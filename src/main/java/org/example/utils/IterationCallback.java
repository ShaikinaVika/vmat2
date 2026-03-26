package org.example.utils;

public interface IterationCallback {
    void onIteration(int iteration, double x, double fx, double error);
}