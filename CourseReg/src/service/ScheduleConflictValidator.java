package service;

import exception.RegistrationException;
import model.*;

/** Kiểm tra trùng lịch học. */
public class ScheduleConflictValidator implements CourseValidator {
    @Override public void validate(Student s, Course c) throws RegistrationException {
        for (RegistrationDetail d : s.getRegistration().getDetails()) {
            Course other = d.getCourse();
            if (other.getSchedule().conflictsWith(c.getSchedule()))
                throw new RegistrationException("Trùng lịch học với môn " + other.getCode() + " ("
                        + other.getName() + ", " + other.getSchedule() + ").");
        }
    }
}
