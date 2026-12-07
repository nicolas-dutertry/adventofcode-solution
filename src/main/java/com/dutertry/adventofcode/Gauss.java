package com.dutertry.adventofcode;

public class Gauss {
    public static void main(String[] args) {
        // x + y + z = 10
        // x - y + z = 4
        double[][] a = {
                {1, 1, 1, 10},
                {1, -1, 1, 4}
        };

        elimination(a);

        for (double[] row : a) {
            for (double v : row) {
                System.out.printf("%8.2f", v);
            }
            System.out.println();
        }
    }

    public static void elimination(double[][] a) {
        int rows = a.length;
        int cols = a[0].length;

        int pivotRow = 0;

        for (int pivotCol = 0; pivotCol < cols - 1 && pivotRow < rows; pivotCol++) {

            // Recherche du pivot
            int maxRow = pivotRow;
            for (int r = pivotRow + 1; r < rows; r++) {
                if (Math.abs(a[r][pivotCol]) > Math.abs(a[maxRow][pivotCol])) {
                    maxRow = r;
                }
            }

            if (Math.abs(a[maxRow][pivotCol]) < 1e-10) {
                continue;
            }

            // Permutation
            double[] tmp = a[pivotRow];
            a[pivotRow] = a[maxRow];
            a[maxRow] = tmp;

            // Normalisation de la ligne pivot
            double pivot = a[pivotRow][pivotCol];
            for (int c = pivotCol; c < cols; c++) {
                a[pivotRow][c] /= pivot;
            }

            // Elimination
            for (int r = 0; r < rows; r++) {
                if (r == pivotRow) {
                    continue;
                }

                double factor = a[r][pivotCol];

                for (int c = pivotCol; c < cols; c++) {
                    a[r][c] -= factor * a[pivotRow][c];
                }
            }

            pivotRow++;
        }
    }
}
