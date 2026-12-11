package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public final class Tables {
    private Tables() {
    }

    public static void style(JTable table) {
        table.setRowHeight(58);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Theme.SURFACE);
        table.setSelectionBackground(Theme.TINT_VIOLET);
        table.setSelectionForeground(Theme.INK);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new Header());
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);
        header.setBackground(Theme.SURFACE);
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setViewportBorder(null);
        pane.getViewport().setBackground(Theme.SURFACE);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setOpaque(false);
        Ui.styleScroll(pane);
        return pane;
    }

    public static class Header extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = Ui.smooth(graphics);
                    g.setColor(Theme.SURFACE);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(Theme.LINE);
                    g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                    g.setFont(Theme.mono(9.5f));
                    g.setColor(Theme.MUTED);
                    String text = String.valueOf(value).toUpperCase();
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(Ui.spaced(text, 1), 14, (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - 1);
                    g.dispose();
                }
            };
            panel.setOpaque(false);
            return panel;
        }
    }

    public abstract static class Cell extends JPanel implements TableCellRenderer {
        protected boolean selected;

        protected Cell() {
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            selected = isSelected;
            setBackground(isSelected ? Theme.TINT_VIOLET : Theme.SURFACE);
            configure(value, row);
            return this;
        }

        protected abstract void configure(Object value, int row);

        protected abstract void paintContent(Graphics2D g, int width, int height);

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            g.setColor(selected ? Theme.TINT_VIOLET : Theme.SURFACE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Theme.LINE_SOFT);
            g.drawLine(14, getHeight() - 1, getWidth() - 14, getHeight() - 1);
            paintContent(g, getWidth(), getHeight());
            g.dispose();
        }
    }

    public static class Text extends Cell {
        private String text = "";
        private String sub;
        private Color color = Theme.INK;
        private boolean bold;
        private boolean mono;

        @Override
        protected void configure(Object value, int row) {
            text = value == null ? "" : String.valueOf(value);
        }

        public Text color(Color color) {
            this.color = color;
            return this;
        }

        public Text bold(boolean bold) {
            this.bold = bold;
            return this;
        }

        public Text mono(boolean mono) {
            this.mono = mono;
            return this;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            g.setFont(mono ? Theme.mono(11.5f) : Theme.body(bold ? 12.5f : 12f).deriveFont(bold ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
            g.setColor(color);
            FontMetrics fm = g.getFontMetrics();
            int y = sub == null ? (height - fm.getHeight()) / 2 + fm.getAscent() : height / 2 - 2;
            g.drawString(Ui.ellipsis(text, g.getFont(), width - 28, fm), 14, y);
            if (sub != null) {
                g.setFont(Theme.body(11));
                g.setColor(Theme.MUTED);
                g.drawString(Ui.ellipsis(sub, Theme.body(11), width - 28, g.getFontMetrics()), 14, height / 2 + 15);
            }
        }
    }
}
