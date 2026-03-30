package coursework.gauss;

public class GaussianEliminationSequential implements LinearSystemSolver {

    private static final double EPSILON = 1e-10;

    @Override
    public double[] solve(double[][] matrix, double[] vector) {
        double[][] a = MatrixUtils.copyMatrix(matrix);
        double[] b = MatrixUtils.copyVector(vector);

        int n = a.length;

        forwardElimination(a, b, n);
        return backwardSubstitution(a, b, n);
    }

    private void forwardElimination(double[][] a, double[] b, int n) {
        for (int k = 0; k < n; k++) {
            int pivotRowIndex = findPivotRow(a, k, n);

            if (Math.abs(a[pivotRowIndex][k]) < EPSILON) {
                throw new IllegalArgumentException("The system has no unique solution.");
            }

            if (pivotRowIndex != k) {
                MatrixUtils.swapRows(a, k, pivotRowIndex);
                MatrixUtils.swapElements(b, k, pivotRowIndex);
            }

            double[] pivotRow = a[k];
            double pivot = pivotRow[k];
            double invPivot = 1.0 / pivot;
            double pivotB = b[k];

            for (int i = k + 1; i < n; i++) {
                double[] currentRow = a[i];
                double factor = currentRow[k] * invPivot;
                currentRow[k] = 0.0;

                for (int j = k + 1; j < n; j++) {
                    currentRow[j] -= factor * pivotRow[j];
                }

                b[i] -= factor * pivotB;
            }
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