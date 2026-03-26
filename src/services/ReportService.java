package services;

import models.*;
import java.util.*;
import java.util.stream.*;

public class ReportService {

    // ── Report 1: Due for Service ─────────────────────────────────────────────
    public void reportDueForService() {
        List<Vehicle> due = DataStore.getVehicles().values().stream()
                .filter(Vehicle::needsService)
                .sorted(Comparator.comparingInt(Vehicle::getKmsSinceLastService).reversed())
                .collect(Collectors.toList());

        System.out.println("\n  🔧 VEHICLES DUE FOR SERVICE");
        printHeader();
        if (due.isEmpty()) System.out.println("  | All vehicles are within service limits.                                          |");
        else due.forEach(v -> System.out.println("  " + v.toTableRow()));
        printHeader();
    }

    // ── Report 2: All Vehicles Sorted by Rental Price ─────────────────────────
    public void reportByRentalPrice() {
        List<Vehicle> sorted = DataStore.getVehicles().values().stream()
                .sorted(Comparator.comparingDouble(Vehicle::getRentalPricePerDay))
                .collect(Collectors.toList());
        System.out.println("\n  💰 ALL VEHICLES SORTED BY RENTAL PRICE");
        printHeader();
        sorted.forEach(v -> System.out.println("  " + v.toTableRow()));
        printHeader();
    }

    // ── Report 3: Search by Name / Filter by Type ─────────────────────────────
    public void reportSearchAndFilter(String keyword, String typeFilter) {
        Stream<Vehicle> stream = DataStore.getVehicles().values().stream();
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.toLowerCase();
            stream = stream.filter(v -> v.getName().toLowerCase().contains(kw));
        }
        if ("CAR".equalsIgnoreCase(typeFilter)) {
            stream = stream.filter(v -> v.getType() == Vehicle.VehicleType.CAR);
        } else if ("BIKE".equalsIgnoreCase(typeFilter)) {
            stream = stream.filter(v -> v.getType() == Vehicle.VehicleType.BIKE);
        }
        List<Vehicle> result = stream.collect(Collectors.toList());
        System.out.println("\n  🔍 SEARCH RESULTS");
        printHeader();
        if (result.isEmpty()) System.out.println("  | No vehicles matched your search.                                                 |");
        else result.forEach(v -> System.out.println("  " + v.toTableRow()));
        printHeader();
    }

    // ── Report 4: Rented vs Never Rented ─────────────────────────────────────
    public void reportRentedVsNeverRented() {
        Set<String> everRentedIds = DataStore.getRentals().stream()
                .map(Rental::getVehicleId)
                .collect(Collectors.toSet());

        Set<String> currentlyRentedIds = DataStore.getRentals().stream()
                .filter(r -> r.getStatus() == Rental.RentalStatus.ACTIVE)
                .map(Rental::getVehicleId)
                .collect(Collectors.toSet());

        System.out.println("\n  📊 RENTED vs NEVER RENTED VEHICLES");

        System.out.println("\n  Currently Rented Out:");
        printHeader();
        DataStore.getVehicles().values().stream()
                .filter(v -> currentlyRentedIds.contains(v.getVehicleId()))
                .forEach(v -> System.out.println("  " + v.toTableRow()));

        System.out.println("\n  Never Been Rented:");
        printHeader();
        List<Vehicle> neverRented = DataStore.getVehicles().values().stream()
                .filter(v -> !everRentedIds.contains(v.getVehicleId()))
                .collect(Collectors.toList());
        if (neverRented.isEmpty()) System.out.println("  | All vehicles have been rented at least once.                                     |");
        else neverRented.forEach(v -> System.out.println("  " + v.toTableRow()));
        printHeader();
    }

    private void printHeader() {
        System.out.println("  +----------+------------------------+--------------+------+------------+-------+--------------+----------+");
        System.out.println("  | ID       | Name                   | Plate        | Type | Price/Day  | Count | Status       | KMS      |");
        System.out.println("  +----------+------------------------+--------------+------+------------+-------+--------------+----------+");
    }
}
