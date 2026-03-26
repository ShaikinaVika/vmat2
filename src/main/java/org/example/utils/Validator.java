package org.example.utils;

import java.util.Scanner;

public class Validator {

    Scanner scanner;

    public Validator(Scanner scanner) {
        this.scanner = scanner;
    }

    public int getIntInput(int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.print("Введите число от " + min + " до " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Некорректный ввод. Повторите: ");
            }
        }
    }

    public double getDoubleInput(double min, double max) {
        while (true) {
            try {
                double value = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.print("Введите число от " + min + " до " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Некорректный ввод. Повторите: ");
            }
        }
    }
}
