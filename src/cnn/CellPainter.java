package cnn;

import java.awt.Color;

/** Tells a GridView how to draw each cell. */
public interface CellPainter {
    Color fill(int row, int col);
    String text(int row, int col);
    boolean outlined(int row, int col);
}
