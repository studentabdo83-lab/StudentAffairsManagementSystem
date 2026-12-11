package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public final class Icons {
    private Icons() {
    }

    public static void paint(Graphics2D target, String name, double x, double y, int size, Color color) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        double scale = size / 24.0;
        g.scale(scale, scale);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if ("grid".equals(name)) {
            g.fill(new RoundRectangle2D.Double(3.2, 3.2, 7.4, 7.4, 2.6, 2.6));
            g.fill(new RoundRectangle2D.Double(13.4, 3.2, 7.4, 7.4, 2.6, 2.6));
            g.fill(new RoundRectangle2D.Double(3.2, 13.4, 7.4, 7.4, 2.6, 2.6));
            g.fill(new RoundRectangle2D.Double(13.4, 13.4, 7.4, 7.4, 2.6, 2.6));
        } else if ("users".equals(name)) {
            g.draw(new Ellipse2D.Double(8.2, 4.4, 7.2, 7.2));
            Path2D p = new Path2D.Double();
            p.moveTo(3.4, 20.4);
            p.curveTo(3.4, 15.9, 6.4, 13.4, 11.8, 13.4);
            p.curveTo(17.2, 13.4, 20.2, 15.9, 20.2, 20.4);
            g.draw(p);
        } else if ("user".equals(name)) {
            g.draw(new Ellipse2D.Double(8.4, 4.2, 7.2, 7.2));
            Path2D p = new Path2D.Double();
            p.moveTo(4.2, 20.2);
            p.curveTo(4.2, 15.6, 7.4, 13.2, 12, 13.2);
            p.curveTo(16.6, 13.2, 19.8, 15.6, 19.8, 20.2);
            g.draw(p);
        } else if ("building".equals(name)) {
            g.draw(new RoundRectangle2D.Double(4.4, 3.6, 15.2, 16.8, 2.4, 2.4));
            g.draw(new Line2D.Double(4.4, 9.4, 19.6, 9.4));
            g.draw(new Line2D.Double(4.4, 14.6, 19.6, 14.6));
            g.draw(new Line2D.Double(9.4, 20.4, 9.4, 14.6));
            g.draw(new Line2D.Double(14.6, 20.4, 14.6, 14.6));
        } else if ("book".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(12, 6.6);
            p.curveTo(9.6, 4.6, 6.6, 4.2, 3.6, 5.2);
            p.lineTo(3.6, 18.4);
            p.curveTo(6.6, 17.4, 9.6, 17.8, 12, 19.8);
            p.curveTo(14.4, 17.8, 17.4, 17.4, 20.4, 18.4);
            p.lineTo(20.4, 5.2);
            p.curveTo(17.4, 4.2, 14.4, 4.6, 12, 6.6);
            p.closePath();
            g.draw(p);
            g.draw(new Line2D.Double(12, 6.6, 12, 19.8));
        } else if ("cap".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(2.4, 9.2);
            p.lineTo(12, 4.6);
            p.lineTo(21.6, 9.2);
            p.lineTo(12, 13.8);
            p.closePath();
            g.draw(p);
            g.draw(new Line2D.Double(6.4, 11.1, 6.4, 15.6));
            Path2D q = new Path2D.Double();
            q.moveTo(6.4, 15.6);
            q.curveTo(8.2, 17.4, 15.8, 17.4, 17.6, 15.6);
            g.draw(q);
            g.draw(new Line2D.Double(21.6, 9.2, 21.6, 14.4));
        } else if ("clipboard".equals(name)) {
            g.draw(new RoundRectangle2D.Double(5.2, 4.6, 13.6, 16.2, 2.6, 2.6));
            g.fill(new RoundRectangle2D.Double(8.8, 2.4, 6.4, 4.2, 1.8, 1.8));
            g.draw(new Line2D.Double(8.6, 11.2, 15.4, 11.2));
            g.draw(new Line2D.Double(8.6, 15.2, 13.4, 15.2));
        } else if ("chart".equals(name)) {
            g.fill(new RoundRectangle2D.Double(3.6, 12.4, 4.2, 8, 1.6, 1.6));
            g.fill(new RoundRectangle2D.Double(9.9, 7.4, 4.2, 13, 1.6, 1.6));
            g.fill(new RoundRectangle2D.Double(16.2, 3.6, 4.2, 16.8, 1.6, 1.6));
        } else if ("calendar".equals(name)) {
            g.draw(new RoundRectangle2D.Double(3.6, 5.4, 16.8, 15, 2.8, 2.8));
            g.draw(new Line2D.Double(3.6, 10.2, 20.4, 10.2));
            g.draw(new Line2D.Double(8.2, 2.8, 8.2, 6.6));
            g.draw(new Line2D.Double(15.8, 2.8, 15.8, 6.6));
            g.fill(new Ellipse2D.Double(7.6, 13.4, 2.2, 2.2));
            g.fill(new Ellipse2D.Double(14.2, 13.4, 2.2, 2.2));
        } else if ("search".equals(name)) {
            g.draw(new Ellipse2D.Double(4.4, 4.4, 12.2, 12.2));
            g.draw(new Line2D.Double(15.4, 15.4, 20.2, 20.2));
        } else if ("minus".equals(name)) {
            g.draw(new Line2D.Double(5, 12, 19, 12));
        } else if ("plus".equals(name)) {
            g.draw(new Line2D.Double(12, 5, 12, 19));
            g.draw(new Line2D.Double(5, 12, 19, 12));
        } else if ("edit".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(16.4, 3.8);
            p.lineTo(20.2, 7.6);
            p.lineTo(8.6, 19.2);
            p.lineTo(3.8, 20.2);
            p.lineTo(4.8, 15.4);
            p.closePath();
            g.draw(p);
        } else if ("trash".equals(name)) {
            g.draw(new Line2D.Double(3.8, 6.6, 20.2, 6.6));
            g.draw(new Line2D.Double(9.2, 6.6, 9.2, 3.8));
            g.draw(new Line2D.Double(14.8, 6.6, 14.8, 3.8));
            g.draw(new RoundRectangle2D.Double(5.6, 6.6, 12.8, 13.6, 2.4, 2.4));
            g.draw(new Line2D.Double(10.2, 10.6, 10.2, 16.6));
            g.draw(new Line2D.Double(13.8, 10.6, 13.8, 16.6));
        } else if ("check".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(4.6, 12.6);
            p.lineTo(9.8, 17.8);
            p.lineTo(19.4, 6.6);
            g.draw(p);
        } else if ("close".equals(name)) {
            g.draw(new Line2D.Double(6, 6, 18, 18));
            g.draw(new Line2D.Double(18, 6, 6, 18));
        } else if ("chevron-down".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(6, 9.4);
            p.lineTo(12, 15.4);
            p.lineTo(18, 9.4);
            g.draw(p);
        } else if ("chevron-right".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(9.4, 5.6);
            p.lineTo(15.6, 12);
            p.lineTo(9.4, 18.4);
            g.draw(p);
        } else if ("arrow-right".equals(name)) {
            g.draw(new Line2D.Double(4.4, 12, 19.4, 12));
            Path2D p = new Path2D.Double();
            p.moveTo(13.4, 6);
            p.lineTo(19.4, 12);
            p.lineTo(13.4, 18);
            g.draw(p);
        } else if ("logout".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(14.6, 3.8);
            p.lineTo(5.6, 3.8);
            p.lineTo(5.6, 20.2);
            p.lineTo(14.6, 20.2);
            g.draw(p);
            g.draw(new Line2D.Double(10.6, 12, 20.6, 12));
            Path2D q = new Path2D.Double();
            q.moveTo(17.2, 8.6);
            q.lineTo(20.6, 12);
            q.lineTo(17.2, 15.4);
            g.draw(q);
        } else if ("lock".equals(name)) {
            g.draw(new RoundRectangle2D.Double(5.4, 10.4, 13.2, 10.2, 2.6, 2.6));
            Path2D p = new Path2D.Double();
            p.moveTo(8.4, 10.4);
            p.lineTo(8.4, 8.2);
            p.curveTo(8.4, 5.2, 15.6, 5.2, 15.6, 8.2);
            p.lineTo(15.6, 10.4);
            g.draw(p);
            g.fill(new Ellipse2D.Double(11.2, 14.4, 1.6, 1.6));
        } else if ("clock".equals(name)) {
            g.draw(new Ellipse2D.Double(3.6, 3.6, 16.8, 16.8));
            g.draw(new Line2D.Double(12, 7.6, 12, 12.4));
            g.draw(new Line2D.Double(12, 12.4, 15.4, 14.2));
        } else if ("bell".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(5.6, 17.2);
            p.lineTo(5.6, 10.6);
            p.curveTo(5.6, 6.8, 8.4, 4.2, 12, 4.2);
            p.curveTo(15.6, 4.2, 18.4, 6.8, 18.4, 10.6);
            p.lineTo(18.4, 17.2);
            p.closePath();
            g.draw(p);
            g.draw(new Line2D.Double(3.8, 17.2, 20.2, 17.2));
            Path2D q = new Path2D.Double();
            q.moveTo(10, 20.2);
            q.curveTo(10.6, 21.4, 13.4, 21.4, 14, 20.2);
            g.draw(q);
        } else if ("info".equals(name)) {
            g.draw(new Ellipse2D.Double(3.6, 3.6, 16.8, 16.8));
            g.fill(new Ellipse2D.Double(11.1, 7.2, 1.8, 1.8));
            g.draw(new Line2D.Double(12, 11, 12, 16.6));
        } else if ("filter".equals(name)) {
            g.draw(new Line2D.Double(3.8, 7, 20.2, 7));
            g.draw(new Line2D.Double(6.6, 12, 17.4, 12));
            g.draw(new Line2D.Double(9.6, 17, 14.4, 17));
        } else if ("star".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(12, 3.4);
            p.lineTo(14.6, 9.2);
            p.lineTo(20.8, 9.9);
            p.lineTo(16.1, 14.1);
            p.lineTo(17.5, 20.2);
            p.lineTo(12, 17.1);
            p.lineTo(6.5, 20.2);
            p.lineTo(7.9, 14.1);
            p.lineTo(3.2, 9.9);
            p.lineTo(9.4, 9.2);
            p.closePath();
            g.draw(p);
        } else if ("pin".equals(name)) {
            Path2D p = new Path2D.Double();
            p.moveTo(12, 21);
            p.curveTo(12, 21, 19, 14.4, 19, 9.4);
            p.curveTo(19, 5.5, 15.9, 3, 12, 3);
            p.curveTo(8.1, 3, 5, 5.5, 5, 9.4);
            p.curveTo(5, 14.4, 12, 21, 12, 21);
            p.closePath();
            g.draw(p);
            g.draw(new Ellipse2D.Double(9.8, 7.2, 4.4, 4.4));
        }
        g.dispose();
    }
}
