package edu.campusfind.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Colour palettes (light + dark) and font helpers shared by every UI class. */
final class Theme {
    static final String FAMILY = pickFamily();

    // Brand colours (same in both themes)
    static final Color SAFFRON_A = new Color(255, 190, 70);
    static final Color SAFFRON_B = new Color(255, 120, 45);
    static final Color MINT = new Color(16, 185, 129);
    static final Color AMBER = new Color(245, 158, 11);
    static final Color ROSE = new Color(225, 29, 72);

    static final Theme LIGHT = new Theme(false);
    static final Theme DARK = new Theme(true);

    final boolean dark;
    final Color page, surface, border, ink, body, muted;
    final Color accent, accent2, accentText;
    final Color field, fieldBorder, shadow;
    final Color sidebarTop, sidebarBottom;
    final Color heroA, heroB, heroC;

    private Theme(boolean dark) {
        this.dark = dark;
        page = dark ? rgb(12, 15, 29) : rgb(243, 245, 252);
        surface = dark ? rgb(22, 26, 47) : Color.WHITE;
        border = dark ? rgb(40, 46, 78) : rgb(226, 230, 244);
        ink = dark ? rgb(238, 241, 252) : rgb(22, 28, 54);
        body = dark ? rgb(178, 187, 211) : rgb(82, 92, 120);
        muted = dark ? rgb(128, 138, 168) : rgb(122, 132, 158);
        accent = dark ? rgb(112, 108, 250) : rgb(88, 80, 236);
        accent2 = dark ? rgb(176, 98, 250) : rgb(155, 82, 240);
        accentText = dark ? rgb(170, 166, 255) : rgb(79, 70, 229);
        field = dark ? rgb(28, 33, 59) : Color.WHITE;
        fieldBorder = dark ? rgb(52, 59, 96) : rgb(212, 217, 236);
        shadow = dark ? rgb(0, 0, 0) : rgb(40, 50, 120);
        sidebarTop = dark ? rgb(9, 11, 23) : rgb(26, 28, 70);
        sidebarBottom = dark ? rgb(20, 16, 42) : rgb(54, 36, 116);
        heroA = dark ? rgb(52, 46, 160) : rgb(79, 70, 229);
        heroB = dark ? rgb(96, 46, 172) : rgb(139, 60, 236);
        heroC = dark ? rgb(150, 42, 118) : rgb(222, 62, 146);
    }

    static Color rgb(int r, int g, int b) {
        return new Color(r, g, b);
    }

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    static Color mix(Color a, Color b, float f) {
        f = Math.max(0f, Math.min(1f, f));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * f),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * f),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * f));
    }

    static Font font(int style, float size) {
        return new Font(FAMILY, style, 12).deriveFont(style, size);
    }

    private static String pickFamily() {
        Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Avenir Next", "Segoe UI", "Inter", "Helvetica Neue", "Roboto", "Ubuntu"}) {
            if (have.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }
}
