package com.vehiclerental.model.vehicle;

import com.vehiclerental.util.FormatUtils;

/**
 * Van Vehicle Type
 * Commercial and passenger vans for cargo or group transport
 */
public class Van extends Vehicle {
    private String vanType;            // CARGO, PASSENGER, MINIVAN
    private int cargoVolume;           // cubic feet
    private int seatingCapacity;       // 2, 3, 5, 8, 12, 15
    private boolean hasSlidingDoor;
    private boolean hasRearAC;
    private boolean hasPartition;
    private int maxPayload;            // lbs
    private boolean hasRoofRack;

    public Van() {
        super();
        setVehicleType(VehicleType.VAN);
    }

    public Van(String brand, String model, int year, String licensePlate,
               double baseRatePerDay, String color, int mileage, String fuelType,
               int cargoVolume, int seatingCapacity, boolean hasSlidingDoor,
               boolean hasRearAC, String vanType) {
        super(brand, model, year, licensePlate, baseRatePerDay, color, mileage, fuelType, VehicleType.VAN);
        this.cargoVolume = cargoVolume;
        this.seatingCapacity = seatingCapacity;
        this.hasSlidingDoor = hasSlidingDoor;
        this.hasRearAC = hasRearAC;
        this.vanType = vanType;
        this.hasPartition = "CARGO".equalsIgnoreCase(vanType);
        this.maxPayload = "CARGO".equalsIgnoreCase(vanType) ? 3500 : 1500;
        this.hasRoofRack = false;
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = getBaseRatePerDay() * days;

        // Van type pricing
        switch (vanType.toUpperCase()) {
            case "CARGO" -> {
                cost += (cargoVolume / 10.0) * days * 1.5; // Per 10 cu ft
                // Commercial discount for long term
                if (days >= 30) cost *= 0.80;
            }
            case "PASSENGER" -> {
                cost += seatingCapacity * days * 3; // $3 per seat per day
                if (days >= 7) cost *= 0.90; // 10% weekly discount
            }
            case "MINIVAN" -> {
                cost *= 1.15; // Premium for family features
                if (days >= 7) cost *= 0.85; // 15% weekly discount
            }
        }

        // Features
        if (hasSlidingDoor) cost += days * 5;
        if (hasRearAC) cost += days * 8;
        if (hasPartition) cost += days * 3; // Commercial feature
        if (hasRoofRack) cost += days * 6;

        // Fuel type
        if ("DIESEL".equalsIgnoreCase(getFuelType())) {
            cost *= 1.10; // Diesel premium
        } else if ("ELECTRIC".equalsIgnoreCase(getFuelType())) {
            cost *= 1.25;
        }

        // Short-term premium
        if (days <= 2) {
            cost *= 1.20;
        }

        return Math.round(cost * 100.0) / 100.0;
    }

    @Override
    public double getInsuranceRatePerDay() {
        double base = 30.0; // Higher base for commercial vehicles
        if ("CARGO".equalsIgnoreCase(vanType)) base += 10;
        if (seatingCapacity >= 12) base += 15; // Large passenger van
        if (getBaseRatePerDay() > 100) base += 10;
        return base;
    }

    @Override
    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s Van, %d seats, %d cu ft cargo", vanType, seatingCapacity, cargoVolume));
        if (hasSlidingDoor) sb.append(", sliding door");
        if (hasRearAC) sb.append(", rear A/C");
        if (hasPartition) sb.append(", cargo partition");
        if (hasRoofRack) sb.append(", roof rack");
        sb.append(String.format(". %s, max payload %s lbs, %s km.",
                getFuelType(), FormatUtils.formatNumber(maxPayload), FormatUtils.formatNumber(getMileage())));
        return sb.toString();
    }

    // ============ GETTERS & SETTERS ============

    public String getVanType() { return vanType; }
    public void setVanType(String vanType) { this.vanType = vanType; }

    public int getCargoVolume() { return cargoVolume; }
    public void setCargoVolume(int cargoVolume) { this.cargoVolume = cargoVolume; }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public boolean isHasSlidingDoor() { return hasSlidingDoor; }
    public void setHasSlidingDoor(boolean hasSlidingDoor) { this.hasSlidingDoor = hasSlidingDoor; }

    public boolean isHasRearAC() { return hasRearAC; }
    public void setHasRearAC(boolean hasRearAC) { this.hasRearAC = hasRearAC; }

    public boolean isHasPartition() { return hasPartition; }
    public void setHasPartition(boolean hasPartition) { this.hasPartition = hasPartition; }

    public int getMaxPayload() { return maxPayload; }
    public void setMaxPayload(int maxPayload) { this.maxPayload = maxPayload; }

    public boolean isHasRoofRack() { return hasRoofRack; }
    public void setHasRoofRack(boolean hasRoofRack) { this.hasRoofRack = hasRoofRack; }
}