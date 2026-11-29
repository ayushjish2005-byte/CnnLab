package cnn;

import java.util.List;

/** The "fully connected + softmax" end of a CNN: one trainable layer, trained with gradient descent. */
public class Classifier {
    private final int classes, features;
    private final double[][] w; // [class][feature], last column is the bias
    private double scale = 1;

    public Classifier(int classes, int features) {
        this.classes = classes;
        this.features = features;
        this.w = new double[classes][features + 1];
    }

    public int features() { return features; }

    /** Divides all inputs by the largest value seen in training, so learning stays stable. */
    public void fitScale(List<double[]> x) {
        double m = 1e-9;
        for (double[] row : x) for (double v : row) m = Math.max(m, Math.abs(v));
        scale = m;
    }

    public static double[] softmax(double[] z) {
        double max = Double.NEGATIVE_INFINITY, sum = 0;
        for (double v : z) max = Math.max(max, v);
        double[] p = new double[z.length];
        for (int i = 0; i < z.length; i++) { p[i] = Math.exp(z[i] - max); sum += p[i]; }
        for (int i = 0; i < z.length; i++) p[i] /= sum;
        return p;
    }

    public double[] predict(double[] x) {
        double[] z = new double[classes];
        for (int c = 0; c < classes; c++) {
            double s = w[c][features];
            for (int f = 0; f < features; f++) s += w[c][f] * x[f] / scale;
            z[c] = s;
        }
        return softmax(z);
    }

    /** One full-batch gradient descent step. Returns the average cross-entropy loss. */
    public double step(List<double[]> x, int[] y, double lr) {
        double[][] grad = new double[classes][features + 1];
        double loss = 0;
        for (int n = 0; n < x.size(); n++) {
            double[] p = predict(x.get(n));
            loss -= Math.log(Math.max(p[y[n]], 1e-12));
            for (int c = 0; c < classes; c++) {
                double g = p[c] - (c == y[n] ? 1 : 0);
                for (int f = 0; f < features; f++) grad[c][f] += g * x.get(n)[f] / scale;
                grad[c][features] += g;
            }
        }
        for (int c = 0; c < classes; c++)
            for (int f = 0; f <= features; f++)
                w[c][f] -= lr * grad[c][f] / x.size();
        return loss / x.size();
    }

    public double accuracy(List<double[]> x, int[] y) {
        int ok = 0;
        for (int n = 0; n < x.size(); n++) {
            double[] p = predict(x.get(n));
            int best = 0;
            for (int c = 1; c < p.length; c++) if (p[c] > p[best]) best = c;
            if (best == y[n]) ok++;
        }
        return (double) ok / x.size();
    }
}
