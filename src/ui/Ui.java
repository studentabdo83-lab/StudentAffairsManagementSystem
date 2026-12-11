package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dimension;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;

public final class Ui {
    private Ui() {
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    public static void fillRound(Graphics2D g, Color color, double x, double y, double w, double h, double r) {
        g.setColor(color);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, r, r));
    }

    public static void drawRound(Graphics2D g, Color color, float stroke, double x, double y, double w, double h, double r) {
        g.setColor(color);
        g.setStroke(new java.awt.BasicStroke(stroke));
        g.draw(new RoundRectangle2D.Double(x + stroke / 2, y + stroke / 2, w - stroke, h - stroke, r, r));
    }

    public static void fillCircle(Graphics2D g, Color color, double x, double y, double d) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x, y, d, d));
    }

    public static void shadow(Graphics2D g, double x, double y, double w, double h, double r) {
        for (int i = 5; i >= 1; i--) {
            g.setColor(new Color(0x16, 0x16, 0x2E, 3 + i));
            g.fill(new RoundRectangle2D.Double(x - i, y + i * 0.9, w + i * 2, h + i * 2, r + i, r + i));
        }
    }

    public static Color alpha(Color color, float a) {
        int alpha = Math.max(0, Math.min(255, Math.round(a * 255)));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color mix(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static void text(Graphics2D g, String value, Font font, Color color, double x, double baseline) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(value, (float) x, (float) baseline);
    }

    public static void textCentered(Graphics2D g, String value, Font font, Color color, double cx, double baseline) {
        g.setFont(font);
        g.setColor(color);
        int width = g.getFontMetrics().stringWidth(value);
        g.drawString(value, (float) (cx - width / 2.0), (float) baseline);
    }

    public static String ellipsis(String value, Font font, int maxWidth, FontMetrics metrics) {
        if (metrics.stringWidth(value) <= maxWidth) {
            return value;
        }
        String cut = value;
        while (cut.length() > 1 && metrics.stringWidth(cut + "...") > maxWidth) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "...";
    }

    public static List<String> wrap(String value, FontMetrics metrics, int maxWidth) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : value.split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (metrics.stringWidth(candidate) > maxWidth && line.length() > 0) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(candidate);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }

    public static String spaced(String value, int gaps) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            sb.append(c);
            if (i < value.length() - 1 && c != ' ') {
                for (int g = 0; g < gaps; g++) {
                    sb.append(' ');
                }
            }
        }
        return sb.toString();
    }

    public static void styleScroll(JScrollPane pane) {
        JScrollBar bar = pane.getVerticalScrollBar();
        bar.setPreferredSize(new Dimension(10, 0));
        bar.setUnitIncrement(22);
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = Theme.LINE;
                trackColor = Theme.SURFACE;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle thumb) {
                Graphics2D g2 = smooth(g);
                g2.setColor(Theme.LINE);
                g2.fillRoundRect(thumb.x + 2, thumb.y + 2, thumb.width - 4, thumb.height - 4, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle track) {
                g.setColor(Theme.SURFACE);
                g.fillRect(track.x, track.y, track.width, track.height);
            }

            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    public static String initials(String first, String last) {
        String a = first == null || first.isEmpty() ? "" : first.substring(0, 1);
        String b = last == null || last.isEmpty() ? "" : last.substring(0, 1);
        return (a + b).toUpperCase();
    }

    public static Color avatarColor(String seed) {
        Color[] palette = {Theme.VIOLET, Theme.TEAL, Theme.AMBER, Theme.CORAL, new Color(0x3D, 0x5A, 0xD9),
            new Color(0x9B, 0x51, 0xE0), new Color(0x1F, 0x9C, 0x8A), new Color(0xD1, 0x6B, 0x2C)};
        int hash = seed == null ? 0 : Math.abs(seed.hashCode());
        return palette[hash % palette.length];
    }

    public static void avatar(Graphics2D g, double x, double y, int d, java.awt.image.BufferedImage image,
            String initials, Color color) {
        java.awt.Shape old = g.getClip();
        g.clip(new Ellipse2D.Double(x, y, d, d));
        if (image != null) {
            java.awt.image.BufferedImage cover = Images.cover(image, d, d);
            g.drawImage(cover, (int) x, (int) y, null);
        } else {
            g.setColor(mix(color, Color.WHITE, 0.82f));
            g.fill(new Ellipse2D.Double(x, y, d, d));
            g.setFont(Theme.displayBold(Math.max(10f, d * 0.36f)));
            g.setColor(color);
            java.awt.FontMetrics fm = g.getFontMetrics();
            g.drawString(initials, (float) (x + (d - fm.stringWidth(initials)) / 2.0),
                    (float) (y + (d - fm.getHeight()) / 2.0 + fm.getAscent()));
        }
        g.setClip(old);
    }

    public static void clip(Graphics2D g, java.awt.Shape shape) {
        g.clip(shape);
    }
}
