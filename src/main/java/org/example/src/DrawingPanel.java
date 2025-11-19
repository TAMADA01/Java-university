package org.example.src;

import org.example.src.figure.Figure;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DrawingPanel extends JPanel {
    // Класс для хранения фигуры с её позицией
    public static class FigurePosition {
        public Figure figure;
        public double x;
        public double y;
        
        public FigurePosition(Figure figure, double x, double y) {
            this.figure = figure;
            this.x = x;
            this.y = y;
        }
    }
    
    private List<FigurePosition> figures;
    private final Object lock;

    public DrawingPanel() {
        this.figures = new ArrayList<>();
        this.lock = new Object();
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 400));
    }

    public void addFigure(Figure fig, double x, double y) {
        synchronized (lock) {
            figures.add(new FigurePosition(fig, x, y));
        }
        repaint();
    }
    
    public int addFigureAndGetIndex(Figure fig, double x, double y) {
        synchronized (lock) {
            figures.add(new FigurePosition(fig, x, y));
            int index = figures.size() - 1;
            repaint();
            return index;
        }
    }
    
    public void updateFigure(int index, double x, double y) {
        synchronized (lock) {
            if (index >= 0 && index < figures.size()) {
                figures.get(index).x = x;
                figures.get(index).y = y;
            }
        }
        repaint();
    }
    
    public void removeFigures(java.util.List<Integer> indices) {
        synchronized (lock) {
            // Сортируем индексы по убыванию, чтобы удаление не сбивало следующие индексы
            java.util.List<Integer> sortedIndices = new java.util.ArrayList<>(indices);
            sortedIndices.sort(java.util.Collections.reverseOrder());
            
            for (int index : sortedIndices) {
                if (index >= 0 && index < figures.size()) {
                    figures.remove(index);
                }
            }
        }
        repaint();
    }

    public void clearFigures() {
        synchronized (lock) {
            figures.clear();
        }
        repaint();
    }

    public Object getLock() {
        return lock;
    }
    
    public int getFigureCount() {
        synchronized (lock) {
            return figures.size();
        }
    }
    
    public FigurePosition getFigurePosition(int index) {
        synchronized (lock) {
            if (index >= 0 && index < figures.size()) {
                return figures.get(index);
            }
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        synchronized (lock) {
            for (FigurePosition figPos : figures) {
                g2d.setColor(figPos.figure.getColor());
                g2d.translate(figPos.x, figPos.y);
                figPos.figure.draw(g2d);
                g2d.translate(-figPos.x, -figPos.y);
            }
        }
    }
}
