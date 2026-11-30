package model;

import java.io.Serializable;

import java.time.LocalDateTime;

/** Một môn học cụ thể trong phiếu đăng ký. */
public class RegistrationDetail implements Serializable {
    private final Course course;
    private final LocalDateTime registeredAt;

    public RegistrationDetail(Course course) {
        this.course = course;
        this.registeredAt = LocalDateTime.now();
    }
    public Course getCourse() { return course; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
}
