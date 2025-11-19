package org.example.src.figure;

import org.example.src.interfaces.*;

import java.awt.*;
import java.io.Serializable;

public abstract class Figure implements IArea, IPerimeter, Comparable<Figure>, Serializable, ISerializableFigure, ISerializableFigureJSON, ISerializableDataBase {
    private String _name;
    protected Color _color;
    public boolean active = true;

    public Figure(String name){
        _name = name;
    }

    public Color getColor() {
        return _color;
    }

    public void setColor(Color color) {
        _color = color;
    }

    public String getName(){
        return _name;
    }

    @Override
    public abstract String toString();

    @Override
    public int compareTo(Figure other) {
        return Double.compare(this.getPerimeter(), other.getPerimeter());
    }

    public abstract void draw(Graphics g);
    
    // Методы для получения размеров bounding box (для поворота)
    public abstract double getBoundingWidth();
    public abstract double getBoundingHeight();
}
