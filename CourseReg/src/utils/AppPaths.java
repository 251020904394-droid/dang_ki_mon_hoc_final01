package utils;

import java.nio.file.*;
import java.util.*;

/** Tự tìm thư mục dự án (nơi có cả "web" và "data"), không phụ thuộc Working directory của IntelliJ. */
public final class AppPaths {
    private static Path base;

    private AppPaths() {}

    public static synchronized Path base() {
        if (base == null) base = find();
        return base;
    }

    public static Path web() { return base().resolve("web"); }

    private static boolean isProject(Path d) {
        return d != null && Files.isDirectory(d.resolve("web")) && Files.isDirectory(d.resolve("data"));
    }

    private static Path find() {
        List<Path> starts = new ArrayList<>();
        starts.add(Paths.get("").toAbsolutePath());
        try {
            starts.add(Paths.get(AppPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toAbsolutePath());
        } catch (Exception ignored) { }
        for (Path s : starts) {
            Path d = s;
            for (int i = 0; i < 5 && d != null; i++, d = d.getParent()) {   // thư mục này và các thư mục cha
                if (isProject(d)) return d;
                try (DirectoryStream<Path> kids = Files.newDirectoryStream(d, Files::isDirectory)) {
                    for (Path k : kids) if (isProject(k)) return k;         // thư mục con (trường hợp giải nén bị lồng)
                } catch (Exception ignored) { }
            }
        }
        System.err.println("CẢNH BÁO: không tìm thấy thư mục chứa 'web' và 'data'. Đang dùng: " + starts.get(0));
        return starts.get(0);
    }
}
