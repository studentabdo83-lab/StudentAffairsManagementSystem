package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.File;

public final class Theme {
    public static final Color INK = new Color(0x16, 0x16, 0x2E);
    public static final Color INK_SOFT = new Color(0x25, 0x26, 0x4C);
    public static final Color CANVAS = new Color(0xF2, 0xF3, 0xF9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color LINE = new Color(0xE2, 0xE5, 0xF1);
    public static final Color LINE_SOFT = new Color(0xEE, 0xF0, 0xF8);
    public static final Color LIME = new Color(0xD7, 0xF3, 0x5A);
    public static final Color LIME_DEEP = new Color(0xBD, 0xDE, 0x2C);
    public static final Color VIOLET = new Color(0x5B, 0x4B, 0xE0);
    public static final Color CORAL = new Color(0xFF, 0x6B, 0x57);
    public static final Color TEAL = new Color(0x0F, 0xA9, 0x7F);
    public static final Color AMBER = new Color(0xE0, 0x96, 0x2E);
    public static final Color MUTED = new Color(0x6F, 0x74, 0x92);
    public static final Color MUTED_LIGHT = new Color(0x9B, 0xA1, 0xBC);
    public static final Color TINT_VIOLET = new Color(0xEE, 0xEC, 0xFD);
    public static final Color TINT_LIME = new Color(0xF2, 0xFA, 0xD4);
    public static final Color TINT_CORAL = new Color(0xFF, 0xED, 0xE9);
    public static final Color TINT_TEAL = new Color(0xE2, 0xF7, 0xF1);
    public static final Color TINT_AMBER = new Color(0xFC, 0xF2, 0xE1);

    private static Font display;
    private static Font body;
    private static Font mono;
    private static boolean loaded;

    private Theme() {
    }

    public static void load(File fontsDir) {
        if (loaded) {
            return;
        }
        loaded = true;
        display = register(fontsDir, "SpaceGrotesk-500.ttf", "SansSerif");
        body = register(fontsDir, "Inter-400.ttf", "SansSerif");
        mono = register(fontsDir, "JetBrainsMono-400.ttf", "Monospaced");
    }

    private static Font register(File dir, String name, String fallback) {
        try {
            File file = new File(dir, name);
            if (!file.isFile()) {
                return new Font(fallback, Font.PLAIN, 12);
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, file);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (Exception ex) {
            return new Font(fallback, Font.PLAIN, 12);
        }
    }

    public static Font display(float size) {
        return display((int) size);
    }

    public static Font display(int size) {
        return (display == null ? new Font("SansSerif", Font.PLAIN, size) : display.deriveFont(Font.PLAIN, (float) size));
    }

    public static Font displayBold(float size) {
        return display(size).deriveFont(Font.BOLD);
    }

    public static Font displayBold(int size) {
        return display(size).deriveFont(Font.BOLD);
    }

    public static Font body(float size) {
        return (body == null ? new Font("SansSerif", Font.PLAIN, 12) : body.deriveFont(Font.PLAIN, size));
    }

    public static Font body(int size) {
        return (body == null ? new Font("SansSerif", Font.PLAIN, size) : body.deriveFont(Font.PLAIN, (float) size));
    }

    public static Font bodyBold(float size) {
        return body(size).deriveFont(Font.BOLD);
    }

    public static Font bodyBold(int size) {
        return body(size).deriveFont(Font.BOLD);
    }

    public static Font mono(float size) {
        return (mono == null ? new Font("Monospaced", Font.PLAIN, 12) : mono.deriveFont(Font.PLAIN, size));
    }

    public static Font mono(int size) {
        return (mono == null ? new Font("Monospaced", Font.PLAIN, size) : mono.deriveFont(Font.PLAIN, (float) size));
    }
}
