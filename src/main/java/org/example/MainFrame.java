package org.example;

import org.example.algorithm.*;
import org.example.model.*;
import org.example.utils.IterationCallback;
import org.jfree.chart.*;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame implements IterationCallback {
    private JTable systemIterationsTable;
    private DefaultTableModel systemTableModel;
    private JTextArea outputArea;
    private JTable iterationsTable;
    private DefaultTableModel tableModel;
    private JComboBox<Equation> equationCombo;
    private JTextField aField, bField, epsilonField;
    private JComboBox<String> methodCombo;
    private JComboBox<SystemEquation> systemCombo;
    private JTextField x1Field, x2Field, sysEpsilonField;
    private List<Equation> equations;
    private List<SystemEquation> systems;

    public MainFrame() {
        setTitle("Решение нелинейных уравнений и систем");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        initializeData();
        initComponents();
    }

    private void initializeData() {
        equations = new ArrayList<>();
        equations.add(new Equation("x³ - 2x - 5 = 0",
                x -> Math.pow(x, 3) - 2 * x - 5,
                x -> 3 * Math.pow(x, 2) - 2));
        equations.add(new Equation("sin(x) - x/2 = 0",
                x -> Math.sin(x) - x / 2,
                x -> Math.cos(x) - 0.5));
        equations.add(new Equation("e^(-x) - x = 0",
                x -> Math.exp(-x) - x,
                x -> -Math.exp(-x) - 1));
        equations.add(new Equation("x² - 4x + 3 = 0",
                x -> Math.pow(x, 2) - 4 * x + 3,
                x -> 2 * x - 4));
        equations.add(new Equation("ln(x) + x - 2 = 0",
                x -> Math.log(x) + x - 2,
                x -> 1.0 / x + 1));

        systems = new ArrayList<>();
        systems.add(new SystemEquation(
                "Окружность и парабола: x² + y² = 4, y = x² - 2",
                (x1, x2) -> x1 * x1 + x2 * x2 - 4,
                (x1, x2) -> x2 - x1 * x1 + 2,
                (x1, x2) -> new double[][]{{2 * x1, 2 * x2}, {-2 * x1, 1}}
        ));
        systems.add(new SystemEquation(
                "Тригонометрическая: sin(x) + y = 1, x - cos(y) = 0",
                (x1, x2) -> Math.sin(x1) + x2 - 1,
                (x1, x2) -> x1 - Math.cos(x2),
                (x1, x2) -> new double[][]{{Math.cos(x1), 1}, {1, Math.sin(x2)}}
        ));
        systems.add(new SystemEquation(
                "Экспоненциальная: e^x + y = 3, x² + y² = 4",
                (x1, x2) -> Math.exp(x1) + x2 - 3,
                (x1, x2) -> x1 * x1 + x2 * x2 - 4,
                (x1, x2) -> new double[][]{{Math.exp(x1), 1}, {2 * x1, 2 * x2}}
        ));
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Уравнения", createEquationPanel());
        tabbedPane.addTab("Системы уравнений", createSystemPanel());

        JPanel outputPanel = createOutputPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setTopComponent(tabbedPane);
        splitPane.setBottomComponent(outputPanel);
        splitPane.setResizeWeight(0.5);

        add(splitPane, BorderLayout.CENTER);

        setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");

        JMenuItem loadEquationDataItem = new JMenuItem("Загрузить данные для уравнения");
        loadEquationDataItem.addActionListener(e -> loadEquationFromFile());
        fileMenu.add(loadEquationDataItem);

        menuBar.add(fileMenu);

        return menuBar;
    }

    private JPanel createEquationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("Уравнение:"), gbc);
        gbc.gridx = 1;
        equationCombo = new JComboBox<>(equations.toArray(new Equation[0]));
        equationCombo.setPreferredSize(new Dimension(400, 25));
        topPanel.add(equationCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        topPanel.add(new JLabel("Начало интервала (a):"), gbc);
        gbc.gridx = 1;
        aField = new JTextField("0", 10);
        topPanel.add(aField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        topPanel.add(new JLabel("Конец интервала (b):"), gbc);
        gbc.gridx = 1;
        bField = new JTextField("2", 10);
        topPanel.add(bField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        topPanel.add(new JLabel("Погрешность:"), gbc);
        gbc.gridx = 1;
        epsilonField = new JTextField("1e-7", 10);
        topPanel.add(epsilonField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        topPanel.add(new JLabel("Метод решения:"), gbc);
        gbc.gridx = 1;
        methodCombo = new JComboBox<>(new String[]{"Метод хорд", "Метод Ньютона", "Метод простой итерации"});
        topPanel.add(methodCombo, gbc);

        JPanel buttonPanel = getjPanel();

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        topPanel.add(buttonPanel, gbc);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Итерация", "x", "f(x)", "Погрешность"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        iterationsTable = new JTable(tableModel);
        iterationsTable.setAutoCreateRowSorter(true);
        iterationsTable.setFont(new Font("Monospaced", Font.PLAIN, 11));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        iterationsTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        iterationsTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        iterationsTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        iterationsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        iterationsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        iterationsTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        iterationsTable.getColumnModel().getColumn(3).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(iterationsTable);
        scrollPane.setPreferredSize(new Dimension(500, 250));
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Ход вычислений (итерации)",
                TitledBorder.LEFT, TitledBorder.TOP));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel getjPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton solveBtn = new JButton("Решить");
        JButton plotBtn = new JButton("Построить график");
        JButton saveBtn = new JButton("Сохранить результат");
        JButton clearBtn = new JButton("Очистить таблицу");

        solveBtn.addActionListener(e -> solveEquation());
        plotBtn.addActionListener(e -> plotEquation());
        saveBtn.addActionListener(e -> saveEquationResult());
        clearBtn.addActionListener(e -> tableModel.setRowCount(0));

        buttonPanel.add(solveBtn);
        buttonPanel.add(plotBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(clearBtn);
        return buttonPanel;
    }

    private JPanel createSystemPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("Система уравнений:"), gbc);
        gbc.gridx = 1;
        systemCombo = new JComboBox<>(systems.toArray(new SystemEquation[0]));
        systemCombo.setPreferredSize(new Dimension(400, 25));
        topPanel.add(systemCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        topPanel.add(new JLabel("x0:"), gbc);
        gbc.gridx = 1;
        x1Field = new JTextField("1", 10);
        topPanel.add(x1Field, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        topPanel.add(new JLabel("y0:"), gbc);
        gbc.gridx = 1;
        x2Field = new JTextField("1", 10);
        topPanel.add(x2Field, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        topPanel.add(new JLabel("Погрешность:"), gbc);
        gbc.gridx = 1;
        sysEpsilonField = new JTextField("1e-7", 10);
        topPanel.add(sysEpsilonField, gbc);

        JPanel buttonPanel = getPanel();

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        topPanel.add(buttonPanel, gbc);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Итерация", "x", "y", "f1(x,y)", "f2(x,y)", "|Δx|", "|Δy|"};
        systemTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        systemIterationsTable = new JTable(systemTableModel);
        systemIterationsTable.setAutoCreateRowSorter(true);
        systemIterationsTable.setFont(new Font("Monospaced", Font.PLAIN, 11));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 1; i < columns.length; i++) {
            systemIterationsTable.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
        }

        systemIterationsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        systemIterationsTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        systemIterationsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        systemIterationsTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        systemIterationsTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        systemIterationsTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        systemIterationsTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(systemIterationsTable);
        scrollPane.setPreferredSize(new Dimension(800, 250));
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Ход вычислений (итерации)",
                TitledBorder.LEFT, TitledBorder.TOP));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel getPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton solveBtn = new JButton("Решить систему");
        JButton plotBtn = new JButton("Построить график");
        JButton saveBtn = new JButton("Сохранить результат");
        JButton clearBtn = new JButton("Очистить таблицу");

        solveBtn.addActionListener(e -> solveSystem());
        plotBtn.addActionListener(e -> plotSystem());
        saveBtn.addActionListener(e -> saveSystemResult());
        clearBtn.addActionListener(e -> systemTableModel.setRowCount(0));

        buttonPanel.add(solveBtn);
        buttonPanel.add(plotBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(clearBtn);
        return buttonPanel;
    }

    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Результаты"));

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);

        panel.add(scrollPane, BorderLayout.CENTER);

        JToolBar toolBar = new JToolBar();
        JButton clearBtn = new JButton("Очистить");
        clearBtn.addActionListener(e -> outputArea.setText(""));
        toolBar.add(clearBtn);

        panel.add(toolBar, BorderLayout.NORTH);

        return panel;
    }

    private void loadEquationFromFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Выберите файл с данными для уравнения");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы", "txt"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                boolean dataLoaded = false;

                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) {
                        continue;
                    }

                    String[] parts = line.split("\\s+");
                    if (parts.length >= 3) {
                        try {
                            double a = Double.parseDouble(parts[0].trim().replace(",", "."));
                            double b = Double.parseDouble(parts[1].trim().replace(",", "."));
                            double epsilon = Double.parseDouble(parts[2].trim().replace(",", "."));

                            aField.setText(String.valueOf(a));
                            bField.setText(String.valueOf(b));
                            epsilonField.setText(String.valueOf(epsilon));

                            dataLoaded = true;
                            outputArea.append("Данные загружены из файла: " + file.getName() + "\n");
                            outputArea.append("a = " + a + ", b = " + b + ", ε = " + epsilon + "\n\n");

                            JOptionPane.showMessageDialog(this,
                                    "Данные успешно загружены!\n" +
                                            "a = " + a + "\n" +
                                            "b = " + b + "\n" +
                                            "ε = " + epsilon,
                                    "Загрузка данных", JOptionPane.INFORMATION_MESSAGE);
                            break;
                        } catch (NumberFormatException e) {
                            outputArea.append("Ошибка парсинга строки: " + line + "\n");
                        }
                    }
                }

                if (!dataLoaded) {
                    showError("Файл не содержит корректных данных. Ожидается формат: a b epsilon");
                }

            } catch (IOException e) {
                showError("Ошибка чтения файла: " + e.getMessage());
            }
        }
    }


    private void solveEquation() {
        try {
            tableModel.setRowCount(0);

            Equation eq = (Equation) equationCombo.getSelectedItem();
            double a = Double.parseDouble(aField.getText().trim().replace(",", "."));
            double b = Double.parseDouble(bField.getText().trim().replace(",", "."));
            double epsilon = Double.parseDouble(epsilonField.getText().trim().replace(",", "."));
            int methodIndex = methodCombo.getSelectedIndex();

            if (a >= b) {
                showError("Начало интервала должно быть меньше конца");
                return;
            }

            MethodsOfSolving method;
            switch (methodIndex) {
                case 0:
                    ChordMethod chordMethod = new ChordMethod(epsilon);
                    chordMethod.setCallback(this);
                    method = chordMethod;
                    break;
                case 1:
                    NewtonMethod newtonMethod = new NewtonMethod(epsilon);
                    newtonMethod.setCallback(this);
                    method = newtonMethod;
                    break;
                case 2:
                    SimpleIterationMethod simpleMethod = new SimpleIterationMethod(epsilon);
                    simpleMethod.setCallback(this);
                    method = simpleMethod;
                    break;
                default:
                    ChordMethod defaultMethod = new ChordMethod(epsilon);
                    defaultMethod.setCallback(this);
                    method = defaultMethod;
            }

            Result result = method.solve(eq, a, b);

            outputArea.append("РЕЗУЛЬТАТЫ РЕШЕНИЯ УРАВНЕНИЯ\n");
            outputArea.append("Уравнение: " + eq.getName() + "\n");
            outputArea.append("Интервал: [" + a + ", " + b + "]\n");
            outputArea.append("Метод: " + method.getClass().getSimpleName() + "\n");
            outputArea.append("Погрешность: " + epsilon + "\n\n");
            outputArea.append(result.toString() + "\n");
            outputArea.append("=".repeat(50) + "\n\n");

            if (result.success) {
                JOptionPane.showMessageDialog(this,
                        "Решение найдено!\nКорень: " + String.format("%.8f", result.root) +
                                "\nИтераций: " + result.iterations,
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Решение не найдено!\n" + result.message,
                        "Предупреждение", JOptionPane.WARNING_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            showError("Некорректный ввод чисел");
        } catch (Exception ex) {
            showError("Ошибка: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void solveSystem() {
        try {
            systemTableModel.setRowCount(0);

            SystemEquation system = (SystemEquation) systemCombo.getSelectedItem();
            double x1 = Double.parseDouble(x1Field.getText().trim());
            double x2 = Double.parseDouble(x2Field.getText().trim());
            double epsilon = Double.parseDouble(sysEpsilonField.getText().trim());

            NewtonSystemMethod method = getNewtonSystemMethod(epsilon);

            SystemResult result = method.solve(system, x1, x2);

            outputArea.append("РЕЗУЛЬТАТЫ РЕШЕНИЯ СИСТЕМЫ\n");
            outputArea.append(system.getName() + "\n");
            outputArea.append("Начальные приближения: (" + x1 + ", " + x2 + ")\n");
            outputArea.append("Погрешность: " + epsilon + "\n\n");
            outputArea.append(result.toString() + "\n");
            outputArea.append("=".repeat(50) + "\n\n");

            if (result.success) {
                JOptionPane.showMessageDialog(this,
                        "Решение найдено!\n" +
                                "x₁ = " + String.format("%.8f", result.x1) +
                                "\nx₂ = " + String.format("%.8f", result.x2) +
                                "\nНорма невязки: " + String.format("%.2e", Math.sqrt(result.f1*result.f1 + result.f2*result.f2)) +
                                "\nИтераций: " + result.iterations,
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Решение не найдено!\n" + result.message,
                        "Предупреждение", JOptionPane.WARNING_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            showError("Некорректный ввод чисел");
        } catch (Exception ex) {
            showError("Ошибка: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private NewtonSystemMethod getNewtonSystemMethod(double epsilon) {
        NewtonSystemMethod method = new NewtonSystemMethod(epsilon);

        method.setCallback((iteration, x1_val, x2_val, f1_val, f2_val, error1, error2) -> {
            SwingUtilities.invokeLater(() -> {
                DecimalFormat df = new DecimalFormat("0.##########");
                DecimalFormat ef = new DecimalFormat("0.######E0");

                systemTableModel.addRow(new Object[]{
                        iteration,
                        df.format(x1_val),
                        df.format(x2_val),
                        df.format(f1_val),
                        df.format(f2_val),
                        ef.format(error1),
                        ef.format(error2)
                });

                int lastRow = systemTableModel.getRowCount() - 1;
                if (lastRow >= 0) {
                    systemIterationsTable.scrollRectToVisible(
                            systemIterationsTable.getCellRect(lastRow, 0, true));
                }
            });
        });
        return method;
    }

    @Override
    public void onIteration(int iteration, double x, double fx, double error) {
        SwingUtilities.invokeLater(() -> {
            DecimalFormat df = new DecimalFormat("0.##########");
            DecimalFormat ef = new DecimalFormat("0.######E0");

            tableModel.addRow(new Object[]{
                    iteration,
                    df.format(x),
                    df.format(fx),
                    ef.format(error)
            });

            int lastRow = tableModel.getRowCount() - 1;
            if (lastRow >= 0) {
                iterationsTable.scrollRectToVisible(iterationsTable.getCellRect(lastRow, 0, true));
            }
        });
    }

    private void plotEquation() {
        try {
            Equation eq = (Equation) equationCombo.getSelectedItem();
            double a = Double.parseDouble(aField.getText().trim().replace(",", "."));
            double b = Double.parseDouble(bField.getText().trim().replace(",", "."));
            double epsilon = Double.parseDouble(epsilonField.getText().trim().replace(",", "."));
            int methodIndex = methodCombo.getSelectedIndex();

            MethodsOfSolving method = switch (methodIndex) {
                case 0 -> new ChordMethod(epsilon);
                case 1 -> new NewtonMethod(epsilon);
                case 2 -> new SimpleIterationMethod(epsilon);
                default -> new ChordMethod(epsilon);
            };

            Result result = method.solve(eq, a, b);

            XYSeries series = new XYSeries("f(x)");
            int points = 1000;
            double step = (b - a) / points;

            for (int i = 0; i <= points; i++) {
                double x = a + i * step;
                double y = eq.f(x);
                if (Double.isFinite(y) && Math.abs(y) < 100) {
                    series.add(x, y);
                }
            }

            XYSeries zeroSeries = new XYSeries("y=0");
            zeroSeries.add(a, 0);
            zeroSeries.add(b, 0);

            XYSeriesCollection dataset = new XYSeriesCollection();
            dataset.addSeries(series);
            dataset.addSeries(zeroSeries);

            if (result.success) {
                XYSeries rootSeries = new XYSeries("Найденный корень");
                rootSeries.add(result.root, eq.f(result.root));
                dataset.addSeries(rootSeries);
            }

            JFreeChart chart = ChartFactory.createXYLineChart(
                    "График функции: " + eq.getName(),
                    "x", "y", dataset,
                    PlotOrientation.VERTICAL, true, true, false
            );

            XYPlot plot = chart.getXYPlot();
            XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

            renderer.setSeriesPaint(0, Color.BLUE);
            renderer.setSeriesShapesVisible(0, false);

            renderer.setSeriesPaint(1, Color.RED);
            renderer.setSeriesShapesVisible(1, false);
            renderer.setSeriesStroke(1, new BasicStroke(1.0f, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));

            if (result.success) {
                renderer.setSeriesPaint(2, Color.GREEN);
                renderer.setSeriesShapesVisible(2, true);
                renderer.setSeriesShape(2, new Ellipse2D.Double(-5, -5, 10, 10));
                renderer.setSeriesOutlinePaint(2, Color.BLACK);
                renderer.setSeriesOutlineStroke(2, new BasicStroke(1.5f));

                XYTextAnnotation annotation = new XYTextAnnotation(
                        String.format("Корень: %.6f", result.root),
                        result.root, eq.f(result.root) + 0.5);
                annotation.setFont(new Font("SansSerif", Font.BOLD, 12));
                annotation.setBackgroundPaint(new Color(255, 255, 200, 200));
                annotation.setPaint(Color.BLACK);
                annotation.setTextAnchor(TextAnchor.BOTTOM_CENTER);
                plot.addAnnotation(annotation);
            }

            plot.setRenderer(renderer);

            showChart(chart, "График функции");

        } catch (NumberFormatException ex) {
            showError("Некорректные границы интервала");
        }
    }

    private void plotSystem() {
        try {
            SystemEquation system = (SystemEquation) systemCombo.getSelectedItem();
            double x1 = Double.parseDouble(x1Field.getText().trim().replace(",", "."));
            double x2 = Double.parseDouble(x2Field.getText().trim().replace(",", "."));
            double epsilon = Double.parseDouble(sysEpsilonField.getText().trim());

            NewtonSystemMethod method = new NewtonSystemMethod(epsilon);
            SystemResult result = method.solve(system, x1, x2);

            XYSeries series1 = new XYSeries("f1(x,y)=0");
            XYSeries series2 = new XYSeries("f2(x,y)=0");
            XYSeries rootSeries = new XYSeries("Начальное приближение");

            int points = 5000;
            double xMin = x1 - 5, xMax = x1 + 5;
            double yMin = x2 - 5, yMax = x2 + 5;
            double xStep = (xMax - xMin) / points;
            double yStep = (yMax - yMin) / points;
            double tolerance = 0.01;

            for (int i = 0; i <= points; i++) {
                double x = xMin + i * xStep;
                for (int j = 0; j <= points; j++) {
                    double y = yMin + j * yStep;

                    double val1 = system.f1(x, y);
                    double val2 = system.f2(x, y);

                    if (Math.abs(val1) < tolerance) {
                        series1.add(x, y);
                    }
                    if (Math.abs(val2) < tolerance) {
                        series2.add(x, y);
                    }
                }
            }

            rootSeries.add(x1, x2);

            XYSeriesCollection dataset = new XYSeriesCollection();
            dataset.addSeries(series1);
            dataset.addSeries(series2);
            dataset.addSeries(rootSeries);

            if (result.success) {
                XYSeries solutionSeries = new XYSeries("Найденное решение");
                solutionSeries.add(result.x1, result.x2);
                dataset.addSeries(solutionSeries);
            }

            JFreeChart chart = ChartFactory.createScatterPlot(
                    "График системы: " + system.getName(),
                    "x", "y", dataset,
                    PlotOrientation.VERTICAL, true, true, false
            );

            XYPlot plot = chart.getXYPlot();
            XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);

            renderer.setSeriesPaint(0, new Color(0, 0, 255, 100));
            renderer.setSeriesShape(0, new Ellipse2D.Double(-2, -2, 4, 4));

            renderer.setSeriesPaint(1, new Color(255, 0, 0, 100));
            renderer.setSeriesShape(1, new Ellipse2D.Double(-2, -2, 4, 4));

            renderer.setSeriesPaint(2, Color.GREEN);
            renderer.setSeriesShape(2, new Ellipse2D.Double(-6, -6, 12, 12));
            renderer.setSeriesOutlinePaint(2, Color.BLACK);
            renderer.setSeriesOutlineStroke(2, new BasicStroke(1.5f));

            if (result.success) {
                renderer.setSeriesPaint(3, Color.MAGENTA);
                renderer.setSeriesShape(3, new Ellipse2D.Double(-8, -8, 16, 16));
                renderer.setSeriesOutlinePaint(3, Color.BLACK);
                renderer.setSeriesOutlineStroke(3, new BasicStroke(2.0f));

                XYTextAnnotation annotation = new XYTextAnnotation(
                        String.format("Решение\n(%.4f, %.4f)", result.x1, result.x2),
                        result.x1 + 0.2, result.x2 + 0.2);
                annotation.setFont(new Font("SansSerif", Font.BOLD, 11));
                annotation.setBackgroundPaint(new Color(255, 255, 200, 200));
                annotation.setPaint(Color.BLACK);
                annotation.setTextAnchor(TextAnchor.BOTTOM_LEFT);
                plot.addAnnotation(annotation);
            }

            plot.setRenderer(renderer);

            showChart(chart, "График системы уравнений");

        } catch (NumberFormatException ex) {
            showError("Некорректные начальные приближения");
        }
    }

    private void saveEquationResult() {
        if (outputArea.getText().isEmpty()) {
            showError("Нет результатов для сохранения");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("result.txt"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                writer.println(outputArea.getText());

                if (tableModel.getRowCount() > 0) {
                    writer.println("\n\nХОД ВЫЧИСЛЕНИЙ");
                    writer.println(String.format("%-10s %-20s %-20s %-15s",
                            "Итерация", "x", "f(x)", "Погрешность"));
                    writer.println("-".repeat(65));

                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        writer.println(String.format("%-10d %-20s %-20s %-15s",
                                tableModel.getValueAt(i, 0),
                                tableModel.getValueAt(i, 1),
                                tableModel.getValueAt(i, 2),
                                tableModel.getValueAt(i, 3)));
                    }
                }

                JOptionPane.showMessageDialog(this, "Результаты сохранены успешно!");
            } catch (IOException ex) {
                showError("Ошибка сохранения: " + ex.getMessage());
            }
        }
    }

    private void saveSystemResult() {
        if (outputArea.getText().isEmpty() && systemTableModel.getRowCount() == 0) {
            showError("Нет результатов для сохранения");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("system_result.txt"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                writer.println(outputArea.getText());

                if (systemTableModel.getRowCount() > 0) {
                    writer.println("\n\nХОД ВЫЧИСЛЕНИЙ");
                    writer.println(String.format("%-10s %-15s %-15s %-15s %-15s %-12s %-12s",
                            "Итерация", "x₁", "x₂", "f₁(x₁,x₂)", "f₂(x₁,x₂)", "|Δx₁|", "|Δx₂|"));
                    writer.println("-".repeat(100));

                    for (int i = 0; i < systemTableModel.getRowCount(); i++) {
                        writer.println(String.format("%-10d %-15s %-15s %-15s %-15s %-12s %-12s",
                                systemTableModel.getValueAt(i, 0),
                                systemTableModel.getValueAt(i, 1),
                                systemTableModel.getValueAt(i, 2),
                                systemTableModel.getValueAt(i, 3),
                                systemTableModel.getValueAt(i, 4),
                                systemTableModel.getValueAt(i, 5),
                                systemTableModel.getValueAt(i, 6)));
                    }
                }

                JOptionPane.showMessageDialog(this, "Результаты сохранены успешно!");
            } catch (IOException ex) {
                showError("Ошибка сохранения: " + ex.getMessage());
            }
        }
    }

    private void showChart(JFreeChart chart, String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);
        frame.add(chartPanel);
        frame.setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MainFrame().setVisible(true);
        });
    }
}