package utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Hàm đọc/ghi file text dùng chung (File IO). */
public final class FileUtil {
    private FileUtil() {}

    /** Đọc các dòng có nội dung; bỏ dòng trống và dòng chú thích bắt đầu bằng #. */
    public static List<String> readLines(String path) {
        Path p = Paths.get(path);
        if (!Files.exists(p)) return new ArrayList<>();
        try {
            List<String> out = new ArrayList<>();
            for (String l : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                String t = l.trim();
                if (!t.isEmpty() && !t.startsWith("#")) out.add(t);
            }
            return out;
        } catch (IOException e) {
            throw new RuntimeException("Không đọc được file " + path + ": " + e.getMessage(), e);
        }
    }

    public static void writeLines(String path, List<String> lines) {
        try {
            Files.write(Paths.get(path), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Không ghi được file " + path + ": " + e.getMessage(), e);
        }
    }
}
