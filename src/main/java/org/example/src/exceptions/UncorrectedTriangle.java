package org.example.src.exceptions;

public class UncorrectedTriangle extends Exception {
    public UncorrectedTriangle(double a, double b, double c){
        super("Uncorrected triangle: (" + a + ", " + b + ", " + c + ")");
    }
}