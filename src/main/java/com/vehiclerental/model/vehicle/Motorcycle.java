package com.vehiclerental.model.vehicle;

import com.vehiclerental.util.FormatUtils;

/**
 * Motorcycle Vehicle Type
 * Two-wheeled vehicles with unique pricing by engine displacement and type
 */
public class Motorcycle extends Vehicle {
    private int engineDisplacement;       // CC (cubic centimeters)
    private String motorcycleType;        // SPORT, CRUISER, TOURING, ADVENTURE, SCOOTER
    private boolean hasABS;
    private boolean hasSidecar;
    private boolean isElectric;
    private int seatHeight;               // mm
    private int fuelCapacity;             // liters

    public Motorcycle() {
        super();
        setVehicleType(VehicleType.MOTORCYCLE);
    }

    public Motorcycle(String brand, String model, int year, String licensePlate,
                      double baseRatePerDay, String color, int mileage, String fuelType,
                      int engineDisplacement, String motorcycleType, boolean hasABS,
                      boolean hasSidecar) {
        super(brand, model, year, licensePlate, baseRatePerDay, color, mileage, fuelType, VehicleType.MOTORCYCLE);
        this.engineDisplacement = engineDisplacement;
        this.motorcycleType = motorcycleType;
        this.hasABS = hasABS;
        this.hasSidecar = hasSidecar;
        this.isElectric = "ELECTRIC".equalsIgnoreCase(fuelType);
        this.seatHeight = isElectric ? 780 : 800;
        this.fuelCapacity = isElectric ? 0 : 15;
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = getBaseRatePerDay() * days;

        // Engine displacement tiers
        if (engineDisplacement <= 300) {
            cost *= 0.85; // Discount for small bikes
        } else if (engineDisplacement <= 600) {
            cost *= 1.0;
        } else if (engineDisplacement <= 1000) {
            cost *= 1.25;
        } else if (engineDisplacement <= 1500) {
            cost *= 1.50;
        } else {
            cost *= 1.75;
        }

        // Type-based pricing
        switch (motorcycleType.toUpperCase()) {
            case "SPORT" -> cost *= 1.20;
            case "CRUISER" -> cost *= 1.15;
            case "TOURING" -> cost *= 1.25;
            case "ADVENTURE" -> cost *= 1.18;
            case "SCOOTER" -> cost *= 0.70; // Big discount for scooters
        }

        // Features
        if (hasABS) cost += days * 5;
        if (hasSidecar) cost += days * 25;
        if (isElectric) cost *= 1.15; // Electric premium

        // Short-term premium
        if (days == 1) cost *= 1.30;
        else if (days <= 2) cost *= 1.15;

        // Weekly discount
        if (days >= 7) cost *= 0.85;

        // Monthly discount
        if (days >= 30) cost *= 0.70;

        return Math.round(cost * 100.0) / 100.0;
    }

    @Override
    public double getInsuranceRatePerDay() {
        double base = 20.0;
        if (engineDisplacement > 1000) base += 10;
        if (engineDisplacement > 1500) base += 10;
        if ("TOURING".equalsIgnoreCase(motorcycleType)) base += 10;
        if (hasSidecar) base += 15;
        if (getBaseRatePerDay() > 100) base += 10;
        return base;
    }

    @Override
    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%dcc %s", engineDisplacement, motorcycleType));
        if (isElectric) sb.append(", Electric");
        if (hasABS) sb.append(", ABS");
        if (hasSidecar) sb.append(", Sidecar");
        if (fuelCapacity > 0) {
            sb.append(String.format(", %dL tank", fuelCapacity));
        }
        sb.append(String.format(", seat ht %dmm, %s km.", seatHeight, FormatUtils.formatNumber(getMileage())));
        return sb.toString();
    }

    // ============ GETTERS & SETTERS ============

    public int getEngineDisplacement() { return engineDisplacement; }
    public void setEngineDisplacement(int engineDisplacement) { this.engineDisplacement = engineDisplacement; }

    public String getMotorcycleType() { return motorcycleType; }
    public void setMotorcycleType(String motorcycleType) { this.motorcycleType = motorcycleType; }

    public boolean isHasABS() { return hasABS; }
    public void setHasABS(boolean hasABS) { this.hasABS = hasABS; }

    public boolean isHasSidecar() { return hasSidecar; }
    public void setHasSidecar(boolean hasSidecar) { this.hasSidecar = hasSidecar; }

    public boolean isElectric() { return isElectric; }
    public void setElectric(boolean electric) { isElectric = electric; }

    public int getSeatHeight() { return seatHeight; }
    public void setSeatHeight(int seatHeight) { this.seatHeight = seatHeight; }

    public int getFuelCapacity() { return fuelCapacity; }
    public void setFuelCapacity(int fuelCapacity) { this.fuelCapacity = fuelCapacity; }
}