package model;

/** Hành vi của đối tượng có thể được đăng ký. */
public interface Registrable {
    boolean hasSlot();
    void addStudent();
    void removeStudent();
}
