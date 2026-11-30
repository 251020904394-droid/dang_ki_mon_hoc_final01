package service;

import exception.RegistrationException;
import model.*;

/** Không cho đăng ký trùng môn. */
public class DuplicateValidator implements CourseValidator {
    @Override public void validate(Student s, Course c) throws RegistrationException {
        if (s.getRegistration().contains(c.getCode()))
            throw new RegistrationException("Bạn đã đăng ký môn " + c.getCode() + " trước đó.");
    }
}
