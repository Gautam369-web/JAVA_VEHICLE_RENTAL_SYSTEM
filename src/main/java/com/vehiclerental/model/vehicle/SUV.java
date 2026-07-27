package com.vehiclerental.model.vehicle;

import com.vehiclerental.util.FormatUtils;

/**
 * SUV Vehicle Type
 * Sport Utility Vehicles with higher ground clearance and optional 4WD
 */
public class SUV extends Vehicle {
    private String sizeCategory;      // COMPACT, MID_SIZE, FULL_SIZE
    private int seatingCapacity;      // 5 or 7
    private boolean fourWheelDrive;
    private boolean hasThirdRow;
    private boolean hasRoofRack;
    private boolean hasTowPackage;
    private int towingCapacity;       // in lbs
    private boolean hasPanoramicRoof;
    private boolean hasLeatherSeats;

    public SUV() {
        super();
        setVehicleType(VehicleType.SUV);
    }

    public SUV(String brand, String model, int year, String licensePlate,
               double baseRatePerDay, String color, int mileage, String fuelType,
               String sizeCategory, boolean fourWheelDrive, boolean hasThirdRow,
               boolean hasRoofRack, int towingCapacity) {
        super(brand, model, year, licensePlate, baseRatePerDay, color, mileage, fuelType, VehicleType.SUV);
        this.sizeCategory = sizeCategory;
        this.fourWheelDrive = fourWheelDrive;
        this.hasThirdRow = hasThirdRow;
        this.hasRoofRack = hasRoofRack;
        this.hasTowPackage = towingCapacity > 0;
        this.towingCapacity = towingCapacity;
        this.hasPanoramicRoof = false;
        this.hasLeatherSeats = getBaseRatePerDay() > 100;
        this.seatingCapacity = hasThirdRow ? 7 : 5;
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = getBaseRatePerDay() * days;

        // Size category pricing
        switch (sizeCategory.toUpperCase()) {
            case "COMPACT" -> cost *= 1.0;
            case "MID_SIZE" -> cost *= 1.25;
            case "FULL_SIZE" -> cost *= 1.5;
        }

        // Feature surcharges
        if (fourWheelDrive) cost += days * 15;
        if (hasThirdRow) cost += days * 10;
        if (hasRoofRack) cost += days * 8;
        if (hasTowPackage) cost += days * 12;
        if (hasPanoramicRoof) cost += days * 8;
        if (hasLeatherSeats) cost += days * 8;

        // Fuel type
        if ("HYBRID".equalsIgnoreCase(getFuelType())) {
            cost *= 1.05;
        } else if ("ELECTRIC".equalsIgnoreCase(getFuelType())) {
            cost *= 1.20;
        }

        // Short-term premium (weekend rentals)
        if (days <= 2) {
            cost *= 1.15;
        }

        // Weekly discount
        if (days >= 7) {
            cost *= 0.88; // 12% weekly discount
        }

        // Monthly discount
        if (days >= 30) {
            cost *= 0.75; // 25% monthly discount
        }

        return Math.round(cost * 100.0) / 100.0;
    }

    @Override
    public double getInsuranceRatePerDay() {
        double base = 25.0;
        if ("FULL_SIZE".equalsIgnoreCase(sizeCategory)) base += 10;
        if (fourWheelDrive) base += 5;
        if (getBaseRatePerDay() > 120) base += 10; // Luxury surcharge
        return base;
    }

    @Override
    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s SUV, %d seats", sizeCategory, seatingCapacity));
        if (fourWheelDrive) sb.append(", 4WD");
        if (hasThirdRow) sb.append(", 3rd row");
        if (hasRoofRack) sb.append(", roof rack");
        if (hasTowPackage) sb.append(String.format(", tow package (%s lbs)", FormatUtils.formatNumber(towingCapacity)));
        if (hasPanoramicRoof) sb.append(", panoramic roof");
        if (hasLeatherSeats) sb.append(", leather");
        sb.append(String.format(". %s, %s km.", getFuelType(), FormatUtils.formatNumber(getMileage())));
        return sb.toString();
    }

    // ============ GETTERS & SETTERS ============

    public String getSizeCategory() { return sizeCategory; }
    public void setSizeCategory(String sizeCategory) { this.sizeCategory = sizeCategory; }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public boolean isFourWheelDrive() { return fourWheelDrive; }
    public void setFourWheelDrive(boolean fourWheelDrive) { this.fourWheelDrive = fourWheelDrive; }

    public boolean isHasThirdRow() { return hasThirdRow; }
    public void setHasThirdRow(boolean hasThirdRow) { this.hasThirdRow = hasThirdRow; }

    public boolean isHasRoofRack() { return hasRoofRack; }
    public void setHasRoofRack(boolean hasRoofRack) { this.hasRoofRack = hasRoofRack; }

    public boolean isHasTowPackage() { return hasTowPackage; }
    public void setHasTowPackage(boolean hasTowPackage) { this.hasTowPackage = hasTowPackage; }

    public int getTowingCapacity() { return towingCapacity; }
    public void setTowingCapacity(int towingCapacity) { this.towingCapacity = towingCapacity; }

    public boolean isHasPanoramicRoof() { return hasPanoramicRoof; }
    public void setHasPanoramicRoof(boolean hasPanoramicRoof) { this.hasPanoramicRoof = hasPanoramicRoof; }

    public boolean isHasLeatherSeats() { return hasLeatherSeats; }
    public void setHasLeatherSeats(boolean hasLeatherSeats) { this.hasLeatherSeats = hasLeatherSeats; }
}