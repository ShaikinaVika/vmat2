package org.example.algorithm;

import org.example.model.Equation;
import org.example.model.Result;

// Метод Ньютона
public class NewtonMethod extends MethodsOfSolving {
    public NewtonMethod(double epsilon) {
        super(epsilon);
    }

    @Override
    public Result solve(Equation eq, double a, double b) {
        // Выбор начального приближения
        double x0 = selectInitialApproximation(eq, a, b);

        double x1 = x0;
        int iterations = 0;

        while (iterations < maxIterations) {
            double fx = eq.f(x1);
            double dfx = eq.df(x1);

            if (Math.abs(dfx) < 1e-10) {
                return new Result(x1, fx, iterations, false,
                        "Производная близка к нулю. Метод Ньютона не сходится.");
            }

            double x2 = x1 - fx / dfx;

            if (checkConvergence(x2, x1) || Math.abs(eq.f(x2)) < epsilon) {
                return new Result(x2, eq.f(x2), iterations + 1, true, "");
            }

            x1 = x2;
            iterations++;
        }

        return new Result(x1, eq.f(x1), iterations, false,
                "Достигнуто максимальное количество итераций");
    }

    private double selectInitialApproximation(Equation eq, double a, double b) {
        // Выбираем точку, где знак функции совпадает со знаком второй производной
        double mid = (a + b) / 2;
        double fmid = eq.f(mid);
        double d2f = (eq.df(mid + 0.001) - eq.df(mid)) / 0.001; // приближенная вторая производная

        if (fmid * d2f > 0) {
            return mid;
        } else {
            // Пробуем концы интервала
            if (eq.f(a) * (eq.df(a + 0.001) - eq.df(a)) / 0.001 > 0) {
                return a;
            } else {
                return b;
            }
        }
    }
}
