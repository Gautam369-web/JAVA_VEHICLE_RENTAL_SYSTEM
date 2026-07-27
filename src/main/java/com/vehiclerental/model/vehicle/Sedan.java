package com.vehiclerental.model.vehicle;

import com.vehiclerental.util.FormatUtils;

/**
 * Sedan Vehicle Type
 * Standard 4-door passenger cars
 */
public class Sedan extends Vehicle {
    private int doors;
    private String bodyStyle;       // SEDAN, COUPE, HATCHBACK
    private String transmissionType; // AUTOMATIC, MANUAL, CVT
    private boolean hasSunroof;
    private boolean hasLeatherSeats;
    private boolean hasHeatedSeats;
    private boolean hasNavigation;
    private boolean isHybrid;

    public Sedan() {
        super();
        setVehicleType(VehicleType.SEDAN);
    }

    public Sedan(String brand, String model, int year, String licensePlate,
                 double baseRatePerDay, String color, int mileage, String fuelType,
                 int doors, String bodyStyle, String transmissionType,
                 boolean hasSunroof, boolean hasLeatherSeats) {
        super(brand, model, year, licensePlate, baseRatePerDay, color, mileage, fuelType, VehicleType.SEDAN);
        this.doors = doors;
        this.bodyStyle = bodyStyle;
        this.transmissionType = transmissionType;
        this.hasSunroof = hasSunroof;
        this.hasLeatherSeats = hasLeatherSeats;
        this.hasHeatedSeats = hasLeatherSeats; // Usually together
        this.hasNavigation = hasSunroof || hasLeatherSeats; // Premium package
        this.isHybrid = "HYBRID".equalsIgnoreCase(fuelType);
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = getBaseRatePerDay() * days;

        // Luxury feature surcharges
        if (hasSunroof) cost += days * 5;
        if (hasLeatherSeats) cost += days * 8;
        if (hasNavigation) cost += days * 3;
        if (hasHeatedSeats) cost += days * 2;

        // Transmission type
        if ("AUTOMATIC".equalsIgnoreCase(transmissionType)) {
            cost *= 1.05; // 5% premium for automatic
        }

        // Fuel type adjustments
        if (isHybrid) {
            cost *= 0.95; // 5% discount for hybrid eco-friendly
        } else if ("ELECTRIC".equalsIgnoreCase(getFuelType())) {
            cost *= 1.15; // 15% premium for electric
        }

        // Body style premium
        if ("COUPE".equalsIgnoreCase(bodyStyle)) {
            cost *= 1.10; // 10% sport premium
        } else if ("HATCHBACK".equalsIgnoreCase(bodyStyle)) {
            cost *= 1.03; // Slight utility premium
        }

        // Weekly discount
        if (days >= 7) {
            cost *= 0.90; // 10% weekly discount
        }

        // Monthly discount
        if (days >= 30) {
            cost *= 0.80; // 20% monthly discount
        }

        return Math.round(cost * 100.0) / 100.0;
    }

    @Override
    public double getInsuranceRatePerDay() {
        double base = 15.0;
        if (hasLeatherSeats) base += 5;
        if ("COUPE".equalsIgnoreCase(bodyStyle)) base += 5;
        if (getBaseRatePerDay() > 80) base += 10; // Luxury vehicle surcharge
        return base;
    }

    @Override
    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%d-door %s", doors, bodyStyle.toLowerCase()));
        sb.append(String.format(" with %s transmission", transmissionType.toLowerCase()));

        if (hasSunroof) sb.append(", sunroof");
        if (hasLeatherSeats) sb.append(", leather seats");
        if (hasHeatedSeats) sb.append(", heated seats");
        if (hasNavigation) sb.append(", navigation");
        if (isHybrid) sb.append(", hybrid");

        sb.append(String.format(". Mileage: %s km.", FormatUtils.formatNumber(getMileage())));
        return sb.toString();
    }

    // ============ GETTERS & SETTERS ============

    public int getDoors() { return doors; }
    public void setDoors(int doors) { this.doors = doors; }

    public String getBodyStyle() { return bodyStyle; }
    public void setBodyStyle(String bodyStyle) { this.bodyStyle = bodyStyle; }

    public String getTransmissionType() { return transmissionType; }
    public void setTransmissionType(String transmissionType) { this.transmissionType = transmissionType; }

    public boolean isHasSunroof() { return hasSunroof; }
    public void setHasSunroof(boolean hasSunroof) { this.hasSunroof = hasSunroof; }

    public boolean isHasLeatherSeats() { return hasLeatherSeats; }
    public void setHasLeatherSeats(boolean hasLeatherSeats) { this.hasLeatherSeats = hasLeatherSeats; }

    public boolean isHasHeatedSeats() { return hasHeatedSeats; }
    public void setHasHeatedSeats(boolean hasHeatedSeats) { this.hasHeatedSeats = hasHeatedSeats; }

    public boolean isHasNavigation() { return hasNavigation; }
    public void setHasNavigation(boolean hasNavigation) { this.hasNavigation = hasNavigation; }

    public boolean isHybrid() { return isHybrid; }
    public void setHybrid(boolean hybrid) { isHybrid = hybrid; }
}