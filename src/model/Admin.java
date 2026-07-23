package model;

import enums.UserRole;

/**
 * Represents an Admin in the system.
 */
public class Admin extends Person {
    public Admin() {
        super();
        this.role = UserRole.ADMIN;
    }

    public Admin(int id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password, UserRole.ADMIN);
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}