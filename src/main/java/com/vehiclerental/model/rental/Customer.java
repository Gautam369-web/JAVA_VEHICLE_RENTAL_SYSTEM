package com.vehiclerental.model.rental;

import java.time.LocalDate;
import java.io.Serializable;

public class Customer implements Serializable {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String licenseNumber;
    private LocalDate memberSince;
    private int totalRentals;
    private double totalSpent;
    private String tier;
    private LocalDate lastRentalDate;

    public Customer() {
        this.totalRentals = 0;
        this.totalSpent = 0.0;
        this.tier = "Bronze";
        this.memberSince = LocalDate.now();
    }

    public Customer(String id, String name, String email, String phone, String licenseNumber) {
        this();
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getCustomerId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public LocalDate getMemberSince() { return memberSince; }
    public void setMemberSince(LocalDate memberSince) { this.memberSince = memberSince; }

    public int getTotalRentals() { return totalRentals; }
    public void setTotalRentals(int totalRentals) { this.totalRentals = totalRentals; }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }

    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }

    public LocalDate getLastRentalDate() { return lastRentalDate; }
    public void setLastRentalDate(LocalDate lastRentalDate) { this.lastRentalDate = lastRentalDate; }

    public void addRental(double cost) {
        this.totalRentals++;
        this.totalSpent += cost;
        updateTier();
    }

    private void updateTier() {
        if (totalSpent >= 10000) tier = "Platinum";
        else if (totalSpent >= 5000) tier = "Gold";
        else if (totalSpent >= 1000) tier = "Silver";
        else tier = "Bronze";
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}