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
import org.json.JSONObject;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/figure-info")
public class FigureInfoServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Устанавливаем кодировку для корректной работы с русскими символами
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // Получаем имя фигуры из параметра запроса
        String figureName = request.getParameter("name");
        
        PrintWriter out = response.getWriter();
        
        if (figureName == null || figureName.trim().isEmpty()) {
            // Если имя не указано
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Имя фигуры не указано");
            errorResponse.put("success", false);
            out.print(errorResponse.toString());
            return;
        }
        
        // Ищем фигуру в базе данных
        Figure figure = findFigureByName(figureName.trim());
        
        if (figure == null) {
            // Фигура не найдена
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("error", "Фигура с именем '" + figureName + "' не найдена");
            errorResponse.put("success", false);
            out.print(errorResponse.toString());
        } else {
            // Фигура найдена - возвращаем её данные
            JSONObject figureData = figure.serializeToJSON();
            figureData.put("success", true);
            figureData.put("area", figure.getArea());
            figureData.put("perimeter", figure.getPerimeter());
            out.print(figureData.toString());
        }
    }
    
    private Figure findFigureByName(String name) {
        try {
            String projectRoot = System.getProperty("user.dir");
            String dbPath = projectRoot + java.io.File.separator + "figures.db";
            String url = "jdbc:sqlite:" + dbPath;
            
            try (Connection conn = DriverManager.getConnection(url)) {
                String sql = "SELECT * FROM figures WHERE name = ? AND active = 1 LIMIT 1";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, name);
                    
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            String type = rs.getString("type");
                            
                            // Создаем объект фигуры в зависимости от типа
                            switch (type) {
                                case "Circle":
                                    return Circle.deserializeFromDataBase(rs);
                                case "Rectangle":
                                    return Rectangle.deserializeFromDataBase(rs);
                                case "Triangle":
                                    return Triangle.deserializeFromDataBase(rs);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error finding figure: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
}

