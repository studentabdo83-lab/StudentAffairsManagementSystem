package repository;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class DataPaths {
    private static final Path BASE = resolve();

    private DataPaths() {
    }

    private static Path resolve() {
        String override = System.getProperty("app.home");
        if (override != null) {
            return Paths.get(override).toAbsolutePath();
        }
        Path current = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        while (current != null) {
            if (current.resolve("data").toFile().isDirectory() && current.resolve("assets").toFile().isDirectory()) {
                return current;
            }
            current = current.getParent();
        }
        try {
            Path jar = Paths.get(DataPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path dir = jar.getParent();
            while (dir != null) {
                if (dir.resolve("data").toFile().isDirectory() && dir.resolve("assets").toFile().isDirectory()) {
                    return dir;
                }
                dir = dir.getParent();
            }
        } catch (Exception ignored) {
        }
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    }

    public static Path base() {
        return BASE;
    }

    public static Path data(String name) {
        return BASE.resolve("data").resolve(name);
    }

    public static File asset(String relative) {
        return BASE.resolve("assets").resolve(relative).toFile();
    }
}
