package service;

import exception.RegistrationException;
import model.*;
import repository.*;

/** Xác thực đăng nhập phân quyền Admin và Sinh viên. */
public class AuthService {
    public static final String LOGIN_ERROR = "Sai tên đăng nhập hoặc mật khẩu.";

    private final StudentRepository students;
    private final AccountRepository accounts;

    public AuthService(StudentRepository students, AccountRepository accounts) {
        this.students = students;
        this.accounts = accounts;
    }

    public boolean isOpenMode() { return accounts.isEmpty(); }

    public User login(String username, String password) throws RegistrationException {
        if (username == null || username.isBlank()) {
            throw new RegistrationException("Vui lòng nhập tên đăng nhập.");
        }
        if (accounts.isEmpty()) {
            if ("admin".equalsIgnoreCase(username.trim())) {
                return new Admin("ADMIN", "Quản trị viên");
            }
            Student s = students.findById(username);
            if (s == null) s = students.findAll().stream().findFirst().orElse(null);
            if (s == null) throw new RegistrationException("Chưa có sinh viên nào trong data/students.txt.");
            return s;
        }
        String target = accounts.match(username, password);
        if (target == null) {
            throw new RegistrationException(LOGIN_ERROR);
        }
        if ("ADMIN".equalsIgnoreCase(target)) {
            return new Admin("ADMIN", "Quản trị viên");
        }
        Student s = students.findById(target);
        if (s == null) {
            throw new RegistrationException("Tài khoản trỏ tới sinh viên không tồn tại: " + target);
        }
        return s;
    }
}
