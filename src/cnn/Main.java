package cnn;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CnnFrame().setVisible(true));
    }
}
