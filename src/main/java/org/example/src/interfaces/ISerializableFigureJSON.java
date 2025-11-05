package org.example.src.interfaces;

import org.example.src.exceptions.NegativeException;
import org.example.src.exceptions.UncorrectedTriangle;
import org.example.src.figure.Figure;
import org.json.JSONObject;

public interface ISerializableFigureJSON {
    JSONObject serializeToJSON();

    static Figure deserializeFromJSON(JSONObject line) throws NegativeException, UncorrectedTriangle {
        return null;
    }
}
