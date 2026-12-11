package ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JComponent;

public class Segmented extends JComponent {
    private final List<String> labels = new ArrayList<>();
    private int selected;
    private Runnable onChange;
    private int hovered = -1;
    private int[] bounds;
    private int height = 38;

    public Segmented(String... labels) {
        this.labels.addAll(Arrays.asList(labels));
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
                    setSelected(index);
                    if (onChange != null) {
                        onChange.run();
                    }
                }
            }
        });
    }

    public Segmented height(int height) {
        this.height = height;
        return this;
    }

    public Segmented onChange(Runnable action) {
        this.onChange = action;
        return this;
    }

    public void setLabels(List<String> values) {
        labels.clear();
        labels.addAll(values);
        selected = 0;
        revalidate();
        repaint();
    }

    public int selected() {
        return selected;
    }

    public void setSelected(int index) {
        if (index >= 0 && index < labels.size()) {
            selected = index;
            repaint();
        }
    }

    public String selectedLabel() {
        return selected >= 0 && selected < labels.size() ? labels.get(selected) : "";
    }

    private int indexAt(int x) {
        if (bounds == null) {
            return -1;
        }
        for (int i = 0; i < labels.size(); i++) {
            int start = bounds[i * 2];
            int end = start + bounds[i * 2 + 1];
            if (x >= start && x <= end) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.bodyBold(12));
        int width = 8;
        for (String label : labels) {
            width += fm.stringWidth(label) + 26;
        }
        return new Dimension(width, height);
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
        int h = getHeight();
        int w = getWidth();
        Ui.fillRound(g, Theme.SURFACE, 0, 0, w, h, h);
        Ui.drawRound(g, Theme.LINE, 1f, 0, 0, w, h, h);
        FontMetrics fm = g.getFontMetrics(Theme.bodyBold(12));
        bounds = new int[labels.size() * 2];
        int x = 4;
        for (int i = 0; i < labels.size(); i++) {
            int cellWidth = fm.stringWidth(labels.get(i)) + 26;
            bounds[i * 2] = x;
            bounds[i * 2 + 1] = cellWidth;
            if (i == selected) {
                Ui.fillRound(g, Theme.INK, x, 4, cellWidth, h - 8, h - 8);
            } else if (i == hovered) {
                Ui.fillRound(g, Theme.LINE_SOFT, x, 4, cellWidth, h - 8, h - 8);
            }
            g.setFont(Theme.bodyBold(12));
            g.setColor(i == selected ? Theme.LIME : Theme.MUTED);
            int textWidth = fm.stringWidth(labels.get(i));
            g.drawString(labels.get(i), x + (cellWidth - textWidth) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            x += cellWidth;
        }
        g.dispose();
    }
}
