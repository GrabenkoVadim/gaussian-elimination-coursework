package coursework.gauss;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class BenchmarkRunner {

    private static final double EPSILON = 1e-6;

    private final LinearSystemFactory generator;

    public BenchmarkRunner() {
        this.generator = new LinearSystemGenerator();
    }

    public List<BenchmarkResult> runBenchmarks(int[] sizes, int[] threadCounts, int repetitions) {
        List<BenchmarkResult> results = new ArrayList<>();

        for (int size : sizes) {
            warmUp(size, threadCounts, 2);
            results.addAll(runBenchmarksForSize(size, threadCounts, repetitions));
        }

        return results;
    }

    private void warmUp(int size, int[] threadCounts, int warmUpRuns) {
        for (int i = 0; i < warmUpRuns; i++) {
            LinearSystem system = generator.generateDiagonallyDominantSystem(size);

            LinearSystemSolver sequentialSolver = new GaussianEliminationSequential();
            sequentialSolver.solve(system.getMatrix(), system.getVector());

            for (int threadCount : threadCounts) {
                LinearSystemSolver parallelSolver = new GaussianEliminationParallel(threadCount);
                parallelSolver.solve(system.getMatrix(), system.getVector());
            }
        }
    }

    private List<BenchmarkResult> runBenchmarksForSize(int size, int[] threadCounts, int repetitions) {
        List<BenchmarkResult> resultsForSize = new ArrayList<>();

        double[] sequentialTimes = new double[repetitions];
        double[][] parallelTimes = new double[threadCounts.length][repetitions];

        boolean[] parallelCorrect = new boolean[threadCounts.length];
        boolean[] solutionsMatch = new boolean[threadCounts.length];

        boolean sequentialCorrect = true;

        for (int i = 0; i < threadCounts.length; i++) {
            parallelCorrect[i] = true;
            solutionsMatch[i] = true;
        }

        for (int attempt = 0; attempt < repetitions; attempt++) {
            LinearSystem system = generator.generateDiagonallyDominantSystem(size);

            LinearSystemSolver sequentialSolver = new GaussianEliminationSequential();

            long sequentialStart = System.nanoTime();
            double[] sequentialSolution = sequentialSolver.solve(system.getMatrix(), system.getVector());
            long sequentialEnd = System.nanoTime();

            sequentialTimes[attempt] = (sequentialEnd - sequentialStart) / 1_000_000.0;

            boolean currentSequentialCorrect = MatrixUtils.isSolutionCorrect(
                    system.getMatrix(),
                    system.getVector(),
                    sequentialSolution,
                    EPSILON
            );

            sequentialCorrect = sequentialCorrect && currentSequentialCorrect;

            for (int i = 0; i < threadCounts.length; i++) {
                int threadCount = threadCounts[i];
                LinearSystemSolver parallelSolver = new GaussianEliminationParallel(threadCount);

                long parallelStart = System.nanoTime();
                double[] parallelSolution = parallelSolver.solve(system.getMatrix(), system.getVector());
                long parallelEnd = System.nanoTime();

                parallelTimes[i][attempt] = (parallelEnd - parallelStart) / 1_000_000.0;

                boolean currentParallelCorrect = MatrixUtils.isSolutionCorrect(
                        system.getMatrix(),
                        system.getVector(),
                        parallelSolution,
                        EPSILON
                );

                boolean currentSolutionsMatch = MatrixUtils.areVectorsEqual(
                        sequentialSolution,
                        parallelSolution,
                        EPSILON
                );

                parallelCorrect[i] = parallelCorrect[i] && currentParallelCorrect;
                solutionsMatch[i] = solutionsMatch[i] && currentSolutionsMatch;
            }
        }

        double averageSequentialMs = average(sequentialTimes);

        for (int i = 0; i < threadCounts.length; i++) {
            double averageParallelMs = average(parallelTimes[i]);
            double speedup = averageSequentialMs / averageParallelMs;
            double efficiency = speedup / threadCounts[i];

            BenchmarkResult result = new BenchmarkResult(
                    size,
                    threadCounts[i],
                    averageSequentialMs,
                    averageParallelMs,
                    speedup,
                    efficiency,
                    sequentialCorrect,
                    parallelCorrect[i],
                    solutionsMatch[i]
            );

            resultsForSize.add(result);
        }

        return resultsForSize;
    }

    private double average(double[] values) {
        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.length;
    }

    public void printResults(List<BenchmarkResult> results) {
        System.out.println("Benchmark results:");
        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf(
                "%10s %10s %18s %18s %12s %12s %12s %12s %12s%n",
                "Size",
                "Threads",
                "Seq Time (ms)",
                "Par Time (ms)",
                "Speedup",
                "Efficiency",
                "Seq OK",
                "Par OK",
                "Match"
        );
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        for (BenchmarkResult result : results) {
            System.out.printf(
                    "%10d %10d %18.3f %18.3f %12.3f %12.3f %12s %12s %12s%n",
                    result.getSystemSize(),
                    result.getThreadCount(),
                    result.getSequentialTimeMs(),
                    result.getParallelTimeMs(),
                    result.getSpeedup(),
                    result.getEfficiency(),
                    result.isSequentialCorrect(),
                    result.isParallelCorrect(),
                    result.isSolutionsMatch()
            );
        }

        System.out.println("------------------------------------------------------------------------------------------------------------------");
    }

    public void saveResultsToCsv(List<BenchmarkResult> results, String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("Size,Threads,SequentialTimeMs,ParallelTimeMs,Speedup,Efficiency,SequentialCorrect,ParallelCorrect,SolutionsMatch");

            for (BenchmarkResult result : results) {
                writer.printf(
                        "%d,%d,%.6f,%.6f,%.6f,%.6f,%s,%s,%s%n",
                        result.getSystemSize(),
                        result.getThreadCount(),
                        result.getSequentialTimeMs(),
                        result.getParallelTimeMs(),
                        result.getSpeedup(),
                        result.getEfficiency(),
                        result.isSequentialCorrect(),
                        result.isParallelCorrect(),
                        result.isSolutionsMatch()
                );
            }

            System.out.println("Results saved to file: " + fileName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save benchmark results to CSV.", e);
        }
    }
}