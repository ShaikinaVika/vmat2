package org.example.inputTypes;

import java.util.Scanner;

public class WillContinue {
    static Scanner scanner = new Scanner(System.in);

    public static boolean execute(String error) {
        System.out.println(error);
        System.out.println("Попробовать снова? (y/n):");
        String answer;
        answer = scanner.nextLine();
        while (!(answer.equals("y") || answer.equals("n"))) {
            System.out.println("Введите y для новой попытки или n для завершения программы:");
            answer = scanner.nextLine();
        }
        return answer.equals("y");
    }
}
