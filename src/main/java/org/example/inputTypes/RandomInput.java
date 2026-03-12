package org.example.inputTypes;

import org.example.algorithm.SimpleIteration;
import org.example.exceptions.UserNotContinueException;
import org.example.model.Matrix;

import java.util.Scanner;

public class RandomInput implements IInput {
    private final Scanner scanner = new Scanner(System.in);
    public Matrix matrix;

    @Override
    public String getMessage() {
        return "Генерация случайной матрицы";
    }

    @Override
    public void execute() {
        try {
            int size = getSizeInit();
            double eps = getEpsInit();
            matrix = createRandomMatrix(size);
            SimpleIteration.compute(matrix, eps);
        } catch (UserNotContinueException ignored) {}
    }

    public Matrix createRandomMatrix(int size) {
        double[][] matrix = new double[size][size + 1];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix.length + 1; j++) {
                matrix[i][j] = Math.random() * 50 - 25;
                if (i==j) {
                    matrix[i][i] = 10000;
                }
            }
        }
        return new Matrix(matrix);
    }

    public int getSizeInit() throws UserNotContinueException {
        int size = 0;
        try {
            System.out.println("Введите размерность:");
            String buffer = scanner.nextLine();
            size = Integer.parseInt(buffer);
            if (size > 20 || size <= 0) {
                throw new Exception();
            }
        } catch (Exception e) {
            boolean flag = WillContinue.execute("Введена неверная размерность");
            if (flag) {
                size = getSizeInit();
            } else {
                throw new UserNotContinueException();
            }
        }
        return size;
    }

    public double getEpsInit() throws UserNotContinueException {
        double eps = 0;
        try {
            System.out.println("Введите точность:");
            String buffer = scanner.nextLine();
            eps = Double.parseDouble(buffer);
        } catch (Exception e) {
            boolean flag = WillContinue.execute("Введена неверная точность");
            if (flag) {
                eps = getEpsInit();
            } else {
                throw new UserNotContinueException();
            }
        }
        return eps;
    }
}
