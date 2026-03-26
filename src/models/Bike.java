package models;

public class Bike extends Vehicle {

    public static final int    SERVICE_INTERVAL_KMS = 1500;
    public static final double MIN_SECURITY_DEPOSIT = 3000.0;

    private String bikeType; // Sports / Cruiser / Commuter / Scooter

    public Bike(String vehicleId, String name, String numberPlate,
                double rentalPricePerDay, int availableCount, String bikeType) {
        super(vehicleId, name, numberPlate, VehicleType.BIKE, rentalPricePerDay, availableCount);
        this.bikeType = bikeType;
    }

    @Override public int     getServiceIntervalKms() { return SERVICE_INTERVAL_KMS; }
    @Override public boolean needsService()           { return kmsSinceLastService >= SERVICE_INTERVAL_KMS; }

    public String getBikeType()           { return bikeType; }
    public void   setBikeType(String t)   { this.bikeType = t; }

    @Override
    public String toTableRow() {
        String status = needsService() ? "SERVICE DUE" : (isAvailable() ? "Available" : "Unavailable");
        return String.format("| %-8s | %-22s | %-12s | BIKE | Rs %-8.2f | %-5d | %-12s | %-11s | %-4d kms |",
                vehicleId, name, numberPlate, rentalPricePerDay,
                availableCount, bikeType, status, kmsSinceLastService);
    }
}
