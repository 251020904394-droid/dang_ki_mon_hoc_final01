package service;

import exception.RegistrationException;
import model.*;

/** Kiểm tra sĩ số tối đa. */
public class CapacityValidator implements CourseValidator {
    @Override public void validate(Student s, Course c) throws RegistrationException {
        if (!c.hasSlot())
            throw new RegistrationException("Môn " + c.getCode() + " đã đủ số lượng ("
                    + c.getEnrolled() + "/" + c.getMaxStudents() + ").");
    }
}
