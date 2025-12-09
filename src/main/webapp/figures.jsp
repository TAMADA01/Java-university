<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.sql.*" %>
<%@ page import="org.example.src.figure.Figure" %>
<%@ page import="org.example.src.figure.impls.*" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Список фигур</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Inter', 'Segoe UI', system-ui, -apple-system, sans-serif;
            background: #ffffff;
            background-image: 
                radial-gradient(circle at 20% 50%, rgba(34, 197, 94, 0.05) 0%, transparent 50%),
                radial-gradient(circle at 80% 80%, rgba(16, 185, 129, 0.05) 0%, transparent 50%);
            min-height: 100vh;
            padding: 30px 20px;
        }

        .container {
            max-width: 1400px;
            margin: 0 auto;
        }

        h1 {
            color: #059669;
            text-align: center;
            margin-bottom: 50px;
            font-size: 3em;
            font-weight: 900;
            letter-spacing: -2px;
        }

        .stats {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 24px;
            margin-bottom: 40px;
        }

        .stat-card {
            background: #ffffff;
            padding: 28px;
            border-radius: 20px;
            text-align: center;
            border: 2px solid #d1fae5;
            transition: all 0.3s ease;
            box-shadow: 0 4px 12px rgba(5, 150, 105, 0.1);
        }

        .stat-card:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 20px rgba(5, 150, 105, 0.2);
            border-color: #10b981;
        }

        .stat-card .number {
            font-size: 3em;
            font-weight: 800;
            color: #059669;
            line-height: 1;
            margin-bottom: 8px;
        }

        .stat-card .label {
            color: #047857;
            margin-top: 8px;
            font-weight: 600;
            text-transform: uppercase;
            font-size: 0.85em;
            letter-spacing: 1px;
        }

        .table-container {
            background: #ffffff;
            border-radius: 24px;
            box-shadow: 0 10px 40px rgba(5, 150, 105, 0.1);
            overflow: hidden;
            border: 2px solid #d1fae5;
        }

        table {
            width: 100%;
            border-collapse: separate;
            border-spacing: 0;
        }

        thead {
            background: linear-gradient(135deg, #059669 0%, #047857 100%);
            color: white;
        }

        th {
            padding: 24px 28px;
            text-align: left;
            font-weight: 700;
            font-size: 0.95em;
            text-transform: uppercase;
            letter-spacing: 1.5px;
            border-bottom: 2px solid rgba(255, 255, 255, 0.1);
        }

        th:first-child {
            border-top-left-radius: 24px;
        }

        th:last-child {
            border-top-right-radius: 24px;
        }

        td {
            padding: 20px 28px;
            border-bottom: 1px solid #d1fae5;
            color: #1f2937;
        }

        tbody tr {
            transition: all 0.2s ease;
            background: #ffffff;
        }

        tbody tr:hover {
            background: #f0fdf4;
        }

        tbody tr:last-child td {
            border-bottom: none;
        }

        tbody tr:last-child td:first-child {
            border-bottom-left-radius: 24px;
        }

        tbody tr:last-child td:last-child {
            border-bottom-right-radius: 24px;
        }

        .figure-type {
            display: inline-block;
            padding: 8px 18px;
            border-radius: 12px;
            font-weight: 700;
            font-size: 0.85em;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            box-shadow: 0 2px 8px rgba(5, 150, 105, 0.2);
        }

        .type-circle {
            background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
            color: #ffffff;
        }

        .type-rectangle {
            background: linear-gradient(135deg, #10b981 0%, #059669 100%);
            color: #ffffff;
        }

        .type-triangle {
            background: linear-gradient(135deg, #059669 0%, #047857 100%);
            color: #ffffff;
        }

        .figure-name {
            font-weight: 700;
            color: #1f2937;
            font-size: 1.05em;
        }

        .dimensions {
            color: #374151;
            font-family: 'JetBrains Mono', 'Courier New', monospace;
            font-size: 0.95em;
        }

        .perimeter {
            color: #047857;
            font-weight: 700;
            font-size: 1.05em;
        }

        .area {
            color: #059669;
            font-weight: 700;
            font-size: 1.05em;
        }

        .error-message {
            background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
            color: white;
            padding: 24px;
            border-radius: 16px;
            margin: 30px 0;
            text-align: center;
            box-shadow: 0 8px 24px rgba(239, 68, 68, 0.3);
            font-weight: 600;
        }

        .no-data {
            text-align: center;
            padding: 80px 20px;
            color: #6b7280;
            font-size: 1.3em;
            font-weight: 500;
        }

        .no-data div {
            font-size: 5em;
            display: block;
            margin-bottom: 24px;
            opacity: 0.4;
        }

        .back-link {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            margin: 32px;
            color: #059669;
            text-decoration: none;
            font-weight: 600;
            transition: all 0.3s ease;
            font-size: 0.95em;
        }

        .back-link:hover {
            color: #047857;
            transform: translateX(-4px);
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>📐 База данных геометрических фигур</h1>
        <a href="index.jsp" class="back-link">← Вернуться на главную</a>

<%
    Connection conn = null;
    Statement stmt = null;
    ResultSet rs = null;
    List<Figure> figures = new ArrayList<>();
    String errorMessage = null;
    int circleCount = 0, rectangleCount = 0, triangleCount = 0;

    try {
        // Получаем путь к базе данных в корне проекта
        // База создается в user.dir (корень проекта) из Main.java
        String projectRoot = System.getProperty("user.dir");
        String dbPath = projectRoot + java.io.File.separator + "figures.db";
        String url = "jdbc:sqlite:" + dbPath;
        
        // Отладочная информация
        System.out.println("Database path: " + dbPath);
        System.out.println("Database exists: " + new java.io.File(dbPath).exists());
        
        // Подключаемся к базе данных
        conn = DriverManager.getConnection(url);
        stmt = conn.createStatement();
        rs = stmt.executeQuery("SELECT * FROM figures WHERE active = 1");

        // Загружаем фигуры из базы данных
        while (rs.next()) {
            String type = rs.getString("type");
            Figure figure = null;

            try {
                switch (type) {
                    case "Circle":
                        figure = Circle.deserializeFromDataBase(rs);
                        circleCount++;
                        break;
                    case "Rectangle":
                        figure = Rectangle.deserializeFromDataBase(rs);
                        rectangleCount++;
                        break;
                    case "Triangle":
                        figure = Triangle.deserializeFromDataBase(rs);
                        triangleCount++;
                        break;
                }

                if (figure != null) {
                    figures.add(figure);
                }
            } catch (Exception e) {
                // Игнорируем некорректные фигуры
            }
        }

    } catch (SQLException e) {
        errorMessage = "Ошибка подключения к базе данных: " + e.getMessage();
    } finally {
        // Закрываем ресурсы
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
%>

        <% if (errorMessage != null) { %>
            <div class="error-message">
                ⚠️ <%= errorMessage %>
            </div>
        <% } %>

        <% if (figures.size() > 0) { %>
            <div class="table-container">
                <table>
                    <thead>
                        <tr>
                            <th>Тип</th>
                            <th>Название</th>
                            <th>Размеры</th>
                            <th>Периметр</th>
                            <th>Площадь</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            for (Figure figure : figures) {
                                String figureType = figure.getClass().getSimpleName();
                                String typeClass = "type-" + figureType.toLowerCase();
                                String dimensions = "";

                                // Формируем информацию о размерах
                                if (figure instanceof Circle) {
                                    Circle circle = (Circle) figure;
                                    dimensions = String.format("Радиус: %.2f", circle.getRadius());
                                } else if (figure instanceof Rectangle) {
                                    Rectangle rect = (Rectangle) figure;
                                    dimensions = String.format("Ширина: %.2f, Высота: %.2f", 
                                                              rect.getSideA(), rect.getSideB());
                                } else if (figure instanceof Triangle) {
                                    Triangle tri = (Triangle) figure;
                                    dimensions = String.format("Стороны: %.2f, %.2f, %.2f", 
                                                              tri.getSideA(), tri.getSideB(), tri.getSideC());
                                }
                        %>
                        <tr>
                            <td>
                                <span class="figure-type <%= typeClass %>">
                                    <%= figureType %>
                                </span>
                            </td>
                            <td>
                                <span class="figure-name"><%= figure.getName() %></span>
                            </td>
                            <td>
                                <span class="dimensions"><%= dimensions %></span>
                            </td>
                            <td>
                                <span class="perimeter"><%= String.format("%.2f", figure.getPerimeter()) %></span>
                            </td>
                            <td>
                                <span class="area"><%= String.format("%.2f", figure.getArea()) %></span>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <div class="stats">
                <div class="stat-card">
                    <div class="number"><%= figures.size() %></div>
                    <div class="label">Всего фигур</div>
                </div>
                <div class="stat-card">
                    <div class="number"><%= circleCount %></div>
                    <div class="label">Кругов</div>
                </div>
                <div class="stat-card">
                    <div class="number"><%= rectangleCount %></div>
                    <div class="label">Прямоугольников</div>
                </div>
                <div class="stat-card">
                    <div class="number"><%= triangleCount %></div>
                    <div class="label">Треугольников</div>
                </div>
            </div>
        <% } else if (errorMessage == null) { %>
            <div class="table-container">
                <div class="no-data">
                    <div>📦</div>
                    База данных пуста. Добавьте фигуры для отображения.
                </div>
            </div>
        <% } %>

    </div>
</body>
</html>

