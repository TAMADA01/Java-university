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

public class Rectangle extends Figure {

    private double _sideA;
    private double _sideB;

    public Rectangle(String name, double a, double b) throws NegativeException {
        super(name);

        if (a <= 0 || b <= 0) {
            throw new NegativeException();
        }

        _sideA = a;
        _sideB = b;
    }

    public Rectangle(String name, double a) throws NegativeException {
        super(name);

        if (a <= 0) {
            throw new NegativeException();
        }

        _sideA = a;
        _sideB = a;
    }

    @Override
    public double getArea() {
        return _sideA * _sideB;
    }

    @Override
    public double getPerimeter() {
        return (_sideA + _sideB) * 2;
    }
    
    public double getSideA() {
        return _sideA;
    }
    
    public double getSideB() {
        return _sideB;
    }

    @Override
    public String toString() {
        return "Rectangle name: " + getName() + " Area: " + getArea() + " Perimeter: " + getPerimeter();
    }

    @Override
    public void draw(Graphics g) {
        Color originalColor = g.getColor();
        if (_color != null) {
            g.setColor(_color);
        }
        g.fillRect(0, 0, (int) _sideA, (int)_sideB);
        g.setColor(originalColor);
    }

    @Override
    public double getBoundingWidth() {
        return _sideA;
    }

    @Override
    public double getBoundingHeight() {
        return _sideB;
    }

    @Override
    public String serializeToString() {
        String result = "";

        result += "Rectangle" + ";";
        result += getName() + ";";
        result += _sideA + ";";
        result += _sideB + ";";
//        result += _color.getRGB() + ";";
        return result;
    }

    public static Figure deserializeFromString(String line) throws NegativeException {
        String[] parts = line.split(";");
        String name = parts[1];
        double sideA = Double.parseDouble(parts[2]);
        double sideB = Double.parseDouble(parts[3]);
//        Color color = new Color(Integer.parseInt(parts[4]));

        var figure = new Rectangle(name, sideA, sideB);
//        figure.setColor(color);
        return figure;
    }

    @Override
    public JSONObject serializeToJSON() {
        var result = new JSONObject();

        result.put("type", "Rectangle");
        result.put("name", getName());
        result.put("A", _sideA);
        result.put("B", _sideB);
        result.put("active", active);

        return result;
    }

    public static Figure deserializeFromJSON(JSONObject jsonObject) throws NegativeException, UncorrectedTriangle {

        String name = jsonObject.getString("name");
        double sideA = jsonObject.getDouble("A");
        double sideB = jsonObject.getDouble("B");
        boolean act = jsonObject.getBoolean("active");

        var figure = new Rectangle(name, sideA, sideB);
        figure.active = act;
        return figure;
    }

    @Override
    public void serializeToDataBase(Connection conn) throws SQLException {
        String sql = "INSERT INTO figures (type, name, side_a, side_b, active) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "Rectangle");
            pstmt.setString(2, getName());
            pstmt.setDouble(3, _sideA);
            pstmt.setDouble(4, _sideB);
            pstmt.setBoolean(5, active);
            pstmt.executeUpdate();
        }
    }

    public static Figure deserializeFromDataBase(ResultSet rs) throws SQLException, NegativeException, UncorrectedTriangle {
        String name = rs.getString("name");
        double sideA = rs.getDouble("side_a");
        double sideB = rs.getDouble("side_b");
        boolean act = rs.getBoolean("active");
        Figure figure = new Rectangle(name, sideA, sideB);
        figure.active = act;
        return figure;
    }
}
