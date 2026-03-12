package org.example.algorithm;

import org.example.model.Equation;
import org.example.model.Result;

public abstract class MethodsOfSolving {
    protected double epsilon;
    protected int maxIterations = 1000;

    public MethodsOfSolving(double epsilon) {
        this.epsilon = epsilon;
    }

    public abstract Result solve(Equation eq, double a, double b);

    protected boolean checkConvergence(double x1, double x2) {
        return Math.abs(x1 - x2) < epsilon;
    }
}