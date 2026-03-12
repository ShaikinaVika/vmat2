package org.example.model;


import java.util.function.Function;

// Класс для представления уравнения
public class Equation {
    private String name;
    private Function<Double, Double> func;
    private Function<Double, Double> derivative;

    public Equation(String name, Function<Double, Double> func,
                    Function<Double, Double> derivative) {
        this.name = name;
        this.func = func;
        this.derivative = derivative;
    }

    public double f(double x) { return func.apply(x); }
    public double df(double x) { return derivative.apply(x); }
    public String getName() { return name; }
    public Function<Double, Double> getFunc() { return func; }
}
