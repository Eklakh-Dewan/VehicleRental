package services;

import models.*;
import java.util.*;

public class DataStore {

    private static Map<String, Admin>    admins    = new LinkedHashMap<>();
    private static Map<String, Borrower> borrowers = new LinkedHashMap<>();
    private static Map<String, Vehicle>  vehicles  = new LinkedHashMap<>();
    private static List<Rental>          rentals   = new ArrayList<>();

    // Configurable security deposit thresholds (admin can change)
    private static double bikMinDeposit = 3000.0;
    private static double carMinDeposit = 10000.0;

    private static int adminCounter    = 100;
    private static int borrowerCounter = 200;
    private static int vehicleCounter  = 300;

    // ── Seed Data ─────────────────────────────────────────────────────────────
    static {
        Admin a1 = new Admin("ADM-001", "Super Admin", "admin@rental.com", "admin123");
        Admin a2 = new Admin("ADM-002", "Divya Menon", "divya@rental.com", "divya123");
        admins.put(a1.getEmail(), a1);
        admins.put(a2.getEmail(), a2);

        Borrower b1 = new Borrower("BRW-001", "Karan Singh",   "karan@gmail.com",  "karan123");
        Borrower b2 = new Borrower("BRW-002", "Sneha Pillai",  "sneha@gmail.com",  "sneha123");
        Borrower b3 = new Borrower("BRW-003", "Arjun Nair",    "arjun@gmail.com",  "arjun123");
        borrowers.put(b1.getEmail(), b1);
        borrowers.put(b2.getEmail(), b2);
        borrowers.put(b3.getEmail(), b3);

        // Cars
        addVehicle(new Car("VHL-301", "Toyota Innova",   "TN01AB1234", 1500.0, 3, "Diesel",  7));
        addVehicle(new Car("VHL-302", "Honda City",      "TN02CD5678", 1200.0, 2, "Petrol",  5));
        addVehicle(new Car("VHL-303", "Tata Nexon EV",   "TN03EF9012", 1800.0, 2, "Electric",5));
        addVehicle(new Car("VHL-304", "Maruti Swift",    "TN04GH3456", 900.0,  4, "Petrol",  5));

        // Bikes
        addVehicle(new Bike("VHL-305", "Royal Enfield Classic", "TN05IJ7890", 600.0, 3, "Cruiser"));
        addVehicle(new Bike("VHL-306", "Honda Activa 6G",       "TN06KL2345", 300.0, 5, "Scooter"));
        addVehicle(new Bike("VHL-307", "KTM Duke 390",          "TN07MN6789", 800.0, 2, "Sports"));
        addVehicle(new Bike("VHL-308", "Hero Splendor Plus",    "TN08OP1234", 250.0, 4, "Commuter"));
    }

    private static void addVehicle(Vehicle v) { vehicles.put(v.getVehicleId(), v); }

    // ── ID Generators ─────────────────────────────────────────────────────────
    public static String nextAdminId()    { return "ADM-" + String.format("%03d", ++adminCounter); }
    public static String nextBorrowerId() { return "BRW-" + String.format("%03d", ++borrowerCounter); }
    public static String nextVehicleId()  { return "VHL-" + String.format("%03d", ++vehicleCounter); }

    // ── Accessors ─────────────────────────────────────────────────────────────
    public static Map<String, Admin>    getAdmins()    { return admins; }
    public static Map<String, Borrower> getBorrowers() { return borrowers; }
    public static Map<String, Vehicle>  getVehicles()  { return vehicles; }
    public static List<Rental>          getRentals()   { return rentals; }

    public static Admin    findAdminByEmail(String e)    { return admins.get(e); }
    public static Borrower findBorrowerByEmail(String e) { return borrowers.get(e); }
    public static Vehicle  findVehicleById(String id)    { return vehicles.get(id); }

    public static Borrower findBorrowerById(String id) {
        return borrowers.values().stream().filter(b -> b.getUserId().equals(id)).findFirst().orElse(null);
    }

    public static Rental findRentalById(String id) {
        return rentals.stream().filter(r -> r.getRentalId().equals(id)).findFirst().orElse(null);
    }

    public static void addAdmin(Admin a)         { admins.put(a.getEmail(), a); }
    public static void addBorrower(Borrower b)   { borrowers.put(b.getEmail(), b); }
    public static void addVehiclePub(Vehicle v)  { vehicles.put(v.getVehicleId(), v); }
    public static void removeVehicle(String id)  { vehicles.remove(id); }
    public static void addRental(Rental r)       { rentals.add(r); }

    // ── Deposit Thresholds ────────────────────────────────────────────────────
    public static double getBikeMinDeposit() { return bikMinDeposit; }
    public static double getCarMinDeposit()  { return carMinDeposit; }
    public static void   setBikeMinDeposit(double d) { bikMinDeposit = d; }
    public static void   setCarMinDeposit(double d)  { carMinDeposit = d; }
}
