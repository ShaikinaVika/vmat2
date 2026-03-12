package org.example;

import org.example.algorithm.ChordMethod;
import org.example.algorithm.MethodsOfSolving;
import org.example.algorithm.NewtonMethod;
import org.example.algorithm.SimpleIterationMethod;
import org.example.model.Equation;
import org.example.model.InteractivePlotter;
import org.example.model.Result;

import javax.swing.*;
import java.util.*;
import java.io.*;

public class EquationSolver {
    private List<Equation> equations;
    private Scanner scanner = new Scanner(System.in);;
    private double epsilon;
    private double a, b;
    private MethodsOfSolving method;

    public EquationSolver() {
        initializeEquations();
    }

    private void initializeEquations() {
        equations = new ArrayList<>();

        equations.add(new Equation(
                "x^3 - 2x - 5 = 0",
                x -> Math.pow(x, 3) - 2 * x - 5,
                x -> 3 * Math.pow(x, 2) - 2
        ));

        equations.add(new Equation(
                "sin(x) - x/2 = 0",
                x -> Math.sin(x) - x / 2,
                x -> Math.cos(x) - 0.5
        ));

        equations.add(new Equation(
                "e^(-x) - x = 0",
                x -> Math.exp(-x) - x,
                x -> -Math.exp(-x) - 1
        ));

        equations.add(new Equation(
                "x^2 - 4x + 3 = 0",
                x -> Math.pow(x, 2) - 4 * x + 3,
                x -> 2 * x - 4
        ));

        equations.add(new Equation(
                "ln(x) + x - 2 = 0",
                x -> Math.log(x) + x - 2,
                x -> 1.0 / x + 1
        ));
    }

    public void run() {
        System.out.println("=== Решение нелинейных уравнений ===");

        Equation selectedEquation = selectEquation();
        if (selectedEquation == null) return;

        if (!selectInputSource()) {
            return;
        }

        if (!selectMethod()) return;

        if (!validateInterval(selectedEquation)) return;

        Result result = method.solve(selectedEquation, a, b);

        outputResults(result, selectedEquation);

        SwingUtilities.invokeLater(() -> {
            InteractivePlotter.plotFunction(
                    "График функции f(x) = x³ - 2x - 5",
                    "x",
                    "y",
                    selectedEquation.getFunc(),
                    a, b,     // интервал
                    result.root
            );
        });
    }

    private boolean selectInputSource() {
        System.out.println("\nВыберите способ ввода данных:");
        System.out.println("1. С клавиатуры");
        System.out.println("2. Из файла");
        System.out.print("Ваш выбор: ");

        int choice = getIntInput(1, 2);

        if (choice == 2) {
            return readFromFile();
        }
        return inputIntervalAndEpsilon();
    }

    private boolean readFromFile() {
        System.out.print("Введите имя файла: ");
        String filename = scanner.nextLine();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ");
                if (parts.length == 3) {
                        try {
                            a = Double.parseDouble(parts[0].trim().replace(",", "."));
                            b = Double.parseDouble(parts[1].trim().replace(",", "."));
                            epsilon = Double.parseDouble(parts[2].trim().replace(",", "."));
                        } catch (NumberFormatException e) {
                            System.out.print("Некорректный ввод. Повторите: ");
                        }

                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
            return false;
        }
    }

    private Equation selectEquation() {
        System.out.println("\nДоступные уравнения:");
        for (int i = 0; i < equations.size(); i++) {
            System.out.println((i + 1) + ". " + equations.get(i).getName());
        }

        System.out.print("Выберите уравнение (1-" + equations.size() + "): ");
        int choice = getIntInput(1, equations.size());

        return equations.get(choice - 1);
    }

    private boolean selectMethod() {
        System.out.println("\nВыберите метод решения:");
        System.out.println("1. Метод хорд");
        System.out.println("2. Метод Ньютона");
        System.out.println("3. Метод простой итерации");
        System.out.print("Ваш выбор: ");

        int choice = getIntInput(1, 3);

        switch (choice) {
            case 1:
                method = new ChordMethod(epsilon);
                break;
            case 2:
                method = new NewtonMethod(epsilon);
                break;
            case 3:
                method = new SimpleIterationMethod(epsilon);
                break;
        }

        return true;
    }

    private boolean inputIntervalAndEpsilon() {
        System.out.println("\nВведите интервал поиска корня:");
        System.out.print("Начало интервала a: ");
        a = getDoubleInput(-1000, 1000);

        System.out.print("Конец интервала b: ");
        b = getDoubleInput(a, 1000);

        System.out.print("Введите погрешность вычисления: ");
        epsilon = getDoubleInput(1e-15, 1.0);

        return true;
    }

    private boolean validateInterval(Equation eq) {
        double fa = eq.f(a);
        double fb = eq.f(b);

        if (fa * fb > 0) {
            System.out.println("\nВнимание: На интервале [" + a + ", " + b + "]");
            System.out.println("значения функции на концах имеют одинаковые знаки.");
            System.out.println("Возможно, на интервале нет корня или их несколько.");

            return false;
        }

        return true;
    }

    private void outputResults(Result result, Equation eq) {
        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
        System.out.println("Уравнение: " + eq.getName());
        System.out.println("Интервал: [" + a + ", " + b + "]");
        System.out.println("Метод: " + method.getClass().getSimpleName());
        System.out.println("Погрешность: " + epsilon);
        System.out.println("\n" + result);

        System.out.print("\nСохранить результаты в файл? (1 - да, 0 - нет): ");
        int choice = getIntInput(0, 1);

        if (choice == 1) {
            saveResultsToFile(result, eq);
        }
    }

    private void saveResultsToFile(Result result, Equation eq) {
        System.out.print("Введите имя файла для сохранения: ");
        String filename = scanner.nextLine();

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=== РЕЗУЛЬТАТЫ РЕШЕНИЯ УРАВНЕНИЯ ===");
            writer.println("Уравнение: " + eq.getName());
            writer.println("Интервал: [" + a + ", " + b + "]");
            writer.println("Метод: " + method.getClass().getSimpleName());
            writer.println("Погрешность: " + epsilon);
            writer.println();
            writer.println(result.toString());

            System.out.println("Результаты сохранены в файл: " + filename);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения в файл: " + e.getMessage());
        }
    }

    private int getIntInput(int min, int max) {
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

    private double getDoubleInput(double min, double max) {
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

    public static void main(String[] args) {
        EquationSolver solver = new EquationSolver();
        solver.run();
    }
}