package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class Chip extends JComponent {
    private final String text;
    private final Color foreground;
    private final Color background;
    private boolean dot;
    private boolean mono;

    public Chip(String text, Color foreground, Color background) {
        this.text = text;
        this.foreground = foreground;
        this.background = background;
        setOpaque(false);
    }

    public Chip dot(boolean dot) {
        this.dot = dot;
        return this;
    }

    public Chip mono(boolean mono) {
        this.mono = mono;
        setFont(Theme.mono(10));
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(mono ? Theme.mono(10) : Theme.bodyBold(11));
        int width = fm.stringWidth(text) + 20 + (dot ? 12 : 0);
        return new Dimension(width, 24);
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
        int w = getWidth();
        int h = getHeight();
        Ui.fillRound(g, background, 0, 0, w, h, h);
        int x = 10;
        if (dot) {
            Ui.fillCircle(g, foreground, x, h / 2.0 - 2.5, 5);
            x += 12;
        }
        g.setFont(mono ? Theme.mono(10) : Theme.bodyBold(11));
        g.setColor(foreground);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x, (h - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
    }
}
