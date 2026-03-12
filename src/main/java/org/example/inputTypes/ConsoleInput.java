package org.example.inputTypes;

import org.example.algorithm.SimpleIteration;
import org.example.exceptions.UserNotContinueException;
import org.example.model.Matrix;

import java.util.Scanner;

public class ConsoleInput implements IInput {
    private final Scanner scanner = new Scanner(System.in);
    public String buffer;
    public Matrix matrix;

    @Override
    public String getMessage() {
        return "Ввод матрицы с консоли";
    }

    @Override
    public void execute() {
        try {
            createMatrixFromKeyBoard();
            SimpleIteration.compute(matrix, getEpsInit());
        } catch (UserNotContinueException ignored) {}
    }

    public void createMatrixFromKeyBoard() throws UserNotContinueException {
        try {
            int size = getSizeInit();

            System.out.println("Введите строки матрицы:");
            String [][] arr = new String[size][size+1];

            for (int i = 0; i < size; i++) {
                buffer = scanner.nextLine();
                arr[i] = buffer.trim().split(" ");
            }

            double [][] matrix1 = new double[size][size+1];
            for (int i = 0; i < size; i++){
                for (int j = 0; j < size+1; j++) {
                    matrix1[i][j] = Double.parseDouble(arr[i][j].trim().replace(',', '.'));
                }
            }
            matrix = new Matrix(matrix1);

        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Введенные строки не соответствуют размерности");
            createMatrixFromKeyBoard();
        } catch (NumberFormatException e) {
            System.out.println("Проверьте, что введенные данные не повреждены (не содержат буквы и специальные символы, кроме . и ,)");
            createMatrixFromKeyBoard();
        }
    }

    public int getSizeInit() throws UserNotContinueException {
        int size = 0;
        try {
            System.out.println("Введите размерность:");
            String buffer = scanner.nextLine().replace(',', '.');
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
            String buffer = scanner.nextLine().replace(',', '.');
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
