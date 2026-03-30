package coursework.gauss;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class GaussianEliminationParallel implements LinearSystemSolver {

    private static final double EPSILON = 1e-10;

    private final ParallelGaussConfig config;

    public GaussianEliminationParallel(int threadCount) {
        this(new ParallelGaussConfig(threadCount, 64, 64));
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
            return backwardSubstitution(a, b, n);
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

            try {
                List<Future<Void>> futures = executorService.invokeAll(tasks);
                for (Future<Void> future : futures) {
                    future.get();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Parallel execution was interrupted.", e);
            } catch (ExecutionException e) {
                throw new RuntimeException("Error during parallel elimination.", e);
            }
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

    private double[] backwardSubstitution(double[][] a, double[] b, int n) {
        double[] x = new double[n];

        for (int i = n - 1; i >= 0; i--) {
            double[] row = a[i];
            double sum = 0.0;

            for (int j = i + 1; j < n; j++) {
                sum += row[j] * x[j];
            }

            if (Math.abs(row[i]) < EPSILON) {
                throw new IllegalArgumentException("The system has no unique solution.");
            }

            x[i] = (b[i] - sum) / row[i];
        }

        return x;
    }
}