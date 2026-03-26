package org.example.algorithm;

import org.example.model.Equation;
import org.example.model.Result;

public class NewtonMethod extends MethodsOfSolving {
    public NewtonMethod(double epsilon) {
        super(epsilon);
    }

    @Override
    public Result solve(Equation eq, double a, double b) {

        double x0 = selectInitialApproximation(eq, a, b);
        int iterations = 0;

        while (iterations < maxIterations) {

            iterations++;

            double fx = eq.f(x0);
            double dfx = eq.df(x0);

            if (Math.abs(dfx) < 1e-10) {
                return new Result(x0, fx, iterations, false,
                        "Производная близка к нулю. Метод Ньютона не сходится.");
            }

            double x1 = x0 - fx / dfx;

            if (checkConvergence(x1, x0)) {
                return new Result(x1, eq.f(x1), iterations, true, "");
            }

            x0 = x1;

        }

        return new Result(x0, eq.f(x0), iterations, false,
                "Достигнуто максимальное количество итераций");
    }

    private double selectInitialApproximation(Equation eq, double a, double b) {

        double mid = (a + b) / 2;
        double fmid = eq.f(mid);
        double d2f = (eq.df(mid + 0.001) - eq.df(mid)) / 0.001;

        if (fmid * d2f > 0) {
            return mid;
        } else {
            if (eq.f(a) * (eq.df(a + 0.001) - eq.df(a)) / 0.001 > 0) {
                return a;
            } else {
                return b;
            }
        }
    }
}
