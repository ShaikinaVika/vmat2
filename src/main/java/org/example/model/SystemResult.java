package org.example.model;


import java.util.List;

// Класс для хранения результата решения системы
public class SystemResult {
    public double x1;
    public double x2;
    public double f1;
    public double f2;
    public int iterations;
    public boolean success;
    public String message;
    public List<double[]> errors; // Вектор погрешностей на каждой итерации

    public SystemResult(double x1, double x2, double f1, double f2, int iterations,
                        boolean success, String message, List<double[]> errors) {
        this.x1 = x1;
        this.x2 = x2;
        this.f1 = f1;
        this.f2 = f2;
        this.iterations = iterations;
        this.success = success;
        this.message = message;
        this.errors = errors;
    }

    @Override
    public String toString() {
        if (!success) return "Ошибка: " + message;

        StringBuilder sb = new StringBuilder();
        sb.append("Решение системы:\n");
        sb.append(String.format("x1 = %.8f\n", x1));
        sb.append(String.format("x2 = %.8f\n", x2));
        sb.append(String.format("f1(x1,x2) = %.2e\n", f1));
        sb.append(String.format("f2(x1,x2) = %.2e\n", f2));
        sb.append(String.format("Количество итераций: %d\n", iterations));
        sb.append("Вектор погрешностей по итерациям:\n");

        for (int i = 0; i < errors.size(); i++) {
            double[] err = errors.get(i);
            sb.append(String.format("  Итерация %d: |dx1| = %.2e, |dx2| = %.2e\n",
                    i + 1, err[0], err[1]));
        }

        return sb.toString();
    }
}

