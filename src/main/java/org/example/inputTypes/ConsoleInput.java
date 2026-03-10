package org.example.inputTypes;

import org.example.algorithm.SimpleIteration;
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
        matrix = createMatrixFromKeyBoard();

        SimpleIteration.compute(matrix, getEpsInit());
    }

    public Matrix createMatrixFromKeyBoard(){
        try {
            int size = getSizeInit();

            System.out.println("Введите строки матрицы:");
            String [][] arr = new String[size][size+1];

            for (int i = 0; i < size; i++) {
                buffer = scanner.nextLine();
                arr[i] = buffer.trim().split(" ");
            }

            double [][] matrix = new double[size][size+1];
            for (int i = 0; i < size; i++){
                for (int j = 0; j < size+1; j++) {
                    matrix[i][j] = Double.parseDouble(arr[i][j].trim().replace(',', '.'));
                }
            }
            return new Matrix(matrix);

        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Введенные строки не соответствуют размерности");
            execute();
        } catch (NumberFormatException e) {
            System.out.println("Проверьте, что введенные данные не повреждены (не содержат буквы и специальные символы, кроме . и ,)");
            execute();
        }
        return new Matrix(new double[0][0]);
    }

    public int getSizeInit() {
        int size = 0;
        try {
            System.out.println("Введите размерность:");
            String buffer = scanner.nextLine().replace(',', '.');
            size = Integer.parseInt(buffer);
            if (size > 20 || size <= 0) {
                throw new Exception();
            }
        } catch (Exception e) {
            System.out.println("Введена неверная размерность");
            System.out.println("Попробовать снова? (y/n):");
            String answer;
            answer = scanner.nextLine();
            while (!(answer.equals("y") || answer.equals("n"))) {
                System.out.println("Введите y для новой попытки или n для завершения программы:");
                answer = scanner.nextLine();
            }
            if (answer.equals("y")) {
                size = getSizeInit();
            } else if (answer.equals("n")) {
                System.exit(0);
            }
        }
        return size;
    }

    public double getEpsInit() {
        double eps = 0;
        try {
            System.out.println("Введите точность:");
            String buffer = scanner.nextLine().replace(',', '.');
            eps = Double.parseDouble(buffer);
        } catch (Exception e) {
            System.out.println("Введена неверная точность");
            System.out.println("Попробовать снова? (y/n):");
            String answer;
            answer = scanner.nextLine();
            while (!(answer.equals("y") || answer.equals("n"))) {
                System.out.println("Введите y для новой попытки или n для завершения программы:");
                answer = scanner.nextLine();
            }
            if (answer.equals("y")) {
                eps = getEpsInit();
            } else if (answer.equals("n")) {
                System.exit(0);
            }
        }
        return eps;
    }
}
