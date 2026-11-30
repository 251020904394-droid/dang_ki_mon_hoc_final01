package model;

import java.io.Serializable;

/** Giảng viên, kế thừa User. */
public class Lecturer extends User {
    private String department;

    public Lecturer(String id, String name, String department) {
        super(id, name);
        this.department = department;
    }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    @Override public String getRole() { return "Giảng viên"; }
}
