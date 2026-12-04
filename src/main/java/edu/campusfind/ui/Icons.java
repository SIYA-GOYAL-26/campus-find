package edu.campusfind.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp vector icons drawn with Java2D on a 24x24 grid. Using drawn shapes instead of
 * emoji/unicode glyphs means they look identical on macOS, Windows and Linux.
 */
final class Icons {
    private Icons() {}

    static void draw(Graphics2D g0, String name, double x, double y, double size, Color color, float stroke) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "pin" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 21.5);
                p.curveTo(12, 21.5, 5, 15, 5, 9.6);
                p.curveTo(5, 5.7, 8.1, 2.6, 12, 2.6);
                p.curveTo(15.9, 2.6, 19, 5.7, 19, 9.6);
                p.curveTo(19, 15, 12, 21.5, 12, 21.5);
                g.draw(p);
                g.draw(new Ellipse2D.Double(9.2, 6.8, 5.6, 5.6));
            }
            case "grid" -> {
                g.draw(new RoundRectangle2D.Double(3.5, 3.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13.5, 3.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(3.5, 13.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13.5, 13.5, 7, 7, 2.5, 2.5));
            }
            case "clock" -> {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(poly(false, 12, 7.2, 12, 12, 15.6, 14));
            }
            case "check" -> {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(poly(false, 7.8, 12.3, 10.7, 15.2, 16.3, 9.3));
            }
            case "tick" -> g.draw(poly(false, 5, 12.5, 10, 17.5, 19, 7));
            case "bolt" -> g.draw(poly(true, 13.2, 2.8, 5.2, 13.4, 11.2, 13.4, 10.2, 21.2, 18.8, 10.2, 12.8, 10.2));
            case "book" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3.8, 5.6);
                p.quadTo(8.2, 3.8, 12, 6.6);
                p.quadTo(15.8, 3.8, 20.2, 5.6);
                p.lineTo(20.2, 18.6);
                p.quadTo(15.8, 16.8, 12, 19.6);
                p.quadTo(8.2, 16.8, 3.8, 18.6);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(12, 6.8, 12, 19.4));
            }
            case "bag" -> {
                g.draw(new RoundRectangle2D.Double(4.5, 8.2, 15, 12.3, 4, 4));
                g.draw(new Arc2D.Double(8.5, 3.4, 7, 7.2, 0, 180, Arc2D.OPEN));
                g.draw(new Line2D.Double(8.5, 7, 8.5, 8.4));
                g.draw(new Line2D.Double(15.5, 7, 15.5, 8.4));
            }
            case "sparkle" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5);
                p.quadTo(12.8, 9.2, 21.5, 12);
                p.quadTo(12.8, 14.8, 12, 21.5);
                p.quadTo(11.2, 14.8, 2.5, 12);
                p.quadTo(11.2, 9.2, 12, 2.5);
                p.closePath();
                g.draw(p);
            }
            case "calendar" -> {
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 4, 4));
                g.draw(new Line2D.Double(3.5, 10.2, 20.5, 10.2));
                g.draw(new Line2D.Double(8, 3, 8, 6.6));
                g.draw(new Line2D.Double(16, 3, 16, 6.6));
            }
            case "moon" -> {
                Area a = new Area(new Ellipse2D.Double(4, 3.5, 16, 16));
                a.subtract(new Area(new Ellipse2D.Double(9.5, 1, 14, 14)));
                g.draw(a);
            }
            case "sun" -> {
                g.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7,
                            12 + Math.cos(a) * 9.6, 12 + Math.sin(a) * 9.6));
                }
            }
            case "plus" -> {
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
            }
            case "search" -> {
                g.draw(new Ellipse2D.Double(3.5, 3.5, 13, 13));
                g.draw(new Line2D.Double(14.6, 14.6, 20.5, 20.5));
            }
            case "arrow" -> {
                g.draw(new Line2D.Double(5, 12, 19, 12));
                g.draw(poly(false, 13, 6, 19, 12, 13, 18));
            }
            case "mail" -> {
                g.draw(new RoundRectangle2D.Double(3, 5.5, 18, 13, 4, 4));
                g.draw(poly(false, 4.2, 7.8, 12, 13.4, 19.8, 7.8));
            }
            case "copy" -> {
                g.draw(new RoundRectangle2D.Double(9, 9, 11.5, 11.5, 3.5, 3.5));
                g.draw(poly(false, 15, 5.8, 15, 5.5, 12, 3.5, 6.5, 3.5, 3.5, 6.5, 3.5, 12, 5.8, 15, 9, 15));
            }
            case "chevron" -> g.draw(poly(false, 6, 9, 12, 15, 18, 9));
            default -> g.draw(new Ellipse2D.Double(4, 4, 16, 16));
        }
        g.dispose();
    }

    /** Four-pointed star used for decoration (filled). */
    static void star(Graphics2D g0, double cx, double cy, double r, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.quadTo(cx + r * 0.12, cy - r * 0.12, cx + r, cy);
        p.quadTo(cx + r * 0.12, cy + r * 0.12, cx, cy + r);
        p.quadTo(cx - r * 0.12, cy + r * 0.12, cx - r, cy);
        p.quadTo(cx - r * 0.12, cy - r * 0.12, cx, cy - r);
        p.closePath();
        g.setColor(color);
        g.fill(p);
        g.dispose();
    }

    private static Path2D poly(boolean close, double... pts) {
        Path2D p = new Path2D.Double();
        p.moveTo(pts[0], pts[1]);
        for (int i = 2; i < pts.length; i += 2) p.lineTo(pts[i], pts[i + 1]);
        if (close) p.closePath();
        return p;
    }

    static String forCategory(String category) {
        return switch (category) {
            case "Electronics" -> "bolt";
            case "Books & notes" -> "book";
            case "Accessories" -> "bag";
            default -> "sparkle";
        };
    }
}
