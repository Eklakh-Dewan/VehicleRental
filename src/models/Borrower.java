package models;

public class Borrower extends User {

    private double securityDeposit;       // Rs 30,000 initial caution deposit
    private String activeCarRentalId;     // rental ID of currently rented car (null if none)
    private String activeBikeRentalId;    // rental ID of currently rented bike (null if none)

    public Borrower(String userId, String name, String email, String password) {
        super(userId, name, email, password, "BORROWER");
        this.securityDeposit    = 30000.0;
        this.activeCarRentalId  = null;
        this.activeBikeRentalId = null;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public double getSecurityDeposit()    { return securityDeposit; }
    public String getActiveCarRentalId()  { return activeCarRentalId; }
    public String getActiveBikeRentalId() { return activeBikeRentalId; }

    public boolean hasActiveCar()  { return activeCarRentalId != null; }
    public boolean hasActiveBike() { return activeBikeRentalId != null; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setActiveCarRentalId(String id)  { this.activeCarRentalId = id; }
    public void setActiveBikeRentalId(String id) { this.activeBikeRentalId = id; }
    public void setSecurityDeposit(double amt)   { this.securityDeposit = amt; }
    public void deductDeposit(double amt)        { this.securityDeposit -= amt; }
    public void addDeposit(double amt)           { this.securityDeposit += amt; }

    @Override
    public String toString() {
        return String.format("| %-8s | %-22s | %-28s | Rs %-10.2f | %-5s | %-5s |",
                userId, name, email, securityDeposit,
                hasActiveCar()  ? "Yes" : "No",
                hasActiveBike() ? "Yes" : "No");
    }
}
