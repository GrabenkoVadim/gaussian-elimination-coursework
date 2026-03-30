package coursework.gauss;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        printSystemInfo();
        runSimpleTest();
        runBenchmark();
        runParameterSearch();
    }

    private static void printSystemInfo() {
        System.out.println("=== SYSTEM INFO ===");
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("OS name: " + System.getProperty("os.name"));
        System.out.println("OS version: " + System.getProperty("os.version"));
        System.out.println();
    }

    private static void runSimpleTest() {
        System.out.println("=== SIMPLE TEST ===");

        LinearSystemGenerator generator = new LinearSystemGenerator(42);
        LinearSystem system = generator.generateDiagonallyDominantSystem(5);

        LinearSystemSolver sequentialSolver = new GaussianEliminationSequential();
        double[] sequentialSolution = sequentialSolver.solve(system.getMatrix(), system.getVector());

        ParallelGaussConfig config = new ParallelGaussConfig(4, 64, 128);
        LinearSystemSolver parallelSolver = new GaussianEliminationParallel(config);
        double[] parallelSolution = parallelSolver.solve(system.getMatrix(), system.getVector());

        boolean sequentialCorrect = MatrixUtils.isSolutionCorrect(
                system.getMatrix(),
                system.getVector(),
                sequentialSolution,
                1e-6
        );

        boolean parallelCorrect = MatrixUtils.isSolutionCorrect(
                system.getMatrix(),
                system.getVector(),
                parallelSolution,
                1e-6
        );

        boolean solutionsMatch = MatrixUtils.areVectorsEqual(
                sequentialSolution,
                parallelSolution,
                1e-6
        );

        System.out.println("Parallel config: " + config);
        System.out.println("Sequential correct: " + sequentialCorrect);
        System.out.println("Parallel correct: " + parallelCorrect);
        System.out.println("Solutions match: " + solutionsMatch);
        System.out.println();
    }

    private static void runBenchmark() {
        System.out.println("=== BENCHMARK ===");

        BenchmarkRunner benchmarkRunner = new BenchmarkRunner();

        int[] sizes = {1024, 1536, 2048, 2560, 3072};
        int[] threadCounts = {2, 4, 8};
        int repetitions = 3;

        List<BenchmarkResult> results = benchmarkRunner.runBenchmarks(sizes, threadCounts, repetitions);
        benchmarkRunner.printResults(results);
        benchmarkRunner.saveResultsToCsv(results, "benchmark_results.csv");

        System.out.println();
    }

    private static void runParameterSearch() {
        System.out.println("=== PARAMETER SEARCH ===");

        ParameterSearchRunner searchRunner = new ParameterSearchRunner();

        int systemSize = 1024;
        int[] threadCounts = {2, 4, 8};
        int[] minRowsValues = {32, 64, 128};
        int[] blockSizes = {32, 64, 128, 256};
        int repetitions = 3;

        List<ParameterSearchResult> results = searchRunner.runSearch(
                systemSize,
                threadCounts,
                minRowsValues,
                blockSizes,
                repetitions
        );

        searchRunner.printTopResults(results, 10);
        searchRunner.saveResultsToCsv(results, "parameter_search_results.csv");

        System.out.println();
    }
}