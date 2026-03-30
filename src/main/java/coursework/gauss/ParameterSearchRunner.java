package coursework.gauss;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ParameterSearchRunner {

    private static final double EPSILON = 1e-6;

    private final LinearSystemFactory generator;

    public ParameterSearchRunner() {
        this.generator = new LinearSystemGenerator();
    }

    public List<ParameterSearchResult> runSearch(
            int systemSize,
            int[] threadCounts,
            int[] minRowsValues,
            int[] blockSizes,
            int repetitions
    ) {
        List<ParameterSearchResult> results = new ArrayList<>();

        for (int threadCount : threadCounts) {
            for (int minRows : minRowsValues) {
                for (int blockSize : blockSizes) {
                    ParameterSearchResult result = runSingleConfiguration(
                            systemSize,
                            threadCount,
                            minRows,
                            blockSize,
                            repetitions
                    );
                    results.add(result);
                }
            }
        }

        results.sort(Comparator.comparingDouble(ParameterSearchResult::getAverageParallelTimeMs));
        return results;
    }

    private ParameterSearchResult runSingleConfiguration(
            int systemSize,
            int threadCount,
            int minRows,
            int blockSize,
            int repetitions
    ) {
        double totalTimeMs = 0.0;
        boolean parallelCorrect = true;
        boolean solutionsMatch = true;

        for (int attempt = 0; attempt < repetitions; attempt++) {
            LinearSystem system = generator.generateDiagonallyDominantSystem(systemSize);

            LinearSystemSolver sequentialSolver = new GaussianEliminationSequential();
            double[] sequentialSolution = sequentialSolver.solve(system.getMatrix(), system.getVector());

            ParallelGaussConfig config = new ParallelGaussConfig(threadCount, minRows, blockSize);
            LinearSystemSolver parallelSolver = new GaussianEliminationParallel(config);

            long start = System.nanoTime();
            double[] parallelSolution = parallelSolver.solve(system.getMatrix(), system.getVector());
            long end = System.nanoTime();

            totalTimeMs += (end - start) / 1_000_000.0;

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

            parallelCorrect = parallelCorrect && currentParallelCorrect;
            solutionsMatch = solutionsMatch && currentSolutionsMatch;
        }

        return new ParameterSearchResult(
                systemSize,
                threadCount,
                minRows,
                blockSize,
                totalTimeMs / repetitions,
                parallelCorrect,
                solutionsMatch
        );
    }

    public void printTopResults(List<ParameterSearchResult> results, int topN) {
        System.out.println("=== PARAMETER SEARCH RESULTS ===");
        System.out.println("--------------------------------------------------------------------------------------");
        System.out.printf(
                "%10s %10s %12s %12s %20s %12s %12s%n",
                "Size",
                "Threads",
                "MinRows",
                "BlockSize",
                "Par Time (ms)",
                "Par OK",
                "Match"
        );
        System.out.println("--------------------------------------------------------------------------------------");

        int limit = Math.min(topN, results.size());
        for (int i = 0; i < limit; i++) {
            ParameterSearchResult result = results.get(i);
            System.out.printf(
                    "%10d %10d %12d %12d %20.3f %12s %12s%n",
                    result.getSystemSize(),
                    result.getThreadCount(),
                    result.getMinRowsForParallelization(),
                    result.getBlockSize(),
                    result.getAverageParallelTimeMs(),
                    result.isParallelCorrect(),
                    result.isSolutionsMatch()
            );
        }

        System.out.println("--------------------------------------------------------------------------------------");
    }

    public void saveResultsToCsv(List<ParameterSearchResult> results, String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("Size,Threads,MinRowsForParallelization,BlockSize,AverageParallelTimeMs,ParallelCorrect,SolutionsMatch");

            for (ParameterSearchResult result : results) {
                writer.printf(
                        "%d,%d,%d,%d,%.6f,%s,%s%n",
                        result.getSystemSize(),
                        result.getThreadCount(),
                        result.getMinRowsForParallelization(),
                        result.getBlockSize(),
                        result.getAverageParallelTimeMs(),
                        result.isParallelCorrect(),
                        result.isSolutionsMatch()
                );
            }

            System.out.println("Parameter search results saved to file: " + fileName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save parameter search results to CSV.", e);
        }
    }
}