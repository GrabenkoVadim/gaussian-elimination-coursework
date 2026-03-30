package coursework.gauss;

import java.util.Arrays;

public final class MatrixUtils {

    private MatrixUtils() {
    }

    public static double[][] copyMatrix(double[][] source) {
        double[][] copy = new double[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Arrays.copyOf(source[i], source[i].length);
        }
        return copy;
    }

    public static double[] copyVector(double[] source) {
        return Arrays.copyOf(source, source.length);
    }

    public static void printAugmentedMatrix(double[][] matrix, double[] vector) {
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                System.out.printf("%12.6f ", matrix[i][j]);
            }
            System.out.printf("| %12.6f%n", vector[i]);
        }
    }

    public static void printSolution(double[] solution) {
        for (int i = 0; i < solution.length; i++) {
            System.out.printf("x[%d] = %.6f%n", i, solution[i]);
        }
    }

    public static double[] multiply(double[][] matrix, double[] vector) {
        int n = matrix.length;
        double[] result = new double[n];

        for (int i = 0; i < n; i++) {
            double sum = 0.0;
            for (int j = 0; j < matrix[i].length; j++) {
                sum += matrix[i][j] * vector[j];
            }
            result[i] = sum;
        }

        return result;
    }

    public static boolean isSolutionCorrect(
            double[][] matrix,
            double[] vector,
            double[] solution,
            double epsilon
    ) {
        double[] calculated = multiply(matrix, solution);

        for (int i = 0; i < vector.length; i++) {
            if (Math.abs(calculated[i] - vector[i]) > epsilon) {
                return false;
            }
        }

        return true;
    }

    public static boolean areVectorsEqual(double[] first, double[] second, double epsilon) {
        if (first.length != second.length) {
            return false;
        }

        for (int i = 0; i < first.length; i++) {
            if (Math.abs(first[i] - second[i]) > epsilon) {
                return false;
            }
        }

        return true;
    }

    public static void swapRows(double[][] matrix, int firstRow, int secondRow) {
        double[] temp = matrix[firstRow];
        matrix[firstRow] = matrix[secondRow];
        matrix[secondRow] = temp;
    }

    public static void swapElements(double[] vector, int firstIndex, int secondIndex) {
        double temp = vector[firstIndex];
        vector[firstIndex] = vector[secondIndex];
        vector[secondIndex] = temp;
    }
}