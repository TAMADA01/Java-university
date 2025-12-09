package org.example.src;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.src.figure.Figure;
import org.example.src.figure.impls.Circle;
import org.example.src.figure.impls.Rectangle;
import org.example.src.figure.impls.Triangle;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/init-database")
public class InitDatabaseServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Инициализация базы данных</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; padding: 40px; background: #f5f5f5; }");
        out.println(".container { max-width: 800px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
        out.println("h1 { color: #333; }");
        out.println(".success { color: green; padding: 10px; background: #d4edda; border-radius: 5px; margin: 10px 0; }");
        out.println(".error { color: red; padding: 10px; background: #f8d7da; border-radius: 5px; margin: 10px 0; }");
        out.println(".info { color: #004085; padding: 10px; background: #d1ecf1; border-radius: 5px; margin: 10px 0; }");
        out.println("a { display: inline-block; margin-top: 20px; padding: 10px 20px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; }");
        out.println("a:hover { background: #0056b3; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");
        out.println("<h1>🔄 Инициализация базы данных</h1>");
        
        try {
            String projectRoot = System.getProperty("user.dir");
            String dbPath = projectRoot + java.io.File.separator + "figures.db";
            String url = "jdbc:sqlite:" + dbPath;
            
            out.println("<div class='info'>Путь к базе данных: " + dbPath + "</div>");
            
            // Создаем список фигур
            List<Figure> figures = initializeFigures();
            
            // Подключаемся к БД
            try (Connection conn = DriverManager.getConnection(url)) {
                out.println("<div class='success'>✅ Подключение к базе данных успешно</div>");
                
                // Создаем таблицу
                createTable(conn);
                out.println("<div class='success'>✅ Таблица создана</div>");
                
                // Сохраняем фигуры
                int saved = saveToDatabase(conn, figures);
                out.println("<div class='success'>✅ Сохранено фигур: " + saved + "</div>");
                
                out.println("<h2>Список сохраненных фигур:</h2>");
                out.println("<ul>");
                for (Figure figure : figures) {
                    out.println("<li>" + figure.toString() + "</li>");
                }
                out.println("</ul>");
                
            } catch (SQLException e) {
                out.println("<div class='error'>❌ Ошибка работы с базой данных: " + e.getMessage() + "</div>");
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            out.println("<div class='error'>❌ Ошибка инициализации: " + e.getMessage() + "</div>");
            e.printStackTrace();
        }
        
        out.println("<a href='figures.jsp'>📐 Просмотреть фигуры</a>");
        out.println("<a href='index.jsp' style='margin-left: 10px;'>🏠 На главную</a>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
    
    private List<Figure> initializeFigures() throws Exception {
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

        return figures;
    }
    
    private void createTable(Connection conn) throws SQLException {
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

    private int saveToDatabase(Connection conn, List<Figure> figures) throws SQLException {
        int count = 0;
        for (Figure figure : figures) {
            try {
                figure.serializeToDataBase(conn);
                count++;
            } catch (SQLException e) {
                System.err.println("Error saving figure " + figure.getName() + ": " + e.getMessage());
            }
        }
        return count;
    }
}

