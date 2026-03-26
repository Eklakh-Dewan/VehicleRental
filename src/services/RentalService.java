package services;

import models.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.*;

public class RentalService {

    private static final int    MAX_KMS_PER_DAY      = 500;
    private static final double EXTRA_KM_SURCHARGE   = 0.15; // 15% of base charge
    private static final int    MAX_EXTENSIONS        = 2;

    // ── Rent a Vehicle ────────────────────────────────────────────────────────

    public Rental rentVehicle(Borrower borrower, String vehicleId) {
        Vehicle v = DataStore.findVehicleById(vehicleId);
        if (v == null) { System.out.println("  ✘ Vehicle not found."); return null; }

        // Service check – already filtered in catalogue, but double check
        if (v.needsService()) {
            System.out.println("  ✘ Vehicle is due for service and cannot be rented."); return null;
        }
        if (!v.isAvailable()) {
            System.out.println("  ✘ Vehicle is not available."); return null;
        }

        // One-car / one-bike limit
        if (v.getType() == Vehicle.VehicleType.CAR && borrower.hasActiveCar()) {
            System.out.println("  ✘ You already have an active Car rental. Return it first."); return null;
        }
        if (v.getType() == Vehicle.VehicleType.BIKE && borrower.hasActiveBike()) {
            System.out.println("  ✘ You already have an active Bike rental. Return it first."); return null;
        }

        // Security deposit check
        double required = (v.getType() == Vehicle.VehicleType.CAR)
                ? DataStore.getCarMinDeposit() : DataStore.getBikeMinDeposit();
        if (borrower.getSecurityDeposit() < required) {
            System.out.printf("  ✘ Insufficient security deposit. Required: Rs %.2f | Yours: Rs %.2f%n",
                    required, borrower.getSecurityDeposit());
            return null;
        }

        // Must return same day
        LocalDate today = LocalDate.now();
        Rental rental = new Rental(borrower.getUserId(), vehicleId, v.getName(),
                v.getType().name(), v.getRentalPricePerDay(), today, today);

        v.decrementAvailable();
        if (v.getType() == Vehicle.VehicleType.CAR)  borrower.setActiveCarRentalId(rental.getRentalId());
        else                                           borrower.setActiveBikeRentalId(rental.getRentalId());

        DataStore.addRental(rental);
        System.out.println("\n  ✔ Vehicle rented successfully!");
        System.out.println("  Rental ID     : " + rental.getRentalId());
        System.out.println("  Vehicle       : " + v.getName());
        System.out.printf("  Price/Day     : Rs %.2f%n", v.getRentalPricePerDay());
        System.out.println("  Return By     : " + today + " (same day)");
        System.out.printf("  Your Deposit  : Rs %.2f%n", borrower.getSecurityDeposit());
        return rental;
    }

    // ── Return a Vehicle ──────────────────────────────────────────────────────

    public void returnVehicle(Borrower borrower, String rentalId,
                               int kmsRidden, String damageLabelStr,
                               boolean payByCash) {
        Rental rental = DataStore.findRentalById(rentalId);
        if (rental == null || !rental.getBorrowerId().equals(borrower.getUserId())) {
            System.out.println("  ✘ Rental not found."); return;
        }
        if (rental.getStatus() != Rental.RentalStatus.ACTIVE) {
            System.out.println("  ✘ Rental is already closed."); return;
        }

        Vehicle v = DataStore.findVehicleById(rental.getVehicleId());

        // ── Compute charges ───────────────────────────────────────────────────
        long   days          = rental.getDurationDays();
        double baseCharge    = days * rental.getRentalPricePerDay();
        double extraKmCharge = 0;

        if (days > 0 && (kmsRidden / (double) days) > MAX_KMS_PER_DAY) {
            extraKmCharge = baseCharge * EXTRA_KM_SURCHARGE;
        }

        Rental.DamageLabel dmg = parseDamage(damageLabelStr);
        double damageCharge = computeDamageCharge(baseCharge, dmg);

        double totalFine    = extraKmCharge + damageCharge;
        double depositBack  = 0;

        // Fine payment
        if (payByCash) {
            depositBack = borrower.getSecurityDeposit(); // full deposit back
            System.out.printf("  ✔ Please pay fine of Rs %.2f by cash.%n", totalFine);
        } else {
            // Deduct from deposit
            borrower.deductDeposit(totalFine);
            depositBack = borrower.getSecurityDeposit();
            System.out.printf("  ✔ Fine of Rs %.2f deducted from security deposit.%n", totalFine);
        }

        // Update KMs on vehicle
        if (v != null) {
            v.addKms(kmsRidden);
            v.incrementAvailable();
        }

        // Clear borrower's active slot
        if ("CAR".equals(rental.getVehicleType()))  borrower.setActiveCarRentalId(null);
        else                                          borrower.setActiveBikeRentalId(null);

        // Finalise rental record
        rental.setKmsRidden(kmsRidden);
        rental.setDamageLabel(dmg);
        rental.setActualReturnDate(LocalDate.now());
        rental.setStatus(Rental.RentalStatus.RETURNED);
        rental.setBaseRentalCharge(baseCharge);
        rental.setExtraKmCharge(extraKmCharge);
        rental.setDamageCharge(damageCharge);
        rental.setTotalFine(totalFine);
        rental.setDepositRefunded(depositBack);

        rental.printReceipt();
        System.out.printf("  Security Deposit Balance: Rs %.2f%n", borrower.getSecurityDeposit());
    }

    // ── Extend Rental ─────────────────────────────────────────────────────────

    public void extendRental(Borrower borrower, String rentalId, int extraDays) {
        Rental rental = validateActiveRental(borrower, rentalId);
        if (rental == null) return;

        if (rental.getExtensionCount() >= MAX_EXTENSIONS) {
            System.out.println("  ✘ Maximum " + MAX_EXTENSIONS + " extensions already used."); return;
        }
        if (extraDays <= 0) { System.out.println("  ✘ Extension days must be positive."); return; }

        LocalDate newReturn = rental.getExpectedReturnDate().plusDays(extraDays);
        rental.setExpectedReturnDate(newReturn);
        rental.incrementExtension();
        System.out.printf("  ✔ Rental extended by %d day(s). New return date: %s (Extensions used: %d/%d)%n",
                extraDays, newReturn, rental.getExtensionCount(), MAX_EXTENSIONS);
    }

    // ── Exchange Vehicle ──────────────────────────────────────────────────────

    public void exchangeVehicle(Borrower borrower, String rentalId, String newVehicleId) {
        Rental rental = validateActiveRental(borrower, rentalId);
        if (rental == null) return;

        Vehicle oldV = DataStore.findVehicleById(rental.getVehicleId());
        Vehicle newV = DataStore.findVehicleById(newVehicleId);

        if (newV == null) { System.out.println("  ✘ New vehicle not found."); return; }
        if (!newV.getType().name().equals(rental.getVehicleType())) {
            System.out.println("  ✘ Can only exchange for same vehicle type (" + rental.getVehicleType() + ")."); return;
        }
        if (!newV.isAvailable()) { System.out.println("  ✘ New vehicle is not available."); return; }

        // Release old, take new
        if (oldV != null) oldV.incrementAvailable();
        newV.decrementAvailable();

        rental.setStatus(Rental.RentalStatus.EXCHANGED);

        // Create a new rental for the exchanged vehicle
        LocalDate today = LocalDate.now();
        Rental newRental = new Rental(borrower.getUserId(), newVehicleId, newV.getName(),
                newV.getType().name(), newV.getRentalPricePerDay(), today, today);
        DataStore.addRental(newRental);

        if ("CAR".equals(rental.getVehicleType()))  borrower.setActiveCarRentalId(newRental.getRentalId());
        else                                          borrower.setActiveBikeRentalId(newRental.getRentalId());

        System.out.println("  ✔ Vehicle exchanged!");
        System.out.println("  Old: " + (oldV != null ? oldV.getName() : rental.getVehicleId()));
        System.out.println("  New: " + newV.getName() + " | New Rental ID: " + newRental.getRentalId());
    }

    // ── Mark as Lost ──────────────────────────────────────────────────────────

    public void markVehicleLost(Borrower borrower, String rentalId) {
        Rental rental = validateActiveRental(borrower, rentalId);
        if (rental == null) return;

        Vehicle v = DataStore.findVehicleById(rental.getVehicleId());

        // Full security deposit forfeited
        double deposit = borrower.getSecurityDeposit();
        borrower.deductDeposit(deposit);

        // Remove vehicle from fleet
        if (v != null) DataStore.removeVehicle(v.getVehicleId());

        rental.setStatus(Rental.RentalStatus.LOST);
        rental.setActualReturnDate(LocalDate.now());
        rental.setTotalFine(deposit);
        rental.setDepositRefunded(0);

        if ("CAR".equals(rental.getVehicleType()))  borrower.setActiveCarRentalId(null);
        else                                          borrower.setActiveBikeRentalId(null);

        System.out.println("  ⚠ Vehicle marked as LOST.");
        System.out.printf("  Your full security deposit of Rs %.2f has been forfeited.%n", deposit);
        System.out.printf("  Remaining balance: Rs %.2f%n", borrower.getSecurityDeposit());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Rental validateActiveRental(Borrower borrower, String rentalId) {
        Rental r = DataStore.findRentalById(rentalId);
        if (r == null || !r.getBorrowerId().equals(borrower.getUserId())) {
            System.out.println("  ✘ Rental not found for your account."); return null;
        }
        if (r.getStatus() != Rental.RentalStatus.ACTIVE) {
            System.out.println("  ✘ Rental is not active."); return null;
        }
        return r;
    }

    private Rental.DamageLabel parseDamage(String s) {
        if (s == null) return Rental.DamageLabel.NONE;
        return switch (s.trim().toUpperCase()) {
            case "LOW"    -> Rental.DamageLabel.LOW;
            case "MEDIUM" -> Rental.DamageLabel.MEDIUM;
            case "HIGH"   -> Rental.DamageLabel.HIGH;
            default       -> Rental.DamageLabel.NONE;
        };
    }

    private double computeDamageCharge(double base, Rental.DamageLabel dmg) {
        return switch (dmg) {
            case LOW    -> base * 0.20;
            case MEDIUM -> base * 0.50;
            case HIGH   -> base * 0.75;
            default     -> 0.0;
        };
    }

    // ── Borrower's Rental History ─────────────────────────────────────────────

    public List<Rental> getRentalHistory(String borrowerId) {
        return DataStore.getRentals().stream()
                .filter(r -> r.getBorrowerId().equals(borrowerId))
                .sorted(Comparator.comparing(Rental::getRentDate).reversed())
                .collect(Collectors.toList());
    }

    public void printActiveRentals(Borrower borrower) {
        System.out.println("\n  🚗 YOUR ACTIVE RENTALS");
        boolean any = false;
        if (borrower.hasActiveCar()) {
            Rental r = DataStore.findRentalById(borrower.getActiveCarRentalId());
            if (r != null) { System.out.println("  " + r.toSummaryRow()); any = true; }
        }
        if (borrower.hasActiveBike()) {
            Rental r = DataStore.findRentalById(borrower.getActiveBikeRentalId());
            if (r != null) { System.out.println("  " + r.toSummaryRow()); any = true; }
        }
        if (!any) System.out.println("  (No active rentals)");
    }
}
