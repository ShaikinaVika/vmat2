package org.example;

import org.example.inputTypes.ConsoleInput;
import org.example.inputTypes.FileInput;
import org.example.inputTypes.IInput;
import org.example.inputTypes.RandomInput;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ArrayList<IInput> inputTypes = new ArrayList<>();
        inputTypes.add(new ConsoleInput());
        inputTypes.add(new FileInput());
        inputTypes.add(new RandomInput());
        boolean flag = true;
        while (flag) {
            System.out.println("Введите:");

            for (int i = 0; i < inputTypes.size(); i++) {
                System.out.println((i + 1) + " - " + inputTypes.get(i).getMessage());
            }
            System.out.println("4 - Выход");

            String result = scanner.nextLine();
            if (isNumber(result) && Integer.parseInt(result) > 0 && Integer.parseInt(result) <= inputTypes.size()+1) {
                if (Integer.parseInt(result) == 4) {
                    flag = false;
                } else {
                    int input = Integer.parseInt(result);
                    inputTypes.get(input - 1).execute();
                }
            } else {
                System.out.println("Такого варианта нет");
            }
        }
    }

    private static boolean isNumber(String str) {
        try {
            Integer.parseInt(str);
        } catch(NumberFormatException e) {
            return false;
        }
        return true;
    }
}