package coursework.gauss;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class GaussianEliminationParallel implements LinearSystemSolver {

    private static final double EPSILON = 1e-10;

    private final ParallelGaussConfig config;

    public GaussianEliminationParallel(int threadCount) {
        this(new ParallelGaussConfig(threadCount, 64, 128, true, 256));
    }

    public GaussianEliminationParallel(ParallelGaussConfig config) {
        this.config = config;
    }

    @Override
    public double[] solve(double[][] matrix, double[] vector) {
        double[][] a = MatrixUtils.copyMatrix(matrix);
        double[] b = MatrixUtils.copyVector(vector);

        int n = a.length;
        ExecutorService executorService = Executors.newFixedThreadPool(config.getThreadCount());

        try {
            forwardEliminationParallel(a, b, n, executorService);
            return backwardSubstitution(a, b, n, executorService);
        } finally {
            executorService.shutdown();
        }
    }

    private void forwardEliminationParallel(
            double[][] a,
            double[] b,
            int n,
            ExecutorService executorService
    ) {
        for (int k = 0; k < n; k++) {
            int pivotRowIndex = findPivotRow(a, k, n);

            if (Math.abs(a[pivotRowIndex][k]) < EPSILON) {
                throw new IllegalArgumentException("The system has no unique solution.");
            }

            if (pivotRowIndex != k) {
                MatrixUtils.swapRows(a, k, pivotRowIndex);
                MatrixUtils.swapElements(b, k, pivotRowIndex);
            }

            int rowsBelow = n - (k + 1);
            if (rowsBelow <= 0) {
                continue;
            }

            if (rowsBelow < config.getMinRowsForParallelization()) {
                eliminateRowsBlock(a, b, k, k + 1, n, n);
                continue;
            }

            int taskCount = Math.min(config.getThreadCount(), rowsBelow);
            int rowsPerTask = (rowsBelow + taskCount - 1) / taskCount;

            List<Callable<Void>> tasks = new ArrayList<>(taskCount);

            for (int taskIndex = 0; taskIndex < taskCount; taskIndex++) {
                int startRow = k + 1 + taskIndex * rowsPerTask;
                int endRow = Math.min(startRow + rowsPerTask, n);

                if (startRow >= endRow) {
                    continue;
                }

                int currentK = k;
                int currentStartRow = startRow;
                int currentEndRow = endRow;

                tasks.add(() -> {
                    eliminateRowsBlock(a, b, currentK, currentStartRow, currentEndRow, n);
                    return null;
                });
            }

            invokeAll(executorService, tasks, "Error during parallel forward elimination.");
        }
    }

    private void eliminateRowsBlock(
            double[][] a,
            double[] b,
            int k,
            int startRow,
            int endRow,
            int n
    ) {
        double[] pivotRow = a[k];
        double pivot = pivotRow[k];
        double invPivot = 1.0 / pivot;
        double pivotB = b[k];

        for (int i = startRow; i < endRow; i++) {
            double[] currentRow = a[i];
            double factor = currentRow[k] * invPivot;
            currentRow[k] = 0.0;

            for (int j = k + 1; j < n; j++) {
                currentRow[j] -= factor * pivotRow[j];
            }

            b[i] -= factor * pivotB;
        }
    }

    private int findPivotRow(double[][] a, int column, int n) {
        int pivotRow = column;
        double max = Math.abs(a[column][column]);

        for (int i = column + 1; i < n; i++) {
            double current = Math.abs(a[i][column]);
            if (current > max) {
                max = current;
                pivotRow = i;
            }
        }

        return pivotRow;
    }

    private double[] backwardSubstitution(
            double[][] a,
            double[] b,
            int n,
            ExecutorService executorService
    ) {
        double[] x = new double[n];

        for (int i = n - 1; i >= 0; i--) {
            double[] row = a[i];

            if (Math.abs(row[i]) < EPSILON) {
                throw new IllegalArgumentException("The system has no unique solution.");
            }

            int columnsToProcess = n - (i + 1);
            double sum;

            if (!config.isParallelBackwardSubstitution()
                    || columnsToProcess < config.getMinColumnsForParallelBackward()) {
                sum = computeSequentialSum(row, x, i + 1, n);
            } else {
                sum = computeParallelSum(row, x, i + 1, n, executorService);
            }

            x[i] = (b[i] - sum) / row[i];
        }

        return x;
    }

    private double computeSequentialSum(double[] row, double[] x, int start, int end) {
        double sum = 0.0;
        for (int j = start; j < end; j++) {
            sum += row[j] * x[j];
        }
        return sum;
    }

    private double computeParallelSum(
            double[] row,
            double[] x,
            int start,
            int end,
            ExecutorService executorService
    ) {
        int length = end - start;
        int taskCount = Math.min(config.getThreadCount(), length);
        int columnsPerTask = (length + taskCount - 1) / taskCount;

        List<Callable<Double>> tasks = new ArrayList<>(taskCount);

        for (int taskIndex = 0; taskIndex < taskCount; taskIndex++) {
            int chunkStart = start + taskIndex * columnsPerTask;
            int chunkEnd = Math.min(chunkStart + columnsPerTask, end);

            if (chunkStart >= chunkEnd) {
                continue;
            }

            tasks.add(() -> {
                double partialSum = 0.0;
                for (int j = chunkStart; j < chunkEnd; j++) {
                    partialSum += row[j] * x[j];
                }
                return partialSum;
            });
        }

        try {
            List<Future<Double>> futures = executorService.invokeAll(tasks);
            double total = 0.0;
            for (Future<Double> future : futures) {
                total += future.get();
            }
            return total;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parallel backward substitution was interrupted.", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Error during parallel backward substitution.", e);
        }
    }

    private void invokeAll(
            ExecutorService executorService,
            List<Callable<Void>> tasks,
            String errorMessage
    ) {
        try {
            List<Future<Void>> futures = executorService.invokeAll(tasks);
            for (Future<Void> future : futures) {
                future.get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parallel execution was interrupted.", e);
        } catch (ExecutionException e) {
            throw new RuntimeException(errorMessage, e);
        }
    }
}