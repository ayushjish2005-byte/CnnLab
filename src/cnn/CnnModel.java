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

    private int stride = 1;
    private int pad = 0;
    private int poolSize = 2;
    private boolean avgPool = false;

    public int stride() { return stride; }
    public int pad() { return pad; }
    public int poolSize() { return poolSize; }
    public boolean avgPool() { return avgPool; }

    public void setConfig(int stride, int pad, int poolSize, boolean avgPool) {
        this.stride = stride;
        this.pad = pad;
        this.poolSize = poolSize;
        this.avgPool = avgPool;
        recompute();
    }

    public void setImage(int[][] img) { image = img; recompute(); }
    /** Flattened pooled features for any image, using the current filter and settings (model state is untouched). */
    public double[] featuresFor(int[][] img) {
        double[][] p = pool(convolve(img, kernel.weights(), stride, pad), poolSize, avgPool);
        double[] flat = new double[p.length * p[0].length];
        for (int i = 0; i < p.length; i++)
            System.arraycopy(p[i], 0, flat, i * p[0].length, p[0].length);
        return flat;
    }

    public double[] features() { return featuresFor(image); }

    public void setPixel(int r, int c, int value) {
        image[r][c] = value;
        recompute();
    }

    public void setKernel(Kernel k) { kernel = k; recompute(); }

    public void recompute() {
        featureMap = convolve(image, kernel.weights(), stride, pad);
        pooled = pool(featureMap, poolSize, avgPool);
    }

    /** Pixel value, or 0 when (r, c) is outside the image. */
    public int pixelAt(int r, int c) {
        boolean inside = r >= 0 && c >= 0 && r < image.length && c < image[0].length;
        return inside ? image[r][c] : 0;
    }

    /** Output width of a convolution: floor((N + 2P - K) / S) + 1. */
    public static int outputSize(int n, int k, int stride, int pad) {
        return (n + 2 * pad - k) / stride + 1;
    }

    /** S(i,j) = sum_m sum_n I(i*s+m-p, j*s+n-p) * K(m,n); pixels outside the image count as 0. */
    public static double[][] convolve(int[][] img, double[][] k, int stride, int pad) {
        int kn = k.length, n = img.length;
        int out = outputSize(n, kn, stride, pad);
        double[][] fm = new double[out][out];
        for (int i = 0; i < out; i++)
            for (int j = 0; j < out; j++) {
                double s = 0;
                for (int m = 0; m < kn; m++)
                    for (int q = 0; q < kn; q++) {
                        int r = i * stride - pad + m, c = j * stride - pad + q;
                        if (r >= 0 && c >= 0 && r < n && c < n) s += img[r][c] * k[m][q];
                    }
                fm[i][j] = s;
            }
        return fm;
    }

    /** ReLU, then max or average over non-overlapping size x size blocks. */
    public static double[][] pool(double[][] fm, int size, boolean avg) {
        int rows = fm.length / size, cols = fm[0].length / size;
        double[][] out = new double[rows][cols];
        for (int a = 0; a < rows; a++)
            for (int b = 0; b < cols; b++) {
                double mx = 0, sum = 0; // starting max at 0 applies ReLU
                for (int p = 0; p < size; p++)
                    for (int q = 0; q < size; q++) {
                        double v = Math.max(0, fm[a * size + p][b * size + q]);
                        mx = Math.max(mx, v);
                        sum += v;
                    }
                out[a][b] = avg ? sum / (size * size) : mx;
            }
        return out;
    }

    public static double maxAbs(double[][] g) {
        double m = 0;
        for (double[] row : g) for (double v : row) m = Math.max(m, Math.abs(v));
        return m == 0 ? 1 : m;
    }
}
