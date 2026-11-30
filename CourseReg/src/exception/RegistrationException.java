package exception;

/** Lỗi nghiệp vụ (mang theo lý do cụ thể để hiển thị cho người dùng). */
public class RegistrationException extends Exception {
    public RegistrationException(String message) { super(message); }
}
