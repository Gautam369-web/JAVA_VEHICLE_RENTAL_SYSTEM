package com.vehiclerental.service;

import com.vehiclerental.model.rental.Customer;
import com.vehiclerental.model.rental.Rental;
import com.vehiclerental.model.vehicle.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Vehicle Rental Service - Core business logic for the rental system
 * Demonstrates: Service layer, polymorphism, collection management, stream operations
 */
public class VehicleRentalService {
    private Map<String, Vehicle> vehicles = new ConcurrentHashMap<>();
    private Map<String, Customer> customers = new ConcurrentHashMap<>();
    private Map<String, Rental> rentals = new ConcurrentHashMap<>();
    private Map<String, List<Rental>> customerRentals = new ConcurrentHashMap<>();
    private Map<String, List<Rental>> vehicleRentals = new ConcurrentHashMap<>();

    // Statistics
    private double totalRevenue = 0.0;
    private int totalRentals = 0;
    private int activeRentals = 0;

    public VehicleRentalService() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        // Add sample vehicles
        addVehicle(new Sedan("Toyota", "Camry", 2023, "ABC1234", 85.0, "Silver", 15000, "GASOLINE",
                4, "SEDAN", "AUTOMATIC", true, true));
        addVehicle(new Sedan("Honda", "Accord", 2024, "DEF5678", 90.0, "White", 8000, "HYBRID",
                4, "SEDAN", "CVT", true, true));
        addVehicle(new SUV("Ford", "Explorer", 2023, "GHI9012", 120.0, "Black", 20000, "GASOLINE",
                "MID_SIZE", true, true, true, 5000));
        addVehicle(new SUV("Tesla", "Model Y", 2024, "JKL3456", 150.0, "Red", 5000, "ELECTRIC",
                "MID_SIZE", true, false, false, 3500));
        addVehicle(new Van("Mercedes", "Sprinter", 2023, "MNO7890", 180.0, "White", 25000, "DIESEL",
                319, 3, true, true, "CARGO"));
        addVehicle(new Van("Honda", "Odyssey", 2024, "PQR1234", 130.0, "Blue", 12000, "GASOLINE",
                150, 8, true, true, "PASSENGER"));
        addVehicle(new Motorcycle("Harley-Davidson", "Street Glide", 2023, "STU5678", 85.0, "Black", 8000, "GASOLINE",
                1868, "TOURING", true, false));
        addVehicle(new Motorcycle("Honda", "CBR600RR", 2024, "VWX9012", 75.0, "Red", 3000, "GASOLINE",
                599, "SPORT", true, false));
        addVehicle(new Sedan("BMW", "3 Series", 2024, "YZA3456", 110.0, "Gray", 3000, "GASOLINE",
                4, "SEDAN", "AUTOMATIC", true, true));
        addVehicle(new SUV("Toyota", "RAV4", 2023, "BCD7890", 100.0, "Green", 18000, "HYBRID",
                "COMPACT", false, false, true, 1500));

        // Add sample customers
        addCustomer(new Customer("C001", "John Smith", "john@email.com", "555-1234", "DL123456"));
        addCustomer(new Customer("C002", "Jane Doe", "jane@email.com", "555-5678", "DL789012"));
        addCustomer(new Customer("C003", "Bob Wilson", "bob@email.com", "555-9012", "DL345678"));

        // Sample rentals will be created by the UI or manually
    }

    // ========== Vehicle Management ==========

    public void addVehicle(Vehicle vehicle) {
        vehicles.put(vehicle.getId(), vehicle);
        vehicleRentals.put(vehicle.getId(), new ArrayList<>());
    }

    public void removeVehicle(String vehicleId) {
        vehicles.remove(vehicleId);
        vehicleRentals.remove(vehicleId);
    }

    public Vehicle getVehicle(String vehicleId) {
        return vehicles.get(vehicleId);
    }

    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles.values());
    }

    public List<Vehicle> getAvailableVehicles() {
        return vehicles.values().stream()
            .filter(Vehicle::isAvailable)
            .collect(Collectors.toList());
    }

    public List<Vehicle> getAvailableVehicles(LocalDate startDate, LocalDate endDate) {
        return vehicles.values().stream()
            .filter(v -> v.isAvailable() && isVehicleAvailable(v.getId(), startDate, endDate))
            .collect(Collectors.toList());
    }

    public List<Vehicle> getVehiclesByType(String type) {
        return vehicles.values().stream()
            .filter(v -> v.getVehicleType().getDisplayName().equalsIgnoreCase(type))
            .collect(Collectors.toList());
    }

    public Map<String, Long> getVehicleCountByType() {
        return vehicles.values().stream()
            .collect(Collectors.groupingBy(v -> v.getVehicleType().getDisplayName(), Collectors.counting()));
    }

    public boolean isVehicleAvailable(String vehicleId, LocalDate startDate, LocalDate endDate) {
        List<Rental> rentals = vehicleRentals.getOrDefault(vehicleId, Collections.emptyList());
        return rentals.stream().noneMatch(r ->
            r.getStatus() == Rental.RentalStatus.ACTIVE ||
            r.getStatus() == Rental.RentalStatus.CONFIRMED) &&
            rentals.stream().noneMatch(r ->
                (r.getStartDate().isBefore(endDate) || r.getStartDate().isEqual(endDate)) &&
                (r.getEndDate().isAfter(startDate) || r.getEndDate().isEqual(startDate))
            );
    }

    public void updateVehicleAvailability(String vehicleId, boolean available) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle != null) {
            vehicle.setAvailable(available);
        }
    }

    // ========== Customer Management ==========

    public void addCustomer(Customer customer) {
        customers.put(customer.getCustomerId(), customer);
        customerRentals.put(customer.getCustomerId(), new ArrayList<>());
    }

    public void removeCustomer(String customerId) {
        customers.remove(customerId);
        customerRentals.remove(customerId);
    }

    public Customer getCustomer(String customerId) {
        return customers.get(customerId);
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    public Customer getCustomerByEmail(String email) {
        return customers.values().stream()
            .filter(c -> c.getEmail().equalsIgnoreCase(email))
            .findFirst()
            .orElse(null);
    }

    // ========== Rental Management ==========

    public Rental createRental(String customerId, String vehicleId, LocalDate startDate, LocalDate endDate) {
        Customer customer = customers.get(customerId);
        Vehicle vehicle = vehicles.get(vehicleId);

        if (customer == null || vehicle == null) {
            throw new IllegalArgumentException("Customer or vehicle not found");
        }

        if (!vehicle.isAvailable()) {
            throw new IllegalStateException("Vehicle is not available");
        }

        if (!isVehicleAvailable(vehicleId, startDate, endDate)) {
            throw new IllegalStateException("Vehicle not available for selected dates");
        }

        int days = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double baseCost = vehicle.calculateRentalCost(days);
        double insuranceCost = vehicle.getInsuranceRatePerDay() * days;

        double discount = 0;
        // Simple tier logic based on total spent
        if (customer.getTotalSpent() >= 10000) {
            discount = baseCost * 0.15;
        } else if (customer.getTotalSpent() >= 5000) {
            discount = baseCost * 0.10;
        } else if (customer.getTotalSpent() >= 1000) {
            discount = baseCost * 0.05;
        }

        double totalCost = baseCost + insuranceCost - discount;

        Rental rental = new Rental(vehicleId, customerId, customer.getName(),
                                  customer.getEmail(), customer.getPhone(), customer.getLicenseNumber(),
                                  startDate, endDate);
        rental.setBaseCost(baseCost);
        rental.setInsuranceCost(insuranceCost);
        rental.setDiscountAmount(discount);
        rental.setTotalCost(totalCost);
        rental.confirm();

        rentals.put(rental.getRentalId(), rental);
        customerRentals.get(customerId).add(rental);
        vehicleRentals.get(vehicleId).add(rental);

        vehicle.setAvailable(false);
        totalRevenue += totalCost;
        totalRentals++;
        activeRentals++;

        if (startDate.isEqual(LocalDate.now()) || startDate.isBefore(LocalDate.now())) {
            rental.start();
        }

        customer.addRental(totalCost);
        customer.setLastRentalDate(endDate);

        return rental;
    }

    public void addExistingRental(Rental rental) {
        if (rental == null) return;
        rentals.put(rental.getRentalId(), rental);
        customerRentals.computeIfAbsent(rental.getCustomerId(), k -> new ArrayList<>()).add(rental);
        vehicleRentals.computeIfAbsent(rental.getVehicleId(), k -> new ArrayList<>()).add(rental);
        if (rental.getStatus() == Rental.RentalStatus.ACTIVE || rental.getStatus() == Rental.RentalStatus.CONFIRMED) {
            activeRentals++;
        }
        totalRentals++;
        totalRevenue += rental.getTotalCost();
    }

    public void cancelRental(String rentalId) {
        Rental rental = rentals.get(rentalId);
        if (rental != null && rental.getStatus() != Rental.RentalStatus.COMPLETED) {
            rental.cancel();
            Vehicle vehicle = vehicles.get(rental.getVehicleId());
            if (vehicle != null) {
                vehicle.setAvailable(true);
            }
            activeRentals--;
        }
    }

    public Rental completeRental(String rentalId, LocalDate returnDate) {
        Rental rental = rentals.get(rentalId);
        if (rental != null && rental.getStatus() == Rental.RentalStatus.ACTIVE) {
            rental.complete(returnDate);
            Vehicle vehicle = vehicles.get(rental.getVehicleId());
            if (vehicle != null) {
                vehicle.setAvailable(true);
            }
            activeRentals--;

            // Check for late return fees
            if (returnDate.isAfter(rental.getEndDate())) {
                long daysLate = java.time.temporal.ChronoUnit.DAYS.between(rental.getEndDate(), returnDate);
                double lateFee = daysLate * 50; // $50 per day late
                rental.setAdditionalFees(rental.getAdditionalFees() + lateFee);
                rental.setTotalCost(rental.getTotalCost() + lateFee);
                totalRevenue += lateFee;
            }
        }
        return rental;
    }

    public Rental getRental(String rentalId) {
        return rentals.get(rentalId);
    }

    public List<Rental> getAllRentals() {
        return new ArrayList<>(rentals.values());
    }

    public List<Rental> getCustomerRentals(String customerId) {
        return customerRentals.getOrDefault(customerId, Collections.emptyList());
    }

    public List<Rental> getVehicleRentalHistory(String vehicleId) {
        return vehicleRentals.getOrDefault(vehicleId, Collections.emptyList());
    }

    public List<Rental> getVehicleRentals(String vehicleId) {
        return getVehicleRentalHistory(vehicleId);
    }

    public List<Rental> getActiveRentals() {
        return rentals.values().stream()
            .filter(r -> r.getStatus() == Rental.RentalStatus.ACTIVE)
            .collect(Collectors.toList());
    }

    public List<Rental> getOverdueRentals() {
        return rentals.values().stream()
            .filter(Rental::isOverdue)
            .collect(Collectors.toList());
    }

    // ========== Revenue & Reporting ==========

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public double getRevenueByPeriod(LocalDate start, LocalDate end) {
        return rentals.values().stream()
            .filter(r -> r.getStatus() == Rental.RentalStatus.COMPLETED)
            .filter(r -> !r.getStartDate().isBefore(start) && !r.getEndDate().isAfter(end))
            .mapToDouble(Rental::getTotalCost)
            .sum();
    }

    public Map<String, Double> getRevenueByVehicleType() {
        return rentals.values().stream()
            .filter(r -> r.getStatus() == Rental.RentalStatus.COMPLETED)
            .filter(r -> getVehicle(r.getVehicleId()) != null)
            .collect(Collectors.groupingBy(
                r -> getVehicle(r.getVehicleId()).getVehicleType().getDisplayName(),
                Collectors.summingDouble(Rental::getTotalCost)
            ));
    }

    public Map<String, Long> getRentalCountByVehicleType() {
        return rentals.values().stream()
            .filter(r -> r.getStatus() == Rental.RentalStatus.COMPLETED)
            .filter(r -> getVehicle(r.getVehicleId()) != null)
            .collect(Collectors.groupingBy(
                r -> getVehicle(r.getVehicleId()).getVehicleType().getDisplayName(),
                Collectors.counting()
            ));
    }

    public double getVehicleUtilizationRate(String vehicleId) {
        Vehicle vehicle = vehicles.get(vehicleId);
        if (vehicle == null) return 0.0;

        List<Rental> history = vehicleRentals.getOrDefault(vehicleId, Collections.emptyList());
        long totalDaysRented = history.stream()
            .filter(r -> r.getStatus() == Rental.RentalStatus.COMPLETED)
            .mapToLong(Rental::getRentalDays)
            .sum();

        long daysSinceAdded = java.time.temporal.ChronoUnit.DAYS.between(
            vehicle.getCreatedAt(), LocalDate.now());
        if (daysSinceAdded <= 0) return 0.0;

        return (double) totalDaysRented / daysSinceAdded * 100;
    }

    public Customer getTopCustomer() {
        return customers.values().stream()
            .max(Comparator.comparingDouble(Customer::getTotalSpent))
            .orElse(null);
    }

    public Vehicle getMostRentedVehicle() {
        return vehicles.values().stream()
            .max(Comparator.comparingInt(v -> vehicleRentals.getOrDefault(v.getId(), Collections.emptyList()).size()))
            .orElse(null);
    }

    // ========== Utility ==========

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVehicles", vehicles.size());
        stats.put("availableVehicles", (int) vehicles.values().stream().filter(Vehicle::isAvailable).count());
        stats.put("totalCustomers", customers.size());
        stats.put("activeRentals", activeRentals);
        stats.put("totalRentals", totalRentals);
        stats.put("totalRevenue", totalRevenue);
        stats.put("overdueRentals", getOverdueRentals().size());
        stats.put("vehicleTypes", getVehicleCountByType());
        return stats;
    }
}