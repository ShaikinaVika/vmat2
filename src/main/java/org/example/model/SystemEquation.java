package org.example.model;

import java.util.function.BiFunction;

public class SystemEquation {
    private String name;
    private BiFunction<Double, Double, Double> f1;
    private BiFunction<Double, Double, Double> f2;
    private Jacobian jacobian;

    public SystemEquation(String name, BiFunction<Double, Double, Double> f1, BiFunction<Double, Double, Double> f2, Jacobian jacobian) {
        this.name = name;
        this.f1 = f1;
        this.f2 = f2;
        this.jacobian = jacobian;
    }

    public double f1(double x1, double x2) { return f1.apply(x1, x2); }
    public double f2(double x1, double x2) { return f2.apply(x1, x2); }
    public double[][] getJacobian(double x1, double x2) { return jacobian.apply(x1, x2); }
    public String getName() { return name; }
    public BiFunction<Double, Double, Double> getFunc1() { return f1; }
    public BiFunction<Double, Double, Double> getFunc2() { return f2; }

    public String toString() {
        return name;
    }

}
