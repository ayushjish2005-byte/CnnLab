package cnn;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Built-in filters, plus one user-editable "Custom" filter. */
public final class Kernels {
    private Kernels() { }

    /** Editable by the user; starts as the identity filter. */
    public static final Kernel CUSTOM = new Kernel("Custom (editable)",
        new double[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}});

    public static final List<Kernel> ALL = Collections.unmodifiableList(Arrays.asList(
        new Kernel("Vertical edges", new double[][]{{-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}}),
        new Kernel("Horizontal edges", new double[][]{{-1, -2, -1}, {0, 0, 0}, {1, 2, 1}}),
        new Kernel("Diagonal edges", new double[][]{{-2, -1, 0}, {-1, 0, 1}, {0, 1, 2}}),
        new Kernel("Laplacian (outline)", new double[][]{{0, 1, 0}, {1, -4, 1}, {0, 1, 0}}),
        new Kernel("Emboss", new double[][]{{-2, -1, 0}, {-1, 1, 1}, {0, 1, 2}}),
        new Kernel("Blur", ninth()),
        new Kernel("Sharpen", new double[][]{{0, -1, 0}, {-1, 5, -1}, {0, -1, 0}}),
        new Kernel("Identity", new double[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}),
        CUSTOM
    ));

    private static double[][] ninth() {
        double[][] w = new double[3][3];
        for (double[] row : w) Arrays.fill(row, 1.0 / 9);
        return w;
    }
}
