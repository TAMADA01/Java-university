package org.example.src.interfaces;

import org.example.src.exceptions.NegativeException;
import org.example.src.exceptions.UncorrectedTriangle;
import org.example.src.figure.Figure;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public interface ISerializableDataBase {
    void serializeToDataBase(Connection conn) throws SQLException;

    static Figure deserializeFromDataBase(ResultSet rs) throws SQLException, NegativeException, UncorrectedTriangle {
        return null;
    }
}
