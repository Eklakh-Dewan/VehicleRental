package models;

import java.time.LocalDate;

public abstract class Vehicle {

    public enum VehicleType { CAR, BIKE }

    protected String      vehicleId;
    protected String      name;
    protected String      numberPlate;
    protected VehicleType type;
    protected double      rentalPricePerDay;
    protected int         availableCount;
    protected int         totalKmsRun;         // cumulative KMs across all rentals
    protected int         kmsSinceLastService; // resets on each service
    protected LocalDate   lastServiceDate;
    protected boolean     isAvailable;         // false if under service / deleted

    public Vehicle(String vehicleId, String name, String numberPlate,
                   VehicleType type, double rentalPricePerDay, int availableCount) {
        this.vehicleId           = vehicleId;
        this.name                = name;
        this.numberPlate         = numberPlate;
        this.type                = type;
        this.rentalPricePerDay   = rentalPricePerDay;
        this.availableCount      = availableCount;
        this.totalKmsRun         = 0;
        this.kmsSinceLastService = 0;
        this.lastServiceDate     = LocalDate.now();
        this.isAvailable         = true;
    }

    // ── Abstract ──────────────────────────────────────────────────────────────
    public abstract int  getServiceIntervalKms();
    public abstract boolean needsService();

    // ── Getters ───────────────────────────────────────────────────────────────
    public String      getVehicleId()           { return vehicleId; }
    public String      getName()                { return name; }
    public String      getNumberPlate()         { return numberPlate; }
    public VehicleType getType()                { return type; }
    public double      getRentalPricePerDay()   { return rentalPricePerDay; }
    public int         getAvailableCount()      { return availableCount; }
    public int         getTotalKmsRun()         { return totalKmsRun; }
    public int         getKmsSinceLastService() { return kmsSinceLastService; }
    public LocalDate   getLastServiceDate()     { return lastServiceDate; }
    public boolean     isAvailable()            { return isAvailable && !needsService() && availableCount > 0; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setName(String name)                          { this.name = name; }
    public void setNumberPlate(String np)                     { this.numberPlate = np; }
    public void setRentalPricePerDay(double price)            { this.rentalPricePerDay = price; }
    public void setAvailableCount(int count)                  { this.availableCount = count; }
    public void setIsAvailable(boolean available)             { this.isAvailable = available; }
    public void decrementAvailable()                          { if (availableCount > 0) availableCount--; }
    public void incrementAvailable()                          { availableCount++; }

    public void addKms(int kms) {
        this.totalKmsRun         += kms;
        this.kmsSinceLastService += kms;
    }

    public void performService() {
        this.kmsSinceLastService = 0;
        this.lastServiceDate     = LocalDate.now();
        System.out.println("  ✔ Vehicle serviced: " + name + " | Total KMs: " + totalKmsRun);
    }

    public String toTableRow() {
        String status = needsService() ? "SERVICE DUE" : (isAvailable() ? "Available" : "Unavailable");
        return String.format("| %-8s | %-22s | %-12s | %-5s | Rs %-8.2f | %-5d | %-11s | %-6d kms |",
                vehicleId, name, numberPlate, type, rentalPricePerDay,
                availableCount, status, kmsSinceLastService);
    }
}
