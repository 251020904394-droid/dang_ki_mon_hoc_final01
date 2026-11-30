package main;

import com.sun.net.httpserver.*;
import exception.RegistrationException;
import model.*;
import repository.*;
import service.*;
import utils.AppPaths;
import utils.BinaryDataStore;
import utils.Json;
import java.awt.Desktop;
import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Web server: phục vụ giao diện web/ và các API JSON phân quyền Admin / Sinh viên. */
public class WebServer {
    private static final Path WEB = AppPaths.web().toAbsolutePath().normalize();
    private static final String NOT_LOGGED_IN =
            "{\"ok\":false,\"auth\":false,\"message\":\"Phiên đăng nhập đã hết hạn, hãy đăng nhập lại.\"}";
    private static final String FORBIDDEN =
            "{\"ok\":false,\"forbidden\":true,\"message\":\"Bạn không có quyền truy cập chức năng quản trị.\"}";

    private final RegistrationService reg;
    private final AdminService admin;
    private final AuthService auth;
    private final CourseRepository courseRepo;
    private final StudentRepository studentRepo;
    private final RegistrationRepository regRepo;
    private final String regFile;
    private final BinaryDataStore binaryStore;
    private final PaymentRepository paymentRepo = new PaymentRepository();
    private final Map<String, String> sessions = new ConcurrentHashMap<>();   // token -> "ADMIN" hoặc mã SV

    public WebServer(RegistrationService reg, AdminService admin, AuthService auth, CourseRepository courseRepo,
                     StudentRepository studentRepo, RegistrationRepository regRepo, String regFile, BinaryDataStore binaryStore) {
        this.reg = reg; this.admin = admin; this.auth = auth;
        this.courseRepo = courseRepo; this.studentRepo = studentRepo;
        this.regRepo = regRepo; this.regFile = regFile; this.binaryStore = binaryStore;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", this::handleApi);
        server.createContext("/", this::handleStatic);
        server.start();
        String url = "http://localhost:" + port;
        System.out.println("Web chạy tại " + url);
        if (System.getenv("RENDER") == null) openBrowser(url);
    }

    private void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                return;
            }
        } catch (Exception ignored) { }
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
        } catch (Exception e) {
            System.out.println("Vui lòng mở trình duyệt tại: " + url);
        }
    }

    // ---------- API ----------
    private void handleApi(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            Map<String, String> p = params(ex);
            String body = path.startsWith("/api/admin/import") ? readBody(ex) : "";
            String out;
            synchronized (this) {
                out = dispatch(path, p, body);
                if (out.contains("\"ok\":true") && isDataChange(path))
                    binaryStore.save(courseRepo.findAll(), studentRepo.findAll());
            }
            send(ex, 200, "application/json; charset=utf-8", out.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, "application/json; charset=utf-8",
                    Json.result(false, "Lỗi máy chủ: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    private String dispatch(String path, Map<String, String> p, String body) throws SQLException {
        try {
            switch (path) {
                case "/api/login-info": return "{\"ok\":true,\"open\":" + auth.isOpenMode() + "}";
                case "/api/login": return login(p);
                default: break;
            }

            String token = p.get("t");
            String principal = token == null ? null : sessions.get(token);
            if (principal == null) return NOT_LOGGED_IN;

            // Khu vực dành riêng cho ADMIN
            if (path.startsWith("/api/admin/")) {
                if (!"ADMIN".equals(principal)) return FORBIDDEN;
                switch (path) {
                    case "/api/admin/courses": return adminCourses();
                    case "/api/admin/students": return adminStudents();
                    case "/api/admin/import-courses": return importJson(admin.importCourses(body));
                    case "/api/admin/import-students": return importJson(admin.importStudents(body));
                    case "/api/admin/update-course":
                        admin.updateCourse(p.get("code"), p.get("name"), Integer.parseInt(p.get("credits")), p.get("lecturer"), Integer.parseInt(p.get("max")), Long.parseLong(p.get("fee")));
                        return Json.result(true, "Đã cập nhật môn học " + p.get("code") + ".");
                    case "/api/admin/update-student":
                        admin.updateStudent(p.get("id"), p.get("name"), p.get("className"), p.get("major"), Integer.parseInt(p.get("min")), Integer.parseInt(p.get("max")));
                        return Json.result(true, "Đã cập nhật sinh viên " + p.get("id") + ".");
                    case "/api/admin/delete-course":
                        admin.deleteCourse(p.get("code"));
                        return Json.result(true, "Đã xóa môn " + p.get("code") + ".");
                    case "/api/admin/delete-student":
                        admin.deleteStudent(p.get("id"));
                        return Json.result(true, "Đã xóa sinh viên " + p.get("id") + ".");
                    case "/api/admin/reload":
                        admin.reload();
                        return Json.result(true, "Đã đọc lại dữ liệu từ các file.");
                    default:
                        return Json.result(false, "API quản trị không tồn tại: " + path);
                }
            }

            // Khu vực dành cho Sinh viên
            if ("ADMIN".equals(principal)) {
                return Json.result(false, "Tài khoản quản trị không dùng chức năng của sinh viên.");
            }
            Student s = studentRepo.findById(principal);
            if (s == null) return NOT_LOGGED_IN;

            switch (path) {
                case "/api/me": return studentJson(s);
                case "/api/payment-data": return paymentData(s);
                case "/api/payment-pay": {
                    long invoiceId = Long.parseLong(p.getOrDefault("invoiceId", "0"));
                    return paymentRepo.pay(invoiceId, s.getId(), p.get("method"));
                }
                case "/api/courses": return coursesJson(s);
                case "/api/register": {
                    String msg = reg.register(s.getId(), p.get("code"));
                    regRepo.save(regFile, studentRepo);
                    return Json.result(true, msg);
                }
                case "/api/cancel": {
                    String msg = reg.cancel(s.getId(), p.get("code"));
                    regRepo.save(regFile, studentRepo);
                    return Json.result(true, msg);
                }
                default: return Json.result(false, "API không tồn tại: " + path);
            }
        } catch (RegistrationException e) {
            return Json.result(false, e.getMessage());
        }
    }

    private String login(Map<String, String> p) throws RegistrationException {
        User u = auth.login(p.getOrDefault("u", ""), p.getOrDefault("p", ""));
        String token = UUID.randomUUID().toString();
        if (u instanceof Admin) {
            sessions.put(token, "ADMIN");
            return "{\"ok\":true,\"role\":\"ADMIN\",\"token\":" + Json.str(token) + ",\"name\":\"Quản trị viên\"}";
        }
        Student s = (Student) u;
        sessions.put(token, s.getId());
        return "{\"ok\":true,\"role\":\"STUDENT\",\"token\":" + Json.str(token) + ",\"name\":" + Json.str(s.getName()) + "}";
    }

    private String paymentData(Student student) throws SQLException {
        PaymentRepository.Invoice invoice = paymentRepo.getOrCreateInvoice(student);
        return "{\"ok\":true,\"invoiceId\":" + invoice.id
                + ",\"total\":" + invoice.total
                + ",\"status\":" + Json.str(invoice.status)
                + ",\"history\":" + paymentRepo.historyJson(student.getId()) + "}";
    }

    private boolean isDataChange(String path) {
        return path.equals("/api/register") || path.equals("/api/cancel")
                || path.startsWith("/api/admin/import-")
                || path.equals("/api/admin/delete-course") || path.equals("/api/admin/delete-student")
                || path.equals("/api/admin/update-course") || path.equals("/api/admin/update-student");
    }

    // ---------- JSON ----------
    private String courseJson(Course c, boolean registered) {
        Schedule s = c.getSchedule();
        return "{\"code\":" + Json.str(c.getCode()) + ",\"name\":" + Json.str(c.getName())
                + ",\"credits\":" + c.getCredits() + ",\"tuitionFee\":" + c.getTuitionFee() + ",\"lecturer\":" + Json.str(c.getLecturerName())
                + ",\"enrolled\":" + c.getEnrolled() + ",\"max\":" + c.getMaxStudents()
                + ",\"seed\":" + c.getSeedEnrolled()
                + ",\"days\":" + s.getDays() + ",\"start\":" + s.getStartPeriod() + ",\"end\":" + s.getEndPeriod()
                + ",\"schedule\":" + Json.str(s.toString()) + ",\"type\":" + Json.str(c.getType())
                + ",\"startDate\":" + Json.str(c.getStartDate()) + ",\"endDate\":" + Json.str(c.getEndDate())
                + ",\"full\":" + !c.hasSlot() + ",\"registered\":" + registered + "}";
    }

    private String studentJson(Student s) {
        StringJoiner mine = new StringJoiner(",", "[", "]");
        for (RegistrationDetail d : s.getRegistration().getDetails()) mine.add(courseJson(d.getCourse(), true));
        return "{\"ok\":true,\"id\":" + Json.str(s.getId()) + ",\"name\":" + Json.str(s.getName())
                + ",\"className\":" + Json.str(s.getClassName()) + ",\"major\":" + Json.str(s.getMajor())
                + ",\"minCredits\":" + s.getMinCredits() + ",\"maxCredits\":" + s.getMaxCredits()
                + ",\"total\":" + s.getRegistration().getTotalCredits() + ",\"meetsMin\":" + s.meetsMinimum()
                + ",\"status\":" + Json.str(reg.creditStatus(s)) + ",\"courses\":" + mine + "}";
    }

    private String coursesJson(Student s) {
        StringJoiner list = new StringJoiner(",", "[", "]");
        for (Course c : courseRepo.findAllSortedByCredits()) list.add(courseJson(c, s.getRegistration().contains(c.getCode())));
        return "{\"ok\":true,\"courses\":" + list + "}";
    }

    private String adminCourses() {
        StringJoiner list = new StringJoiner(",", "[", "]");
        for (Course c : courseRepo.findAllSortedByCredits()) list.add(courseJson(c, false));
        return "{\"ok\":true,\"courses\":" + list + "}";
    }

    private String adminStudents() {
        StringJoiner list = new StringJoiner(",", "[", "]");
        for (Student s : studentRepo.findAll())
            list.add("{\"id\":" + Json.str(s.getId()) + ",\"name\":" + Json.str(s.getName())
                    + ",\"className\":" + Json.str(s.getClassName()) + ",\"major\":" + Json.str(s.getMajor())
                    + ",\"minCredits\":" + s.getMinCredits() + ",\"maxCredits\":" + s.getMaxCredits()
                    + ",\"total\":" + s.getRegistration().getTotalCredits() + "}");
        return "{\"ok\":true,\"students\":" + list + "}";
    }

    private String importJson(AdminService.ImportResult r) {
        StringJoiner errs = new StringJoiner(",", "[", "]");
        r.getErrors().forEach(e -> errs.add(Json.str(e)));
        return "{\"ok\":true,\"added\":" + r.getAdded() + ",\"errors\":" + errs + "}";
    }

    // ---------- file tĩnh ----------
    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/login.html";
        Path f = WEB.resolve(path.substring(1)).normalize();
        if (!f.startsWith(WEB) || !Files.isRegularFile(f)) {
            send(ex, 404, "text/plain; charset=utf-8", ("404 - Không tìm thấy trang: " + path + "\nThư mục web đang dùng: " + WEB).getBytes(StandardCharsets.UTF_8));
            return;
        }
        send(ex, 200, contentType(f.getFileName().toString()), Files.readAllBytes(f));
    }

    private String contentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }

    // ---------- tiện ích ----------
    private Map<String, String> params(HttpExchange ex) {
        Map<String, String> m = new HashMap<>();
        String q = ex.getRequestURI().getRawQuery();
        if (q == null) return m;
        for (String kv : q.split("&")) {
            String[] a = kv.split("=", 2);
            m.put(URLDecoder.decode(a[0], StandardCharsets.UTF_8),
                  a.length > 1 ? URLDecoder.decode(a[1], StandardCharsets.UTF_8) : "");
        }
        return m;
    }

    private String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private void send(HttpExchange ex, int code, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(code, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }
}
