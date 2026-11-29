package cnn;

import java.awt.Color;

/** Shared colors and number formatting. */
public final class Theme {
    private Theme() { }

    public static final Color EMPTY = new Color(236, 236, 232);
    public static final Color INK = new Color(60, 60, 60);
    public static final Color POS = new Color(214, 64, 48);
    public static final Color NEG = new Color(48, 110, 214);
    public static final Color TEAL = new Color(30, 140, 110);
    public static final Color HIGHLIGHT = new Color(226, 75, 74);

    /** Mixes EMPTY toward base; a = 0 gives EMPTY, a = 1 gives base. */
    public static Color blend(Color base, double a) {
        a = Math.max(0, Math.min(1, a));
        return new Color(
            (int) (EMPTY.getRed() + (base.getRed() - EMPTY.getRed()) * a),
            (int) (EMPTY.getGreen() + (base.getGreen() - EMPTY.getGreen()) * a),
            (int) (EMPTY.getBlue() + (base.getBlue() - EMPTY.getBlue()) * a));
    }

    /** Rounds to 1 decimal and drops a trailing ".0". */
    public static String fmt(double v) {
        double r = Math.rint(v * 10) / 10;
        return r == Math.rint(r) ? String.valueOf((int) r) : String.valueOf(r);
    }
}
