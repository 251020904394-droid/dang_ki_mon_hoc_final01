package main;

import repository.*;
import utils.AppPaths;
import utils.BinaryDataStore;
import service.*;

/** Điểm khởi chạy chính: Khởi động trực tiếp Web Server đăng ký môn học. */
public class Main {
    private static final String DATA = AppPaths.base().resolve("data") + java.io.File.separator;
    private static final String COURSES = DATA + "courses.txt";
    private static final String STUDENTS = DATA + "students.txt";
    private static final String REGS = DATA + "registrations.txt";
    private static final String ACCOUNTS = DATA + "accounts.txt";
    private static final String BINARY = DATA + "system.dat";

    public static void main(String[] args) throws Exception {
        System.out.println("Thư mục dự án: " + AppPaths.base());
        CourseRepository cr = new CourseRepository();
        StudentRepository sr = new StudentRepository();
        RegistrationRepository rr = new RegistrationRepository();
        AccountRepository ar = new AccountRepository();

        BinaryDataStore binaryStore = new BinaryDataStore(BINARY);
        ar.load(ACCOUNTS);
        if (binaryStore.exists()) {
            BinaryDataStore.Data data = binaryStore.load();
            cr.replaceAll(data.getCourses());
            sr.replaceAll(data.getStudents());
            System.out.println("Đã khôi phục dữ liệu từ data/system.dat");
        } else {
            cr.load(COURSES);
            sr.load(STUDENTS);
            rr.load(REGS, sr, cr);
            binaryStore.save(cr.findAll(), sr.findAll());
            System.out.println("Đã khởi tạo data/system.dat từ dữ liệu ban đầu.");
        }

        RegistrationService reg = new RegistrationService(sr, cr);
        AdminService admin = new AdminService(cr, sr, rr, ar, COURSES, STUDENTS, REGS, ACCOUNTS);
        AuthService auth = new AuthService(sr, ar);

        int port = 8080;
        String portValue = System.getenv("PORT");
        if (portValue != null && !portValue.isBlank()) port = Integer.parseInt(portValue);
        new WebServer(reg, admin, auth, cr, sr, rr, REGS, binaryStore).start(port);
    }
}
