package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import ui.Theme;
import ui.Ui;

public final class Chrome {
    private Chrome() {
    }

    public static JPanel header(String eyebrow, String title, String subtitle, JComponent... actions) {
        JPanel panel = new JPanel(new BorderLayout(20, 0));
        panel.setOpaque(false);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel top = new JLabel(Ui.spaced(eyebrow.toUpperCase(), 1));
        top.setFont(Theme.mono(9.5f));
        top.setForeground(Theme.VIOLET);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.displayBold(29));
        heading.setForeground(Theme.INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        JLabel sub = new JLabel(subtitle);
        sub.setFont(Theme.body(12.5f));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        left.add(top);
        left.add(heading);
        left.add(sub);
        panel.add(left, BorderLayout.WEST);
        if (actions.length > 0) {
            JPanel right = new JPanel();
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
            right.add(Box.createHorizontalGlue());
            for (int i = 0; i < actions.length; i++) {
                if (i > 0) {
                    right.add(Box.createHorizontalStrut(10));
                }
                right.add(actions[i]);
            }
            panel.add(right, BorderLayout.EAST);
        }
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 22, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    public static JPanel section(String title, String subtitle, JComponent... right) {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.displayBold(16));
        heading.setForeground(Theme.INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(heading);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel sub = new JLabel(subtitle);
            sub.setFont(Theme.body(11.5f));
            sub.setForeground(Theme.MUTED);
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            sub.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
            left.add(sub);
        }
        panel.add(left, BorderLayout.WEST);
        if (right.length > 0) {
            JPanel actions = new JPanel();
            actions.setOpaque(false);
            actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
            for (int i = 0; i < right.length; i++) {
                if (i > 0) {
                    actions.add(Box.createHorizontalStrut(8));
                }
                actions.add(right[i]);
            }
            panel.add(actions, BorderLayout.EAST);
        }
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        return panel;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel caption(String text) {
        JLabel label = label(text, Theme.mono(9.5f), Theme.MUTED);
        return label;
    }

    public static JPanel row(JComponent... items) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                panel.add(Box.createHorizontalStrut(12));
            }
            panel.add(items[i]);
        }
        return panel;
    }

    public static JPanel rowGlue(JComponent... items) {
        JPanel panel = row(items);
        panel.add(Box.createHorizontalGlue());
        return panel;
    }

    public static JPanel column(JComponent... items) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                panel.add(Box.createVerticalStrut(10));
            }
            items[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(items[i]);
        }
        return panel;
    }

    public static JComponent gap(int width, int height) {
        return (JComponent) Box.createRigidArea(new Dimension(width, height));
    }

    public static JPanel grid(int columns, int hgap, int vgap, JComponent... items) {
        JPanel panel = new JPanel(new java.awt.GridLayout(0, columns, hgap, vgap));
        panel.setOpaque(false);
        for (JComponent item : items) {
            panel.add(item);
        }
        return panel;
    }

    public static JPanel split(double leftWeight, double rightWeight, JComponent left, JComponent right) {
        JPanel panel = new JPanel(new java.awt.GridBagLayout());
        panel.setOpaque(false);
        java.awt.GridBagConstraints lc = new java.awt.GridBagConstraints();
        lc.gridx = 0;
        lc.gridy = 0;
        lc.weightx = leftWeight;
        lc.weighty = 1;
        lc.fill = java.awt.GridBagConstraints.BOTH;
        lc.insets = new java.awt.Insets(0, 0, 0, 14);
        panel.add(left, lc);
        java.awt.GridBagConstraints rc = new java.awt.GridBagConstraints();
        rc.gridx = 1;
        rc.gridy = 0;
        rc.weightx = rightWeight;
        rc.weighty = 1;
        rc.fill = java.awt.GridBagConstraints.BOTH;
        panel.add(right, rc);
        return panel;
    }

    public static class Divider extends JComponent {
        private final Color color;

        public Divider(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(1, 22));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            g.setColor(color);
            g.fillRect(getWidth() / 2, 0, 1, getHeight());
            g.dispose();
        }
    }

    public static class Dot extends JComponent {
        private final Color color;
        private final int size;

        public Dot(Color color, int size) {
            this.color = color;
            this.size = size;
            setPreferredSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            Ui.fillCircle(g, color, 0, (getHeight() - size) / 2.0, size);
            g.dispose();
        }
    }
}
