package coursework.gauss;

public class ParallelGaussConfig {
    private final int threadCount;
    private final int minRowsForParallelization;
    private final int blockSize;
    private final boolean parallelBackwardSubstitution;
    private final int minColumnsForParallelBackward;

    public ParallelGaussConfig(int threadCount, int minRowsForParallelization, int blockSize) {
        this(threadCount, minRowsForParallelization, blockSize, false, 256);
    }

    public ParallelGaussConfig(
            int threadCount,
            int minRowsForParallelization,
            int blockSize,
            boolean parallelBackwardSubstitution,
            int minColumnsForParallelBackward
    ) {
        if (threadCount <= 0) {
            throw new IllegalArgumentException("Thread count must be greater than 0.");
        }
        if (minRowsForParallelization <= 0) {
            throw new IllegalArgumentException("minRowsForParallelization must be greater than 0.");
        }
        if (blockSize <= 0) {
            throw new IllegalArgumentException("blockSize must be greater than 0.");
        }
        if (minColumnsForParallelBackward <= 0) {
            throw new IllegalArgumentException("minColumnsForParallelBackward must be greater than 0.");
        }

        this.threadCount = threadCount;
        this.minRowsForParallelization = minRowsForParallelization;
        this.blockSize = blockSize;
        this.parallelBackwardSubstitution = parallelBackwardSubstitution;
        this.minColumnsForParallelBackward = minColumnsForParallelBackward;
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

    public boolean isParallelBackwardSubstitution() {
        return parallelBackwardSubstitution;
    }

    public int getMinColumnsForParallelBackward() {
        return minColumnsForParallelBackward;
    }

    @Override
    public String toString() {
        return "ParallelGaussConfig{" +
                "threadCount=" + threadCount +
                ", minRowsForParallelization=" + minRowsForParallelization +
                ", blockSize=" + blockSize +
                ", parallelBackwardSubstitution=" + parallelBackwardSubstitution +
                ", minColumnsForParallelBackward=" + minColumnsForParallelBackward +
                '}';
    }
}