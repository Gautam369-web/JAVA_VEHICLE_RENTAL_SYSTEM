package com.vehiclerental.model.vehicle;

import com.vehiclerental.util.FormatUtils;

/**
 * Vehicle Type Enumeration
 * Represents the different categories of vehicles in the rental fleet
 */
public enum VehicleType {
    SEDAN("Sedan", "🚗", "Standard passenger car with 4 doors"),
    SUV("SUV", "🚙", "Sport Utility Vehicle with higher ground clearance"),
    VAN("Van", "🚐", "Multi-passenger or cargo van"),
    MOTORCYCLE("Motorcycle", "🏍️", "Two-wheeled motor vehicle");

    private final String displayName;
    private final String icon;
    private final String description;

    VehicleType(String displayName, String icon, String description) {
        this.displayName = displayName;
        this.icon = icon;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}