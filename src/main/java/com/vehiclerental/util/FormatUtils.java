package com.vehiclerental.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utility class for formatting currency, numbers, dates, and other display values
 */
public class FormatUtils {

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.US);
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance(Locale.US);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter SHORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    static {
        CURRENCY_FORMAT.setMinimumFractionDigits(2);
        CURRENCY_FORMAT.setMaximumFractionDigits(2);
    }

    /**
     * Format a number as currency (e.g., $1,234.56)
     */
    public static String formatCurrency(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    /**
     * Format a number with thousands separators (e.g., 1,234)
     */
    public static String formatNumber(long number) {
        return NUMBER_FORMAT.format(number);
    }

    /**
     * Format a number with thousands separators (e.g., 1,234.56)
     */
    public static String formatNumber(double number) {
        return NUMBER_FORMAT.format(number);
    }

    /**
     * Format a LocalDate as "MMM dd, yyyy" (e.g., Jan 15, 2024)
     */
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    /**
     * Format a LocalDate as "MM/dd/yyyy" (e.g., 01/15/2024)
     */
    public static String formatShortDate(LocalDate date) {
        return date != null ? date.format(SHORT_DATE_FORMATTER) : "";
    }

    /**
     * Format a rental cost breakdown
     */
    public static String formatRentalCost(double baseCost, double insuranceCost,
                                          double additionalFees, double discount) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Base Rental: %s%n", formatCurrency(baseCost)));
        if (insuranceCost > 0) {
            sb.append(String.format("Insurance: %s%n", formatCurrency(insuranceCost)));
        }
        if (additionalFees > 0) {
            sb.append(String.format("Additional Fees: %s%n", formatCurrency(additionalFees)));
        }
        if (discount > 0) {
            sb.append(String.format("Discount: -%s%n", formatCurrency(discount)));
        }
        double total = baseCost + insuranceCost + additionalFees - discount;
        sb.append(String.format("Total: %s", formatCurrency(total)));
        return sb.toString();
    }

    /**
     * Get vehicle spec summary as formatted string
     */
    public static String getVehicleSpecs(com.vehiclerental.model.vehicle.Vehicle vehicle) {
        if (vehicle == null) return "";

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%d %s %s%n", vehicle.getYear(), vehicle.getBrand(), vehicle.getModel()));
        sb.append(String.format("Type: %s | Rate: %s/day%n", vehicle.getVehicleType(), formatCurrency(vehicle.getBaseRatePerDay())));
        sb.append(String.format("Color: %s | Fuel: %s | Mileage: %s%n",
            vehicle.getColor(), vehicle.getFuelType(), formatNumber(vehicle.getMileage())));

        if (vehicle instanceof com.vehiclerental.model.vehicle.Sedan sedan) {
            sb.append(String.format("Doors: %d | Style: %s | Transmission: %s%n",
                sedan.getDoors(), sedan.getBodyStyle(), sedan.getTransmissionType()));
            if (sedan.isHasSunroof()) sb.append("☀️ Sunroof ");
            if (sedan.isHasLeatherSeats()) sb.append("💺 Leather Seats ");
            sb.append("\n");
        } else if (vehicle instanceof com.vehiclerental.model.vehicle.SUV suv) {
            sb.append(String.format("Size: %s | Seats: %d | 4WD: %s%n",
                suv.getSizeCategory(), suv.isHasThirdRow() ? 7 : 5, suv.isFourWheelDrive() ? "Yes" : "No"));
            if (suv.isHasRoofRack()) sb.append("🎒 Roof Rack ");
            sb.append(String.format("Towing: %s lbs", formatNumber(suv.getTowingCapacity())));
        } else if (vehicle instanceof com.vehiclerental.model.vehicle.Van van) {
            sb.append(String.format("Type: %s | Seats: %d | Cargo: %s cu ft%n",
                van.getVanType(), van.getSeatingCapacity(), formatNumber(van.getCargoVolume())));
            if (van.isHasSlidingDoor()) sb.append("🚪 Sliding Door ");
            if (van.isHasRearAC()) sb.append("❄️ Rear AC ");
            sb.append("\n");
        } else if (vehicle instanceof com.vehiclerental.model.vehicle.Motorcycle mc) {
            sb.append(String.format("Engine: %dcc | Type: %s%n", mc.getEngineDisplacement(), mc.getMotorcycleType()));
            if (mc.isHasABS()) sb.append("🛑 ABS ");
            if (mc.isHasSidecar()) sb.append("🛻 Sidecar ");
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Calculate days between two dates
     */
    public static long daysBetween(LocalDate start, LocalDate end) {
        return java.time.temporal.ChronoUnit.DAYS.between(start, end);
    }

    /**
     * Check if a date is in the past
     */
    public static boolean isPast(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }

    /**
     * Check if a date is today
     */
    public static boolean isToday(LocalDate date) {
        return date != null && date.isEqual(LocalDate.now());
    }

    /**
     * Check if a date is in the future
     */
    public static boolean isFuture(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }

    /**
     * Get relative time string (e.g., "2 days ago", "in 3 days")
     */
    public static String getRelativeTime(LocalDate date) {
        if (date == null) return "";
        long days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), date);
        if (days == 0) return "Today";
        if (days == 1) return "Tomorrow";
        if (days == -1) return "Yesterday";
        if (days > 0) return "in " + days + " days";
        return Math.abs(days) + " days ago";
    }
}