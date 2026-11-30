package model;

import java.io.Serializable;

/** Sinh viên, kế thừa User. Giữ phiếu đăng ký của mình. */
public class Student extends User {
    private String className;
    private String major;
    private int maxCredits;
    private int minCredits;
    private final Registration registration;

    public Student(String id, String name, String className, String major, int maxCredits, int minCredits) {
        super(id, name);
        this.className = className;
        this.major = major;
        this.maxCredits = maxCredits;
        this.minCredits = minCredits;
        this.registration = new Registration(id);
    }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public int getMaxCredits() { return maxCredits; }
    public void setMaxCredits(int maxCredits) { this.maxCredits = maxCredits; }
    public int getMinCredits() { return minCredits; }
    public void setMinCredits(int minCredits) { this.minCredits = minCredits; }
    public Registration getRegistration() { return registration; }

    /** Đã đạt số tín chỉ tối thiểu chưa. */
    public boolean meetsMinimum() { return registration.getTotalCredits() >= minCredits; }

    @Override public String getRole() { return "Sinh viên"; }
}
