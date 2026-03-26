package org.example.utils;

public interface SystemIterationCallback {
    void onIteration(int iteration, double x1, double x2, double f1, double f2, double error1, double error2);
}
