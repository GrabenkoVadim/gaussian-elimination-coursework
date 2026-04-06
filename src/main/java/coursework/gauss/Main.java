package coursework.gauss;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        runSimpleTest();
        runBenchmark();
        runParameterSearch();
    }

    private static void runSimpleTest() {
        LinearSystemGenerator generator = new LinearSystemGenerator(42);
        LinearSystem system = generator.generateDiagonallyDominantSystem(5);

        LinearSystemSolver sequentialSolver = new GaussianEliminationSequential();
        double[] sequentialSolution = sequentialSolver.solve(system.getMatrix(), system.getVector());

        ParallelGaussConfig config = new ParallelGaussConfig(8, 64, 128, true, 256);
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

        System.out.println("Test");
        System.out.println("Seq correct: " + sequentialCorrect);
        System.out.println("Par correct: " + parallelCorrect);
        System.out.println("Match: " + solutionsMatch);
        System.out.println("Config: " + config);
        System.out.println();
    }

    private static void runBenchmark() {
        BenchmarkRunner benchmarkRunner = new BenchmarkRunner();

        int[] sizes = {100, 250, 500, 1000, 2000, 3000, 4000};
        int[] threadCounts = {1, 2, 4, 8, 16};
        int repetitions = 3;

        List<BenchmarkResult> results = benchmarkRunner.runBenchmarks(sizes, threadCounts, repetitions);
        benchmarkRunner.printResults(results);
        benchmarkRunner.saveResultsToCsv(results, "benchmark_results.csv");

        System.out.println();
    }

    private static void runParameterSearch() {
        ParameterSearchRunner searchRunner = new ParameterSearchRunner();

        int systemSize = 1024;
        int[] threadCounts = {1, 2, 4, 8, 16};
        int[] minRowsValues = {32, 64, 128};
        int[] blockSizes = {64, 128, 256};
        int repetitions = 1;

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