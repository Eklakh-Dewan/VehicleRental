# 🚗 Vehicle Rental System — Java Console Project

A monolith console-based Vehicle Rental System covering all 5 modules from the specification.

---

## 📁 Project Structure

```
VehicleRental/
└── src/
    ├── Main.java
    ├── models/
    │   ├── User.java           ← Abstract base
    │   ├── Admin.java
    │   ├── Borrower.java       ← Security deposit, active rental slots
    │   ├── Vehicle.java        ← Abstract base (service KMs, availability)
    │   ├── Car.java            ← 3000 KM service, Rs 10,000 min deposit
    │   ├── Bike.java           ← 1500 KM service, Rs 3,000 min deposit
    │   └── Rental.java         ← Full rental lifecycle with fines
    ├── services/
    │   ├── DataStore.java      ← In-memory store, seeded data
    │   ├── AuthService.java    ← Login + Borrower registration
    │   ├── InventoryService.java
    │   ├── RentalService.java  ← Rent / Return / Extend / Exchange / Lost
    │   └── ReportService.java  ← 4 admin reports
    └── menus/
        ├── AdminMenu.java
        └── BorrowerMenu.java
```

---

## 🚀 Build & Run (Windows)

```cmd
cd VehicleRental
mkdir out
javac -d out -sourcepath src src\Main.java src\models\*.java src\services\*.java src\menus\*.java
java -cp out Main
```

### Linux / macOS
```bash
mkdir -p out
find src -name "*.java" | xargs javac -d out -sourcepath src
java -cp out Main
```

---

## 🔑 Default Credentials

| Role     | Email                | Password   |
|----------|----------------------|------------|
| Admin    | admin@rental.com     | admin123   |
| Admin    | divya@rental.com     | divya123   |
| Borrower | karan@gmail.com      | karan123   |
| Borrower | sneha@gmail.com      | sneha123   |
| Borrower | arjun@gmail.com      | arjun123   |

---

## 📦 Modules Implemented

### Module A — Authentication & Signup
- Login for Admin and Borrower (email + password)
- Borrower self-registration (Rs 30,000 security deposit auto-loaded)

### Module B — Vehicle Inventory (Admin)
- Add / Modify / Delete Cars and Bikes
- Service a vehicle (resets KM counter)
- View sorted by Name or Available Count
- Search by vehicle name or number plate
- Configurable security deposit thresholds (Car / Bike)

### Module C — Renting a Vehicle
- Browse catalogue (unserviced vehicles hidden automatically)
- Rent by Vehicle ID
- One Car + One Bike limit enforced per borrower
- Security deposit check (Car ≥ Rs 10,000 / Bike ≥ Rs 3,000)
- Same-day return policy enforced

### Module D — Fines & Regulations
| Rule | Detail |
|---|---|
| Base deposit | Rs 30,000 per borrower |
| Extra KM charge | >500 km/day → +15% of base rental |
| Damage — LOW | 20% of base charge |
| Damage — MEDIUM | 50% of base charge |
| Damage — HIGH | 75% of base charge |
| Car service interval | Every 3,000 KMs |
| Bike service interval | Every 1,500 KMs |
| Unserviced vehicles | Hidden from catalogue |
| Fine payment | Cash or deducted from security deposit |
| Extensions | Up to 2 consecutive only |
| Transaction options | Extend / Exchange / Mark Lost per rental |

### Module E — Reports
**Admin reports:**
1. Vehicles due for service
2. All vehicles sorted by rental price
3. Search by name + filter by CAR / BIKE
4. Currently rented vs never rented

**Borrower reports:**
1. Full rental history (with drill-down to receipt)

---

## 💡 Design Notes

- `Vehicle` is abstract → `Car` and `Bike` override `needsService()` and `getServiceIntervalKms()`
- `Rental` snapshots price at booking time, so price changes don't affect active rentals
- Exchange creates a new Rental record for the swapped vehicle
- Marking a vehicle Lost removes it from the fleet and forfeits full deposit


### Output Screen shot
![alt text](image.png)
![alt text](image-1.png)
![alt text](image-2.png)
![alt text](image-3.png)
![alt text](image-4.png)
![alt text](image-5.png)
