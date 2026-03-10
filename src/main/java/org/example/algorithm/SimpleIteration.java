package org.example.algorithm;

import org.example.Printer;
import org.example.model.Matrix;
import org.example.model.Result;

import java.util.ArrayList;

import static java.lang.Math.abs;

public class SimpleIteration {
    private static final Printer printer = new Printer();
    private static double[][] data;
    private static boolean isDiagonal = false;

    public static void compute(Matrix matrix, double eps) {
        printer.printMatrix(matrix);
        printer.println("");

        if (checkDiagonal(matrix.getMatrix(), matrix.getSize())) {
            Result rs = methodOfSimpleIterations(matrix, eps);

            printer.println("Норма:");
            printer.println(rs.getNorma());
            printer.println(rs.getTable());
            printer.printVector("Решение (вектор x): ", rs.getResult());
            printer.printVector("Вектор невязки: ", rs.getResiduals());
            return;
        }

        int count = permuteMatrix(matrix.getMatrix(), 0, matrix.getSize() - 1);
        printer.println("Перестановок строк: "+ count);
        if (data != null) {
            Matrix newMatrix = new Matrix(data);
            printer.println("После перестановки строк");
            printer.printMatrix(newMatrix);

            Result rs = methodOfSimpleIterations(newMatrix, eps);

            printer.println("\nНорма:");
            printer.println(rs.getNorma() + "\n");
            printer.println(rs.getTable());
            printer.printVector("Решение системы: ", rs.getResult());
            printer.printVector("Вектор невязки: ", rs.getResiduals());
        } else {
            printer.println("Нет диагонального преобладания");
        }
    }

    public static boolean checkDiagonal(double[][] matrix, int size) {
        boolean res = true;
        int i, j;
        double sum;

        for (i = 0; i < size; i++) {
            sum = 0;
            for (j = 0; j < size; j++) {
                sum += abs(matrix[i][j]);
            }

            sum -= abs(matrix[i][i]);
            if (sum >= abs(matrix[i][i])) {
                res = false;
            }
        }
        return res;
    }

    public static int permuteMatrix(double[][] matrix, int startRow, int endRow) {
        if (startRow == endRow) {
            if (checkDiagonal(matrix, matrix.length)) {
                isDiagonal = true;
                data = new double[matrix.length][matrix.length + 1];

                for (int i = 0; i < matrix.length; i++) {
                    for (int j = 0; j < matrix.length + 1; j++) {
                        data[i][j] = matrix[i][j];
                    }
                }
            }
            return 1;
        }

        int count = 0;
        for (int i = startRow; i <= endRow; i++) {

            if (isDiagonal) {
                break;
            }
            double[] temp = matrix[startRow];
            matrix[startRow] = matrix[i];
            matrix[i] = temp;

            count += permuteMatrix(matrix, startRow + 1, endRow);

            temp = matrix[startRow];
            matrix[startRow] = matrix[i];
            matrix[i] = temp;
        }

        return count;
    }

    public static double calcNorma (Matrix matrix) {
        double norma, normaSum;
        norma = 0;
        for (int i = 0; i < matrix.getSize(); i++) {
            normaSum = 0;
            for (int j = 0; j < matrix.getSize(); j++) {
                if (j != i) {
                    normaSum += abs(matrix.getMatrix()[i][j] / matrix.getMatrix()[i][i]);
                }
            }
            if (normaSum > norma) {
                norma = normaSum;
            }
        }
        return norma;
    }

    private static Result methodOfSimpleIterations(Matrix matrix, double eps) {
        Result rs = new Result();
        double[] x = new double[matrix.getSize()];
        rs.setNorma(calcNorma(matrix));

        double norma, sum, t;
        do {
            ArrayList<Double> epsis = new ArrayList<>();
            norma = 0;

            for (int i = 0; i < matrix.getSize(); i++) {
                t = x[i];
                sum = 0;

                for (int j = 0; j < matrix.getSize(); j++) {
                    if (j != i) {
                        sum += matrix.getMatrix()[i][j] * x[j];
                    }
                }

                x[i] = (matrix.getVector()[i] - sum) / matrix.getMatrix()[i][i];
                epsis.add(abs(x[i] - t));

                if (abs(x[i] - t) > norma) {
                    norma = abs(x[i] - t);
                }
            }
            rs.addIter(x);
            rs.addEps(epsis);
        } while (norma > eps);

        rs.setResult(x);

        ArrayList<Double> residuals = new ArrayList<>();

        for (int i = 0; i < matrix.getSize(); i++) {
            double S = 0;
            for (int j = 0; j < matrix.getSize(); j++) {
                S += matrix.getMatrix()[i][j] * x[j];
            }
            residuals.add(S - matrix.getVector()[i]);
        }

        rs.setResiduals(residuals);
        return rs;
    }
}
