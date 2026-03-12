package org.example.algorithm;


import org.example.model.Equation;
import org.example.model.Result;

// Метод простой итерации
public class SimpleIterationMethod extends MethodsOfSolving {
    public SimpleIterationMethod(double epsilon) {
        super(epsilon);
    }

    @Override
    public Result solve(Equation eq, double a, double b) {
        if (!checkConvergenceCondition(eq, a, b)) {
            return new Result(0, 0, 0, false,
                    "Не выполняется достаточное условие сходимости метода простой итерации на заданном интервале.");
        }

        double lambda = calculateLambda(eq, a, b);
        double x0 = selectInitialApproximation(eq, a, b);;
        int iterations = 0;

        while (iterations < maxIterations) {
            double x1 = x0 - lambda * eq.f(x0);

            if (checkConvergence(x1, x0) || Math.abs(eq.f(x1)) < epsilon) {
                return new Result(x1, eq.f(x1), iterations + 1, true,
                        String.format("λ = %.4f", lambda));
            }

            x0 = x1;
            iterations++;
        }

        return new Result(x0, eq.f(x0), iterations, false,
                "Достигнуто максимальное количество итераций");
    }

    private double calculateLambda(Equation eq, double a, double b) {// Оценка производной на интервале
        double dfMax = 0;
        int steps = 100;
        double step = (b - a) / steps;

        for (int i = 0; i <= steps; i++) {
            double x = a + i * step;
            double df = eq.df(x);
            if (Math.abs(df) > Math.abs(dfMax)) {
                dfMax = df;
            }
        }

        return 1.0 / (dfMax);
    }

    private boolean checkConvergenceCondition(Equation eq, double a, double b) {

        double lambda = calculateLambda(eq, a, b);

        int steps = 100;
        double step = (b - a) / steps;

        for (int i = 0; i <= steps; i++) {
            double x = a + i * step;
            double phiDerivative = Math.abs(1 - lambda * eq.df(x));
            if (phiDerivative >= 1) {
                return false;
            }
        }
        return true;
    }

    private double selectInitialApproximation(Equation eq, double a, double b) {
        return (a + b) / 2;
    }
}

