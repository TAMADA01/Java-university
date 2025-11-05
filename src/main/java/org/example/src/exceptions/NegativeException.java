package org.example.src.exceptions;

public class NegativeException extends Exception {
    public NegativeException(){
        super("Value is negative");
    }
}
