package menus;

import models.*;
import services.*;
import java.util.*;

public class BorrowerMenu {

    private final Borrower         borrower;
    private final RentalService    rentalService    = new RentalService();
    private final InventoryService inventoryService = new InventoryService();
    private final Scanner          sc;

    public BorrowerMenu(Borrower borrower, Scanner sc) {
        this.borrower = borrower;
        this.sc       = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n╔═════════════════════════════════════════╗");
            System.out.printf( "║  Hi, %-35s║%n", borrower.getName() + "!");
            System.out.printf( "║  🔐 Deposit : Rs %-22.2f║%n", borrower.getSecurityDeposit());
            System.out.println("╠═════════════════════════════════════════╣");
            System.out.println("║  BROWSE & RENT                          ║");
            System.out.println("║   1. Browse Available Vehicles          ║");
            System.out.println("║   2. Browse Cars Only                   ║");
            System.out.println("║   3. Browse Bikes Only                  ║");
            System.out.println("║   4. Rent a Vehicle                     ║");
            System.out.println("║  MANAGE ACTIVE RENTALS                  ║");
            System.out.println("║   5. View My Active Rentals             ║");
            System.out.println("║   6. Return a Vehicle                   ║");
            System.out.println("║   7. Extend Rental                      ║");
            System.out.println("║   8. Exchange Vehicle                   ║");
            System.out.println("║   9. Mark Vehicle as Lost               ║");
            System.out.println("║  HISTORY                                ║");
            System.out.println("║  10. View Rental History                ║");
            System.out.println("║   0. Logout                             ║");
            System.out.println("╚═════════════════════════════════════════╝");
            System.out.print("  Choice: ");

            int ch = readInt();
            switch (ch) {
                case 1  -> browseAvailable(null);
                case 2  -> browseAvailable("CAR");
                case 3  -> browseAvailable("BIKE");
                case 4  -> rentVehicle();
                case 5  -> rentalService.printActiveRentals(borrower);
                case 6  -> returnVehicle();
                case 7  -> extendRental();
                case 8  -> exchangeVehicle();
                case 9  -> markLost();
                case 10 -> viewHistory();
                case 0  -> { System.out.println("  Logged out. Drive safe! 👋"); running = false; }
                default -> System.out.println("  ✘ Invalid choice.");
            }
        }
    }

    // ── Browse ────────────────────────────────────────────────────────────────

    private void browseAvailable(String typeFilter) {
        List<Vehicle> list;
        if ("CAR".equals(typeFilter)) {
            list = inventoryService.availableForRent().stream()
                    .filter(v -> v.getType() == Vehicle.VehicleType.CAR)
                    .collect(java.util.stream.Collectors.toList());
        } else if ("BIKE".equals(typeFilter)) {
            list = inventoryService.availableForRent().stream()
                    .filter(v -> v.getType() == Vehicle.VehicleType.BIKE)
                    .collect(java.util.stream.Collectors.toList());
        } else {
            list = inventoryService.availableForRent();
        }
        System.out.println("\n  🚗 AVAILABLE VEHICLES"
                + (typeFilter != null ? " [" + typeFilter + "]" : ""));
        System.out.printf("  Car  min deposit: Rs %.2f | Bike min deposit: Rs %.2f%n",
                DataStore.getCarMinDeposit(), DataStore.getBikeMinDeposit());
        inventoryService.printVehicleTable(list);
    }

    // ── Rent ──────────────────────────────────────────────────────────────────

    private void rentVehicle() {
        browseAvailable(null);
        System.out.println("\n  Current limits → Car: Rs " + DataStore.getCarMinDeposit()
                + " | Bike: Rs " + DataStore.getBikeMinDeposit());
        System.out.printf("  Your deposit: Rs %.2f%n", borrower.getSecurityDeposit());
        System.out.print("  Enter Vehicle ID to rent: ");
        String id = sc.nextLine().trim();
        rentalService.rentVehicle(borrower, id);
    }

    // ── Return ────────────────────────────────────────────────────────────────

    private void returnVehicle() {
        rentalService.printActiveRentals(borrower);
        if (!borrower.hasActiveCar() && !borrower.hasActiveBike()) return;

        System.out.print("  Enter Rental ID to return: ");  String rid  = sc.nextLine().trim();
        System.out.print("  KMs ridden               : ");  int kms     = readInt();
        System.out.println("  Damage level: NONE / LOW / MEDIUM / HIGH");
        System.out.print("  Damage label             : ");  String dmg  = sc.nextLine().trim();
        System.out.print("  Pay fine by CASH? (yes/no): "); boolean cash =
                "yes".equalsIgnoreCase(sc.nextLine().trim());
        rentalService.returnVehicle(borrower, rid, kms, dmg, cash);
    }

    // ── Extend ────────────────────────────────────────────────────────────────

    private void extendRental() {
        rentalService.printActiveRentals(borrower);
        if (!borrower.hasActiveCar() && !borrower.hasActiveBike()) return;
        System.out.print("  Enter Rental ID to extend : "); String rid  = sc.nextLine().trim();
        System.out.print("  Extra days (consecutive)  : "); int days    = readInt();
        rentalService.extendRental(borrower, rid, days);
    }

    // ── Exchange ──────────────────────────────────────────────────────────────

    private void exchangeVehicle() {
        rentalService.printActiveRentals(borrower);
        if (!borrower.hasActiveCar() && !borrower.hasActiveBike()) return;
        System.out.print("  Enter Rental ID to exchange  : "); String rid   = sc.nextLine().trim();
        browseAvailable(null);
        System.out.print("  Enter NEW Vehicle ID         : ");  String newId = sc.nextLine().trim();
        rentalService.exchangeVehicle(borrower, rid, newId);
    }

    // ── Mark Lost ─────────────────────────────────────────────────────────────

    private void markLost() {
        rentalService.printActiveRentals(borrower);
        if (!borrower.hasActiveCar() && !borrower.hasActiveBike()) return;
        System.out.print("  Enter Rental ID to mark LOST : "); String rid = sc.nextLine().trim();
        System.out.print("  ⚠ This will forfeit your full deposit. Confirm? (yes/no): ");
        if ("yes".equalsIgnoreCase(sc.nextLine().trim())) rentalService.markVehicleLost(borrower, rid);
        else System.out.println("  Cancelled.");
    }

    // ── History ───────────────────────────────────────────────────────────────

    private void viewHistory() {
        List<Rental> history = rentalService.getRentalHistory(borrower.getUserId());
        System.out.println("\n  📋 RENTAL HISTORY for " + borrower.getName());
        System.out.println("  +----------+------------------------+-------+--------------+--------------+------------+----------+");
        System.out.println("  | Rental ID| Vehicle Name           | Type  | Rented On    | Returned On  | Status     | Fine     |");
        System.out.println("  +----------+------------------------+-------+--------------+--------------+------------+----------+");
        if (history.isEmpty()) System.out.println("  | No rentals found.                                                                 |");
        else history.forEach(r -> System.out.println("  " + r.toSummaryRow()));
        System.out.println("  +----------+------------------------+-------+--------------+--------------+------------+----------+");

        if (!history.isEmpty()) {
            System.out.print("  Enter Rental ID for full receipt (or Enter to skip): ");
            String rid = sc.nextLine().trim();
            if (!rid.isBlank()) {
                history.stream()
                       .filter(r -> r.getRentalId().equalsIgnoreCase(rid))
                       .findFirst()
                       .ifPresentOrElse(Rental::printReceipt,
                               () -> System.out.println("  ✘ Not found."));
            }
        }
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); } catch (Exception e) { return -1; }
    }
}
