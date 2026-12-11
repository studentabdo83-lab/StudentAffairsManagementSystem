package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class ProgressBar extends JComponent {
    private double ratio;
    private Color color;
    private int thickness;

    public ProgressBar(double ratio, Color color, int thickness) {
        this.ratio = Math.max(0, Math.min(1, ratio));
        this.color = color;
        this.thickness = thickness;
        setOpaque(false);
    }

    public void setRatio(double ratio) {
        this.ratio = Math.max(0, Math.min(1, ratio));
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, thickness);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, thickness);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        Ui.fillRound(g, Theme.LINE_SOFT, 0, 0, w, h, h);
        if (ratio > 0) {
            Ui.fillRound(g, color, 0, 0, Math.max(h, w * ratio), h, h);
        }
        g.dispose();
    }
}
