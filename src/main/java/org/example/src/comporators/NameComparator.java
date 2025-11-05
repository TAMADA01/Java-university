package org.example.src.comporators;

import org.example.src.figure.Figure;

import java.util.Comparator;

public class NameComparator implements Comparator<Figure> {
    @Override
    public int compare(Figure fig1, Figure fig2) {
        return fig1.getName().compareTo(fig2.getName());
    }
}
