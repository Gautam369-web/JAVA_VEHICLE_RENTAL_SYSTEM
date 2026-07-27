package com.vehiclerental.model.rental;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Rental transaction model - represents a vehicle rental
 */
public class Rental implements Serializable {
    private String rentalId;
    private String vehicleId;
    private String customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerLicenseNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualReturnDate;
    private int rentalDays;
    private double baseCost;
    private double insuranceCost;
    private double additionalFees;
    private double discountAmount;
    private double totalCost;
    private RentalStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String notes;

    public enum RentalStatus {
        PENDING, CONFIRMED, ACTIVE, COMPLETED, CANCELLED, OVERDUE
    }

    public Rental() {
        this.rentalId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = RentalStatus.PENDING;
    }

    public Rental(String vehicleId, String customerId, String customerName,
                  String customerEmail, String customerPhone, String customerLicenseNumber,
                  LocalDate startDate, LocalDate endDate) {
        this();
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.customerLicenseNumber = customerLicenseNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.rentalDays = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    // Getters and Setters
    public String getRentalId() { return rentalId; }
    public void setRentalId(String rentalId) { this.rentalId = rentalId; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerLicenseNumber() { return customerLicenseNumber; }
    public void setCustomerLicenseNumber(String customerLicenseNumber) { this.customerLicenseNumber = customerLicenseNumber; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public LocalDate getActualReturnDate() { return actualReturnDate; }
    public void setActualReturnDate(LocalDate actualReturnDate) { this.actualReturnDate = actualReturnDate; }

    public int getRentalDays() { return rentalDays; }
    public void setRentalDays(int rentalDays) { this.rentalDays = rentalDays; }

    public double getBaseCost() { return baseCost; }
    public void setBaseCost(double baseCost) { this.baseCost = baseCost; }

    public double getInsuranceCost() { return insuranceCost; }
    public void setInsuranceCost(double insuranceCost) { this.insuranceCost = insuranceCost; }

    public double getAdditionalFees() { return additionalFees; }
    public void setAdditionalFees(double additionalFees) { this.additionalFees = additionalFees; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public RentalStatus getStatus() { return status; }
    public void setStatus(RentalStatus status) { this.status = status; this.updatedAt = java.time.LocalDateTime.now(); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public void confirm() {
        this.status = RentalStatus.CONFIRMED;
    }

    public void start() {
        this.status = RentalStatus.ACTIVE;
    }

    public void complete(LocalDate returnDate) {
        this.status = RentalStatus.COMPLETED;
        this.actualReturnDate = returnDate;
    }

    public void cancel() {
        this.status = RentalStatus.CANCELLED;
    }

    public boolean isOverdue() {
        return status == RentalStatus.ACTIVE && LocalDate.now().isAfter(endDate);
    }

    public long getDaysOverdue() {
        if (!isOverdue()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(endDate, LocalDate.now());
    }
}