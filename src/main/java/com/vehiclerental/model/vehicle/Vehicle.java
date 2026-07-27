package com.vehiclerental.model.vehicle;

import com.vehiclerental.util.FormatUtils;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Abstract base class for all vehicles
 * Demonstrates polymorphism - each subclass implements its own rental cost calculation
 */
public abstract class Vehicle {
    private String id;
    private String brand;
    private String model;
    private int year;
    private String licensePlate;
    private double baseRatePerDay;
    private String color;
    private int mileage;
    private String fuelType;
    private VehicleType vehicleType;
    private boolean available;
    private LocalDate lastMaintenance;
    private String notes;
    private LocalDate createdAt;

    protected Vehicle() {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.available = true;
        this.lastMaintenance = LocalDate.now().minusMonths(randomMonths(1, 6));
        this.mileage = 0;
        this.createdAt = LocalDate.now();
    }

    protected Vehicle(String brand, String model, int year, String licensePlate,
                      double baseRatePerDay, String color, int mileage, String fuelType,
                      VehicleType vehicleType) {
        this();
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.licensePlate = licensePlate;
        this.baseRatePerDay = baseRatePerDay;
        this.color = color;
        this.mileage = mileage;
        this.fuelType = fuelType;
        this.vehicleType = vehicleType;
    }

    // ============ ABSTRACT METHODS (Polymorphism) ============

    /**
     * Calculate rental cost for given number of days
     * Each vehicle type has its own pricing logic
     */
    public abstract double calculateRentalCost(int days);

    /**
     * Get insurance rate per day for this vehicle type
     */
    public abstract double getInsuranceRatePerDay();

    /**
     * Get detailed description of vehicle features
     */
    public abstract String getDescription();

    // ============ COMMON METHODS ============

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void markMaintenance() {
        this.lastMaintenance = LocalDate.now();
    }

    public boolean needsMaintenance() {
        return lastMaintenance == null ||
               lastMaintenance.plusMonths(6).isBefore(LocalDate.now()) ||
               mileage > 50000;
    }

    // ============ GETTERS & SETTERS ============

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public double getBaseRatePerDay() { return baseRatePerDay; }
    public void setBaseRatePerDay(double baseRatePerDay) { this.baseRatePerDay = baseRatePerDay; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public LocalDate getLastMaintenance() { return lastMaintenance; }
    public void setLastMaintenance(LocalDate lastMaintenance) { this.lastMaintenance = lastMaintenance; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    // ============ UTILITY METHODS ============

    private int randomMonths(int min, int max) {
        return min + new java.util.Random().nextInt(max - min + 1);
    }

    public String getShortDescription() {
        return String.format("%d %s %s (%s)", year, brand, model, vehicleType.getDisplayName());
    }

    @Override
    public String toString() {
        return String.format("%s %s %s - %s/day",
            year, brand, model, FormatUtils.formatCurrency(baseRatePerDay));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vehicle vehicle = (Vehicle) obj;
        return id != null && id.equals(vehicle.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}