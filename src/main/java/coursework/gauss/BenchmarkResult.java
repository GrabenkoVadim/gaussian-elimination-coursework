package coursework.gauss;

public class BenchmarkResult {
    private final int systemSize;
    private final int threadCount;
    private final double sequentialTimeMs;
    private final double parallelTimeMs;
    private final double speedup;
    private final double efficiency;
    private final boolean sequentialCorrect;
    private final boolean parallelCorrect;
    private final boolean solutionsMatch;

    public BenchmarkResult(
            int systemSize,
            int threadCount,
            double sequentialTimeMs,
            double parallelTimeMs,
            double speedup,
            double efficiency,
            boolean sequentialCorrect,
            boolean parallelCorrect,
            boolean solutionsMatch
    ) {
        this.systemSize = systemSize;
        this.threadCount = threadCount;
        this.sequentialTimeMs = sequentialTimeMs;
        this.parallelTimeMs = parallelTimeMs;
        this.speedup = speedup;
        this.efficiency = efficiency;
        this.sequentialCorrect = sequentialCorrect;
        this.parallelCorrect = parallelCorrect;
        this.solutionsMatch = solutionsMatch;
    }

    public int getSystemSize() {
        return systemSize;
    }

    public int getThreadCount() {
        return threadCount;
    }

    public double getSequentialTimeMs() {
        return sequentialTimeMs;
    }

    public double getParallelTimeMs() {
        return parallelTimeMs;
    }

    public double getSpeedup() {
        return speedup;
    }

    public double getEfficiency() {
        return efficiency;
    }

    public boolean isSequentialCorrect() {
        return sequentialCorrect;
    }

    public boolean isParallelCorrect() {
        return parallelCorrect;
    }

    public boolean isSolutionsMatch() {
        return solutionsMatch;
    }
}