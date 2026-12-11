package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

public class Logo extends JComponent {
    private final int size;
    private final Color background;
    private final Color mark;

    public Logo(int size, Color background, Color mark) {
        this.size = size;
        this.background = background;
        this.mark = mark;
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
        int d = Math.min(size, Math.min(getWidth(), getHeight()));
        Ui.fillRound(g, background, 0, 0, d, d, d * 0.32);
        double s = d / 30.0;
        g.scale(s, s);
        Path2D arch = new Path2D.Double();
        arch.moveTo(8, 23);
        arch.lineTo(8, 14);
        arch.curveTo(8, 8.6, 11.2, 6.4, 15, 6.4);
        arch.curveTo(18.8, 6.4, 22, 8.6, 22, 14);
        arch.lineTo(22, 23);
        g.setColor(mark);
        g.setStroke(new java.awt.BasicStroke(3.4f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        g.draw(arch);
        g.fill(new java.awt.geom.RoundRectangle2D.Double(13.4, 14, 3.2, 9, 1.6, 1.6));
        g.dispose();
    }
}
