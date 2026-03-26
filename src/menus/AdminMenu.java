package menus;

import models.*;
import services.*;
import java.util.*;

public class AdminMenu {

    private final Admin             admin;
    private final InventoryService  inventory = new InventoryService();
    private final ReportService     reports   = new ReportService();
    private final Scanner           sc;

    public AdminMenu(Admin admin, Scanner sc) {
        this.admin = admin;
        this.sc    = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n╔═════════════════════════════════════════╗");
            System.out.printf( "║  Admin: %-32s║%n", admin.getName());
            System.out.println("║          ADMIN DASHBOARD                ║");
            System.out.println("╠═════════════════════════════════════════╣");
            System.out.println("║  VEHICLE INVENTORY                      ║");
            System.out.println("║   1.  Add Car                           ║");
            System.out.println("║   2.  Add Bike                          ║");
            System.out.println("║   3.  Modify Vehicle                    ║");
            System.out.println("║   4.  Delete Vehicle                    ║");
            System.out.println("║   5.  Service a Vehicle                 ║");
            System.out.println("║   6.  View All (Sort by Name)           ║");
            System.out.println("║   7.  View All (Sort by Availability)   ║");
            System.out.println("║   8.  Search by Name                    ║");
            System.out.println("║   9.  Search by Number Plate            ║");
            System.out.println("║  10.  Change Security Deposit Limits    ║");
            System.out.println("║  USER MANAGEMENT                        ║");
            System.out.println("║  11.  List All Borrowers                ║");
            System.out.println("║  REPORTS                                ║");
            System.out.println("║  12.  Vehicles Due for Service          ║");
            System.out.println("║  13.  Vehicles by Rental Price          ║");
            System.out.println("║  14.  Search & Filter Vehicles          ║");
            System.out.println("║  15.  Rented vs Never-Rented            ║");
            System.out.println("║   0.  Logout                            ║");
            System.out.println("╚═════════════════════════════════════════╝");
            System.out.print("  Choice: ");

            int ch = readInt();
            switch (ch) {
                case 1  -> addCar();
                case 2  -> addBike();
                case 3  -> modifyVehicle();
                case 4  -> deleteVehicle();
                case 5  -> serviceVehicle();
                case 6  -> inventory.printVehicleTable(inventory.allSortedByName());
                case 7  -> inventory.printVehicleTable(inventory.allSortedByCount());
                case 8  -> searchByName();
                case 9  -> searchByPlate();
                case 10 -> changeDeposits();
                case 11 -> listBorrowers();
                case 12 -> reports.reportDueForService();
                case 13 -> reports.reportByRentalPrice();
                case 14 -> searchAndFilter();
                case 15 -> reports.reportRentedVsNeverRented();
                case 0  -> { System.out.println("  Logged out."); running = false; }
                default -> System.out.println("  ✘ Invalid choice.");
            }
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void addCar() {
        System.out.print("  Name        : "); String name  = sc.nextLine().trim();
        System.out.print("  Plate No.   : "); String plate = sc.nextLine().trim();
        System.out.print("  Price/Day   : "); double price = readDouble();
        System.out.print("  Count       : "); int count    = readInt();
        System.out.print("  Fuel Type   : "); String fuel  = sc.nextLine().trim();
        System.out.print("  Seating Cap.: "); int seats    = readInt();
        inventory.addCar(name, plate, price, count, fuel, seats);
    }

    private void addBike() {
        System.out.print("  Name        : "); String name     = sc.nextLine().trim();
        System.out.print("  Plate No.   : "); String plate    = sc.nextLine().trim();
        System.out.print("  Price/Day   : "); double price    = readDouble();
        System.out.print("  Count       : "); int count       = readInt();
        System.out.print("  Bike Type   : "); String bikeType = sc.nextLine().trim();
        inventory.addBike(name, plate, price, count, bikeType);
    }

    private void modifyVehicle() {
        inventory.printVehicleTable(inventory.allSortedByName());
        System.out.print("  Vehicle ID  : "); String id = sc.nextLine().trim();
        System.out.println("  (Leave blank to keep current value)");
        System.out.print("  New Name    : "); String name  = sc.nextLine().trim();
        System.out.print("  New Price   : "); String pStr  = sc.nextLine().trim();
        System.out.print("  New Count   : "); String cStr  = sc.nextLine().trim();
        System.out.print("  New Plate   : "); String plate = sc.nextLine().trim();
        inventory.modifyVehicle(id,
                name.isBlank()  ? null : name,
                pStr.isBlank()  ? null : Double.parseDouble(pStr),
                cStr.isBlank()  ? null : Integer.parseInt(cStr),
                plate.isBlank() ? null : plate);
    }

    private void deleteVehicle() {
        inventory.printVehicleTable(inventory.allSortedByName());
        System.out.print("  Vehicle ID to delete: "); String id = sc.nextLine().trim();
        System.out.print("  Confirm? (yes/no)   : "); String c  = sc.nextLine().trim();
        if ("yes".equalsIgnoreCase(c)) inventory.deleteVehicle(id);
        else System.out.println("  Cancelled.");
    }

    private void serviceVehicle() {
        reports.reportDueForService();
        System.out.print("  Vehicle ID to service: "); String id = sc.nextLine().trim();
        inventory.serviceVehicle(id);
    }

    private void searchByName() {
        System.out.print("  Keyword: "); String kw = sc.nextLine().trim();
        inventory.printVehicleTable(inventory.searchByName(kw));
    }

    private void searchByPlate() {
        System.out.print("  Number Plate: "); String plate = sc.nextLine().trim();
        inventory.printVehicleTable(inventory.searchByPlate(plate));
    }

    private void changeDeposits() {
        System.out.printf("  Current Car  deposit limit : Rs %.2f%n", DataStore.getCarMinDeposit());
        System.out.printf("  Current Bike deposit limit : Rs %.2f%n", DataStore.getBikeMinDeposit());
        System.out.print("  New Car  deposit (Enter to skip): "); String cs = sc.nextLine().trim();
        System.out.print("  New Bike deposit (Enter to skip): "); String bs = sc.nextLine().trim();
        if (!cs.isBlank()) inventory.setCarMinDeposit(Double.parseDouble(cs));
        if (!bs.isBlank()) inventory.setBikeMinDeposit(Double.parseDouble(bs));
    }

    private void listBorrowers() {
        System.out.println("\n  👥 ALL BORROWERS");
        System.out.println("  +----------+------------------------+------------------------------+--------------+---------+---------+");
        System.out.println("  | ID       | Name                   | Email                        | Deposit      | Car?    | Bike?   |");
        System.out.println("  +----------+------------------------+------------------------------+--------------+---------+---------+");
        DataStore.getBorrowers().values().forEach(b -> System.out.println("  " + b));
        System.out.println("  +----------+------------------------+------------------------------+--------------+---------+---------+");
    }

    private void searchAndFilter() {
        System.out.print("  Search keyword (blank = all): "); String kw = sc.nextLine().trim();
        System.out.print("  Filter (CAR / BIKE / ALL)   : "); String f  = sc.nextLine().trim();
        reports.reportSearchAndFilter(kw, f.equalsIgnoreCase("ALL") ? "" : f);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); } catch (Exception e) { return -1; }
    }

    private double readDouble() {
        try { return Double.parseDouble(sc.nextLine().trim()); } catch (Exception e) { return 0.0; }
    }
}
