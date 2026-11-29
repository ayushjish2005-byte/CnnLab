package cnn;

import java.awt.image.BufferedImage;

/** Dependency-free tests. Run: java -cp out cnn.SelfTest (exit code 1 if anything fails). */
public final class SelfTest {
    private static int passed, failed;

    private SelfTest() { }

    public static void main(String[] args) {
        identityKernelCopiesTheImage();
        outputSizeFormula();
        edgeFilterHasBothSigns();
        poolingMatchesTheDiagram();
        reluRemovesNegatives();
        softmaxSumsToOne();
        imageLoaderThresholdsDarkPixels();
        classifierLearnsTheShapes();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static void identityKernelCopiesTheImage() {
        int[][] img = Images.get(0);
        double[][] id = {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}};
        double[][] out = CnnModel.convolve(img, id, 1, 0);
        boolean ok = out.length == 10;
        for (int i = 0; i < out.length; i++)
            for (int j = 0; j < out.length; j++)
                ok &= out[i][j] == img[i + 1][j + 1];
        check("identity filter returns the cropped image", ok);
    }

    private static void outputSizeFormula() {
        boolean ok = CnnModel.outputSize(12, 3, 1, 0) == 10
            && CnnModel.outputSize(12, 3, 1, 1) == 12
            && CnnModel.outputSize(12, 3, 2, 0) == 5
            && CnnModel.outputSize(12, 3, 2, 1) == 6;
        double[][] fm = CnnModel.convolve(Images.get(1), Kernels.ALL.get(0).weights(), 2, 1);
        check("output size = floor((N+2P-K)/S)+1", ok && fm.length == 6);
    }

    private static void edgeFilterHasBothSigns() {
        double[][] fm = CnnModel.convolve(Images.get(1), Kernels.ALL.get(0).weights(), 1, 0);
        double min = 0, max = 0;
        for (double[] row : fm) for (double v : row) { min = Math.min(min, v); max = Math.max(max, v); }
        check("vertical edge filter gives positive and negative responses on the box", min < 0 && max > 0);
    }

    private static void poolingMatchesTheDiagram() {
        double[][] g = {{0, 0, 9, 8}, {0, 2, 9, 4}, {0, 5, 9, 0}, {0, 7, 9, 0}};
        double[][] mx = CnnModel.pool(g, 2, false), av = CnnModel.pool(g, 2, true);
        check("max pool of the 4x4 example is [[2,9],[7,9]]",
            mx[0][0] == 2 && mx[0][1] == 9 && mx[1][0] == 7 && mx[1][1] == 9);
        check("average pool of the 4x4 example is [[0.5,7.5],[3,4.5]]",
            av[0][0] == 0.5 && av[0][1] == 7.5 && av[1][0] == 3 && av[1][1] == 4.5);
    }

    private static void reluRemovesNegatives() {
        double[][] g = {{-5, -1}, {-2, -3}};
        check("ReLU turns an all-negative block into 0", CnnModel.pool(g, 2, false)[0][0] == 0);
    }

    private static void softmaxSumsToOne() {
        double[] p = Classifier.softmax(new double[]{1000, 1001, 999});
        double sum = p[0] + p[1] + p[2];
        check("softmax is stable for big inputs and sums to 1", Math.abs(sum - 1) < 1e-9 && p[1] > p[0]);
    }

    private static void imageLoaderThresholdsDarkPixels() {
        BufferedImage img = new BufferedImage(48, 48, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 48; y++)
            for (int x = 0; x < 48; x++)
                img.setRGB(x, y, x < 24 ? 0x000000 : 0xFFFFFF);
        int[][] out = ImageLoader.toBinary(img);
        check("left half black becomes 1s, right half white becomes 0s", out[5][0] == 1 && out[5][11] == 0);
    }

    private static void classifierLearnsTheShapes() {
        CnnModel m = new CnnModel();
        Dataset train = Dataset.generate(m, 60, 1), test = Dataset.generate(m, 40, 2);
        Classifier c = new Classifier(3, train.x.get(0).length);
        c.fitScale(train.x);
        double first = c.step(train.x, train.y, 0.8), last = first;
        for (int i = 0; i < 199; i++) last = c.step(train.x, train.y, 0.8);
        check("training loss goes down", last < first);
        check("test accuracy above 90%", c.accuracy(test.x, test.y) > 0.9);
    }
}
