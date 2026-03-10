package org.example;

import org.example.model.Matrix;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;

public class Printer {
    private final MathContext contextMatrix = new MathContext(5, RoundingMode.HALF_UP);
    private final MathContext contextVector = new MathContext(15, RoundingMode.HALF_UP);

    public void println(Object message) {
        System.out.println(message);
    }

    public void print(Object message) {
        System.out.print(message);
    }

    public void printVector(Object message, ArrayList<Double> list){
        println(message);

        for(int i = 0; i < list.size(); i++){
            println("["+(i+1)+"] = " + new BigDecimal(list.get(i), contextVector));
        }
    }

    public void printMatrix(Matrix matrix) {
        println("Матрица:");

        if (matrix == null) {
            return;
        }

        for (int i = 0; i < matrix.getSize(); i++) {
            for (int j = 0; j < matrix.getSize() + 1; j++) {
                print(new BigDecimal(matrix.getMatrix()[i][j], contextMatrix));
                print(" ");
            }
            println("");
        }
    }
}
