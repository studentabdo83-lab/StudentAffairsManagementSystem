package ui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import repository.DataPaths;

public final class Images {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private Images() {
    }

    public static BufferedImage load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        if (CACHE.containsKey(fileName)) {
            return CACHE.get(fileName);
        }
        BufferedImage image = null;
        try {
            File file = DataPaths.asset("images/" + fileName);
            if (file.isFile()) {
                image = ImageIO.read(file);
            }
        } catch (Exception ignored) {
        }
        CACHE.put(fileName, image);
        return image;
    }

    public static java.util.List<String> list(String prefix) {
        java.util.List<String> names = new java.util.ArrayList<>();
        java.io.File dir = DataPaths.asset("images");
        java.io.File[] files = dir.listFiles();
        if (files != null) {
            java.util.Arrays.sort(files);
            for (java.io.File file : files) {
                String name = file.getName().toLowerCase();
                if (name.startsWith(prefix) && (name.endsWith(".jpg") || name.endsWith(".png"))) {
                    names.add(file.getName());
                }
            }
        }
        return names;
    }

    public static BufferedImage cover(BufferedImage source, int width, int height) {
        if (source == null || width <= 0 || height <= 0) {
            return null;
        }
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double scale = Math.max(width / (double) source.getWidth(), height / (double) source.getHeight());
        int w = (int) Math.round(source.getWidth() * scale);
        int h = (int) Math.round(source.getHeight() * scale);
        g.drawImage(source, (width - w) / 2, (height - h) / 2, w, h, null);
        g.dispose();
        return out;
    }
}
