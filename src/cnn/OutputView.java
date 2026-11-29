package cnn;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Probability bars for each class, like the "Output" box in the original diagram. */
public class OutputView extends JPanel {
    private double[] probs;
    private String status = "Train the classifier to see predictions.";

    public OutputView() { setPreferredSize(new Dimension(300, 100)); }

    public void setProbs(double[] p) { probs = p; repaint(); }
    public void setStatus(String s) { status = s; repaint(); }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setColor(Color.DARK_GRAY);
        g.drawString("5. Output (toy classifier, 3 shapes only)", 4, 14);
        String[] names = Images.NAMES;
        int best = 0;
        if (probs != null) for (int i = 1; i < probs.length; i++) if (probs[i] > probs[best]) best = i;
        for (int i = 0; i < names.length; i++) {
            int y = 24 + i * 18;
            g.setColor(Color.DARK_GRAY);
            g.drawString(names[i], 4, y + 11);
            g.setColor(Theme.EMPTY);
            g.fillRect(50, y, 150, 12);
            if (probs != null) {
                g.setColor(i == best ? Theme.POS : Theme.NEG);
                g.fillRect(50, y, (int) (150 * probs[i]), 12);
                g.setColor(Color.DARK_GRAY);
                g.drawString(Math.round(probs[i] * 100) + "%", 206, y + 11);
            }
        }
        g.setColor(Color.DARK_GRAY);
        g.drawString(status, 4, 90);
    }
}
