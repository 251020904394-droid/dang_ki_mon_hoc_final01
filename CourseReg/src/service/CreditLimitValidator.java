package service;

import exception.RegistrationException;
import model.*;

/** Kiểm tra không vượt số tín chỉ tối đa (mặc định 16). */
public class CreditLimitValidator implements CourseValidator {
    @Override public void validate(Student s, Course c) throws RegistrationException {
        int after = s.getRegistration().getTotalCredits() + c.getCredits();
        if (after > s.getMaxCredits())
            throw new RegistrationException("Vượt giới hạn tín chỉ: sau khi đăng ký là " + after
                    + " TC, tối đa " + s.getMaxCredits() + " TC.");
    }
}
