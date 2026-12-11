package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

public class BarChart extends JComponent {
    private final double[] values;
    private final String[] labels;
    private Color color = Theme.LIME;
    private Color highlight = Theme.VIOLET;

    public BarChart(double[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
        setOpaque(false);
    }

    public BarChart colors(Color color, Color highlight) {
        this.color = color;
        this.highlight = highlight;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(320, 190);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        int baseline = h - 26;
        int top = 24;
        double max = 1;
        for (double v : values) {
            max = Math.max(max, v);
        }
        int count = Math.max(1, values.length);
        int slot = w / count;
        int barWidth = Math.min(46, Math.max(14, slot - 18));
        int bestIndex = 0;
        for (int i = 1; i < values.length; i++) {
            if (values[i] > values[bestIndex]) {
                bestIndex = i;
            }
        }
        for (int i = 0; i < values.length; i++) {
            int cx = i * slot + slot / 2;
            int barHeight = (int) Math.round((values[i] / max) * (baseline - top));
            int x = cx - barWidth / 2;
            Ui.fillRound(g, Theme.LINE_SOFT, x, top, barWidth, baseline - top, 10);
            Color fill = i == bestIndex ? highlight : color;
            g.setColor(fill);
            if (barHeight > 0) {
                g.fill(new RoundRectangle2D.Double(x, baseline - barHeight, barWidth, Math.max(6, barHeight), 10, 10));
            }
            g.setFont(Theme.displayBold(12));
            g.setColor(Theme.INK);
            String value = String.valueOf((int) Math.round(values[i]));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(value, cx - fm.stringWidth(value) / 2, baseline - barHeight - 8);
            g.setFont(Theme.mono(9));
            g.setColor(Theme.MUTED);
            String label = labels[i];
            FontMetrics lm = g.getFontMetrics();
            g.drawString(label, cx - lm.stringWidth(label) / 2, h - 6);
        }
        g.setColor(Theme.LINE);
        g.drawLine(0, baseline + 1, w, baseline + 1);
        g.dispose();
    }
}
