package org.example.algorithm;

import org.example.model.SystemEquation;
import org.example.model.SystemResult;
import org.example.utils.SystemIterationCallback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NewtonSystemMethod {
    private final double epsilon;
    private SystemIterationCallback callback;
    private List<double[]> errors; // Сохраняем ошибки для результата

    public NewtonSystemMethod(double epsilon) {
        this.epsilon = epsilon;
        this.errors = new ArrayList<>();
    }

    public void setCallback(SystemIterationCallback callback) {
        this.callback = callback;
    }

    public SystemResult solve(SystemEquation system, double x1_0, double x2_0) {
        double x1 = x1_0;
        double x2 = x2_0;
        int iterations = 0;
        errors.clear();
        List<double[]> errorsList = new ArrayList<>();

        int maxIterations = 100;
        while (iterations < maxIterations) {
            double f1 = system.f1(x1, x2);
            double f2 = system.f2(x1, x2);

            if (Math.abs(f1) < epsilon && Math.abs(f2) < epsilon) {
                return new SystemResult(x1, x2, f1, f2, iterations, true,
                        "Решение найдено", errorsList);
            }

            double[][] J = system.getJacobian(x1, x2);

            double[] delta = solveLinearSystem(J, new double[]{-f1, -f2});

            if (Arrays.equals(delta, new double[]{})) {
                return new SystemResult(x1, x2, f1, f2, iterations, false,
                        "Матрица Якоби вырождена (det = 0)", errorsList);
            }

            double error1 = Math.abs(delta[0]);
            double error2 = Math.abs(delta[1]);
            errorsList.add(new double[]{error1, error2});

            // Вызов колбэка для отображения итерации
            if (callback != null) {
                callback.onIteration(iterations + 1, x1, x2, f1, f2, error1, error2);
            }

            x1 += delta[0];
            x2 += delta[1];
            iterations++;

            if (error1 < epsilon && error2 < epsilon) {
                f1 = system.f1(x1, x2);
                f2 = system.f2(x1, x2);
                return new SystemResult(x1, x2, f1, f2, iterations, true,
                        "Решение найдено", errorsList);
            }
        }

        double f1 = system.f1(x1, x2);
        double f2 = system.f2(x1, x2);
        return new SystemResult(x1, x2, f1, f2, iterations, false,
                "Достигнуто максимальное количество итераций", errorsList);
    }

    private double[] solveLinearSystem(double[][] J, double[] F) {
        double a = J[0][0];
        double b = J[0][1];
        double c = J[1][0];
        double d = J[1][1];

        double det = a * d - b * c;

        if (Math.abs(det) < 1e-12) {
            return new double[]{};
        }

        double det1 = F[0] * d - b * F[1];
        double det2 = a * F[1] - F[0] * c;

        return new double[]{det1 / det, det2 / det};
    }
}