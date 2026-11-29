package cnn;

/** A named square convolution filter. */
public final class Kernel {
    private final String name;
    private final double[][] weights;

    public Kernel(String name, double[][] weights) {
        this.name = name;
        this.weights = weights;
    }

    public String name() { return name; }
    public double[][] weights() { return weights; }
    public int size() { return weights.length; }

    @Override public String toString() { return name; }
}
