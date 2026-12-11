package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TxtStore {
    private TxtStore() {
    }

    public static List<String[]> read(String fileName) {
        List<String[]> rows = new ArrayList<>();
        Path path = DataPaths.data(fileName);
        if (!Files.exists(path)) {
            return rows;
        }
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                rows.add(line.split("\\|", -1));
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read " + fileName, ex);
        }
        return rows;
    }

    public static void write(String fileName, List<String[]> rows) {
        Path path = DataPaths.data(fileName);
        List<String> lines = new ArrayList<>();
        for (String[] row : rows) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < row.length; i++) {
                if (i > 0) {
                    sb.append('|');
                }
                sb.append(row[i] == null ? "" : row[i].replace("|", "/").replace("\n", " "));
            }
            lines.add(sb.toString());
        }
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot write " + fileName, ex);
        }
    }

    public static String at(String[] row, int index) {
        return index < row.length ? row[index] : "";
    }

    public static int intAt(String[] row, int index, int fallback) {
        try {
            return Integer.parseInt(at(row, index).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public static double doubleAt(String[] row, int index, double fallback) {
        try {
            return Double.parseDouble(at(row, index).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
