package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Rental {

    public enum RentalStatus { ACTIVE, RETURNED, LOST, EXCHANGED }
    public enum DamageLabel  { NONE, LOW, MEDIUM, HIGH }

    private static int counter = 5000;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    private String       rentalId;
    private String       borrowerId;
    private String       vehicleId;
    private String       vehicleName;
    private String       vehicleType;     // "CAR" or "BIKE"
    private double       rentalPricePerDay;

    private LocalDate    rentDate;
    private LocalDate    expectedReturnDate;
    private LocalDate    actualReturnDate;

    private int          extensionCount;   // max 2 consecutive extensions
    private int          kmsRidden;

    private RentalStatus status;
    private DamageLabel  damageLabel;

    private double       baseRentalCharge;
    private double       extraKmCharge;
    private double       damageCharge;
    private double       totalFine;
    private double       depositRefunded;

    public Rental(String borrowerId, String vehicleId, String vehicleName,
                  String vehicleType, double rentalPricePerDay,
                  LocalDate rentDate, LocalDate expectedReturnDate) {
        this.rentalId           = "RNT-" + (++counter);
        this.borrowerId         = borrowerId;
        this.vehicleId          = vehicleId;
        this.vehicleName        = vehicleName;
        this.vehicleType        = vehicleType;
        this.rentalPricePerDay  = rentalPricePerDay;
        this.rentDate           = rentDate;
        this.expectedReturnDate = expectedReturnDate;
        this.extensionCount     = 0;
        this.kmsRidden          = 0;
        this.status             = RentalStatus.ACTIVE;
        this.damageLabel        = DamageLabel.NONE;
        this.baseRentalCharge   = 0;
        this.extraKmCharge      = 0;
        this.damageCharge       = 0;
        this.totalFine          = 0;
        this.depositRefunded    = 0;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String       getRentalId()           { return rentalId; }
    public String       getBorrowerId()          { return borrowerId; }
    public String       getVehicleId()           { return vehicleId; }
    public String       getVehicleName()         { return vehicleName; }
    public String       getVehicleType()         { return vehicleType; }
    public double       getRentalPricePerDay()   { return rentalPricePerDay; }
    public LocalDate    getRentDate()            { return rentDate; }
    public LocalDate    getExpectedReturnDate()  { return expectedReturnDate; }
    public LocalDate    getActualReturnDate()    { return actualReturnDate; }
    public int          getExtensionCount()      { return extensionCount; }
    public int          getKmsRidden()           { return kmsRidden; }
    public RentalStatus getStatus()              { return status; }
    public DamageLabel  getDamageLabel()         { return damageLabel; }
    public double       getBaseRentalCharge()    { return baseRentalCharge; }
    public double       getExtraKmCharge()       { return extraKmCharge; }
    public double       getDamageCharge()        { return damageCharge; }
    public double       getTotalFine()           { return totalFine; }
    public double       getDepositRefunded()     { return depositRefunded; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setActualReturnDate(LocalDate d)    { this.actualReturnDate = d; }
    public void setStatus(RentalStatus s)            { this.status = s; }
    public void setDamageLabel(DamageLabel d)        { this.damageLabel = d; }
    public void setKmsRidden(int kms)                { this.kmsRidden = kms; }
    public void setBaseRentalCharge(double c)        { this.baseRentalCharge = c; }
    public void setExtraKmCharge(double c)           { this.extraKmCharge = c; }
    public void setDamageCharge(double c)            { this.damageCharge = c; }
    public void setTotalFine(double f)               { this.totalFine = f; }
    public void setDepositRefunded(double d)         { this.depositRefunded = d; }
    public void setExpectedReturnDate(LocalDate d)   { this.expectedReturnDate = d; }
    public void incrementExtension()                 { this.extensionCount++; }

    public long getDurationDays() {
        return ChronoUnit.DAYS.between(rentDate, expectedReturnDate) + 1;
    }

    public void printReceipt() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║           VEHICLE RENTAL SYSTEM - RECEIPT               ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.printf("  Rental ID       : %s%n",   rentalId);
        System.out.printf("  Vehicle         : %s (%s)%n", vehicleName, vehicleType);
        System.out.printf("  Vehicle ID      : %s%n",   vehicleId);
        System.out.printf("  Rent Date       : %s%n",   rentDate.format(FMT));
        System.out.printf("  Expected Return : %s%n",   expectedReturnDate.format(FMT));
        if (actualReturnDate != null)
            System.out.printf("  Actual Return   : %s%n", actualReturnDate.format(FMT));
        System.out.printf("  Status          : %s%n",   status);
        System.out.printf("  KMs Ridden      : %d km%n", kmsRidden);
        System.out.printf("  Damage          : %s%n",   damageLabel);
        System.out.println("  ----------------------------------------------------------");
        System.out.printf("  Base Rental     : Rs %.2f%n", baseRentalCharge);
        if (extraKmCharge > 0)
            System.out.printf("  Extra KM Charge : Rs %.2f (>500km/day surcharge 15%%)%n", extraKmCharge);
        if (damageCharge > 0)
            System.out.printf("  Damage Charge   : Rs %.2f (%s)%n", damageCharge, damageLabel);
        System.out.printf("  Total Fine      : Rs %.2f%n",   totalFine);
        System.out.printf("  Deposit Refunded: Rs %.2f%n",   depositRefunded);
        System.out.println("══════════════════════════════════════════════════════════════");
    }

    public String toSummaryRow() {
        return String.format("| %-8s | %-22s | %-5s | %-12s | %-12s | %-10s | Rs %-8.2f |",
                rentalId, vehicleName, vehicleType,
                rentDate.format(FMT),
                actualReturnDate != null ? actualReturnDate.format(FMT) : "Active",
                status, totalFine);
    }
}
