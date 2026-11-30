package utils;

/** Hàm hỗ trợ dựng JSON thủ công (không dùng thư viện ngoài). */
public final class Json {
    private Json() {}

    public static String str(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : (s == null ? "" : s).toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> { if (c < 0x20) sb.append(' '); else sb.append(c); }
            }
        }
        return sb.append('"').toString();
    }

    public static String result(boolean ok, String message) {
        return "{\"ok\":" + ok + ",\"message\":" + str(message) + "}";
    }
}
