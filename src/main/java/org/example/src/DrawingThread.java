package org.example.src;

import org.example.src.figure.Figure;
import java.util.ArrayList;
import java.util.List;

public class DrawingThread extends Thread{
    private DrawingPanel drawingPanel;
    private Figure _figure;
    private int count;
    private double offset;
    private double yOffset;
    private volatile boolean running;
    private double speed = 2.0; // Скорость движения в пикселях за кадр
    private List<Integer> myFigureIndices; // Индексы фигур этого потока

    public DrawingThread(DrawingPanel drawingPanel, Figure figure, int count, int Offset, int yOffset, double speed) {
        this.drawingPanel = drawingPanel;
        _figure = figure;
        this.count = count;
        this.yOffset = yOffset;
        this.offset = Offset;
        this.running = true;
        this.speed = speed;
        this.myFigureIndices = new ArrayList<>();
    }

    public void stopDrawing() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        // Инициализируем фигуры с начальными позициями
        synchronized (drawingPanel.getLock()) {
            // НЕ очищаем панель, чтобы не удалить фигуры других потоков
            
            for (int i = 0; i < count; i++) {
                // Расставляем фигуры с интервалом по горизонтали
                double startX = i * (offset + _figure.getBoundingWidth());
                int figureIndex = drawingPanel.addFigureAndGetIndex(_figure, startX, yOffset);
                myFigureIndices.add(figureIndex);
            }
        }

        // Основной цикл анимации
        while (running) {
            try {
                synchronized (drawingPanel.getLock()) {
                    // Обновляем только свои фигуры
                    for (int index : myFigureIndices) {
                        if (!running) break;
                        
                        // Получаем текущую позицию и двигаем фигуру вправо
                        DrawingPanel.FigurePosition figPos = drawingPanel.getFigurePosition(index);
                        if (figPos != null) {
                            double currentX = figPos.x;
                            double newX = currentX + speed;
                            
                            // Если фигура ушла за правую границу, возвращаем её влево
                            if (newX > drawingPanel.getWidth()) {
                                newX = -_figure.getBoundingWidth();
                            }
                            
                            drawingPanel.updateFigure(index, newX, figPos.y);
                        }
                    }
                }
                
                // Задержка для плавной анимации (~60 FPS)
                Thread.sleep(16);
            } catch (InterruptedException e) {
                running = false;
            }
        }

        // Очистка только своих фигур при завершении потока
        synchronized (drawingPanel.getLock()) {
            drawingPanel.removeFigures(myFigureIndices);
        }
    }
}
