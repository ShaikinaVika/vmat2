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

        if (fa * fb > 0) {
            return new Result(0, 0, 0, false,
                    "На интервале нет корня или их несколько. Знаки функции на концах интервала совпадают.");
        }

        double xPrev = a;
        double xCurr = b;
        int iterations = 0;

        while (iterations < maxIterations) {

            iterations++;

            fa = eq.f(a);
            fb = eq.f(b);

            xCurr = a - fa * (b - a) / (fb - fa);
            double fCurr = eq.f(xCurr);

            if (fa * fCurr > 0) {
                a = xCurr;
            } else {
                b = xCurr;
            }

            if (checkConvergence(xCurr, xPrev)) {
                return new Result(xCurr, fCurr, iterations, true, "");
            }

            xPrev = xCurr;

        }

        return new Result(xCurr, eq.f(xCurr), iterations, false,
                "Достигнуто максимальное количество итераций");
    }
}

