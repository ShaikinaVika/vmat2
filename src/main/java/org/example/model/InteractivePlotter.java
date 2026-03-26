package org.example.model;

import org.jfree.chart.*;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.*;
import java.awt.*;
import java.util.function.BiFunction;
import java.util.function.Function;

public class InteractivePlotter {

    public static void plotFunction(String title, String xLabel, String yLabel,
                                    Function<Double, Double> func,
                                    double xMin, double xMax,
                                    double root) {

        XYSeries functionSeries = new XYSeries("f(x)");

        int points = 1000;
        double step = (xMax - xMin) / points;

        for (int i = 0; i <= points; i++) {
            double x = xMin + i * step;
            double y = func.apply(x);
            if (Double.isFinite(y)) {
                functionSeries.add(x, y);
            }
        }

        XYSeries rootSeries = new XYSeries("Корень");
        if (Double.isFinite(root)) {
            rootSeries.add(root, func.apply(root));
        }

        XYSeries zeroSeries = new XYSeries("y=0");
        zeroSeries.add(xMin, 0);
        zeroSeries.add(xMax, 0);

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(functionSeries);
        dataset.addSeries(rootSeries);
        dataset.addSeries(zeroSeries);

        JFreeChart chart = ChartFactory.createXYLineChart(
                title,
                xLabel,
                yLabel,
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, Color.BLUE);
        renderer.setSeriesPaint(1, Color.RED);
        renderer.setSeriesPaint(2, Color.GRAY);

        renderer.setSeriesShapesVisible(0, false);
        renderer.setSeriesShapesVisible(1, true);
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShape(1, new java.awt.geom.Ellipse2D.Double(-5, -5, 10, 10));

        renderer.setSeriesShapesVisible(2, false);
        renderer.setSeriesStroke(2, new BasicStroke(1.0f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));

        plot.setRenderer(renderer);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        chartPanel.setMouseWheelEnabled(true);

        JFrame frame = new JFrame("Интерактивный график функции");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().add(chartPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void plotSystem(String title, String xLabel, String yLabel,
                                  BiFunction<Double, Double, Double> func1,
                                  BiFunction<Double, Double, Double> func2,
                                  double xMin, double xMax, double yMin, double yMax,
                                  double rootX, double rootY) {

        XYSeries series1 = new XYSeries("f1(x,y)=0");
        XYSeries series2 = new XYSeries("f2(x,y)=0");

        XYSeries rootSeries = new XYSeries("Корень");

        int points = 2000;
        double xStep = (xMax - xMin) / points;
        double yStep = (yMax - yMin) / points;

        double epsilon = 0.005;

        for (int i = 0; i <= points; i++) {
            double x = xMin + i * xStep;

            for (int j = 0; j <= points; j++) {
                double y = yMin + j * yStep;

                double val1 = func1.apply(x, y);
                double val2 = func2.apply(x, y);

                if (Math.abs(val1) < epsilon) {
                    series1.add(x, y);
                }

                if (Math.abs(val2) < epsilon) {
                    series2.add(x, y);
                }
            }
        }

        if (Double.isFinite(rootX) && Double.isFinite(rootY)) {
            rootSeries.add(rootX, rootY);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(rootSeries);
        dataset.addSeries(series1);
        dataset.addSeries(series2);

        JFreeChart chart = ChartFactory.createScatterPlot(
                title,
                xLabel,
                yLabel,
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);

        renderer.setSeriesPaint(0, Color.GREEN);
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-6, -6, 12, 12));
        renderer.setSeriesOutlinePaint(0, Color.BLACK);
        renderer.setSeriesOutlineStroke(0, new BasicStroke(2.0f));

        renderer.setSeriesPaint(2, new Color(0, 0, 255, 100));
        renderer.setSeriesShape(2, new java.awt.geom.Ellipse2D.Double(-2, -2, 4, 4));

        renderer.setSeriesPaint(1, new Color(255, 0, 0, 100));
        renderer.setSeriesShape(1, new java.awt.geom.Ellipse2D.Double(-2, -2, 4, 4));

        plot.setRenderer(renderer);

        plot.getDomainAxis().setRange(xMin, xMax);
        plot.getRangeAxis().setRange(yMin, yMax);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        chartPanel.setMouseWheelEnabled(true);

        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().add(chartPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
