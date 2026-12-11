package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class StatCard extends Card {
    private final String eyebrow;
    private final String value;
    private final String caption;
    private final Color accent;

    public StatCard(String eyebrow, String value, String caption, Color accent) {
        super(null);
        this.eyebrow = eyebrow;
        this.value = value;
        this.caption = caption;
        this.accent = accent;
        padding(18, 20, 18, 20);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(240, 128);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = Ui.smooth(graphics);
        Ui.fillRound(g, accent, 20, 20, 26, 4, 4);
        g.setFont(Theme.mono(9.5f));
        g.setColor(Theme.MUTED);
        g.drawString(Ui.spaced(eyebrow.toUpperCase(), 1), 20, 44);
        g.setFont(Theme.displayBold(30));
        g.setColor(Theme.INK);
        g.drawString(value, 19, 82);
        g.setFont(Theme.body(11.5f));
        g.setColor(Theme.MUTED);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(Ui.ellipsis(caption, Theme.body(11.5f), getWidth() - 44, fm), 20, 102);
        g.dispose();
    }
}
