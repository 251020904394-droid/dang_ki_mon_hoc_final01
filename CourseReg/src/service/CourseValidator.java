package service;

import exception.RegistrationException;
import model.*;

/** Interface kiểm tra một điều kiện đăng ký. */
public interface CourseValidator {
    void validate(Student student, Course course) throws RegistrationException;
}
