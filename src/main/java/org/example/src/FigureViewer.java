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
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
    private JButton figureInfoButton;

    private JCheckBox getAllCheckBox;
    
    // Поля для Figure Info функционала
    private JTextField figureNameField;
    private JTextArea figureInfoArea;

    private int clickCount = 0;

    private DrawingThread thread1;
    private DrawingThread thread2;

    private final String _default_path = "C:/Alex/Programming/University/Java/oop/MavenOOP/";
    private static final String SERVER_URL = "http://localhost:8080/figure-info";

    public FigureViewer() {
        super("Просмотр геометрических фигур");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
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
        figureInfoButton = new JButton("Figure Info");

        threadLabel = new JLabel("Thread stop");

        getAllCheckBox = new JCheckBox("Загружать все фигуры");
        
        // Инициализация полей для Figure Info
        figureNameField = new JTextField(15);
        figureInfoArea = new JTextArea(8, 30);
        figureInfoArea.setEditable(false);
        figureInfoArea.setLineWrap(true);
        figureInfoArea.setWrapStyleWord(true);
        figureInfoArea.setFont(new Font("Monospaced", Font.PLAIN, 11));

        // Обработчики событий
        openButton.addActionListener(e -> openFile());
        clearButton.addActionListener(e -> clearComboBox());
        openJsonButton.addActionListener(e -> openJson());
        saveJsonButton.addActionListener(e -> saveJson());
        openDBButton.addActionListener(e -> openDB());
        saveDBButton.addActionListener(e -> saveDB());
        exitButton.addActionListener(e -> System.exit(0));
        threadButton.addActionListener(e -> startThread());
        figureInfoButton.addActionListener(e -> getFigureInfoFromServer());
        
        // Обработка Enter в поле имени фигуры
        figureNameField.addActionListener(e -> getFigureInfoFromServer());

        // Создаем панель для рисования
        drawingPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawFigure(g);
            }
        };
        drawingPanel.setPreferredSize(new Dimension(600, 500));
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
        setSize(1400, 800);

        // Верхняя панель - кнопки управления файлами
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        topPanel.setBorder(BorderFactory.createTitledBorder("Управление файлами"));
        topPanel.add(openButton);
        topPanel.add(clearButton);
        topPanel.add(openJsonButton);
        topPanel.add(saveJsonButton);
        topPanel.add(openDBButton);
        topPanel.add(saveDBButton);
        topPanel.add(getAllCheckBox);
        topPanel.add(exitButton);

        // Центральная панель - разделена на левую и правую части
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Левая часть - просмотр фигур
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Просмотр фигур"));
        
        // Панель настроек рисования
        JPanel drawControlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        drawControlsPanel.add(new JLabel("X:"));
        drawControlsPanel.add(xField);
        drawControlsPanel.add(new JLabel("Y:"));
        drawControlsPanel.add(yField);
        drawControlsPanel.add(new JLabel("Color:"));
        drawControlsPanel.add(colorComboBox);
        drawControlsPanel.add(rotationCheckBox);
        
        // Комбобокс фигур
        JPanel comboPanel = new JPanel(new BorderLayout());
        comboPanel.setBorder(BorderFactory.createTitledBorder("Список фигур"));
        comboPanel.add(new JScrollPane(figureComboBox), BorderLayout.CENTER);
        
        // Панель рисования
        JPanel drawingContainer = new JPanel(new BorderLayout());
        drawingContainer.setBorder(BorderFactory.createTitledBorder("Визуализация"));
        drawingContainer.add(drawingPanel, BorderLayout.CENTER);
        
        leftPanel.add(comboPanel, BorderLayout.NORTH);
        leftPanel.add(drawControlsPanel, BorderLayout.CENTER);
        leftPanel.add(drawingContainer, BorderLayout.SOUTH);

        // Правая часть - разделена на верх (потоки) и низ (поиск)
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        
        // Верхняя правая часть - демонстрация потоков
        JPanel threadsPanel = new JPanel(new BorderLayout(5, 5));
        threadsPanel.setBorder(BorderFactory.createTitledBorder("Демонстрация потоков"));
        
        // Панель управления потоками
        JPanel threadControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        threadControlPanel.add(threadButton);
        threadControlPanel.add(threadLabel);
        
        // Информационная панель о потоках
        JPanel threadInfoPanel = new JPanel();
        threadInfoPanel.setLayout(new BoxLayout(threadInfoPanel, BoxLayout.Y_AXIS));
        
        // Панель анимации потоков
        JPanel threadVisualPanel = new JPanel(new BorderLayout());
        threadVisualPanel.add(drawingThreadPanel, BorderLayout.CENTER);
        
        JPanel threadTopSection = new JPanel(new BorderLayout(5, 5));
        threadTopSection.add(threadControlPanel, BorderLayout.NORTH);
        threadTopSection.add(threadInfoPanel, BorderLayout.CENTER);
        
        threadsPanel.add(threadTopSection, BorderLayout.NORTH);
        threadsPanel.add(threadVisualPanel, BorderLayout.CENTER);
        
        // Нижняя правая часть - поиск фигуры
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Поиск фигуры"));
        
        // Панель ввода для поиска
        JPanel searchInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        searchInputPanel.add(new JLabel("Figure name:"));
        searchInputPanel.add(figureNameField);
        searchInputPanel.add(figureInfoButton);
        
        // Панель примеров
        JPanel examplesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        examplesPanel.setBorder(BorderFactory.createTitledBorder("Примеры"));
        String[] examples = {"Circle 1", "Draw Circle", "Rect 1", "Draw rect", "Triangle 1", "Draw Triangle 1"};
        for (String example : examples) {
            JButton exampleBtn = new JButton(example);
            exampleBtn.setFont(new Font("Arial", Font.PLAIN, 10));
            exampleBtn.addActionListener(e -> {
                figureNameField.setText(example);
                figureNameField.requestFocus();
            });
            examplesPanel.add(exampleBtn);
        }
        
        // Область результата поиска
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Результат"));
        JScrollPane scrollPane = new JScrollPane(figureInfoArea);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        resultPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Информация о сервере
        JPanel serverInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel urlLabel = new JLabel("Server: " + SERVER_URL);
        urlLabel.setFont(new Font("Monospaced", Font.PLAIN, 9));
        urlLabel.setForeground(Color.GRAY);
        serverInfoPanel.add(urlLabel);
        
        JPanel searchTopSection = new JPanel(new BorderLayout(5, 5));
        searchTopSection.add(searchInputPanel, BorderLayout.NORTH);
        searchTopSection.add(examplesPanel, BorderLayout.CENTER);
        
        searchPanel.add(searchTopSection, BorderLayout.NORTH);
        searchPanel.add(resultPanel, BorderLayout.CENTER);
        searchPanel.add(serverInfoPanel, BorderLayout.SOUTH);
        
        // Разделяем правую панель на верх и низ
        rightPanel.add(threadsPanel, BorderLayout.CENTER);
        rightPanel.add(searchPanel, BorderLayout.SOUTH);
        
        // Разделяем центральную панель на левую и правую
        centerPanel.add(leftPanel, BorderLayout.WEST);
        centerPanel.add(rightPanel, BorderLayout.CENTER);

        // Добавляем все панели в главное окно
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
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
                Figure fig = null;
                try {
                    fig = new Circle("1", 100);
                } catch (NegativeException e) {
                    throw new RuntimeException(e);
                }
                fig.setColor(Color.MAGENTA);
                thread1 = new DrawingThread(drawingThreadPanel, fig, 4, 110, 50, 2);
                thread1.start();
                threadLabel.setText("Thread 1 active");
                break;
            case 2:
                // Второе нажатие - добавляем второй поток (первый продолжает работать)
                Figure fig2 = null;
                try {
                    fig2 = new Rectangle("2", 130, 50);
                } catch (NegativeException e) {
                    throw new RuntimeException(e);
                }
                fig2.setColor(Color.CYAN);
                thread2 = new DrawingThread(drawingThreadPanel, fig2,2, 200, 70, 5);
                thread2.start();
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

    private void clearComboBox() {
        comboBoxModel.removeAllElements();
        drawingPanel.repaint(); // Очищаем панель рисования
        JOptionPane.showMessageDialog(this,
                "Список фигур очищен",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void getFigureInfoFromServer() {
        String figureName = figureNameField.getText().trim();
        
        if (figureName.isEmpty()) {
            figureInfoArea.setText("❌ Ошибка: Введите имя фигуры!");
            return;
        }
        
        // Показываем индикатор загрузки
        figureInfoArea.setText("⏳ Отправка запроса на сервер...\n");
        figureInfoButton.setEnabled(false);

        new Thread(() -> {
            try {
                // Формируем URL с параметром
                String encodedName = URLEncoder.encode(figureName, StandardCharsets.UTF_8.toString());
                String urlString = SERVER_URL + "?name=" + encodedName;
                
                // Создаем HTTP соединение
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                
                // Читаем ответ
                int responseCode = conn.getResponseCode();

                System.out.println("Response Code: " + responseCode);
                if (responseCode == 200) {
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));

                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    // Обрабатываем JSON ответ
                    String result = processJsonResponse(response.toString());

                    // Обновляем GUI в потоке событий
                    SwingUtilities.invokeLater(() -> {
                        figureInfoArea.setText(result);
                        figureInfoButton.setEnabled(true);
                    });
                }
                else {
                    SwingUtilities.invokeLater(() -> {
                        figureInfoArea.setText("❌ Ошибка от сервера: " + responseCode);
                        figureInfoButton.setEnabled(true);
                    });
                }
                
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    figureInfoArea.setText("❌ Ошибка подключения к серверу:\n" + 
                                         e.getMessage() + "\n\n" +
                                         "Убедитесь что:\n" +
                                         "1. Jetty сервер запущен\n" +
                                         "2. Сервер доступен на " + SERVER_URL);
                    figureInfoButton.setEnabled(true);
                });
                e.printStackTrace();
            }
        }).start();
    }
    
    private String processJsonResponse(String jsonString) {
        try {
            JSONObject json = new JSONObject(jsonString);
            
            // Проверяем успешность запроса
            if (!json.getBoolean("success")) {
                return "❌ " + json.getString("error");
            }
            
            // Получаем данные фигуры
            String type = json.getString("type");
            String name = json.getString("name");
            boolean active = json.getBoolean("active");
            double area = json.getDouble("area");
            double perimeter = json.getDouble("perimeter");
            
            // Создаем объект фигуры для получения дополнительной информации
            Figure figure = null;
            StringBuilder dimensions = new StringBuilder();
            
            try {
                switch (type) {
                    case "Circle":
                        double radius = json.getDouble("radius");
                        figure = new Circle(name, radius);
                        dimensions.append(String.format("Радиус: %.2f\n", radius));
                        break;
                        
                    case "Rectangle":
                        double sideA = json.getDouble("A");
                        double sideB = json.getDouble("B");
                        figure = new Rectangle(name, sideA, sideB);
                        dimensions.append(String.format("Ширина: %.2f\n", sideA));
                        dimensions.append(String.format("Высота: %.2f\n", sideB));
                        break;
                        
                    case "Triangle":
                        double sideA_tri = json.getDouble("A");
                        double sideB_tri = json.getDouble("B");
                        double sideC_tri = json.getDouble("C");
                        figure = new Triangle(name, sideA_tri, sideB_tri, sideC_tri);
                        dimensions.append(String.format("Сторона A: %.2f\n", sideA_tri));
                        dimensions.append(String.format("Сторона B: %.2f\n", sideB_tri));
                        dimensions.append(String.format("Сторона C: %.2f\n", sideC_tri));
                        break;
                }
                
                figure.active = active;
                
            } catch (Exception e) {
                return "❌ Ошибка создания объекта фигуры: " + e.getMessage();
            }
            
            // Формируем красивый вывод
            StringBuilder result = new StringBuilder();
            result.append("✅ Фигура найдена!\n");
            result.append("═══════════════════════════════\n\n");
            result.append("📝 Информация о фигуре:\n\n");
            result.append(String.format("   Класс:      %s\n", type));
            result.append(String.format("   Имя:        %s\n", name));
            result.append(String.format("   Активна:    %s\n\n", active ? "Да" : "Нет"));
            result.append("📐 Размеры:\n\n");
            result.append("   " + dimensions.toString().replace("\n", "\n   ").trim() + "\n\n");
            result.append("📊 Характеристики:\n\n");
            result.append(String.format("   Площадь:    %.2f\n", area));
            result.append(String.format("   Периметр:   %.2f\n", perimeter));
            result.append("\n═══════════════════════════════");
            
            return result.toString();
            
        } catch (Exception e) {
            return "❌ Ошибка обработки ответа сервера:\n" + e.getMessage();
        }
    }
}