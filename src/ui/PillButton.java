package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class PillButton extends JButton {
    public enum Kind { LIME, DARK, OUTLINE, GHOST, DANGER, SOFT, DARK_GHOST }

    private Kind kind;
    private String iconName;
    private boolean hovered;
    private int height = 40;

    public PillButton(String text) {
        this(text, null, Kind.LIME);
    }

    public PillButton(String text, String iconName, Kind kind) {
        super(text);
        this.iconName = iconName;
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.bodyBold(13));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public PillButton compact() {
        height = 32;
        setFont(Theme.bodyBold(12));
        return this;
    }

    public PillButton kind(Kind kind) {
        this.kind = kind;
        repaint();
        return this;
    }

    public PillButton icon(String name) {
        this.iconName = name;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int width = fm.stringWidth(getText()) + 34;
        if (iconName != null) {
            width += 22;
        }
        return new Dimension(width, height);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        int radius = h;
        Color background;
        Color foreground;
        Color outline = null;
        switch (kind) {
            case DARK:
                background = hovered ? Theme.INK_SOFT : Theme.INK;
                foreground = Color.WHITE;
                break;
            case OUTLINE:
                background = hovered ? Theme.CANVAS : Theme.SURFACE;
                foreground = Theme.INK;
                outline = Theme.LINE;
                break;
            case GHOST:
                background = hovered ? Ui.alpha(Theme.INK, 0.06f) : Ui.alpha(Theme.INK, 0f);
                foreground = Theme.MUTED;
                break;
            case DANGER:
                background = hovered ? Ui.mix(Theme.CORAL, Color.WHITE, 0.12f) : Theme.CORAL;
                foreground = Color.WHITE;
                break;
            case DARK_GHOST:
                background = hovered ? Ui.alpha(Color.WHITE, 0.14f) : Ui.alpha(Color.WHITE, 0.02f);
                foreground = Color.WHITE;
                break;
            case SOFT:
                background = hovered ? Theme.TINT_VIOLET : Ui.mix(Theme.TINT_VIOLET, Color.WHITE, 0.35f);
                foreground = Theme.VIOLET;
                break;
            default:
                background = hovered ? Ui.mix(Theme.LIME, Theme.INK, 0.06f) : Theme.LIME;
                foreground = Theme.INK;
        }
        if (!isEnabled()) {
            background = Theme.LINE_SOFT;
            foreground = Theme.MUTED_LIGHT;
        }
        Ui.fillRound(g, background, 0, 0, w, h, radius);
        if (outline != null) {
            Ui.drawRound(g, outline, 1f, 0, 0, w, h, radius);
        }
        FontMetrics fm = g.getFontMetrics(getFont());
        int textWidth = fm.stringWidth(getText());
        int contentWidth = textWidth + (iconName != null ? 22 : 0);
        int x = (w - contentWidth) / 2;
        int baseline = (h - fm.getHeight()) / 2 + fm.getAscent();
        if (iconName != null) {
            Icons.paint(g, iconName, x, (h - 16) / 2.0, 16, foreground);
            x += 22;
        }
        g.setFont(getFont());
        g.setColor(foreground);
        g.drawString(getText(), x, baseline);
        g.dispose();
    }
}
