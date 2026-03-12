package org.example;

import org.example.algorithm.NewtonSystemMethod;
import org.example.model.*;

import javax.swing.*;
import java.util.*;
import java.io.*;

public class SystemSolver {
    private List<SystemEquation> systems;
    private Scanner scanner = new Scanner(System.in);
    private double epsilon;
    private double x1_0, x2_0;

    public SystemSolver() {
        initializeSystems();
    }

    private void initializeSystems() {
        systems = new ArrayList<>();

        // Система 1: пересечение окружности и параболы
        // x^2 + y^2 = 4
        // y = x^2 - 2
        systems.add(new SystemEquation(
                "Окружность и парабола:\n  x^2 + y^2 = 4\n  y = x^2 - 2",
                (x1, x2) -> x1 * x1 + x2 * x2 - 4,  // f1 = x^2 + y^2 - 4 = 0
                (x1, x2) -> x2 - x1 * x1 + 2,        // f2 = y - x^2 + 2 = 0
                (x1, x2) -> new double[][]{
                        {2 * x1, 2 * x2},                 // df1/dx, df1/dy
                        {-2 * x1, 1}                       // df2/dx, df2/dy
                }
        ));

        // Система 2: пересечение двух кривых
        // sin(x) + y = 1
        // x - cos(y) = 0
        systems.add(new SystemEquation(
                "Тригонометрическая система:\n  sin(x) + y = 1\n  x - cos(y) = 0",
                (x1, x2) -> Math.sin(x1) + x2 - 1,     // f1 = sin(x) + y - 1 = 0
                (x1, x2) -> x1 - Math.cos(x2),          // f2 = x - cos(y) = 0
                (x1, x2) -> new double[][]{
                        {Math.cos(x1), 1},                   // df1/dx, df1/dy
                        {1, Math.sin(x2)}                     // df2/dx, df2/dy
                }
        ));

        // Система 3: экспоненциальная система
        // e^x + y = 3
        // x^2 + y^2 = 4
        systems.add(new SystemEquation(
                "Экспоненциальная система:\n  e^x + y = 3\n  x^2 + y^2 = 4",
                (x1, x2) -> Math.exp(x1) + x2 - 3,      // f1 = e^x + y - 3 = 0
                (x1, x2) -> x1 * x1 + x2 * x2 - 4,       // f2 = x^2 + y^2 - 4 = 0
                (x1, x2) -> new double[][]{
                        {Math.exp(x1), 1},                    // df1/dx, df1/dy
                        {2 * x1, 2 * x2}                       // df2/dx, df2/dy
                }
        ));
    }

    public void run() {
        System.out.println("=== РЕШЕНИЕ СИСТЕМ НЕЛИНЕЙНЫХ УРАВНЕНИЙ МЕТОДОМ НЬЮТОНА ===");

        SystemEquation selectedSystem = selectSystem();
        if (selectedSystem == null) return;

        if (!inputInitialApproximations()) return;

        System.out.print("Введите погрешность вычисления: ");
        epsilon = getDoubleInput(1e-15, 1.0);

        NewtonSystemMethod method = new NewtonSystemMethod(epsilon);

        System.out.println("\nРешение системы...");
        SystemResult result = method.solve(selectedSystem, x1_0, x2_0);

        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
        System.out.println(result);

        verifySolution(selectedSystem, result);

        saveResultsToFile(result, selectedSystem);

        SwingUtilities.invokeLater(() -> {
            InteractivePlotter.plotSystem(
                    "Система уравнений",
                    "X", "Y",
                    selectedSystem.getFunc1(),
                    selectedSystem.getFunc2(),
                    result.x1 - 3, result.x1 + 3,
                    result.x2 - 3, result.x2 + 3,
                    result.x1, result.x2
            );
        });

    }

    private SystemEquation selectSystem() {
        System.out.println("\nДоступные системы уравнений:");
        for (int i = 0; i < systems.size(); i++) {
            System.out.println("\n" + (i + 1) + ". " + systems.get(i).getName());
        }

        System.out.print("\nВыберите систему (1-" + systems.size() + "): ");
        int choice = getIntInput(1, systems.size());

        return systems.get(choice - 1);
    }

    private boolean inputInitialApproximations() {
        System.out.println("\nВведите начальные приближения:");

        System.out.print("x1₀ = ");
        x1_0 = getDoubleInput(-100, 100);

        System.out.print("x2₀ = ");
        x2_0 = getDoubleInput(-100, 100);

        return true;
    }

    private void verifySolution(SystemEquation system, SystemResult result) {
        System.out.println("\n=== ПРОВЕРКА РЕШЕНИЯ ===");

        if (!result.success) {
            System.out.println("Решение не найдено, проверка невозможна.");
            return;
        }

        double f1 = system.f1(result.x1, result.x2);
        double f2 = system.f2(result.x1, result.x2);

        System.out.println("Подстановка найденного решения в исходную систему:");
        System.out.println(String.format("f1(% .8f, % .8f) = % .2e", result.x1, result.x2, f1));
        System.out.println(String.format("f2(% .8f, % .8f) = % .2e", result.x1, result.x2, f2));

        if (Math.abs(f1) < epsilon && Math.abs(f2) < epsilon) {
            System.out.println("✓ Решение удовлетворяет системе с заданной точностью");
        } else {
            System.out.println("✗ Решение НЕ удовлетворяет системе с заданной точностью");
        }

        // Вычисление невязки
        double residual = Math.sqrt(f1 * f1 + f2 * f2);
        System.out.println(String.format("Норма невязки: %.2e", residual));
    }

    private void saveResultsToFile(SystemResult result, SystemEquation system) {
        System.out.print("\nСохранить результаты в файл? (1 - да, 0 - нет): ");
        int choice = getIntInput(0, 1);

        if (choice == 1) {
            System.out.print("Введите имя файла для сохранения: ");
            String filename = scanner.nextLine();

            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                writer.println("=== РЕШЕНИЕ СИСТЕМЫ НЕЛИНЕЙНЫХ УРАВНЕНИЙ МЕТОДОМ НЬЮТОНА ===\n");
                writer.println("Система:");
                writer.println(system.getName());
                writer.println("\nНачальные приближения:");
                writer.printf("x1₀ = %.8f\n", x1_0);
                writer.printf("x2₀ = %.8f\n", x2_0);
                writer.printf("Погрешность: %.2e\n\n", epsilon);
                writer.println(result.toString());

                System.out.println("Результаты сохранены в файл: " + filename);
            } catch (IOException e) {
                System.out.println("Ошибка сохранения в файл: " + e.getMessage());
            }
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
        SystemSolver solver = new SystemSolver();
        solver.run();
    }
}