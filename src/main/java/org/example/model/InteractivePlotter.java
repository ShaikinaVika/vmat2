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

        // Создаем серию данных для функции
        XYSeries functionSeries = new XYSeries("f(x)");

        // Вычисляем точки функции
        int points = 1000;
        double step = (xMax - xMin) / points;

        for (int i = 0; i <= points; i++) {
            double x = xMin + i * step;
            double y = func.apply(x);
            if (Double.isFinite(y)) { // Игнорируем бесконечные значения
                functionSeries.add(x, y);
            }
        }

        // Создаем серию для корня
        XYSeries rootSeries = new XYSeries("Корень");
        if (Double.isFinite(root)) {
            rootSeries.add(root, func.apply(root));
        }

        // Создаем серию для нулевой линии
        XYSeries zeroSeries = new XYSeries("y=0");
        zeroSeries.add(xMin, 0);
        zeroSeries.add(xMax, 0);

        // Добавляем все серии в коллекцию
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(functionSeries);
        dataset.addSeries(rootSeries);
        dataset.addSeries(zeroSeries);

        // Создаем график
        JFreeChart chart = ChartFactory.createXYLineChart(
                title,           // заголовок
                xLabel,          // ось X
                yLabel,          // ось Y
                dataset,         // данные
                PlotOrientation.VERTICAL,
                true,            // легенда
                true,            // всплывающие подсказки
                false            // URL
        );

        // Настройка внешнего вида
        XYPlot plot = chart.getXYPlot();

        // Настройка линий
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, Color.BLUE);           // функция - синяя
        renderer.setSeriesPaint(1, Color.RED);            // корень - красный
        renderer.setSeriesPaint(2, Color.GRAY);           // нулевая линия - серая

        renderer.setSeriesShapesVisible(0, false);        // функция - только линия
        renderer.setSeriesShapesVisible(1, true);         // корень - только точка
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShape(1, new java.awt.geom.Ellipse2D.Double(-5, -5, 10, 10));

        renderer.setSeriesShapesVisible(2, false);        // нулевая линия - только линия
        renderer.setSeriesStroke(2, new BasicStroke(1.0f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0)); // пунктир

        plot.setRenderer(renderer);

        // Создаем окно для отображения
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        chartPanel.setMouseWheelEnabled(true); // Включение масштабирования колесиком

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

        // Находим точки, где функции близки к нулю
        double epsilon = 0.005;

        for (int i = 0; i <= points; i++) {
            double x = xMin + i * xStep;

            // Для первой функции ищем y, где f1(x,y) близко к 0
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

        // Добавляем корень, если он задан
        if (Double.isFinite(rootX) && Double.isFinite(rootY)) {
            rootSeries.add(rootX, rootY);
        }

        // Добавляем все серии в коллекцию
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(rootSeries);
        dataset.addSeries(series1);
        dataset.addSeries(series2);

        // Создаем график
        JFreeChart chart = ChartFactory.createScatterPlot(
                title,           // заголовок
                xLabel,          // ось X
                yLabel,          // ось Y
                dataset,         // данные
                PlotOrientation.VERTICAL,
                true,            // легенда
                true,            // всплывающие подсказки
                false            // URL
        );

        // Настройка внешнего вида
        XYPlot plot = chart.getXYPlot();

        // Настройка точек
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);

        // Настройка корня
        renderer.setSeriesPaint(0, Color.GREEN);                // зеленый
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-6, -6, 12, 12));
        renderer.setSeriesOutlinePaint(0, Color.BLACK);
        renderer.setSeriesOutlineStroke(0, new BasicStroke(2.0f));

        // Настройка первой функции
        renderer.setSeriesPaint(2, new Color(0, 0, 255, 100));  // синий полупрозрачный
        renderer.setSeriesShape(2, new java.awt.geom.Ellipse2D.Double(-2, -2, 4, 4));

        // Настройка второй функции
        renderer.setSeriesPaint(1, new Color(255, 0, 0, 100));  // красный полупрозрачный
        renderer.setSeriesShape(1, new java.awt.geom.Ellipse2D.Double(-2, -2, 4, 4));

        plot.setRenderer(renderer);

        // Устанавливаем диапазоны осей
        plot.getDomainAxis().setRange(xMin, xMax);
        plot.getRangeAxis().setRange(yMin, yMax);

        // Создаем окно для отображения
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
