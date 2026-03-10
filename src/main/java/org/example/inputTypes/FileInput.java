package org.example.inputTypes;

import org.example.algorithm.SimpleIteration;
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
        System.out.println("Введите имя файла:");
        path = scanner.nextLine();
        matrix = readMatrixFromFile(path);
        SimpleIteration.compute(matrix, epsilone);
    }

    public Matrix readMatrixFromFile(String fileName) {
        try(var file = new BufferedReader(new FileReader(fileName))) {
            String[] input_const = file.readLine().trim().split(" ");

            int size = Integer.parseInt(input_const[0].trim().replace(',', '.'));
            epsilone = Double.parseDouble(input_const[1].trim().replace(',', '.'));

            double [][] matrix = new double[size][size + 1];
            for (int i = 0; i < size; i++) {
                String[] row = file.readLine().trim().split(" ");
                if (row.length > size + 1) throw new ArrayIndexOutOfBoundsException();

                for (int j = 0; j < size + 1; j++) {
                    matrix[i][j] = Double.parseDouble(row[j].trim().replace(',', '.'));
                }
            }
            return new Matrix(matrix);

        } catch (IOException e) {
            System.out.println("Ошибка ввода");
            System.out.println(e.getMessage());
            System.out.println("Попробовать снова? (y/n):");
            String answer;
            answer = scanner.nextLine();
            while (!(answer.equals("y") || answer.equals("n"))) {
                System.out.println("Введите y для новой попытки или n для завершения программы:");
                answer = scanner.nextLine();
            }
            if (answer.equals("y")) {
                execute();
                System.exit(0);
            } else if (answer.equals("n")) {
                System.exit(0);
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Проверьте, что данные в файле соответствуют шаблону: ");
            System.out.println("Размерность Точность ");
            System.out.println("*Строки матрицы*");
            execute();
        } catch (NumberFormatException e) {
            System.out.println("Проверьте, что данные в файле не повреждены (не содержат буквы и специальные символы, кроме . и ,)");
            execute();
        }
        return new Matrix(new double[0][0]);
    }
}
