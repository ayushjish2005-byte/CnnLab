package cnn;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A titled grid of colored cells. */
public class GridView extends JPanel {
    private final String title;
    private final int cell;
    private final CellPainter painter;
    private int rows, cols;

    public GridView(String title, int rows, int cols, int cell, CellPainter painter) {
        this.title = title;
        this.rows = rows;
        this.cols = cols;
        this.cell = cell;
        this.painter = painter;
        updateSize();
    }

    public void setDims(int r, int c) {
        if (r == rows && c == cols) return;
        rows = r;
        cols = c;
        updateSize();
        revalidate();
        repaint();
    }

    private void updateSize() {
        setPreferredSize(new Dimension(Math.max(cols * cell + 8, 150), rows * cell + 34));
    }

    /** Returns {row, col} of the cell under the point, or null if the point is outside the grid. */
    public int[] cellAt(java.awt.Point p) {
        if (p.x < 4 || p.y < 24) return null;
        int c = (p.x - 4) / cell, r = (p.y - 24) / cell;
        return (r < rows && c < cols) ? new int[]{r, c} : null;
    }

    // [GRIDVIEW-EXTRAS]

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.DARK_GRAY);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString(title, 4, 14);
        g.setFont(getFont().deriveFont(10f));
        FontMetrics fm = g.getFontMetrics();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                int x = 4 + c * cell, y = 24 + r * cell;
                Color f = painter.fill(r, c);
                g.setColor(f);
                g.fillRect(x, y, cell - 1, cell - 1);
                String t = painter.text(r, c);
                if (t != null && !t.isEmpty()) {
                    double lum = 0.299 * f.getRed() + 0.587 * f.getGreen() + 0.114 * f.getBlue();
                    g.setColor(lum < 140 ? Color.WHITE : Color.BLACK);
                    g.drawString(t, x + (cell - fm.stringWidth(t)) / 2, y + (cell + fm.getAscent()) / 2 - 2);
                }
                if (painter.outlined(r, c)) {
                    g.setColor(Theme.HIGHLIGHT);
                    g.setStroke(new BasicStroke(2f));
                    g.drawRect(x, y, cell - 2, cell - 2);
                }
            }
    }
}
