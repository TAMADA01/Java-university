package org.example.src;

import org.example.src.figure.Figure;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DrawingPanel extends JPanel {
    private List<Figure> figures;
    private final Object lock;
    private int _offset;

    public DrawingPanel() {
        this.figures = new ArrayList<>();
        this.lock = new Object();
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 400));
    }

    public void addFigure(Figure fig) {
        synchronized (lock) {
            figures.add(fig);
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        synchronized (lock) {
            for (int i = 0; i < figures.size(); i++) {
                var fig = figures.get(i);

                int x = 10 + _offset*i;
                int y = 50;

                g2d.setColor(fig.getColor());
                g2d.translate(x, y);
                fig.draw(g2d);
                g2d.translate(-x, -y);
            }
        }
    }

    public void setOffset(int offset) {
        _offset = offset;
    }
}
