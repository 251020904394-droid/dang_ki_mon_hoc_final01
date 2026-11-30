package main;

import repository.*;
import utils.AppPaths;
import service.*;

/** Điểm khởi chạy chính: Khởi động trực tiếp Web Server đăng ký môn học. */
public class Main {
    private static final String DATA = AppPaths.base().resolve("data") + java.io.File.separator;
    private static final String COURSES = DATA + "courses.txt";
    private static final String STUDENTS = DATA + "students.txt";
    private static final String REGS = DATA + "registrations.txt";
    private static final String ACCOUNTS = DATA + "accounts.txt";

    public static void main(String[] args) throws Exception {
        System.out.println("Thư mục dự án: " + AppPaths.base());
        CourseRepository cr = new CourseRepository();
        StudentRepository sr = new StudentRepository();
        RegistrationRepository rr = new RegistrationRepository();
        AccountRepository ar = new AccountRepository();

        cr.load(COURSES);
        sr.load(STUDENTS);
        ar.load(ACCOUNTS);
        rr.load(REGS, sr, cr);

        RegistrationService reg = new RegistrationService(sr, cr);
        AdminService admin = new AdminService(cr, sr, rr, ar, COURSES, STUDENTS, REGS, ACCOUNTS);
        AuthService auth = new AuthService(sr, ar);

        int port = 8080;
        String renderPort = System.getenv("PORT");
        if (renderPort != null && !renderPort.isBlank()) {
            port = Integer.parseInt(renderPort);
        }
        new WebServer(reg, admin, auth, cr, sr, rr, REGS).start(port);
    }
}
