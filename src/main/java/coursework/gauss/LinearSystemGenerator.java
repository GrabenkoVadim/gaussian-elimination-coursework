package coursework.gauss;

import java.util.Random;

public class LinearSystemGenerator implements LinearSystemFactory {

    private static final double MIN_RANDOM_VALUE = -10.0;
    private static final double MAX_RANDOM_VALUE = 10.0;

    private final Random random;

    public LinearSystemGenerator() {
        this.random = new Random();
    }

    public LinearSystemGenerator(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public LinearSystem generateDiagonallyDominantSystem(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Size must be greater than 0.");
        }

        double[][] matrix = new double[size][size];
        double[] vector = new double[size];

        for (int i = 0; i < size; i++) {
            double rowSum = 0.0;

            for (int j = 0; j < size; j++) {
                if (i != j) {
                    matrix[i][j] = randomDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
                    rowSum += Math.abs(matrix[i][j]);
                }
            }

            matrix[i][i] = rowSum + randomDouble(1.0, 5.0);
            vector[i] = randomDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        }

        return new LinearSystem(matrix, vector);
    }

    private double randomDouble(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }
}