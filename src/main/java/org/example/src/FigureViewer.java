package org.example.src;

import org.example.src.exceptions.NegativeException;
import org.example.src.exceptions.UncorrectedTriangle;
import org.example.src.figure.Figure;
import org.example.src.figure.impls.Circle;
import org.example.src.figure.impls.Rectangle;
import org.example.src.figure.impls.Triangle;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FigureViewer extends JFrame {
    private JComboBox<Figure> figureComboBox;
    private DefaultComboBoxModel<Figure> comboBoxModel;
    private JFileChooser fileChooser;
    private JPanel drawingPanel;
    private DrawingPanel drawingThreadPanel;
    private JTextField xField, yField;
    private JComboBox<String> colorComboBox;
    private JCheckBox rotationCheckBox;

    private JButton openButton;
    private JButton clearButton;
    private JButton openJsonButton;
    private JButton saveJsonButton;
    private JButton openDBButton;
    private JButton saveDBButton;
    private JButton exitButton;
    private JButton threadButton;
    private JLabel threadLabel;

    private JCheckBox getAllCheckBox;

    private int clickCount = 0;;

    private DrawingThread thread1;
    private DrawingThread thread2;

    private final String _default_path = "C:/Alex/Programming/University/Java/oop/MavenOOP/";

    public FigureViewer() {
        super("Просмотр геометрических фигур");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initializeComponents();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:figures.db");
    }

    private void initializeComponents() {
        // Модель для комбобокса фигур
        comboBoxModel = new DefaultComboBoxModel<>();
        figureComboBox = new JComboBox<>(comboBoxModel);
        figureComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Figure) {
                    setText(value.toString());
                }
                return this;
            }
        });

        // Добавляем обработчик выбора фигуры
        figureComboBox.addActionListener(e -> drawSelectedFigure());

        // Файловый диалог
        fileChooser = new JFileChooser(_default_path);
        fileChooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".json");
            }

            @Override
            public String getDescription() {
                return "JSON файлы (*.json)";
            }
        });

        fileChooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }

            @Override
            public String getDescription() {
                return "Текстовые файлы (*.txt)";
            }
        });

        // Кнопки
        openButton = new JButton("Open");
        clearButton = new JButton("Clear");
        openJsonButton = new JButton("Open JSON");
        saveJsonButton = new JButton("Save JSON");
        openDBButton = new JButton("Open DB");
        saveDBButton = new JButton("Save DB");
        threadButton = new JButton("Start Thread");
        exitButton = new JButton("Exit");

        threadLabel = new JLabel("Thread stop");

        getAllCheckBox = new JCheckBox("Загружать все фигуры");

        // Обработчики событий
        openButton.addActionListener(e -> openFile());
        clearButton.addActionListener(e -> clearComboBox());
        openJsonButton.addActionListener(e -> openJson());
        saveJsonButton.addActionListener(e -> saveJson());
        openDBButton.addActionListener(e -> openDB());
        saveDBButton.addActionListener(e -> saveDB());
        exitButton.addActionListener(e -> System.exit(0));
        threadButton.addActionListener(e -> startThread());

        // Создаем панель для рисования
        drawingPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawFigure(g);
            }
        };
        drawingPanel.setPreferredSize(new Dimension(600, 300));
        drawingPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        drawingThreadPanel = new DrawingPanel();

        // Создаем элементы управления для рисования
        createDrawingControls();

        // Добавляем компоненты с разными layout managers
        setupLayout();
    }

    private void createDrawingControls() {
        // Поля для координат
        xField = new JTextField("300", 5);
        yField = new JTextField("40", 5);

        // Комбобокс для цвета
        colorComboBox = new JComboBox<>(new String[]{"Black", "Red", "Green", "Blue", "Yellow", "Orange", "Purple"});

        // Чекбокс для поворота
        rotationCheckBox = new JCheckBox("Rotation");

        // Добавляем обработчики изменений
        xField.addActionListener(e -> drawingPanel.repaint());
        yField.addActionListener(e -> drawingPanel.repaint());
        colorComboBox.addActionListener(e -> drawingPanel.repaint());
        rotationCheckBox.addActionListener(e -> drawingPanel.repaint());
    }

    private void setupLayout() {
        // Главный контейнер - BorderLayout
        setLayout(new BorderLayout(5, 5));

        // Верхняя панель - несколько панелей для организации элементов
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Панель для кнопок Open и Close
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(openButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(openJsonButton);
        buttonPanel.add(saveJsonButton);
        buttonPanel.add(openDBButton);
        buttonPanel.add(saveDBButton);
        buttonPanel.add(getAllCheckBox);
        buttonPanel.add(threadButton);
        buttonPanel.add(threadLabel);

        JPanel drawButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        drawButtonPanel.add(new JLabel("X:"));
        drawButtonPanel.add(xField);
        drawButtonPanel.add(new JLabel("Y:"));
        drawButtonPanel.add(yField);
        drawButtonPanel.add(new JLabel("Color:"));
        drawButtonPanel.add(colorComboBox);
        drawButtonPanel.add(rotationCheckBox);

        topPanel.add(buttonPanel, BorderLayout.NORTH);
        topPanel.add(drawButtonPanel, BorderLayout.SOUTH);

        // Центральная панель - используем GridLayout
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 5)); // 2 строки, 1 столбец
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Верхняя панель - комбобокс с фигурами


        // Нижняя панель - область рисования
        JPanel drawingContainerPanel = new JPanel(new BorderLayout());
        drawingContainerPanel.setBorder(BorderFactory.createTitledBorder("Просмотр фигуры"));

        drawingContainerPanel.add(new JScrollPane(figureComboBox), BorderLayout.CENTER);
        drawingContainerPanel.add(drawingPanel, BorderLayout.EAST);

        // Нижняя панель - область рисования
        JPanel drawingThreadContainerPanel = new JPanel(new BorderLayout());
        drawingThreadContainerPanel.setBorder(BorderFactory.createTitledBorder("Просмотр фигуры в потоке"));
        drawingThreadContainerPanel.add(drawingThreadPanel, BorderLayout.WEST);

        // Добавляем обе панели в центральную панель с GridLayout
//        centerPanel.add(comboBoxPanel);
        centerPanel.add(drawingContainerPanel);
        centerPanel.add(drawingThreadContainerPanel);

        // Нижняя панель - BorderLayout для кнопки Exit (справа)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exitPanel.add(exitButton);
        bottomPanel.add(exitPanel, BorderLayout.EAST);

        // Добавляем все панели в главное окно
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void drawSelectedFigure() {
        drawingPanel.repaint();
    }

    private void drawFigure(Graphics g) {
        Figure selectedFigure = (Figure) figureComboBox.getSelectedItem();
        if (selectedFigure == null) {
            return;
        }

        try {
            int x = Integer.parseInt(xField.getText());
            int y = Integer.parseInt(yField.getText());
            boolean rotation = rotationCheckBox.isSelected();
            Color color = getSelectedColor();

            // Очищаем панель
            g.clearRect(0, 0, drawingPanel.getWidth(), drawingPanel.getHeight());

            // Устанавливаем цвет
            g.setColor(color);

            // Рисуем фигуру с учетом поворота
            Graphics2D g2d = (Graphics2D) g;
            
            // Вычисляем центр фигуры
            double centerX = selectedFigure.getBoundingWidth() / 2.0;
            double centerY = selectedFigure.getBoundingHeight() / 2.0;
            
            if (rotation) {
                // Перемещаемся в точку (x + centerX, y + centerY) - центр фигуры
                g2d.translate(x + centerX, y + centerY);
                // Поворачиваем вокруг центра
                g2d.rotate(Math.toRadians(90));
                // Смещаемся обратно, чтобы фигура рисовалась от центра
                g2d.translate(-centerX, -centerY);
                // Рисуем фигуру
                selectedFigure.draw(g2d);
                // Откатываем все трансформации
                g2d.translate(centerX, centerY);
                g2d.rotate(-Math.toRadians(90));
                g2d.translate(-x - centerX, -y - centerY);
            } else {
                g2d.translate(x, y);
                selectedFigure.draw(g2d);
                g2d.translate(-x, -y);
            }

        } catch (NumberFormatException e) {
            // Невалидные координаты - не рисуем
        }
    }

    private Color getSelectedColor() {
        String colorName = (String) colorComboBox.getSelectedItem();
        switch (colorName) {
            case "Red": return Color.RED;
            case "Green": return Color.GREEN;
            case "Blue": return Color.BLUE;
            case "Yellow": return Color.YELLOW;
            case "Orange": return Color.ORANGE;
            case "Purple": return new Color(128, 0, 128);
            default: return Color.BLACK;
        }
    }

    private void openFile() {
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            loadFiguresFromFile(selectedFile);
        }
    }

    private void openJson() {
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            loadFiguresFromJSON(selectedFile);
        }
    }

    private void loadFiguresFromFile(File file) {
        comboBoxModel.removeAllElements();

        List<Figure> figures = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String className = line.split(";")[0];
                switch(className) {
                    case "Circle": figures.add(Circle.deserializeFromString(line)); break;
                    case "Rectangle": figures.add(Rectangle.deserializeFromString(line)); break;
                    case "Triangle": figures.add(Triangle.deserializeFromString(line)); break;
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        comboBoxModel.addAll(figures);
    }

    private void loadFiguresFromJSON(File file) {
        comboBoxModel.removeAllElements();

        List<Figure> figures = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder jsonContent = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonContent.append(line);
            }

            JSONArray jsonArray = new JSONArray(jsonContent.toString());

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Figure figure = null;
                switch(jsonObject.getString("type")) {
                    case "Circle": figure = Circle.deserializeFromJSON(jsonObject); break;
                    case "Rectangle": figure = Rectangle.deserializeFromJSON(jsonObject); break;
                    case "Triangle": figure = Triangle.deserializeFromJSON(jsonObject); break;
                }

                if (figure != null) {
                    if (getAllCheckBox.isSelected() || figure.active){
                        figures.add(figure);
                    }
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        comboBoxModel.addAll(figures);
    }

    private void saveJson() {
        int returnValue = fileChooser.showSaveDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // Добавляем расширение .json если его нет
            if (!selectedFile.getName().toLowerCase().endsWith(".json")) {
                selectedFile = new File(selectedFile.getParent(), selectedFile.getName() + ".json");
            }

            saveFiguresToJSON(selectedFile);

            JOptionPane.showMessageDialog(this,
                    "Фигуры успешно сохранены в JSON",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveFiguresToJSON(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            JSONArray jsonArray = new JSONArray();

            for (int i = 0; i < comboBoxModel.getSize(); i++) {
                Figure figure = comboBoxModel.getElementAt(i);

                jsonArray.put(figure.serializeToJSON());
            }

            // Записываем красиво отформатированный JSON
            writer.write(jsonArray.toString(4));
            writer.flush();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении файла: " + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDB() {
        List<Figure> figures = new ArrayList<>();

        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM figures ORDER BY id";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String type = rs.getString("type");
                    Figure figure = null;

                    switch (type) {
                        case "Triangle":
                            figure = Triangle.deserializeFromDataBase(rs);
                            break;
                        case "Circle":
                            figure = Circle.deserializeFromDataBase(rs);
                            break;
                        case "Rectangle":
                            figure = Rectangle.deserializeFromDataBase(rs);
                            break;
                    }

                    if (figure != null) {
                        if (getAllCheckBox.isSelected() || figure.active){
                            figures.add(figure);
                        }
                    }
                }
            }
        } catch (SQLException | NegativeException | UncorrectedTriangle e) {
            e.printStackTrace();
        }

        comboBoxModel.removeAllElements();
        comboBoxModel.addAll(figures);
    }

    private void saveDB() {
        try (
            var conn = getConnection();
            Statement stmt = conn.createStatement()
        ) {
            stmt.execute("DELETE FROM figures");

            for (int i = 0; i < comboBoxModel.getSize(); i++) {
                Figure figure = comboBoxModel.getElementAt(i);

                figure.serializeToDataBase(conn);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        JOptionPane.showMessageDialog(this,
                "Фигуры успешно сохранены в базе данных",
                "Успех",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void startThread(){
        clickCount = (clickCount + 1) % 3;

        switch (clickCount) {
            case 1:
                // Первое нажатие - запускаем только первый поток
                startThread1();
                threadLabel.setText("Thread 1 active");
                break;
            case 2:
                // Второе нажатие - добавляем второй поток (первый продолжает работать)
                startThread2();
                threadLabel.setText("Thread 1 and 2 active");
                break;
            case 0:
                // Третье нажатие - останавливаем все потоки
                stopAllThreads();
                threadLabel.setText("Thread stop");
                break;
        }
    }

    private void stopAllThreads() {
        if (thread1 != null && thread1.isAlive()) {
            thread1.stopDrawing();
        }

        if (thread2 != null && thread2.isAlive()) {
            thread2.stopDrawing();
        }
        
        // Ждем немного, чтобы потоки успели завершиться и очистить свои фигуры
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Финальная очистка панели на всякий случай
        drawingThreadPanel.clearFigures();
    }

    private void startThread1() {
        // Создаем красные круги для первого потока
        Circle circle = null;
        try {
            circle = new Circle("TEST_CIRCLE", 40);
        } catch (NegativeException e) {
            throw new RuntimeException(e);
        }

        if (circle != null) {
            circle.setColor(Color.RED);
            thread1 = new DrawingThread(drawingThreadPanel, circle, 1, 50);
            thread1.start();
        }

    }

    private void startThread2() {
        // Создаем синие прямоугольники для второго потока
        Rectangle rectangle = null;
        try {
            rectangle = new Rectangle("Test",100, 30);

        } catch (NegativeException e) {
            throw new RuntimeException(e);
        }

        if (rectangle != null) {
            rectangle.setColor(Color.BLUE);
            thread2 = new DrawingThread(drawingThreadPanel, rectangle, 1, 150);
            thread2.start();
        }
    }

    private void clearComboBox() {
        comboBoxModel.removeAllElements();
        drawingPanel.repaint(); // Очищаем панель рисования
        JOptionPane.showMessageDialog(this,
                "Список фигур очищен",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }
}