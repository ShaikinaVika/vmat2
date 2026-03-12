package org.example.model;

// Класс для хранения результата
public class Result {
    public double root;
    public double functionValue;
    public int iterations;
    public boolean success;
    public String message;

    public Result(double root, double functionValue, int iterations, boolean success, String message) {
        this.root = root;
        this.functionValue = functionValue;
        this.iterations = iterations;
        this.success = success;
        this.message = message;
    }

    @Override
    public String toString() {
        if (!success) return "Ошибка: " + message;
        return String.format("Корень: %.8f\nЗначение функции: %.2e\nИтераций: %d\n%s",
                root, functionValue, iterations, message.isEmpty() ? "" : message);
    }
}
