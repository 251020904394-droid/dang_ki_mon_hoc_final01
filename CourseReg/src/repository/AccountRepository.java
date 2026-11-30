package repository;

import utils.FileUtil;
import java.util.*;

/** Đọc tài khoản đăng nhập từ file (tên đăng nhập|mật khẩu|mã SV hoặc ADMIN). */
public class AccountRepository {
    private final Map<String, String[]> accounts = new LinkedHashMap<>();

    public void load(String path) {
        for (String line : FileUtil.readLines(path)) {
            String[] f = line.split("\\|", -1);
            if (f.length >= 3) {
                accounts.put(f[0].trim().toLowerCase(), new String[]{f[1].trim(), f[2].trim().toUpperCase()});
            }
        }
    }

    public void clear() { accounts.clear(); }

    public boolean isEmpty() { return accounts.isEmpty(); }

    /** Trả về mã SV hoặc "ADMIN" nếu đúng tài khoản, ngược lại null. */
    public String match(String username, String password) {
        String key = username == null ? "" : username.trim().toLowerCase();
        String[] a = accounts.get(key);
        return (a != null && a[0].equals(password == null ? "" : password.trim())) ? a[1] : null;
    }

    public void addAndSave(String path, String username, String password, String targetId) {
        String key = username.trim().toLowerCase();
        if (key.isEmpty() || accounts.containsKey(key)) return;
        accounts.put(key, new String[]{password.trim(), targetId.trim().toUpperCase()});
        List<String> lines = new ArrayList<>();
        lines.add("# Tài khoản đăng nhập: tên đăng nhập|mật khẩu|mã sinh viên hoặc ADMIN");
        for (Map.Entry<String, String[]> e : accounts.entrySet()) {
            lines.add(e.getKey() + "|" + e.getValue()[0] + "|" + e.getValue()[1]);
        }
        FileUtil.writeLines(path, lines);
    }
}
