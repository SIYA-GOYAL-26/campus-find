package edu.campusfind.ui;

import edu.campusfind.model.FoundItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Custom-painted widgets: everything here draws itself so the look is identical on every OS. */
final class Ui {
    private Ui() {}

    // ------------------------------------------------------------------ helpers

    static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Soft layered drop shadow around a rounded rectangle. */
    static void shadow(Graphics2D g, Theme t, int x, int y, int w, int h, int r, int spread, int strength) {
        for (int i = spread; i >= 1; i--) {
            float f = 1f - (float) i / (spread + 1);
            int a = Math.max(1, Math.round(strength / (float) spread * f));
            g.setColor(Theme.alpha(t.shadow, a));
            g.fillRoundRect(x - i, y - i, w + 2 * i, h + 2 * i, r + 2 * i, r + 2 * i);
        }
    }

    static String fit(String s, FontMetrics fm, int max) {
        if (fm.stringWidth(s) <= max) return s;
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n).stripTrailing() + "…") > max) n--;
        return s.substring(0, n).stripTrailing() + "…";
    }

    static List<String> wrap(String s, FontMetrics fm, int max, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : s.trim().split("\\s+")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(test) <= max || cur.length() == 0) {
                cur.setLength(0);
                cur.append(test);
            } else {
                lines.add(cur.toString());
                cur.setLength(0);
                cur.append(word);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        if (lines.size() > maxLines) {
            List<String> cut = new ArrayList<>(lines.subList(0, maxLines));
            cut.set(maxLines - 1, fit(cut.get(maxLines - 1) + "…", fm, max));
            return cut;
        }
        return lines;
    }

    static String relative(LocalDate d) {
        long n = ChronoUnit.DAYS.between(d, LocalDate.now());
        if (n <= 0) return "Today";
        if (n == 1) return "Yesterday";
        if (n < 7) return n + " days ago";
        return d.format(DateTimeFormatter.ofPattern("MMM d"));
    }

    static Color categoryColor(String category) {
        return switch (category) {
            case "Electronics" -> new Color(59, 130, 246);
            case "Books & notes" -> new Color(16, 185, 129);
            case "Accessories" -> new Color(249, 115, 22);
            default -> new Color(217, 70, 239);
        };
    }

    static Color categoryColor2(String category) {
        return switch (category) {
            case "Electronics" -> new Color(99, 102, 241);
            case "Books & notes" -> new Color(6, 148, 162);
            case "Accessories" -> new Color(244, 63, 94);
            default -> new Color(139, 92, 246);
        };
    }

    /** Eases a 0..1 value towards a target; used for smooth hover effects. */
    static final class Hover {
        private float value, target;
        private final Timer timer;

        Hover(JComponent c) {
            timer = new Timer(15, e -> {
                float d = target - value;
                if (Math.abs(d) < 0.04f) {
                    value = target;
                    ((Timer) e.getSource()).stop();
                } else {
                    value += d * 0.32f;
                }
                c.repaint();
            });
        }

        void to(boolean on) {
            target = on ? 1f : 0f;
            timer.start();
        }

        float get() {
            return value;
        }
    }

    // ------------------------------------------------------------------ containers

    /** Scrollable column that always matches the viewport width (so nothing scrolls sideways). */
    static final class ScrollColumn extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(100, r.height - 80); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Responsive grid: picks 1-4 columns from the available width. */
    static final class WrapLayout implements LayoutManager {
        private final int minCell;
        private int lastHeight = -1;

        WrapLayout(int minCell) {
            this.minCell = minCell;
        }

        private int cols(int w) {
            return Math.max(1, Math.min(4, w / minCell));
        }

        private int heightFor(Container c, int w) {
            int n = c.getComponentCount();
            if (n == 0) return 0;
            int rows = (n + cols(w) - 1) / cols(w);
            return rows * c.getComponent(0).getPreferredSize().height;
        }

        private int widthOf(Container c) {
            int w = c.getWidth();
            if (w <= 0 && c.getParent() != null) w = c.getParent().getWidth();
            return w <= 0 ? 900 : w;
        }

        @Override public void addLayoutComponent(String n, Component c) {}
        @Override public void removeLayoutComponent(Component c) {}
        @Override public Dimension preferredLayoutSize(Container c) {
            int w = widthOf(c);
            return new Dimension(w, heightFor(c, w));
        }
        @Override public Dimension minimumLayoutSize(Container c) { return new Dimension(minCell, 0); }

        @Override public void layoutContainer(Container c) {
            int w = c.getWidth(), n = c.getComponentCount();
            if (n == 0 || w <= 0) return;
            int cols = cols(w), cellH = c.getComponent(0).getPreferredSize().height;
            for (int i = 0; i < n; i++) {
                int col = i % cols, row = i / cols;
                int x0 = Math.round((float) w * col / cols), x1 = Math.round((float) w * (col + 1) / cols);
                c.getComponent(i).setBounds(x0, row * cellH, x1 - x0, cellH);
            }
            int need = heightFor(c, w);
            if (need != lastHeight) {
                lastHeight = need;
                SwingUtilities.invokeLater(c::revalidate);
            }
        }
    }

    /** Translucent rounded box. */
    static final class Round extends JPanel {
        private final Color fill, line;
        private final int radius;

        Round(Color fill, Color line, int radius) {
            this.fill = fill;
            this.line = line;
            this.radius = radius;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (line != null) {
                g.setColor(line);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g.dispose();
        }
    }

    static final class SidebarPanel extends JPanel {
        private final Theme t;

        SidebarPanel(Theme t) {
            this.t = t;
            setOpaque(true);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, t.sidebarTop, 0, h, t.sidebarBottom));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Float(0, h), 330f, new float[]{0f, 1f},
                    new Color[]{Theme.alpha(t.accent2, 90), Theme.alpha(t.accent2, 0)}));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Float(w, 0), 220f, new float[]{0f, 1f},
                    new Color[]{Theme.alpha(Theme.SAFFRON_B, 46), Theme.alpha(Theme.SAFFRON_B, 0)}));
            g.fillRect(0, 0, w, h);
            g.dispose();
        }
    }

    static final class Logo extends JComponent {
        Logo() {
            setPreferredSize(new Dimension(44, 44));
            setMinimumSize(new Dimension(44, 44));
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            g.setColor(new Color(255, 140, 50, 70));
            g.fillRoundRect(2, 5, 40, 38, 16, 16);
            g.setPaint(new GradientPaint(0, 0, Theme.SAFFRON_A, 44, 44, new Color(244, 63, 94)));
            g.fillRoundRect(0, 0, 42, 40, 15, 15);
            Icons.draw(g, "pin", 9, 8, 24, Color.WHITE, 2.1f);
            g.dispose();
        }
    }

    /** Big gradient banner (also used as the header band of dialogs). */
    static final class HeroPanel extends JPanel {
        private final Theme t;
        private final int radius;
        private final boolean illustration;

        HeroPanel(Theme t, int radius, boolean illustration) {
            this.t = t;
            this.radius = radius;
            this.illustration = illustration;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w, h, radius, radius);
            g.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(w, h),
                    new float[]{0f, 0.55f, 1f}, new Color[]{t.heroA, t.heroB, t.heroC}));
            g.fill(shape);
            Graphics2D c = (Graphics2D) g.create();
            c.clip(shape);
            c.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.86f, h * 0.1f), Math.max(h, 220) * 1.15f,
                    new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255, 70), new Color(255, 255, 255, 0)}));
            c.fillRect(0, 0, w, h);
            c.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.05f, h), h * 1.0f,
                    new float[]{0f, 1f}, new Color[]{new Color(255, 170, 70, 70), new Color(255, 170, 70, 0)}));
            c.fillRect(0, 0, w, h);
            if (illustration && w > 560) paintIllustration(c, w, h);
            c.dispose();
            g.dispose();
        }

        private void paintIllustration(Graphics2D g, int w, int h) {
            double cx = w - 128, cy = 98;
            // dot grid
            g.setColor(new Color(255, 255, 255, 38));
            for (int x = w - 250; x < w - 20; x += 16)
                for (int y = h - 86; y < h - 14; y += 16) g.fillOval(x, y, 3, 3);
            // rings
            g.setStroke(new BasicStroke(1.4f));
            g.setColor(new Color(255, 255, 255, 40));
            g.draw(new Ellipse2D.Double(cx - 92, cy - 92, 184, 184));
            g.setColor(new Color(255, 255, 255, 26));
            g.draw(new Ellipse2D.Double(cx - 124, cy - 124, 248, 248));
            // glass card
            AffineTransform old = g.getTransform();
            g.rotate(Math.toRadians(-7), cx, cy);
            int cw = 176, ch = 112, x = (int) cx - cw / 2, y = (int) cy - ch / 2;
            g.setColor(new Color(0, 0, 0, 28));
            g.fillRoundRect(x + 2, y + 10, cw, ch, 26, 26);
            g.setColor(new Color(255, 255, 255, 52));
            g.fillRoundRect(x, y, cw, ch, 26, 26);
            g.setStroke(new BasicStroke(1.3f));
            g.setColor(new Color(255, 255, 255, 110));
            g.drawRoundRect(x, y, cw, ch, 26, 26);
            g.setPaint(new GradientPaint(x, y, Theme.SAFFRON_A, x + 44, y + 44, Theme.SAFFRON_B));
            g.fillRoundRect(x + 16, y + 16, 44, 44, 15, 15);
            Icons.draw(g, "pin", x + 27, y + 27, 22, Color.WHITE, 2.1f);
            g.setColor(new Color(255, 255, 255, 225));
            g.fillRoundRect(x + 72, y + 20, 80, 9, 9, 9);
            g.setColor(new Color(255, 255, 255, 120));
            g.fillRoundRect(x + 72, y + 38, 54, 9, 9, 9);
            g.setColor(new Color(255, 255, 255, 80));
            g.fillRoundRect(x + 16, y + 76, 92, 20, 20, 20);
            g.setColor(new Color(255, 255, 255, 190));
            g.fillRoundRect(x + 24, y + 83, 40, 6, 6, 6);
            // success badge
            g.setColor(new Color(255, 255, 255, 235));
            g.fillOval(x + cw - 44, y + ch - 30, 46, 46);
            g.setColor(Theme.MINT);
            g.fillOval(x + cw - 40, y + ch - 26, 38, 38);
            Icons.draw(g, "tick", x + cw - 31, y + ch - 17, 20, Color.WHITE, 2.8f);
            g.setTransform(old);
            // sparkles
            Icons.star(g, cx - 104, cy - 62, 9, new Color(255, 255, 255, 230));
            Icons.star(g, cx + 96, cy - 74, 6, new Color(255, 255, 255, 200));
            Icons.star(g, cx + 84, cy + 78, 8, Theme.SAFFRON_A);
        }
    }

    /** Small translucent pill label used in the hero. */
    static final class Tag extends JComponent {
        private final String text;

        Tag(String text) {
            this.text = text;
            setFont(Theme.font(Font.BOLD, 11f));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override public Dimension getPreferredSize() {
            return new Dimension(getFontMetrics(getFont()).stringWidth(text) + 44, 28);
        }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            g.setColor(new Color(255, 255, 255, 40));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g.setPaint(new GradientPaint(0, 0, Theme.SAFFRON_A, 0, 8, Theme.SAFFRON_B));
            g.fillOval(13, getHeight() / 2 - 4, 8, 8);
            g.setColor(Color.WHITE);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, 30, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ buttons

    static final class PillButton extends JButton {
        enum Kind {PRIMARY, OUTLINE, LIGHT, SAFFRON, GHOST}

        private final Theme t;
        private final Kind kind;
        private final String icon;
        private final Hover hover = new Hover(this);

        PillButton(Theme t, String text, String icon, Kind kind) {
            super(text);
            this.t = t;
            this.kind = kind;
            this.icon = icon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(Theme.font(Font.BOLD, 14f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.to(true); }
                @Override public void mouseExited(MouseEvent e) { hover.to(false); }
            });
        }

        @Override public Dimension getPreferredSize() {
            int w = getFontMetrics(getFont()).stringWidth(getText()) + 46 + (icon != null ? 26 : 0);
            return new Dimension(w, 46);
        }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight() - 4;
            float hv = hover.get();
            Color txt;
            switch (kind) {
                case PRIMARY -> {
                    g.setColor(Theme.alpha(t.accent, (int) (46 + 50 * hv)));
                    g.fillRoundRect(3, 4, w - 6, h, h, h);
                    g.setPaint(new GradientPaint(0, 0, Theme.mix(t.accent, Color.WHITE, .12f * hv),
                            w, 0, Theme.mix(t.accent2, Color.WHITE, .12f * hv)));
                    g.fillRoundRect(0, 0, w, h, h, h);
                    txt = Color.WHITE;
                }
                case SAFFRON -> {
                    g.setColor(new Color(255, 120, 40, (int) (60 + 60 * hv)));
                    g.fillRoundRect(3, 4, w - 6, h, h, h);
                    g.setPaint(new GradientPaint(0, 0, Theme.mix(Theme.SAFFRON_A, Color.WHITE, .18f * hv),
                            w, 0, Theme.mix(Theme.SAFFRON_B, Color.WHITE, .12f * hv)));
                    g.fillRoundRect(0, 0, w, h, h, h);
                    txt = new Color(60, 28, 0);
                }
                case LIGHT -> {
                    g.setColor(new Color(0, 0, 0, 30));
                    g.fillRoundRect(2, 4, w - 4, h, h, h);
                    g.setColor(Theme.mix(Color.WHITE, new Color(236, 234, 255), hv));
                    g.fillRoundRect(0, 0, w, h, h, h);
                    txt = new Color(79, 70, 229);
                }
                case OUTLINE -> {
                    g.setColor(Theme.alpha(t.accent, (int) (30 * hv)));
                    g.fillRoundRect(0, 0, w, h, h, h);
                    g.setStroke(new BasicStroke(1.6f));
                    g.setColor(Theme.mix(t.fieldBorder, t.accent, .45f + .55f * hv));
                    g.drawRoundRect(1, 1, w - 3, h - 2, h, h);
                    txt = t.accentText;
                }
                default -> {
                    g.setColor(Theme.alpha(t.ink, (int) (18 * hv)));
                    g.fillRoundRect(0, 0, w, h, h, h);
                    txt = t.body;
                }
            }
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int iconW = icon != null ? 18 : 0, gap = icon != null ? 8 : 0;
            int total = iconW + gap + fm.stringWidth(getText());
            int x = (w - total) / 2;
            if (icon != null) {
                Icons.draw(g, icon, x, (h - 18) / 2.0, 18, txt, 2.2f);
                x += iconW + gap;
            }
            g.setColor(txt);
            g.drawString(getText(), x, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    static final class NavItem extends JButton {
        private final Theme t;
        private final String icon, label;
        private int count;
        private boolean selected;
        private final Hover hover = new Hover(this);

        NavItem(Theme t, String icon, String label) {
            this.t = t;
            this.icon = icon;
            this.label = label;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(Theme.font(Font.BOLD, 14f));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.to(true); }
                @Override public void mouseExited(MouseEvent e) { hover.to(false); }
            });
        }

        void setCount(int c) { count = c; repaint(); }
        void setActive(boolean s) { selected = s; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(216, 48); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 48); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight() - 2;
            float hv = hover.get();
            Color fg;
            if (selected) {
                g.setColor(Theme.alpha(t.accent, 70));
                g.fillRoundRect(3, 5, w - 6, h - 2, 16, 16);
                g.setPaint(new GradientPaint(0, 0, t.accent, w, 0, t.accent2));
                g.fillRoundRect(0, 0, w, h, 16, 16);
                fg = Color.WHITE;
            } else {
                g.setColor(new Color(255, 255, 255, (int) (22 * hv)));
                g.fillRoundRect(0, 0, w, h, 16, 16);
                fg = Theme.mix(new Color(176, 184, 224), Color.WHITE, hv);
            }
            Icons.draw(g, icon, 16, (h - 20) / 2.0, 20, fg, 2f);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(fg);
            int cw = Math.max(26, g.getFontMetrics(Theme.font(Font.BOLD, 12f)).stringWidth(String.valueOf(count)) + 16);
            g.drawString(fit(label, fm, w - 48 - cw - 22), 48, (h - fm.getHeight()) / 2 + fm.getAscent());
            String c = String.valueOf(count);
            g.setFont(Theme.font(Font.BOLD, 12f));
            fm = g.getFontMetrics();
            int pw = Math.max(26, fm.stringWidth(c) + 16);
            g.setColor(selected ? new Color(255, 255, 255, 56) : new Color(255, 255, 255, 24));
            g.fillRoundRect(w - pw - 12, (h - 22) / 2, pw, 22, 22, 22);
            g.setColor(fg);
            g.drawString(c, w - pw - 12 + (pw - fm.stringWidth(c)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    static final class ThemeSwitch extends JButton {
        private final Theme t;
        private final Hover hover = new Hover(this);

        ThemeSwitch(Theme t) {
            this.t = t;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(t.dark ? "Switch to light mode" : "Switch to dark mode");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.to(true); }
                @Override public void mouseExited(MouseEvent e) { hover.to(false); }
            });
        }

        @Override public Dimension getPreferredSize() { return new Dimension(216, 52); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 52); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight() - 2;
            g.setColor(new Color(255, 255, 255, (int) (22 + 14 * hover.get())));
            g.fillRoundRect(0, 0, w, h, 18, 18);
            Color fg = new Color(222, 227, 247);
            Icons.draw(g, t.dark ? "sun" : "moon", 16, (h - 20) / 2.0, 20, fg, 2f);
            g.setFont(Theme.font(Font.BOLD, 14f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(fg);
            g.drawString(t.dark ? "Light mode" : "Dark mode", 48, (h - fm.getHeight()) / 2 + fm.getAscent());
            // switch
            int sw = 40, sh = 22, sx = w - sw - 14, sy = (h - sh) / 2;
            if (t.dark) g.setPaint(new GradientPaint(sx, 0, Theme.SAFFRON_A, sx + sw, 0, Theme.SAFFRON_B));
            else g.setColor(new Color(255, 255, 255, 56));
            g.fillRoundRect(sx, sy, sw, sh, sh, sh);
            g.setColor(Color.WHITE);
            g.fillOval(t.dark ? sx + sw - sh + 3 : sx + 3, sy + 3, sh - 6, sh - 6);
            g.dispose();
        }
    }

    static final class Chip extends JButton {
        private final Theme t;
        private boolean selected;
        private final Hover hover = new Hover(this);

        Chip(Theme t, String text) {
            super(text);
            this.t = t;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(Theme.font(Font.BOLD, 13f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.to(true); }
                @Override public void mouseExited(MouseEvent e) { hover.to(false); }
            });
        }

        void setActive(boolean s) { selected = s; repaint(); }

        @Override public Dimension getPreferredSize() {
            return new Dimension(getFontMetrics(getFont()).stringWidth(getText()) + 34, 40);
        }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight() - 4;
            float hv = hover.get();
            Color txt;
            if (selected) {
                g.setColor(Theme.alpha(t.accent, 50));
                g.fillRoundRect(2, 3, w - 4, h, h, h);
                g.setPaint(new GradientPaint(0, 0, t.accent, w, 0, t.accent2));
                g.fillRoundRect(0, 0, w, h, h, h);
                txt = Color.WHITE;
            } else {
                g.setColor(t.surface);
                g.fillRoundRect(0, 0, w, h, h, h);
                g.setStroke(new BasicStroke(1.2f));
                g.setColor(Theme.mix(t.border, t.accent, .7f * hv));
                g.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                txt = Theme.mix(t.body, t.accentText, hv);
            }
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(txt);
            g.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ inputs

    static final class InputField extends JTextField {
        private final Theme t;
        private final String placeholder, icon;
        private final Color ring;
        private boolean focused;

        InputField(Theme t, String placeholder, String icon, Color ring) {
            this.t = t;
            this.placeholder = placeholder;
            this.icon = icon;
            this.ring = ring;
            setOpaque(false);
            setBorder(new EmptyBorder(0, icon != null ? 46 : 16, 0, 16));
            setFont(Theme.font(Font.PLAIN, 15f));
            setForeground(t.ink);
            setCaretColor(t.accentText);
            setSelectionColor(Theme.alpha(t.accent, 90));
            setSelectedTextColor(t.ink);
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, 48);
        }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 48); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight();
            int arc = icon != null ? h : 16;
            g.setColor(Theme.alpha(Color.BLACK, t.dark ? 40 : 18));
            g.fillRoundRect(1, 3, w - 3, h - 4, arc, arc);
            g.setColor(t.field);
            g.fillRoundRect(0, 0, w - 1, h - 3, arc, arc);
            g.setStroke(new BasicStroke(focused ? 2.2f : 1.2f));
            g.setColor(focused ? ring : t.fieldBorder);
            g.drawRoundRect(1, 1, w - 3, h - 5, arc, arc);
            if (icon != null) Icons.draw(g, icon, 17, (h - 3 - 20) / 2.0, 20, focused ? t.accentText : t.muted, 2f);
            g.dispose();
            super.paintComponent(g0);
            if (getText().isEmpty()) {
                Graphics2D p = aa(g0);
                p.setFont(getFont());
                p.setColor(t.muted);
                FontMetrics fm = p.getFontMetrics();
                p.drawString(placeholder, getInsets().left, (h - 3 - fm.getHeight()) / 2 + fm.getAscent());
                p.dispose();
            }
        }
    }

    /** Multi-line text input with the same rounded look. */
    static final class AreaBox extends JPanel {
        final JTextArea area = new JTextArea();
        private final Theme t;
        private boolean focused;

        AreaBox(Theme t, int rows) {
            this.t = t;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(3, 3, 6, 3));
            area.setOpaque(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setRows(rows);
            area.setFont(Theme.font(Font.PLAIN, 15f));
            area.setForeground(t.ink);
            area.setCaretColor(t.accentText);
            area.setSelectionColor(Theme.alpha(t.accent, 90));
            area.setBorder(new EmptyBorder(10, 13, 10, 13));
            area.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
            JScrollPane sp = new JScrollPane(area, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            sp.setBorder(null);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            sp.getVerticalScrollBar().setUI(new ThinScrollBarUI(t));
            sp.getVerticalScrollBar().setOpaque(false);
            add(sp);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight() - 3;
            g.setColor(t.field);
            g.fillRoundRect(0, 0, w - 1, h, 16, 16);
            g.setStroke(new BasicStroke(focused ? 2.2f : 1.2f));
            g.setColor(focused ? t.accent : t.fieldBorder);
            g.drawRoundRect(1, 1, w - 3, h - 2, 16, 16);
            g.dispose();
        }
    }

    /** Editable drop-down (used for the campus location). */
    static final class ComboField extends JPanel {
        final JComboBox<String> combo = new JComboBox<>();
        private final Theme t;
        private boolean focused;

        ComboField(Theme t, List<String> options) {
            this.t = t;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(0, 8, 3, 6));
            for (String s : options) combo.addItem(s);
            combo.setUI(new BasicComboBoxUI() {
                @Override protected JButton createArrowButton() {
                    JButton b = new JButton() {
                        @Override protected void paintComponent(Graphics g) {
                            Graphics2D g2 = aa(g);
                            Icons.draw(g2, "chevron", (getWidth() - 16) / 2.0, (getHeight() - 16) / 2.0, 16, t.muted, 2.4f);
                            g2.dispose();
                        }
                    };
                    b.setBorder(null);
                    b.setContentAreaFilled(false);
                    b.setFocusPainted(false);
                    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    return b;
                }
                @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {}
                @Override protected ComboPopup createPopup() {
                    BasicComboPopup p = new BasicComboPopup(comboBox);
                    p.setBorder(BorderFactory.createLineBorder(t.border));
                    p.getList().setBackground(t.surface);
                    return p;
                }
            });
            combo.setEditable(true);
            combo.setOpaque(false);
            combo.setBorder(null);
            combo.setFont(Theme.font(Font.PLAIN, 15f));
            combo.setMaximumRowCount(8);
            JTextField ed = (JTextField) combo.getEditor().getEditorComponent();
            ed.setOpaque(false);
            ed.setBorder(new EmptyBorder(0, 6, 0, 4));
            ed.setFont(Theme.font(Font.PLAIN, 15f));
            ed.setForeground(t.ink);
            ed.setCaretColor(t.accentText);
            ed.setSelectionColor(Theme.alpha(t.accent, 90));
            ed.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; ComboField.this.repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; ComboField.this.repaint(); }
            });
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                         boolean sel, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, sel, false);
                    setBorder(new EmptyBorder(9, 14, 9, 14));
                    setFont(Theme.font(Font.PLAIN, 14f));
                    setBackground(sel ? Theme.alpha(t.accent, t.dark ? 80 : 36) : t.surface);
                    setForeground(t.ink);
                    setOpaque(true);
                    return this;
                }
            });
            add(combo);
        }

        String text() {
            Object o = combo.getEditor().getItem();
            return o == null ? "" : o.toString().trim();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(super.getPreferredSize().width, 48); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int w = getWidth(), h = getHeight();
            g.setColor(Theme.alpha(Color.BLACK, t.dark ? 40 : 18));
            g.fillRoundRect(1, 3, w - 3, h - 4, 16, 16);
            g.setColor(t.field);
            g.fillRoundRect(0, 0, w - 1, h - 3, 16, 16);
            g.setStroke(new BasicStroke(focused ? 2.2f : 1.2f));
            g.setColor(focused ? t.accent : t.fieldBorder);
            g.drawRoundRect(1, 1, w - 3, h - 5, 16, 16);
            g.dispose();
        }
    }

    static final class ThinScrollBarUI extends BasicScrollBarUI {
        private final Theme t;

        ThinScrollBarUI(Theme t) { this.t = t; }

        private JButton zero() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }

        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}
        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(14, 48); }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = aa(g);
            g2.setColor(Theme.alpha(t.muted, isDragging ? 170 : 95));
            g2.fillRoundRect(r.x + (r.width - 8) / 2, r.y + 2, 8, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ cards

    static final class StatCard extends JPanel {
        private final Theme t;
        private final String label, note, icon;
        private final Color accent;
        private float shown;
        private int target = -1;
        private Timer anim;

        StatCard(Theme t, String label, String note, String icon, Color accent) {
            this.t = t;
            this.label = label;
            this.note = note;
            this.icon = icon;
            this.accent = accent;
            setOpaque(false);
            setPreferredSize(new Dimension(200, 118));
        }

        void setValue(int v) {
            if (v == target) return;
            target = v;
            if (anim == null) {
                anim = new Timer(16, e -> {
                    float d = target - shown;
                    if (Math.abs(d) < 0.5f) {
                        shown = target;
                        anim.stop();
                    } else {
                        shown += d * 0.2f;
                    }
                    repaint();
                });
            }
            anim.start();
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            int x = 6, y = 2, w = getWidth() - 12, h = getHeight() - 12;
            shadow(g, t, x, y + 2, w, h, 22, 6, t.dark ? 34 : 18);
            g.setColor(t.surface);
            g.fillRoundRect(x, y, w, h, 22, 22);
            g.setStroke(new BasicStroke(1.2f));
            g.setColor(t.border);
            g.drawRoundRect(x, y, w - 1, h - 1, 22, 22);
            // icon bubble
            int b = 44, bx = x + w - b - 16, by = y + 16;
            g.setPaint(new GradientPaint(bx, by, Theme.alpha(accent, t.dark ? 70 : 36), bx, by + b, Theme.alpha(accent, t.dark ? 40 : 18)));
            g.fillRoundRect(bx, by, b, b, 16, 16);
            Icons.draw(g, icon, bx + 11, by + 11, 22, accent, 2.1f);
            // text
            int tx = x + 20, tw = w - 40;
            g.setFont(Theme.font(Font.BOLD, 11.5f));
            g.setColor(t.muted);
            g.drawString(label, tx, y + 32);
            g.setFont(Theme.font(Font.BOLD, 34f));
            g.setColor(t.ink);
            g.drawString(String.valueOf(Math.round(shown)), tx, y + 72);
            g.setFont(Theme.font(Font.PLAIN, 12.5f));
            g.setColor(t.body);
            g.drawString(fit(note, g.getFontMetrics(), tw), tx, y + h - 14);
            g.dispose();
        }
    }

    static final class ItemCard extends JPanel {
        static final int MARGIN = 10;
        static final int HEIGHT = 274;

        private final Theme t;
        private final FoundItem item;
        private final Hover hover = new Hover(this);
        private final PillButton action;

        ItemCard(Theme t, FoundItem item, Runnable onAction) {
            this.t = t;
            this.item = item;
            setOpaque(false);
            setLayout(null);
            boolean claimed = item.getStatus().equals("Claimed");
            action = new PillButton(t, claimed ? "View contact" : "I think this is mine", "arrow",
                    claimed ? PillButton.Kind.OUTLINE : PillButton.Kind.PRIMARY);
            action.addActionListener(e -> onAction.run());
            add(action);
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.to(true); }
                @Override public void mouseExited(MouseEvent e) {
                    Point p = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), ItemCard.this);
                    if (!ItemCard.this.contains(p)) hover.to(false);
                }
            };
            addMouseListener(ma);
            action.addMouseListener(ma);
        }

        @Override public Dimension getPreferredSize() { return new Dimension(320, HEIGHT); }

        @Override public void doLayout() {
            int bh = 46;
            action.setBounds(MARGIN + 20, getHeight() - MARGIN - 18 - bh, getWidth() - 2 * MARGIN - 40, bh);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = aa(g0);
            float hv = hover.get();
            int x = MARGIN, y = MARGIN, w = getWidth() - 2 * MARGIN, h = getHeight() - 2 * MARGIN;
            int r = 24;
            Color c1 = categoryColor(item.getCategory()), c2 = categoryColor2(item.getCategory());

            shadow(g, t, x, y + 3, w, h, r, (int) (8 + 6 * hv), (int) ((t.dark ? 40 : 20) + 22 * hv));
            g.setColor(t.surface);
            g.fillRoundRect(x, y, w, h, r, r);
            Graphics2D c = (Graphics2D) g.create();
            c.clip(new RoundRectangle2D.Float(x, y, w, h, r, r));
            c.setPaint(new GradientPaint(x, y, Theme.alpha(c1, t.dark ? 46 : 34), x, y + 110, Theme.alpha(c1, 0)));
            c.fillRect(x, y, w, 110);
            c.dispose();
            g.setStroke(new BasicStroke(1.3f));
            g.setColor(Theme.mix(t.border, c1, .75f * hv));
            g.drawRoundRect(x, y, w - 1, h - 1, r, r);

            int px = x + 20, py = y + 20, right = x + w - 20;

            // icon tile
            g.setPaint(new GradientPaint(px, py, c1, px + 50, py + 50, c2));
            g.fillRoundRect(px, py, 50, 50, 17, 17);
            Icons.draw(g, Icons.forCategory(item.getCategory()), px + 12, py + 12, 26, Color.WHITE, 2f);

            // status pill (right)
            boolean claimed = item.getStatus().equals("Claimed");
            Color st = claimed ? (t.dark ? new Color(52, 211, 153) : new Color(4, 120, 87))
                    : (t.dark ? new Color(251, 191, 36) : new Color(180, 100, 6));
            Color stBg = Theme.alpha(claimed ? Theme.MINT : Theme.AMBER, t.dark ? 40 : 38);
            g.setFont(Theme.font(Font.BOLD, 12f));
            FontMetrics fm = g.getFontMetrics();
            int pw = fm.stringWidth(item.getStatus()) + 32, ph = 26;
            g.setColor(stBg);
            g.fillRoundRect(right - pw, py + 2, pw, ph, ph, ph);
            g.setColor(st);
            g.fillOval(right - pw + 11, py + 2 + (ph - 7) / 2, 7, 7);
            g.drawString(item.getStatus(), right - pw + 23, py + 2 + (ph - fm.getHeight()) / 2 + fm.getAscent());

            // category + date next to the tile
            int tx = px + 64;
            g.setFont(Theme.font(Font.BOLD, 11.5f));
            fm = g.getFontMetrics();
            g.setColor(t.dark ? Theme.mix(c1, Color.WHITE, .35f) : c2);
            g.drawString(item.getCategory().toUpperCase(), tx, py + 20);
            g.setFont(Theme.font(Font.PLAIN, 12.5f));
            fm = g.getFontMetrics();
            Icons.draw(g, "calendar", tx, py + 28, 14, t.muted, 2f);
            g.setColor(t.muted);
            g.drawString(relative(item.getDateFound()), tx + 20, py + 40);

            int textW = right - px;
            // title
            g.setFont(Theme.font(Font.BOLD, 19f));
            fm = g.getFontMetrics();
            g.setColor(t.ink);
            g.drawString(fit(item.getName(), fm, textW), px, py + 84);

            // location
            Icons.draw(g, "pin", px, py + 96, 16, c1, 2f);
            g.setFont(Theme.font(Font.PLAIN, 13.5f));
            fm = g.getFontMetrics();
            g.setColor(t.body);
            g.drawString(fit(item.getLocation(), fm, textW - 24), px + 22, py + 109);

            // description
            String d = item.getDescription() == null ? "" : item.getDescription().trim();
            boolean empty = d.isEmpty();
            g.setFont(Theme.font(empty ? Font.ITALIC : Font.PLAIN, 13.5f));
            fm = g.getFontMetrics();
            g.setColor(t.muted);
            int ly = py + 136;
            for (String line : wrap(empty ? "No extra details were added." : d, fm, textW, 2)) {
                g.drawString(fit(line, fm, textW), px, ly);
                ly += 20;
            }
            g.dispose();
        }
    }
}
