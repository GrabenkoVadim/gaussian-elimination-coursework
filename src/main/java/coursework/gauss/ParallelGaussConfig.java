package coursework.gauss;

public class ParallelGaussConfig {
    private final int threadCount;
    private final int minRowsForParallelization;
    private final int blockSize;

    public ParallelGaussConfig(int threadCount, int minRowsForParallelization, int blockSize) {
        if (threadCount <= 0) {
            throw new IllegalArgumentException("Thread count must be greater than 0.");
        }
        if (minRowsForParallelization <= 0) {
            throw new IllegalArgumentException("minRowsForParallelization must be greater than 0.");
        }
        if (blockSize <= 0) {
            throw new IllegalArgumentException("blockSize must be greater than 0.");
        }

        this.threadCount = threadCount;
        this.minRowsForParallelization = minRowsForParallelization;
        this.blockSize = blockSize;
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

    @Override
    public String toString() {
        return "ParallelGaussConfig{" +
                "threadCount=" + threadCount +
                ", minRowsForParallelization=" + minRowsForParallelization +
                ", blockSize=" + blockSize +
                '}';
    }
}