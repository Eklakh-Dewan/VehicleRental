package models;

public class Car extends Vehicle {

    public static final int    SERVICE_INTERVAL_KMS = 3000;
    public static final double MIN_SECURITY_DEPOSIT = 10000.0;

    private String fuelType;   // Petrol / Diesel / Electric
    private int    seatingCap;

    public Car(String vehicleId, String name, String numberPlate,
               double rentalPricePerDay, int availableCount,
               String fuelType, int seatingCap) {
        super(vehicleId, name, numberPlate, VehicleType.CAR, rentalPricePerDay, availableCount);
        this.fuelType   = fuelType;
        this.seatingCap = seatingCap;
    }

    @Override public int     getServiceIntervalKms() { return SERVICE_INTERVAL_KMS; }
    @Override public boolean needsService()           { return kmsSinceLastService >= SERVICE_INTERVAL_KMS; }

    public String getFuelType()   { return fuelType; }
    public int    getSeatingCap() { return seatingCap; }
    public void   setFuelType(String f)   { this.fuelType = f; }
    public void   setSeatingCap(int cap)  { this.seatingCap = cap; }

    @Override
    public String toTableRow() {
        String status = needsService() ? "SERVICE DUE" : (isAvailable() ? "Available" : "Unavailable");
        return String.format("| %-8s | %-22s | %-12s | CAR  | Rs %-8.2f | %-5d | %-8s | %-7d | %-11s | %-4d kms |",
                vehicleId, name, numberPlate, rentalPricePerDay,
                availableCount, fuelType, seatingCap, status, kmsSinceLastService);
    }
}
