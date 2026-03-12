package org.example.algorithm;

import org.example.model.Equation;
import org.example.model.Result;

public class ChordMethod extends MethodsOfSolving {
    public ChordMethod(double epsilon) {
        super(epsilon);
    }

    @Override
    public Result solve(Equation eq, double a, double b) {
        double fa = eq.f(a);
        double fb = eq.f(b);

        if (Math.abs(fa) < epsilon) return new Result(a, fa, 0, true, "");
        if (Math.abs(fb) < epsilon) return new Result(b, fb, 0, true, "");

        if (fa * fb > 0) {
            return new Result(0, 0, 0, false,
                    "На интервале нет корня или их несколько. Знаки функции на концах интервала совпадают.");
        }

        double xPrev = a;
        double xCurr = b;
        int iterations = 0;

        while (iterations < maxIterations) {
            fa = eq.f(a);
            fb = eq.f(b);

            // Формула метода хорд
            xCurr = a - fa * (b - a) / (fb - fa);
            double fCurr = eq.f(xCurr);

            if (Math.abs(fCurr) < epsilon) {
                return new Result(xCurr, fCurr, iterations + 1, true, "");
            }

            if (fa * fCurr < 0) {
                b = xCurr;
            } else {
                a = xCurr;
            }

            if (checkConvergence(xCurr, xPrev)) {
                return new Result(xCurr, fCurr, iterations + 1, true, "");
            }

            xPrev = xCurr;
            iterations++;
        }

        return new Result(xCurr, eq.f(xCurr), iterations, false,
                "Достигнуто максимальное количество итераций");
    }
}

