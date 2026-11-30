package model;

import java.io.Serializable;

/** Quản trị viên nhà trường, kế thừa User. */
public class Admin extends User {
    public Admin(String id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
