package cnn;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;

/** Main window: controls on top, pipeline stages in the middle, classifier at the bottom. */
public class CnnFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient CnnModel model = new CnnModel();

    // controls
    private final JComboBox<String> imageBox = new JComboBox<>(Images.NAMES);
    private final JComboBox<Kernel> kernelBox = new JComboBox<>(Kernels.ALL.toArray(new Kernel[0]));
    private final JComboBox<Integer> strideBox = new JComboBox<>(new Integer[]{1, 2});
    private final JComboBox<Integer> padBox = new JComboBox<>(new Integer[]{0, 1});
    private final JComboBox<String> poolBox = new JComboBox<>(new String[]{"Max 2x2", "Avg 2x2", "Max 3x3"});
    private final JButton customBtn = new JButton("Edit custom filter");
    private final JButton playBtn = new JButton("Play");
    private final JButton allBtn = new JButton("Show all");
    private final JCheckBox drawBox = new JCheckBox("Draw on input", true);
    private final JButton clearBtn = new JButton("Clear");
    private final JButton invertBtn = new JButton("Invert");
    private final JButton loadBtn = new JButton("Load image...");
    private final JButton trainBtn = new JButton("Train classifier");
    private final JSlider slider = new JSlider(0, 99, 0);

    // readouts
    private final JLabel posLabel = new JLabel();
    private final JLabel sumLabel = new JLabel();
    private final JLabel sizeLabel = new JLabel();
    private final LossChart lossChart = new LossChart();
    private final OutputView outputView = new OutputView();

    // state
    private final JPanel views = new JPanel(new GridBagLayout());
    private final Timer timer;
    private transient Classifier classifier;
    private Timer trainTimer;
    private GridView inView, fmView, plView;
    private double fmMax = 1, plMax = 1;
    private int drawValue = 1;
    private boolean syncing;

    public CnnFrame() {
        super("CNN Lab");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        buildViews();
        add(buildControls(), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        center.add(views, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        timer = new Timer(90, e -> {
            if (slider.getValue() >= slider.getMaximum()) stopPlaying();
            else slider.setValue(slider.getValue() + 1);
        });
        wireListeners();

        onImageChanged();
        onKernelChanged();
        pack();
        setSize(Math.max(getWidth(), 1120), getHeight());
        setLocationRelativeTo(null);
    }

    // ---------- layout ----------

    private static JPanel flowRow() { return new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4)); }

    private static JSeparator divider() {
        JSeparator s = new JSeparator(SwingConstants.VERTICAL);
        s.setPreferredSize(new Dimension(2, 24));
        return s;
    }

    private JPanel buildControls() {
        JPanel row1 = flowRow();
        row1.add(new JLabel("Image:"));
        row1.add(imageBox);
        row1.add(new JLabel("Filter:"));
        row1.add(kernelBox);
        row1.add(customBtn);
        row1.add(new JLabel("Stride:"));
        row1.add(strideBox);
        row1.add(new JLabel("Padding:"));
        row1.add(padBox);
        row1.add(new JLabel("Pooling:"));
        row1.add(poolBox);

        JPanel row2 = flowRow();
        row2.add(playBtn);
        row2.add(allBtn);
        row2.add(divider());
        row2.add(drawBox);
        row2.add(clearBtn);
        row2.add(invertBtn);
        row2.add(loadBtn);
        row2.add(divider());
        row2.add(trainBtn);

        JPanel row3 = new JPanel(new BorderLayout(10, 0));
        row3.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        row3.add(new JLabel("Filter position"), BorderLayout.WEST);
        row3.add(slider, BorderLayout.CENTER);
        posLabel.setPreferredSize(new Dimension(110, 20));
        row3.add(posLabel, BorderLayout.EAST);

        JPanel controls = new JPanel(new GridLayout(3, 1));
        controls.add(row1);
        controls.add(row2);
        controls.add(row3);
        return controls;
    }

    private JPanel buildBottom() {
        sumLabel.setFont(sumLabel.getFont().deriveFont(Font.BOLD, 16f));
        JLabel hint = new JLabel("Tip: click or drag on the input grid to draw your own image.");
        hint.setForeground(Color.GRAY);

        JPanel sumRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sumLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        sumRow.add(new JLabel("Sum of the products at this position:"));
        sumRow.add(sumLabel);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));
        for (Component c : new Component[]{sumRow, sizeLabel, hint}) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(c);
            info.add(javax.swing.Box.createVerticalStrut(8));
        }

        JPanel classifierPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        classifierPanel.add(lossChart);
        classifierPanel.add(outputView);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 206)));
        bottom.add(info, BorderLayout.WEST);
        bottom.add(classifierPanel, BorderLayout.EAST);
        return bottom;
    }

    /** The five pipeline stages sit in one row, top-aligned, sharing extra width evenly. */
    private void buildViews() {
        inView = new GridView("1. Input (12x12)", 12, 12, 20, new CellPainter() {
            public Color fill(int r, int c) { return model.image()[r][c] == 1 ? Theme.INK : Theme.EMPTY; }
            public String text(int r, int c) { return null; }
            public boolean outlined(int r, int c) {
                int k = model.kernel().size();
                return r >= row0() && r < row0() + k && c >= col0() && c < col0() + k;
            }
        });

        GridView windowView = new GridView("2. Window", 3, 3, 44, new CellPainter() {
            public Color fill(int r, int c) { return model.pixelAt(row0() + r, col0() + c) == 1 ? Theme.INK : Theme.EMPTY; }
            public String text(int r, int c) { return String.valueOf(model.pixelAt(row0() + r, col0() + c)); }
            public boolean outlined(int r, int c) { return false; }
        });

        GridView kernelView = new GridView("x Filter K", 3, 3, 44, new CellPainter() {
            public Color fill(int r, int c) {
                double v = model.kernel().weights()[r][c];
                if (v > 0) return Theme.blend(Theme.POS, 0.25 + Math.abs(v) * 0.2);
                if (v < 0) return Theme.blend(Theme.NEG, 0.25 + Math.abs(v) * 0.3);
                return Theme.EMPTY;
            }
            public String text(int r, int c) { return Theme.fmt(model.kernel().weights()[r][c]); }
            public boolean outlined(int r, int c) { return false; }
        });

        fmView = new GridView("3. Feature map", 10, 10, 22, new CellPainter() {
            public Color fill(int r, int c) {
                if (r * fmCols() + c > slider.getValue()) return Theme.EMPTY;
                double v = model.featureMap()[r][c];
                double a = Math.abs(v) / fmMax;
                if (v > 0) return Theme.blend(Theme.POS, a);
                if (v < 0) return Theme.blend(Theme.NEG, a);
                return Theme.EMPTY;
            }
            public String text(int r, int c) { return null; }
            public boolean outlined(int r, int c) { return r * fmCols() + c == slider.getValue(); }
        });

        plView = new GridView("4. ReLU + pooling", 5, 5, 38, new CellPainter() {
            private boolean ready(int r, int c) {
                int s = model.poolSize();
                return (s * r + s - 1) * fmCols() + (s * c + s - 1) <= slider.getValue();
            }
            public Color fill(int r, int c) {
                if (!ready(r, c)) return Theme.EMPTY;
                return Theme.blend(Theme.TEAL, 0.12 + 0.88 * model.pooled()[r][c] / plMax);
            }
            public String text(int r, int c) { return ready(r, c) ? Theme.fmt(model.pooled()[r][c]) : null; }
            public boolean outlined(int r, int c) { return false; }
        });

        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTH;
        gc.weightx = 1;
        gc.insets = new Insets(4, 8, 4, 8);
        for (GridView v : new GridView[]{inView, windowView, kernelView, fmView, plView}) views.add(v, gc);
    }

    // ---------- events ----------

    private void wireListeners() {
        playBtn.addActionListener(e -> {
            if (timer.isRunning()) { stopPlaying(); return; }
            if (slider.getValue() >= slider.getMaximum()) slider.setValue(0);
            playBtn.setText("Pause");
            timer.start();
        });
        allBtn.addActionListener(e -> { stopPlaying(); slider.setValue(slider.getMaximum()); });
        slider.addChangeListener(e -> { if (!syncing) refresh(); });
        imageBox.addActionListener(e -> onImageChanged());
        kernelBox.addActionListener(e -> onKernelChanged());
        ActionListener config = e -> onConfigChanged();
        strideBox.addActionListener(config);
        padBox.addActionListener(config);
        poolBox.addActionListener(config);
        customBtn.addActionListener(e -> editCustomKernel());
        clearBtn.addActionListener(e -> { model.setImage(new int[Images.SIZE][Images.SIZE]); refresh(); });
        invertBtn.addActionListener(e -> { model.setImage(ImageLoader.invert(model.image())); refresh(); });
        loadBtn.addActionListener(e -> loadImageFile());
        trainBtn.addActionListener(e -> startTraining());

        MouseAdapter painter = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int[] cell = drawBox.isSelected() ? inView.cellAt(e.getPoint()) : null;
                if (cell == null) return;
                drawValue = 1 - model.image()[cell[0]][cell[1]];
                paintCell(cell);
            }
            @Override public void mouseDragged(MouseEvent e) {
                int[] cell = drawBox.isSelected() ? inView.cellAt(e.getPoint()) : null;
                if (cell != null) paintCell(cell);
            }
        };
        inView.addMouseListener(painter);
        inView.addMouseMotionListener(painter);
    }

    private void onImageChanged() {
        model.setImage(Images.get(imageBox.getSelectedIndex()));
        refresh();
    }

    private void onKernelChanged() {
        model.setKernel((Kernel) kernelBox.getSelectedItem());
        pipelineChanged();
    }

    private void onConfigChanged() {
        int poolIdx = poolBox.getSelectedIndex();
        model.setConfig((Integer) strideBox.getSelectedItem(), (Integer) padBox.getSelectedItem(),
            poolIdx == 2 ? 3 : 2, poolIdx == 1);
        pipelineChanged();
    }

    /** Anything that changes how features are computed makes the trained classifier out of date. */
    private void pipelineChanged() {
        if (trainTimer != null) trainTimer.stop();
        classifier = null;
        lossChart.clear();
        outputView.setStatus("Train the classifier to see predictions.");
        refresh();
    }

    private void stopPlaying() {
        timer.stop();
        playBtn.setText("Play");
    }

    private void refresh() {
        syncing = true;
        double[][] fm = model.featureMap();
        double[][] pl = model.pooled();
        slider.setMaximum(fm.length * fm[0].length - 1);
        fmView.setDims(fm.length, fm[0].length);
        plView.setDims(pl.length, pl[0].length);
        fmMax = CnnModel.maxAbs(fm);
        plMax = CnnModel.maxAbs(pl);
        syncing = false;
        posLabel.setText("row " + row() + ", col " + col());
        sumLabel.setText(Theme.fmt(fm[row()][col()]));
        sizeLabel.setText("Output size = floor((" + model.image().length + " + 2*" + model.pad() + " - "
            + model.kernel().size() + ") / " + model.stride() + ") + 1 = " + fm.length
            + "   |   pooled: " + pl.length + "x" + pl[0].length);
        outputView.setProbs(classifier == null ? null : classifier.predict(model.features()));
        views.revalidate();
        views.repaint();
    }

    // ---------- helpers ----------

    private int fmCols() { return model.featureMap()[0].length; }
    private int row() { return slider.getValue() / fmCols(); }
    private int col() { return slider.getValue() % fmCols(); }
    private int row0() { return row() * model.stride() - model.pad(); }
    private int col0() { return col() * model.stride() - model.pad(); }

    private void paintCell(int[] cell) {
        if (model.image()[cell[0]][cell[1]] == drawValue) return;
        model.setPixel(cell[0], cell[1], drawValue);
        refresh();
    }

    private void loadImageFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images (png, jpg, gif, bmp)", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            BufferedImage img = ImageIO.read(chooser.getSelectedFile());
            if (img == null) throw new IOException("Not a supported image file.");
            model.setImage(ImageLoader.toBinary(img));
            refresh();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Couldn't read that file. " + ex.getMessage(),
                "Load failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Lets the user type their own 3x3 filter and selects it. */
    private void editCustomKernel() {
        double[][] w = Kernels.CUSTOM.weights();
        JTextField[][] fields = new JTextField[3][3];
        JPanel grid = new JPanel(new GridLayout(3, 3, 4, 4));
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                fields[i][j] = new JTextField(String.valueOf(w[i][j]), 4);
                fields[i][j].setHorizontalAlignment(JTextField.CENTER);
                grid.add(fields[i][j]);
            }
        int ok = JOptionPane.showConfirmDialog(this, grid, "Custom 3x3 filter",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            double[][] parsed = new double[3][3];
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    parsed[i][j] = Double.parseDouble(fields[i][j].getText().trim());
            for (int i = 0; i < 3; i++) System.arraycopy(parsed[i], 0, w[i], 0, 3);
            kernelBox.setSelectedItem(Kernels.CUSTOM);
            model.setKernel(Kernels.CUSTOM);
            pipelineChanged();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter numbers only, for example -1 or 0.5.",
                "Invalid value", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Trains a softmax layer on shifted/noisy copies of the 3 shapes, 5 epochs per tick so the loss curve animates. */
    private void startTraining() {
        if (trainTimer != null) trainTimer.stop();
        lossChart.clear();
        Dataset train = Dataset.generate(model, 60, 1);
        Dataset test = Dataset.generate(model, 40, 2);
        Classifier c = new Classifier(Images.NAMES.length, train.x.get(0).length);
        c.fitScale(train.x);
        classifier = c;
        int[] epochs = {0};
        trainTimer = new Timer(30, e -> {
            for (int i = 0; i < 5; i++) {
                lossChart.add(c.step(train.x, train.y, 0.8));
                epochs[0]++;
            }
            outputView.setStatus("Training... epoch " + epochs[0] + " / 200");
            outputView.setProbs(c.predict(model.features()));
            if (epochs[0] >= 200) {
                trainTimer.stop();
                outputView.setStatus("Done. Test accuracy: " + Math.round(c.accuracy(test.x, test.y) * 100) + "%");
            }
        });
        trainTimer.start();
    }
}