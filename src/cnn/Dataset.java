package cnn;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Training data: the built-in shapes, randomly shifted by up to 1 pixel and with a little noise. */
public final class Dataset {
    public final List<double[]> x = new ArrayList<>();
    public final int[] y;

    private Dataset(int n) { y = new int[n]; }

    /** Features come from the model's current filter, stride, padding and pooling. */
    public static Dataset generate(CnnModel model, int perClass, long seed) {
        Random rnd = new Random(seed);
        int classes = Images.NAMES.length;
        Dataset d = new Dataset(classes * perClass);
        int k = 0;
        for (int c = 0; c < classes; c++)
            for (int i = 0; i < perClass; i++) {
                d.x.add(model.featuresFor(augment(Images.get(c), rnd)));
                d.y[k++] = c;
            }
        return d;
    }

    static int[][] augment(int[][] img, Random rnd) {
        int n = img.length, dr = rnd.nextInt(3) - 1, dc = rnd.nextInt(3) - 1;
        int[][] out = new int[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                int sr = r - dr, sc = c - dc;
                int v = (sr >= 0 && sc >= 0 && sr < n && sc < n) ? img[sr][sc] : 0;
                out[r][c] = rnd.nextDouble() < 0.03 ? 1 - v : v;
            }
        return out;
    }
}
