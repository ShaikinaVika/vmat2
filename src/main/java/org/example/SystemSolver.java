package org.example;

import org.example.algorithm.NewtonSystemMethod;
import org.example.model.*;
import org.example.utils.Validator;

import javax.swing.*;
import java.util.*;
import java.io.*;

public class SystemSolver {
    private List<SystemEquation> systems;
    private static final Scanner scanner = new Scanner(System.in);
    private static final Validator validator = new Validator(scanner);
    private double epsilon;
    private double x1_0, x2_0;

    public SystemSolver() {
        initializeSystems();
    }

    private void initializeSystems() {
        systems = new ArrayList<>();

        systems.add(new SystemEquation(
                "Окружность и парабола:\n  x^2 + y^2 = 4\n  y = x^2 - 2",
                (x1, x2) -> x1 * x1 + x2 * x2 - 4,
                (x1, x2) -> x2 - x1 * x1 + 2,
                (x1, x2) -> new double[][]{
                        {2 * x1, 2 * x2},
                        {-2 * x1, 1}
                }
        ));

        systems.add(new SystemEquation(
                "Тригонометрическая система:\n  sin(x) + y = 1\n  x - cos(y) = 0",
                (x1, x2) -> Math.sin(x1) + x2 - 1,
                (x1, x2) -> x1 - Math.cos(x2),
                (x1, x2) -> new double[][]{
                        {Math.cos(x1), 1},
                        {1, Math.sin(x2)}
                }
        ));

        systems.add(new SystemEquation(
                "Экспоненциальная система:\n  e^x + y = 3\n  x^2 + y^2 = 4",
                (x1, x2) -> Math.exp(x1) + x2 - 3,
                (x1, x2) -> x1 * x1 + x2 * x2 - 4,
                (x1, x2) -> new double[][]{
                        {Math.exp(x1), 1},
                        {2 * x1, 2 * x2}
                }
        ));
    }

    public void run() {
        System.out.println("Решение систем нелинейных уравнений методом Ньютона");

        SystemEquation selectedSystem = selectSystem();
        if (selectedSystem == null) return;

        if (!inputInitialApproximations()) return;

        System.out.print("Введите погрешность вычисления: ");
        epsilon = validator.getDoubleInput(1e-15, 1.0);

        NewtonSystemMethod method = new NewtonSystemMethod(epsilon);
        SystemResult result = method.solve(selectedSystem, x1_0, x2_0);

        System.out.println("\nРЕЗУЛЬТАТЫ");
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
        int choice = validator.getIntInput(1, systems.size());

        return systems.get(choice - 1);
    }

    private boolean inputInitialApproximations() {
        System.out.println("\nВведите начальные приближения:");

        System.out.print("x1₀ = ");
        x1_0 = validator.getDoubleInput(-100, 100);

        System.out.print("x2₀ = ");
        x2_0 = validator.getDoubleInput(-100, 100);

        return true;
    }

    private void verifySolution(SystemEquation system, SystemResult result) {
        System.out.println("\nПРОВЕРКА РЕШЕНИЯ");

        if (!result.success) {
            System.out.println("Решение не найдено, проверка невозможна.");
            return;
        }

        double f1 = system.f1(result.x1, result.x2);
        double f2 = system.f2(result.x1, result.x2);

        System.out.println(String.format("f1(% .8f, % .8f) = % .2e", result.x1, result.x2, f1));
        System.out.println(String.format("f2(% .8f, % .8f) = % .2e", result.x1, result.x2, f2));

        if (Math.abs(f1) < epsilon && Math.abs(f2) < epsilon) {
            System.out.println("Решение удовлетворяет системе с заданной точностью");
        } else {
            System.out.println("Решение НЕ удовлетворяет системе с заданной точностью");
        }

        double residual = Math.sqrt(f1 * f1 + f2 * f2);
        System.out.println(String.format("Норма невязки: %.2e", residual));
    }

    private void saveResultsToFile(SystemResult result, SystemEquation system) {
        System.out.print("\nСохранить результаты в файл? (1 - да, 0 - нет): ");
        int choice = validator.getIntInput(0, 1);

        if (choice == 1) {
            System.out.print("Введите имя файла для сохранения: ");
            String filename = scanner.nextLine();

            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                writer.println("РЕШЕНИЕ СИСТЕМЫ НЕЛИНЕЙНЫХ УРАВНЕНИЙ МЕТОДОМ НЬЮТОНА\n");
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



    public static void main(String[] args) {
        SystemSolver solver = new SystemSolver();
        boolean flag = true;
        while (flag) {
            solver.run();
            System.out.print("\nПродолжить? (1-да, 2-нет) :");
            if (validator.getIntInput(1, 2) == 2) {
                flag = false;
            }

        }
    }
}