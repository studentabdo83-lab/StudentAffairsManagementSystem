package ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JComponent;

public class EmptyState extends JComponent {
    private final String icon;
    private final String title;
    private final String message;

    public EmptyState(String icon, String title, String message) {
        this.icon = icon;
        this.title = title;
        this.message = message;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(320, 200);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2 - 26;
        Ui.fillCircle(g, Theme.CANVAS, cx - 26, cy - 26, 52);
        Icons.paint(g, icon, cx - 12, cy - 12, 24, Theme.MUTED_LIGHT);
        g.setFont(Theme.displayBold(15));
        g.setColor(Theme.INK);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, cx - fm.stringWidth(title) / 2, cy + 48);
        g.setFont(Theme.body(11.5f));
        g.setColor(Theme.MUTED);
        FontMetrics mf = g.getFontMetrics();
        List<String> lines = Ui.wrap(message, mf, Math.max(200, getWidth() - 80));
        int y = cy + 68;
        for (String line : lines) {
            g.drawString(line, cx - mf.stringWidth(line) / 2, y);
            y += 16;
        }
        g.dispose();
    }
}
