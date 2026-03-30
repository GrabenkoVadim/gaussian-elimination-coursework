package coursework.gauss;

public class ParameterSearchResult {
    private final int systemSize;
    private final int threadCount;
    private final int minRowsForParallelization;
    private final int blockSize;
    private final double averageParallelTimeMs;
    private final boolean parallelCorrect;
    private final boolean solutionsMatch;

    public ParameterSearchResult(
            int systemSize,
            int threadCount,
            int minRowsForParallelization,
            int blockSize,
            double averageParallelTimeMs,
            boolean parallelCorrect,
            boolean solutionsMatch
    ) {
        this.systemSize = systemSize;
        this.threadCount = threadCount;
        this.minRowsForParallelization = minRowsForParallelization;
        this.blockSize = blockSize;
        this.averageParallelTimeMs = averageParallelTimeMs;
        this.parallelCorrect = parallelCorrect;
        this.solutionsMatch = solutionsMatch;
    }

    public int getSystemSize() {
        return systemSize;
    }

    public int getThreadCount() {
        return threadCount;
    }

    public int getMinRowsForParallelization() {
        return minRowsForParallelization;
    }

    public int getBlockSize() {
        return blockSize;
    }

    public double getAverageParallelTimeMs() {
        return averageParallelTimeMs;
    }

    public boolean isParallelCorrect() {
        return parallelCorrect;
    }

    public boolean isSolutionsMatch() {
        return solutionsMatch;
    }
}