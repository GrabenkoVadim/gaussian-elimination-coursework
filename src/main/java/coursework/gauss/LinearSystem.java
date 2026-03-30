package coursework.gauss;

public class LinearSystem {
    private final double[][] matrix;
    private final double[] vector;

    public LinearSystem(double[][] matrix, double[] vector) {
        if (matrix == null || vector == null) {
            throw new IllegalArgumentException("Matrix and vector must not be null.");
        }

        if (matrix.length == 0) {
            throw new IllegalArgumentException("Matrix must not be empty.");
        }

        if (matrix.length != vector.length) {
            throw new IllegalArgumentException("Matrix row count must match vector length.");
        }

        int columns = matrix[0].length;
        if (columns != matrix.length) {
            throw new IllegalArgumentException("Matrix must be square.");
        }

        for (double[] row : matrix) {
            if (row == null || row.length != columns) {
                throw new IllegalArgumentException("All matrix rows must have the same length.");
            }
        }

        this.matrix = matrix;
        this.vector = vector;
    }

    public double[][] getMatrix() {
        return matrix;
    }

    public double[] getVector() {
        return vector;
    }

    public int size() {
        return matrix.length;
    }
}