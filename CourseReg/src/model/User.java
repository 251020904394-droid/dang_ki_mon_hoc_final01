package model;

import java.io.Serializable;

/** Lớp trừu tượng cho người dùng chung của hệ thống (Abstraction). */
public abstract class User implements Serializable {
    private String id;
    private String name;

    protected User(String id, String name) { this.id = id; this.name = name; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /** Mỗi loại người dùng tự mô tả vai trò (Polymorphism). */
    public abstract String getRole();

    @Override
    public String toString() { return getRole() + " " + id + " - " + name; }
}
