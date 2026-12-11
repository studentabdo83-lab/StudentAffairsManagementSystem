package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JComponent;

public class Avatar extends JComponent {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private final BufferedImage image;
    private final String initials;
    private final Color color;
    private final int size;
    private Color ring;

    public Avatar(String photo, String firstName, String lastName, int size) {
        this.image = Images.load(photo);
        this.initials = Ui.initials(firstName, lastName);
        this.color = Ui.avatarColor(firstName + lastName);
        this.size = size;
        setOpaque(false);
    }

    public Avatar ring(Color color) {
        this.ring = color;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size, size);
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
        int d = Math.min(size, Math.min(getWidth(), getHeight()));
        if (image != null) {
            String key = image.hashCode() + ":" + d;
            BufferedImage scaled = CACHE.get(key);
            if (scaled == null) {
                scaled = Images.cover(image, d, d);
                CACHE.put(key, scaled);
            }
            g.clip(new java.awt.geom.Ellipse2D.Double(0, 0, d, d));
            g.drawImage(scaled, 0, 0, null);
            g.setClip(null);
        } else {
            Ui.fillCircle(g, Ui.mix(color, Color.WHITE, 0.82f), 0, 0, d);
            g.setFont(Theme.displayBold(Math.max(11, (int) (d * 0.36))));
            g.setColor(color);
            FontMetrics fm = g.getFontMetrics();
            int x = (d - fm.stringWidth(initials)) / 2;
            int y = (d - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(initials, x, y);
        }
        if (ring != null) {
            g.setStroke(new BasicStroke(2f));
            g.setColor(ring);
            g.draw(new java.awt.geom.Ellipse2D.Double(1, 1, d - 2, d - 2));
        }
        g.dispose();
    }
}
