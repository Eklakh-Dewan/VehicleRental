package services;

import models.*;

public class AuthService {

    public User login(String email, String password) {
        Admin a = DataStore.findAdminByEmail(email);
        if (a != null && a.getPassword().equals(password)) return a;

        Borrower b = DataStore.findBorrowerByEmail(email);
        if (b != null && b.getPassword().equals(password)) return b;

        return null;
    }

    public void registerBorrower(String name, String email, String password) {
        if (DataStore.findAdminByEmail(email) != null ||
            DataStore.findBorrowerByEmail(email) != null) {
            System.out.println("  ✘ Email already in use.");
            return;
        }
        String id = DataStore.nextBorrowerId();
        Borrower b = new Borrower(id, name, email, password);
        DataStore.addBorrower(b);
        System.out.println("  ✔ Registered! Your ID: " + id +
                " | Security Deposit: Rs 30,000 loaded.");
    }
}
