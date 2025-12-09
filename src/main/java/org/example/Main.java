package org.example;

import org.example.src.comporators.NameComparator;
import org.example.src.figure.Figure;
import org.example.src.figure.impls.Circle;
import org.example.src.figure.impls.Rectangle;
import org.example.src.figure.impls.Triangle;
import org.example.src.FigureViewer;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final String filename = "figure.txt";

    public static void main(String[] args) throws Exception {
        var figures = Initialize();

        System.out.println("\nStart");
        figures.forEach(System.out::println);

        System.out.println("\nSort by Name");
        figures.sort(new NameComparator());
        figures.forEach(System.out::println);

        System.out.println("\nSort by Perimeter");
        figures.sort(Figure::compareTo);
        figures.forEach(System.out::println);


        System.out.println("\nSave");
        Save(figures);

        System.out.println("\nLoad");
        var newFigures = Load();
        newFigures.forEach(System.out::println);

        System.out.println("\nSave to Database");
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:figures.db")) {
            CreateTable(conn);
            SaveToDatabase(conn, figures);
            System.out.println("Figures saved to database successfully!");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }

        // Запуск desktop приложения
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            FigureViewer viewer = new FigureViewer();
            viewer.setVisible(true);
        });
    }

    private static String findWebappDirectory() {
        // Пытаемся найти webapp директорию
        String userDir = System.getProperty("user.dir");
        String[] possiblePaths = {
            userDir + File.separator + "src" + File.separator + "main" + File.separator + "webapp",
            "src" + File.separator + "main" + File.separator + "webapp",
            userDir + File.separator + "target" + File.separator + "MavenOOP-1.0-SNAPSHOT",
            "target" + File.separator + "MavenOOP-1.0-SNAPSHOT"
        };
        
        for (String path : possiblePaths) {
            File webappDir = new File(path);
            if (webappDir.exists() && webappDir.isDirectory()) {
                String absolutePath = webappDir.getAbsolutePath();
                System.out.println("Найдена webapp директория: " + absolutePath);
                
                // Проверяем наличие необходимых файлов
                File indexJsp = new File(webappDir, "index.jsp");
                File figuresJsp = new File(webappDir, "figures.jsp");
                if (indexJsp.exists() || figuresJsp.exists()) {
                    System.out.println("Найдены JSP файлы в директории");
                }
                
                return absolutePath;
            }
        }
        
        // Если не найдено, используем путь относительно текущей директории
        String defaultPath = userDir + File.separator + "src" + File.separator + "main" + File.separator + "webapp";
        System.out.println("Используется путь по умолчанию: " + defaultPath);
        return defaultPath;
    }

    private static void CreateTable(Connection conn) throws SQLException {
        String sql = """
        CREATE TABLE IF NOT EXISTS figures (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            type TEXT NOT NULL,
            name TEXT NOT NULL,
            side_a REAL,
            side_b REAL,
            side_c REAL,
            radius REAL,
            active BOOLEAN NOT NULL
        )
        """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            
            // Очищаем таблицу перед заполнением
            stmt.execute("DELETE FROM figures");
        }
    }

    private static void SaveToDatabase(Connection conn, List<Figure> figures) throws SQLException {
        for (Figure figure : figures) {
            try {
                figure.serializeToDataBase(conn);
            } catch (SQLException e) {
                System.err.println("Error saving figure " + figure.getName() + ": " + e.getMessage());
            }
        }
    }

    private static List<Figure> Initialize() throws Exception {
        List<Figure> figures = new ArrayList<>();

        figures.add(new Circle("Draw Circle", 20));
        figures.add(new Rectangle("Draw rect", 60, 100));
        figures.add(new Triangle("Draw Triangle 2", 200, 200, 200));
        figures.add(new Triangle("Draw Triangle 3", 100, 120, 200));
        figures.add(new Triangle("Draw Triangle 1", 120, 150));

        figures.add(new Rectangle("Rect 2", 6));
        figures.add(new Rectangle("Rect 1", 4, 5));
        figures.add(new Triangle("Triangle 1", 3, 4, 5));
        figures.add(new Circle("Circle 1", 2));
        figures.add(new Triangle("Triangle 3", 12, 5, 8));
        figures.add(new Triangle("Triangle 2", 3, 4));

        try {
            figures.add(new Triangle("Triangle 4", 43, 5, 8));
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }

        try {
            figures.add(new Rectangle("Rect 4", -43, 2));
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }

        try {
            figures.add(new Circle("Circle 2", -5));
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }

        return figures;
    }

    private static void Save(List<Figure> figures) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Figure figure : figures) {
                writer.println(figure.serializeToString());
            }
            System.out.println("File has been written in text format");
        } catch (Exception ex) {
            System.out.println("Error saving file: " + ex.getMessage());
        }
    }

    private static List<Figure> Load() {
        List<Figure> figures = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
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
        return figures;
    }
}
