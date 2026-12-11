package ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;

public class Select extends JPanel {
    public static class Option {
        private final String label;
        private final Object value;

        public Option(String label, Object value) {
            this.label = label;
            this.value = value;
        }

        public String getLabel() {
            return label;
        }

        public Object getValue() {
            return value;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final List<Option> options = new ArrayList<>();
    private final String placeholder;
    private int index = -1;
    private Runnable onChange;
    private boolean hovered;
    private int height = 42;

    public Select(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setLayout(new BorderLayout());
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

            @Override
            public void mousePressed(MouseEvent e) {
                openPopup();
            }
        });
    }

    public Select height(int height) {
        this.height = height;
        revalidate();
        return this;
    }

    public Select add(String label, Object value) {
        options.add(new Option(label, value));
        if (index < 0) {
            index = 0;
        }
        repaint();
        return this;
    }

    public Select clear() {
        options.clear();
        index = -1;
        repaint();
        return this;
    }

    public Select onChange(Runnable action) {
        this.onChange = action;
        return this;
    }

    public Object value() {
        return index < 0 || index >= options.size() ? null : options.get(index).getValue();
    }

    public String label() {
        return index < 0 || index >= options.size() ? "" : options.get(index).getLabel();
    }

    public void setValue(Object value) {
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).getValue().equals(value)) {
                index = i;
                repaint();
                return;
            }
        }
    }

    public void selectFirst() {
        if (!options.isEmpty()) {
            index = 0;
        }
        repaint();
    }

    private void openPopup() {
        if (options.isEmpty()) {
            return;
        }
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        menu.setBackground(Theme.SURFACE);
        JPanel list = new JPanel();
        list.setLayout(new javax.swing.BoxLayout(list, javax.swing.BoxLayout.Y_AXIS));
        list.setBackground(Theme.SURFACE);
        list.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        for (int i = 0; i < options.size(); i++) {
            final int target = i;
            JMenuItem item = new JMenuItem(options.get(i).getLabel());
            item.setFont(Theme.body(12.5f));
            item.setForeground(i == index ? Theme.VIOLET : Theme.INK);
            item.setBackground(Theme.SURFACE);
            item.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            item.setOpaque(true);
            item.addActionListener(e -> {
                index = target;
                repaint();
                if (onChange != null) {
                    onChange.run();
                }
            });
            list.add(item);
        }
        if (options.size() > 8) {
            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            scroll.setPreferredSize(new Dimension(Math.max(getWidth(), 220), 260));
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            menu.add(scroll);
        } else {
            menu.add(list);
        }
        menu.show(this, 0, getHeight());
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(180, height);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(120, height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        Ui.fillRound(g, Theme.SURFACE, 0, 0, w, h, 11);
        Ui.drawRound(g, hovered ? Theme.MUTED_LIGHT : Theme.LINE, 1f, 0, 0, w, h, 11);
        String text = label().isEmpty() ? placeholder : label();
        g.setFont(Theme.body(12.5f));
        g.setColor(label().isEmpty() ? Theme.MUTED_LIGHT : Theme.INK);
        FontMetrics fm = g.getFontMetrics();
        String shown = Ui.ellipsis(text, Theme.body(12.5f), w - 44, fm);
        g.drawString(shown, 14, (h - fm.getHeight()) / 2 + fm.getAscent());
        Icons.paint(g, "chevron-down", w - 28, (h - 16) / 2.0, 16, Theme.MUTED);
        g.dispose();
    }
}
