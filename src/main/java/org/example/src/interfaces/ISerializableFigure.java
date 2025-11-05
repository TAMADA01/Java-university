package org.example.src.interfaces;

import org.example.src.exceptions.NegativeException;
import org.example.src.exceptions.UncorrectedTriangle;
import org.example.src.figure.Figure;

public interface ISerializableFigure {
    String serializeToString();

    static Figure deserializeFromString(String line) throws NegativeException, UncorrectedTriangle {
        return null;
    }
}
