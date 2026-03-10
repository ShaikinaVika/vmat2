package org.example.model;

import java.util.ArrayList;

import static java.util.Collections.max;

public class Result {
    private ArrayList<Double> residuals = new ArrayList<>();
    private Double norma;
    private final ArrayList<ArrayList<Double>> iters = new ArrayList<>();
    private final ArrayList<Double> result = new ArrayList<>();
    private final ArrayList<ArrayList<Double>> e = new ArrayList<>();

    public void addIter(double[] iter){
        ArrayList<Double> arrayList = new ArrayList<>();
        for(double item : iter){ arrayList.add(item); }
        iters.add(arrayList);
    }

    public String getTable(){
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("k   |");
        for(int i = 0; i < iters.get(0).size(); i++) {
            stringBuilder.append("x").append(i+1).append("        |");
        }
        stringBuilder.append(" ");
        stringBuilder.append("max|x_i(k)-x_i(k-1)|").append(" |");

        stringBuilder.append("\n");
        for(int i = 0; i < iters.size(); i++){
            stringBuilder.append(i+1).append("   |");
            for(Double it : iters.get(i)){
                stringBuilder.append(String.format("%.5f",it)).append("   |");
            }
            stringBuilder.append(" ");
            try {
                if (!e.isEmpty() && !e.get(i).isEmpty()) {
                    stringBuilder.append(String.format("%.5f", max(e.get(i)))).append("              |");

                }
            } catch (Exception ignored){}
            stringBuilder.append("\n");
        }
        return stringBuilder.toString();
    }

    public void setResult(double[] res){
        for(double it : res){
            result.add(it);
        }
    }

    public ArrayList<Double> getResult() {
        return result;
    }

    public void addEps(ArrayList<Double> e) {
        this.e.add(e);
    }

    public ArrayList<Double> getResiduals() {
        return residuals;
    }

    public void setResiduals(ArrayList<Double> residuals) {
        this.residuals = residuals;
    }

    public void setNorma(double norm){
        norma = norm;
    }

    public double getNorma(){
        return norma;
    }
}
