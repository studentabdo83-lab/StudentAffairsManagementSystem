package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;

public class TabStrip extends JComponent {
    private static class Tab {
        private final String key;
        private final String label;
        private final String icon;

        Tab(String key, String label, String icon) {
            this.key = key;
            this.label = label;
            this.icon = icon;
        }
    }

    private final List<Tab> tabs = new ArrayList<>();
    private String selected;
    private Consumer<String> onSelect;
    private int hovered = -1;
    private int[] xs;
    private int[] widths;

    public TabStrip() {
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hovered = indexAt(e.getX());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = -1;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                int index = indexAt(e.getX());
                if (index >= 0) {
                    select(tabs.get(index).key);
                }
            }
        });
    }

    public TabStrip add(String key, String label, String icon) {
        tabs.add(new Tab(key, label, icon));
        if (selected == null) {
            selected = key;
        }
        revalidate();
        repaint();
        return this;
    }

    public TabStrip onSelect(Consumer<String> action) {
        this.onSelect = action;
        return this;
    }

    public void select(String key) {
        selected = key;
        repaint();
        if (onSelect != null) {
            onSelect.accept(key);
        }
    }

    public String selected() {
        return selected;
    }

    private int indexAt(int x) {
        if (xs == null) {
            return -1;
        }
        for (int i = 0; i < tabs.size(); i++) {
            if (x >= xs[i] && x <= xs[i] + widths[i]) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Dimension getPreferredSize() {
        int width = 0;
        for (Tab tab : tabs) {
            width += getFontMetrics(Theme.bodyBold(12.5f)).stringWidth(tab.label) + 76;
        }
        return new Dimension(width, 52);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 52);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int h = getHeight();
        FontMetrics fm = g.getFontMetrics(Theme.bodyBold(12.5f));
        xs = new int[tabs.size()];
        widths = new int[tabs.size()];
        int x = 0;
        for (int i = 0; i < tabs.size(); i++) {
            Tab tab = tabs.get(i);
            int width = fm.stringWidth(tab.label) + 76;
            xs[i] = x;
            widths[i] = width;
            boolean active = tab.key.equals(selected);
            if (active) {
                Ui.fillRound(g, Theme.LIME, x, 7, width, h - 14, h - 14);
            } else if (i == hovered) {
                Ui.fillRound(g, Theme.TINT_VIOLET, x, 7, width, h - 14, h - 14);
            }
            Color fg = active ? Theme.INK : Theme.MUTED;
            Icons.paint(g, tab.icon, x + 18, (h - 16) / 2.0, 16, fg);
            g.setFont(Theme.bodyBold(12.5f));
            g.setColor(fg);
            g.drawString(tab.label, x + 44, (h - fm.getHeight()) / 2 + fm.getAscent());
            x += width + 4;
        }
        g.dispose();
    }
}
