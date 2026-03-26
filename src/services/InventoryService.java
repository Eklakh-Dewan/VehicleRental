package services;

import models.*;
import java.util.*;
import java.util.stream.*;

public class InventoryService {

    // ── Add Vehicles ──────────────────────────────────────────────────────────

    public void addCar(String name, String plate, double price, int count,
                       String fuel, int seats) {
        String id = DataStore.nextVehicleId();
        Car car = new Car(id, name, plate, price, count, fuel, seats);
        DataStore.addVehiclePub(car);
        System.out.println("  ✔ Car added! ID: " + id);
    }

    public void addBike(String name, String plate, double price, int count, String bikeType) {
        String id = DataStore.nextVehicleId();
        Bike bike = new Bike(id, name, plate, price, count, bikeType);
        DataStore.addVehiclePub(bike);
        System.out.println("  ✔ Bike added! ID: " + id);
    }

    // ── Modify ────────────────────────────────────────────────────────────────

    public void modifyVehicle(String vehicleId, String newName, Double newPrice,
                               Integer newCount, String newPlate) {
        Vehicle v = DataStore.findVehicleById(vehicleId);
        if (v == null) { System.out.println("  ✘ Vehicle not found."); return; }
        if (newName  != null && !newName.isBlank())  v.setName(newName);
        if (newPrice != null && newPrice > 0)         v.setRentalPricePerDay(newPrice);
        if (newCount != null && newCount >= 0)        v.setAvailableCount(newCount);
        if (newPlate != null && !newPlate.isBlank())  v.setNumberPlate(newPlate);
        System.out.println("  ✔ Vehicle updated: " + v.getName());
    }

    public void deleteVehicle(String vehicleId) {
        Vehicle v = DataStore.findVehicleById(vehicleId);
        if (v == null) { System.out.println("  ✘ Vehicle not found."); return; }
        DataStore.removeVehicle(vehicleId);
        System.out.println("  ✔ Vehicle deleted: " + v.getName());
    }

    public void serviceVehicle(String vehicleId) {
        Vehicle v = DataStore.findVehicleById(vehicleId);
        if (v == null) { System.out.println("  ✘ Vehicle not found."); return; }
        v.performService();
    }

    // ── Change Deposit Thresholds ─────────────────────────────────────────────

    public void setCarMinDeposit(double amt)  {
        DataStore.setCarMinDeposit(amt);
        System.out.printf("  ✔ Car minimum security deposit set to Rs %.2f%n", amt);
    }

    public void setBikeMinDeposit(double amt) {
        DataStore.setBikeMinDeposit(amt);
        System.out.printf("  ✔ Bike minimum security deposit set to Rs %.2f%n", amt);
    }

    // ── Listings ──────────────────────────────────────────────────────────────

    public List<Vehicle> allSortedByName() {
        return DataStore.getVehicles().values().stream()
                .sorted(Comparator.comparing(Vehicle::getName))
                .collect(Collectors.toList());
    }

    public List<Vehicle> allSortedByCount() {
        return DataStore.getVehicles().values().stream()
                .sorted(Comparator.comparingInt(Vehicle::getAvailableCount).reversed())
                .collect(Collectors.toList());
    }

    public List<Vehicle> allSortedByPrice() {
        return DataStore.getVehicles().values().stream()
                .sorted(Comparator.comparingDouble(Vehicle::getRentalPricePerDay))
                .collect(Collectors.toList());
    }

    public List<Vehicle> searchByName(String kw) {
        String k = kw.toLowerCase();
        return DataStore.getVehicles().values().stream()
                .filter(v -> v.getName().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public List<Vehicle> searchByPlate(String plate) {
        String p = plate.toLowerCase();
        return DataStore.getVehicles().values().stream()
                .filter(v -> v.getNumberPlate().toLowerCase().contains(p))
                .collect(Collectors.toList());
    }

    public List<Vehicle> filterByType(Vehicle.VehicleType type) {
        return DataStore.getVehicles().values().stream()
                .filter(v -> v.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Vehicle> availableForRent() {
        return DataStore.getVehicles().values().stream()
                .filter(Vehicle::isAvailable)
                .sorted(Comparator.comparing(Vehicle::getName))
                .collect(Collectors.toList());
    }

    public List<Vehicle> dueForService() {
        return DataStore.getVehicles().values().stream()
                .filter(Vehicle::needsService)
                .collect(Collectors.toList());
    }

    // ── Print Helpers ─────────────────────────────────────────────────────────

    public void printVehicleTable(List<Vehicle> list) {
        if (list.isEmpty()) { System.out.println("  (No vehicles found)"); return; }
        printVehicleHeader();
        list.forEach(v -> System.out.println("  " + v.toTableRow()));
        printVehicleHeader();
    }

    private void printVehicleHeader() {
        System.out.println("  +----------+------------------------+--------------+------+------------+-------+--------------+----------+");
        System.out.println("  | ID       | Name                   | Plate        | Type | Price/Day  | Count | Status       | KMS      |");
        System.out.println("  +----------+------------------------+--------------+------+------------+-------+--------------+----------+");
    }
}
