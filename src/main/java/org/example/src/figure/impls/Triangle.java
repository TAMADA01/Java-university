package org.example.src.figure.impls;

import org.example.src.exceptions.NegativeException;
import org.example.src.exceptions.UncorrectedTriangle;
import org.example.src.figure.Figure;
import org.json.JSONObject;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Triangle extends Figure {

    private double _sideA;
    private double _sideB;
    private double _sideC;

    public Triangle(String name, double a, double b, double c) throws NegativeException, UncorrectedTriangle {
        super(name);

        if (a <= 0 || b <= 0 || c <= 0) {
            throw new NegativeException();
        }

        if (!(a + b > c && a + c > b && c + b > a)) {
            throw new UncorrectedTriangle(a, b, c);
        }
        
        _sideA = a;
        _sideB = b;
        _sideC = c;
    }

    public Triangle(String name, double a, double b)  throws NegativeException {
        super(name);

        if (a <= 0 || b <= 0) {
            throw new NegativeException();
        }
        _sideA = a;
        _sideB = b;
        _sideC = Math.sqrt(a*a + b*b);
    }

    @Override
    public double getArea() {
        var p = getPerimeter() / 2;
        return Math.sqrt(p * (p - _sideA) * (p - _sideB) * (p - _sideC));
    }

    @Override
    public double getPerimeter() {
        return _sideA + _sideB + _sideC;
    }
    
    public double getSideA() {
        return _sideA;
    }
    
    public double getSideB() {
        return _sideB;
    }
    
    public double getSideC() {
        return _sideC;
    }

    @Override
    public String toString() {
        return "Triangle name: " + getName() + " Area: " + getArea() + " Perimeter: " + getPerimeter();
    }

    private static double calculateHeight(double a, double b, double c) {
        double s = (a + b + c) / 2;
        double area = Math.sqrt(s * (s - a) * (s - b) * (s - c));
        double maxSide = Math.max(a, Math.max(b, c));
        return 2 * area / maxSide;
    }

    @Override
    public void draw(Graphics g) {
        Color originalColor = g.getColor();
        if (_color != null) {
            g.setColor(_color);
        }

        double xA = 0, yA = 0;
        double xB = _sideC, yB = 0;

        // Вычисляем угол при вершине A
        double cosA = (_sideB * _sideB + _sideC * _sideC - _sideA * _sideA) / (2 * _sideB * _sideC);
        double sinA = Math.sqrt(1 - cosA * cosA);

        double xC = _sideB * cosA;
        double yC = _sideB * sinA;

        int[] xPoints = {(int)xA, (int)xB, (int)xC};
        int[] yPoints = {(int)yA, (int)yB, (int)yC};

        g.fillPolygon(xPoints, yPoints, 3);
        g.setColor(originalColor);
    }

    @Override
    public double getBoundingWidth() {
        return _sideC;
    }

    @Override
    public double getBoundingHeight() {
        // Вычисляем высоту треугольника
        double cosA = (_sideB * _sideB + _sideC * _sideC - _sideA * _sideA) / (2 * _sideB * _sideC);
        double sinA = Math.sqrt(1 - cosA * cosA);
        return _sideB * sinA;
    }

    @Override
    public String serializeToString() {
        String result = "";

        result += "Triangle" + ";";
        result += getName() + ";";
        result += _sideA + ";";
        result += _sideB + ";";
        result += _sideC + ";";
//        result += _color.getRGB() + ";";
        return result;
    }

    public static Figure deserializeFromString(String line) throws NegativeException, UncorrectedTriangle {
        String[] parts = line.split(";");
        String name = parts[1];
        double sideA = Double.parseDouble(parts[2]);
        double sideB = Double.parseDouble(parts[3]);
        double sideC = Double.parseDouble(parts[4]);
//        Color color = new Color(Integer.parseInt(parts[5]));

        var figure = new Triangle(name, sideA, sideB, sideC);
//        figure.setColor(color);
        return figure;
    }

    @Override
    public JSONObject serializeToJSON() {
        var result = new JSONObject();

        result.put("type", "Triangle");
        result.put("name", getName());
        result.put("A", _sideA);
        result.put("B", _sideB);
        result.put("C", _sideC);
        result.put("active", active);

        return result;
    }

    public static Figure deserializeFromJSON(JSONObject jsonObject) throws NegativeException, UncorrectedTriangle {

        String name = jsonObject.getString("name");
        double sideA = jsonObject.getDouble("A");
        double sideB = jsonObject.getDouble("B");
        double sideC = jsonObject.getDouble("C");
        boolean act = jsonObject.getBoolean("active");

        var figure = new Triangle(name, sideA, sideB, sideC);
        figure.active = act;
        return figure;
    }

    @Override
    public void serializeToDataBase(Connection conn) throws SQLException {
        String sql = "INSERT INTO figures (type, name, side_a, side_b, side_c, active) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "Triangle");
            pstmt.setString(2, getName());
            pstmt.setDouble(3, _sideA);
            pstmt.setDouble(4, _sideB);
            pstmt.setDouble(5, _sideC);
            pstmt.setBoolean(6, active);
            pstmt.executeUpdate();
        }
    }

    public static Figure deserializeFromDataBase(ResultSet rs) throws SQLException, NegativeException, UncorrectedTriangle {
        String name = rs.getString("name");
        double sideA = rs.getDouble("side_a");
        double sideB = rs.getDouble("side_b");
        double sideC = rs.getDouble("side_c");
        boolean act = rs.getBoolean("active");
        Figure figure = new Triangle(name, sideA, sideB, sideC);
        figure.active = act;
        return figure;
    }
}
