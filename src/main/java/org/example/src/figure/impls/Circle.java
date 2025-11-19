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

public class Circle extends Figure {

    private double _radius;

    public Circle(String name, double r) throws NegativeException {
        super(name);

        if (r <= 0) {
            throw new NegativeException();
        }

        _radius = r;
    }

    @Override
    public double getArea() {
        return _radius * _radius * Math.PI;
    }

    @Override
    public double getPerimeter() {
        return 2 * _radius * Math.PI;
    }
    
    public double getRadius() {
        return _radius;
    }

    @Override
    public String toString() {
        return "Circle name: " + getName() + " Area: " + getArea() + " Perimeter: " + getPerimeter();
    }

    @Override
    public void draw(Graphics g) {
        Color originalColor = g.getColor();
        if (_color != null) {
            g.setColor(_color);
        }
        g.fillOval(0, 0, (int) _radius, (int)_radius);
        g.setColor(originalColor);
    }

    @Override
    public double getBoundingWidth() {
        return _radius;
    }

    @Override
    public double getBoundingHeight() {
        return _radius;
    }

    public String serializeToString() {
        String result = "";

        result += "Circle" + ";";
        result += getName() + ";";
        result += _radius + ";";
//        result += _color.getRGB() + ";";
        return result;
    }

    public static Figure deserializeFromString(String line) throws NegativeException {
        String[] parts = line.split(";");
        String name = parts[1];
        double radius = Double.parseDouble(parts[2]);
//        Color color = new Color(Integer.parseInt(parts[3]));

        var figure = new Circle(name, radius);
//        figure.setColor(color);
        return figure;
    }

    @Override
    public JSONObject serializeToJSON() {
        var result = new JSONObject();

        result.put("type", "Circle");
        result.put("name", getName());
        result.put("radius", _radius);
        result.put("active", active);

        return result;
    }

    public static Figure deserializeFromJSON(JSONObject jsonObject) throws NegativeException, UncorrectedTriangle {

        String name = jsonObject.getString("name");
        double radius = jsonObject.getDouble("radius");
        boolean act = jsonObject.getBoolean("active");

        var figure = new Circle(name, radius);
        figure.active = act;
        return figure;
    }

    @Override
    public void serializeToDataBase(Connection conn) throws SQLException {
        String sql = "INSERT INTO figures (type, name, radius, active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "Circle");
            pstmt.setString(2, getName());
            pstmt.setDouble(3, _radius);
            pstmt.setBoolean(4, active);
            pstmt.executeUpdate();
        }
    }

    public static Figure deserializeFromDataBase(ResultSet rs) throws SQLException, NegativeException, UncorrectedTriangle {
        String name = rs.getString("name");
        double radius = rs.getDouble("radius");
        boolean act = rs.getBoolean("active");
        Figure figure = new Circle(name, radius);
        figure.active = act;
        return figure;
    }
}
