package cnn;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** Tiny line chart of the training loss. */
public class LossChart extends JPanel {
    private final List<Double> losses = new ArrayList<>();

    public LossChart() { setPreferredSize(new Dimension(220, 100)); }

    public void add(double loss) { losses.add(loss); repaint(); }
    public void clear() { losses.clear(); repaint(); }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setColor(Color.DARK_GRAY);
        g.drawString("Training loss", 4, 14);
        int x0 = 4, y0 = 24, w = getWidth() - 8, h = getHeight() - 34;
        g.setColor(Theme.EMPTY);
        g.fillRect(x0, y0, w, h);
        if (losses.size() < 2) return;
        double max = 1e-9;
        for (double v : losses) max = Math.max(max, v);
        g.setColor(Theme.TEAL);
        for (int i = 1; i < losses.size(); i++) {
            int xa = x0 + (i - 1) * w / (losses.size() - 1), xb = x0 + i * w / (losses.size() - 1);
            int ya = y0 + h - (int) (losses.get(i - 1) / max * (h - 2)) - 1;
            int yb = y0 + h - (int) (losses.get(i) / max * (h - 2)) - 1;
            g.drawLine(xa, ya, xb, yb);
        }
        g.setColor(Color.DARK_GRAY);
        g.drawString("start " + Theme.fmt(losses.get(0)) + "  now " + (Math.rint(losses.get(losses.size() - 1) * 100) / 100), x0 + 4, y0 + 12);
    }
}
