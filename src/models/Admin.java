package models;

public class Admin extends User {

    public Admin(String userId, String name, String email, String password) {
        super(userId, name, email, password, "ADMIN");
    }

    @Override
    public String toString() {
        return String.format("| %-8s | %-22s | %-30s |", userId, name, email);
    }
}
