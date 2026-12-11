package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import javax.swing.JComponent;

public class Donut extends JComponent {
    private final int percent;
    private final String label;
    private final Color color;
    private final int size;

    public Donut(int percent, String label, Color color, int size) {
        this.percent = Math.max(0, Math.min(100, percent));
        this.label = label;
        this.color = color;
        this.size = size;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size, size);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int d = Math.min(size, Math.min(getWidth(), getHeight())) - 8;
        int x = (getWidth() - d) / 2;
        int y = (getHeight() - d) / 2;
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Theme.LINE_SOFT);
        g.draw(new java.awt.geom.Ellipse2D.Double(x, y, d, d));
        if (percent > 0) {
            g.setColor(color);
            g.draw(new Arc2D.Double(x, y, d, d, 90, -(percent * 3.6), Arc2D.OPEN));
        }
        g.setFont(Theme.displayBold(19));
        g.setColor(Theme.INK);
        String value = percent + "%";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(value, (getWidth() - fm.stringWidth(value)) / 2, getHeight() / 2 + 2);
        if (label != null && !label.isEmpty()) {
            g.setFont(Theme.mono(8.5f));
            g.setColor(Theme.MUTED);
            FontMetrics lm = g.getFontMetrics();
            g.drawString(label, (getWidth() - lm.stringWidth(label)) / 2, getHeight() / 2 + 18);
        }
        g.dispose();
    }
}
