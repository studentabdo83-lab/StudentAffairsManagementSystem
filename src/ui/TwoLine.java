package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class TwoLine extends JComponent {
    private String top = "";
    private String bottom = "";
    private Font topFont = Theme.bodyBold(13);
    private Font bottomFont = Theme.body(11.5f);
    private Color topColor = Theme.INK;
    private Color bottomColor = Theme.MUTED;

    public TwoLine(String top, String bottom) {
        this.top = top == null ? "" : top;
        this.bottom = bottom == null ? "" : bottom;
        setOpaque(false);
    }

    public TwoLine fonts(Font topFont, Font bottomFont) {
        this.topFont = topFont;
        this.bottomFont = bottomFont;
        return this;
    }

    public TwoLine colors(Color topColor, Color bottomColor) {
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        return this;
    }

    public TwoLine set(String top, String bottom) {
        this.top = top == null ? "" : top;
        this.bottom = bottom == null ? "" : bottom;
        repaint();
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(220, bottom == null || bottom.isEmpty() ? 22 : 40);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        boolean hasBottom = bottom != null && !bottom.isEmpty();
        FontMetrics fmTop = g.getFontMetrics(topFont);
        int topBaseline = hasBottom ? h / 2 - 3 : (h - fmTop.getHeight()) / 2 + fmTop.getAscent();
        g.setFont(topFont);
        g.setColor(topColor);
        g.drawString(Ui.ellipsis(top, topFont, w - 4, fmTop), 0, topBaseline);
        if (hasBottom) {
            FontMetrics fmBottom = g.getFontMetrics(bottomFont);
            g.setFont(bottomFont);
            g.setColor(bottomColor);
            g.drawString(Ui.ellipsis(bottom, bottomFont, w - 4, fmBottom), 0, h / 2 + 15);
        }
        g.dispose();
    }
}
