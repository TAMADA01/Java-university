package org.example.src;

import org.example.src.figure.Figure;

public class DrawingThread extends Thread{
    private DrawingPanel drawingPanel;
    private Figure _figure;
    private int count;
    private volatile boolean running;

    public DrawingThread(DrawingPanel drawingPanel, Figure figure, int count, int offset) {
        this.drawingPanel = drawingPanel;
        _figure = figure;
        this.count = count;
        drawingPanel.setOffset(offset);
        this.running = true;
    }

    public void stopDrawing() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        drawingPanel.clearFigures();

        while (running) {
            synchronized (drawingPanel.getLock()) {
                drawingPanel.clearFigures();

                for (int i = 0; i < count && running; i++) {

                    if (!running) break;

                    Figure currentFigure = _figure;
                    drawingPanel.addFigure(currentFigure);
                }
            }
        }

        // Очистка при завершении потока
        drawingPanel.clearFigures();
    }
}
