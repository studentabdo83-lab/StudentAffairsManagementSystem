package ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class Toast {
    private Toast() {
    }

    public static void success(Component any, String message) {
        show(any, message, false);
    }

    public static void error(Component any, String message) {
        show(any, message, true);
    }

    private static void show(Component any, String message, boolean error) {
        JRootPane root = SwingUtilities.getRootPane(any);
        if (root == null) {
            return;
        }
        JLayeredPane layers = root.getLayeredPane();
        for (Component existing : layers.getComponents()) {
            if (existing instanceof ToastPanel) {
                layers.remove(existing);
            }
        }
        ToastPanel panel = new ToastPanel(message, error);
        Dimension size = panel.getPreferredSize();
        int x = Math.max(12, (root.getWidth() - size.width) / 2);
        int y = Math.max(12, root.getHeight() - size.height - 34);
        panel.setBounds(x, y, size.width, size.height);
        layers.add(panel, JLayeredPane.POPUP_LAYER);
        layers.repaint();
        Timer timer = new Timer(error ? 4200 : 2600, e -> {
            layers.remove(panel);
            layers.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private static class ToastPanel extends JComponent {
        private final String message;
        private final boolean error;

        ToastPanel(String message, boolean error) {
            this.message = message;
            this.error = error;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(Theme.bodyBold(12));
            int width = Math.min(760, fm.stringWidth(message) + 62);
            return new Dimension(width, 44);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            int w = getWidth();
            int h = getHeight();
            Ui.shadow(g, 2, 2, w - 4, h - 6, h);
            Ui.fillRound(g, error ? Theme.CORAL : Theme.INK, 2, 2, w - 4, h - 6, h);
            Icons.paint(g, error ? "info" : "check", 16, (h - 18) / 2.0, 18, error ? java.awt.Color.WHITE : Theme.LIME);
            g.setFont(Theme.bodyBold(12));
            g.setColor(java.awt.Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            String shown = Ui.ellipsis(message, Theme.bodyBold(12), w - 52, fm);
            g.drawString(shown, 42, (h - 6 - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
