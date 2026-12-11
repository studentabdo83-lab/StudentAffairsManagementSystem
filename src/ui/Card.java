package ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class Card extends JPanel {
    private int radius = 18;
    private boolean shadow = true;
    private Color fill = Theme.SURFACE;
    private Color border = Theme.LINE;

    public Card() {
        this(null);
    }

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(20, 22, 20, 22));
    }

    public Card padding(int top, int left, int bottom, int right) {
        setBorder(new EmptyBorder(top, left, bottom, right));
        return this;
    }

    public Card radius(int radius) {
        this.radius = radius;
        return this;
    }

    public Card shadow(boolean shadow) {
        this.shadow = shadow;
        return this;
    }

    public Card fill(Color color) {
        this.fill = color;
        return this;
    }

    public Card border(Color color) {
        this.border = color;
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        if (shadow) {
            Ui.shadow(g, 1, 1, w - 2, h - 6, radius);
        }
        Ui.fillRound(g, fill, 1, 1, w - 2, h - 4, radius);
        if (border != null) {
            Ui.drawRound(g, border, 1f, 1, 1, w - 2, h - 4, radius);
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
