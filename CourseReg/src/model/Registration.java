package model;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.List;

/** Phiếu đăng ký môn học của một sinh viên. */
public class Registration implements Serializable {
    private final String studentId;
    private final List<RegistrationDetail> details = new ArrayList<>();

    public Registration(String studentId) { this.studentId = studentId; }

    public String getStudentId() { return studentId; }
    public List<RegistrationDetail> getDetails() { return details; }

    public boolean contains(String courseCode) {
        return details.stream().anyMatch(d -> d.getCourse().getCode().equalsIgnoreCase(courseCode));
    }
    public void add(Course c) { details.add(new RegistrationDetail(c)); }
    public boolean remove(String courseCode) {
        return details.removeIf(d -> d.getCourse().getCode().equalsIgnoreCase(courseCode));
    }
    public int getTotalCredits() {
        return details.stream().mapToInt(d -> d.getCourse().getCredits()).sum();
    }
}
