package cnn;

/** The CNN math: convolution, ReLU and max pooling. No GUI code in here. */
public class CnnModel {
    private int[][] image = Images.get(0);
    private Kernel kernel = Kernels.ALL.get(0);
    private double[][] featureMap;
    private double[][] pooled;

    public CnnModel() { recompute(); }

    public int[][] image() { return image; }
    public Kernel kernel() { return kernel; }
    public double[][] featureMap() { return featureMap; }
    public double[][] pooled() { return pooled; }

    public int stride() { return 1; }
    public int pad() { return 0; }
    public int poolSize() { return 2; }

    public void setImage(int[][] img) { image = img; recompute(); }
    public void setKernel(Kernel k) { kernel = k; recompute(); }

    public void recompute() {
        featureMap = convolve(image, kernel.weights());
        pooled = reluMaxPool(featureMap, poolSize());
    }

    /** Pixel value, or 0 when (r, c) is outside the image. */
    public int pixelAt(int r, int c) {
        boolean inside = r >= 0 && c >= 0 && r < image.length && c < image[0].length;
        return inside ? image[r][c] : 0;
    }

    /** S(i,j) = sum_m sum_n I(i+m, j+n) * K(m,n), "valid" convolution (no padding, stride 1). */
    public static double[][] convolve(int[][] img, double[][] k) {
        int kn = k.length;
        int out = img.length - kn + 1;
        double[][] fm = new double[out][out];
        for (int i = 0; i < out; i++)
            for (int j = 0; j < out; j++) {
                double s = 0;
                for (int m = 0; m < kn; m++)
                    for (int n = 0; n < kn; n++)
                        s += img[i + m][j + n] * k[m][n];
                fm[i][j] = s;
            }
        return fm;
    }

    /** ReLU, then max over non-overlapping size x size blocks. */
    public static double[][] reluMaxPool(double[][] fm, int size) {
        int rows = fm.length / size, cols = fm[0].length / size;
        double[][] out = new double[rows][cols];
        for (int a = 0; a < rows; a++)
            for (int b = 0; b < cols; b++) {
                double mx = 0; // starting at 0 applies ReLU
                for (int p = 0; p < size; p++)
                    for (int q = 0; q < size; q++)
                        mx = Math.max(mx, fm[a * size + p][b * size + q]);
                out[a][b] = mx;
            }
        return out;
    }

    public static double maxAbs(double[][] g) {
        double m = 0;
        for (double[] row : g) for (double v : row) m = Math.max(m, Math.abs(v));
        return m == 0 ? 1 : m;
    }
}
