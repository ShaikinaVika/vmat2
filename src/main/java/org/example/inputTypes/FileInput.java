package org.example.inputTypes;

import org.example.algorithm.SimpleIteration;
import org.example.exceptions.UserNotContinueException;
import org.example.exceptions.WrongSizeException;
import org.example.model.Matrix;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class FileInput implements IInput {
    private final Scanner scanner = new Scanner(System.in);

    public String path;
    public Matrix matrix;
    private double epsilone;

    @Override
    public String getMessage() {
        return "Ввод матрицы с файла";
    }

    @Override
    public void execute() {
        try {
            readFileName();
            SimpleIteration.compute(matrix, epsilone);
        } catch (UserNotContinueException ignored) {}
    }

    public void readMatrixFromFile(String fileName) throws UserNotContinueException {
        try(var file = new BufferedReader(new FileReader(fileName))) {
            String[] input_const = file.readLine().trim().split(" ");

            int size = Integer.parseInt(input_const[0].trim().replace(',', '.'));
            epsilone = Double.parseDouble(input_const[1].trim().replace(',', '.'));

            double [][] matrix1 = new double[size][size + 1];
            for (int i = 0; i < size; i++) {
                String[] row = file.readLine().trim().split(" ");
                if (row.length > size + 1) throw new WrongSizeException();

                for (int j = 0; j < size + 1; j++) {
                    matrix1[i][j] = Double.parseDouble(row[j].trim().replace(',', '.'));
                }
            }
            matrix = new Matrix(matrix1);

        } catch (IOException e) {
            boolean flag = WillContinue.execute("Ошибка ввода\n" + e.getMessage());
            if (flag) {
                readFileName();
            } else {
                throw new UserNotContinueException();
            }
        } catch (WrongSizeException e) {
            System.out.println("Проверьте, что данные в файле соответствуют шаблону: ");
            System.out.println("Размерность Точность ");
            System.out.println("*Строки матрицы*");
            readFileName();
        } catch (NumberFormatException e) {
            System.out.println("Проверьте, что данные в файле не повреждены (не содержат буквы и специальные символы, кроме . и ,)");
            readFileName();
        }
    }

    public void readFileName() throws UserNotContinueException {
        System.out.println("Введите имя файла:");
        path = scanner.nextLine();
        readMatrixFromFile(path);
    }
}
