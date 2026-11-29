package cnn;

import java.awt.image.BufferedImage;

/** Converts any picture into the 12x12 black-and-white grid the lab works with. */
public final class ImageLoader {
    private ImageLoader() { }

    /** Averages each block to grayscale, then marks pixels darker than the overall mean as 1. */
    public static int[][] toBinary(BufferedImage src) {
        int n = Images.SIZE, w = src.getWidth(), h = src.getHeight();
        double[][] lum = new double[n][n];
        double total = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                int x0 = j * w / n, x1 = Math.max(x0 + 1, (j + 1) * w / n);
                int y0 = i * h / n, y1 = Math.max(y0 + 1, (i + 1) * h / n);
                double sum = 0;
                int count = 0;
                for (int y = y0; y < Math.min(y1, h); y++)
                    for (int x = x0; x < Math.min(x1, w); x++) {
                        int argb = src.getRGB(x, y);
                        double a = ((argb >>> 24) & 0xFF) / 255.0;
                        double l = 0.299 * ((argb >> 16) & 0xFF) + 0.587 * ((argb >> 8) & 0xFF) + 0.114 * (argb & 0xFF);
                        sum += l * a + 255 * (1 - a); // transparent counts as white
                        count++;
                    }
                lum[i][j] = sum / Math.max(1, count);
                total += lum[i][j];
            }
        double mean = total / (n * n);
        int[][] out = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                out[i][j] = lum[i][j] < mean ? 1 : 0;
        return out;
    }

    public static int[][] invert(int[][] img) {
        int[][] out = new int[img.length][img[0].length];
        for (int i = 0; i < img.length; i++)
            for (int j = 0; j < img[0].length; j++)
                out[i][j] = 1 - img[i][j];
        return out;
    }
}
