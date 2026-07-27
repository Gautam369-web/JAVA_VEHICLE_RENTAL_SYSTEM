package com.vehiclerental.persistence;

import com.vehiclerental.model.vehicle.*;
import com.vehiclerental.model.rental.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.vehiclerental.service.VehicleRentalService;

/**
 * JSON-based persistence layer for the Vehicle Rental System
 * Handles serialization/deserialization of vehicles, customers, and rentals
 */
public class JsonPersistenceService {
    private static final String DATA_DIR = "data";
    private static final String VEHICLES_FILE = DATA_DIR + "/vehicles.json";
    private static final String CUSTOMERS_FILE = DATA_DIR + "/customers.json";
    private static final String RENTALS_FILE = DATA_DIR + "/rentals.json";
    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .registerTypeAdapter(Vehicle.class, new VehicleTypeAdapter())
        .registerTypeAdapter(Rental.class, new RentalTypeAdapter())
        .create();

    private VehicleRentalService service;

    public JsonPersistenceService(VehicleRentalService service) {
        this.service = service;
        ensureDataDirectory();
    }

    private void ensureDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    // ============ VEHICLE PERSISTENCE ============

    public void saveVehicles() {
        try (Writer writer = new FileWriter(VEHICLES_FILE)) {
            List<Vehicle> vehicles = service.getAllVehicles();
            GSON.toJson(vehicles, writer);
            System.out.println("Saved " + vehicles.size() + " vehicles to " + VEHICLES_FILE);
        } catch (IOException e) {
            System.err.println("Failed to save vehicles: " + e.getMessage());
        }
    }

    public void loadVehicles() {
        File file = new File(VEHICLES_FILE);
        if (!file.exists()) {
            System.out.println("No vehicles file found, starting with empty fleet");
            return;
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<Vehicle>>(){}.getType();
            List<Vehicle> vehicles = GSON.fromJson(reader, listType);
            if (vehicles != null) {
                for (Vehicle v : vehicles) {
                    service.addVehicle(v);
                }
                System.out.println("Loaded " + vehicles.size() + " vehicles from " + VEHICLES_FILE);
            }
        } catch (IOException e) {
            System.err.println("Failed to load vehicles: " + e.getMessage());
        }
    }

    // ============ CUSTOMER PERSISTENCE ============

    public void saveCustomers() {
        try (Writer writer = new FileWriter(CUSTOMERS_FILE)) {
            List<Customer> customers = service.getAllCustomers();
            GSON.toJson(customers, writer);
            System.out.println("Saved " + customers.size() + " customers to " + CUSTOMERS_FILE);
        } catch (IOException e) {
            System.err.println("Failed to save customers: " + e.getMessage());
        }
    }

    public void loadCustomers() {
        File file = new File(CUSTOMERS_FILE);
        if (!file.exists()) {
            System.out.println("No customers file found, starting with empty customer list");
            return;
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<Customer>>(){}.getType();
            List<Customer> customers = GSON.fromJson(reader, listType);
            if (customers != null) {
                for (Customer c : customers) {
                    service.addCustomer(c);
                }
                System.out.println("Loaded " + customers.size() + " customers from " + CUSTOMERS_FILE);
            }
        } catch (IOException e) {
            System.err.println("Failed to load customers: " + e.getMessage());
        }
    }

    // ============ RENTAL PERSISTENCE ============

    public void saveRentals() {
        try (Writer writer = new FileWriter(RENTALS_FILE)) {
            List<Rental> rentals = service.getAllRentals();
            GSON.toJson(rentals, writer);
            System.out.println("Saved " + rentals.size() + " rentals to " + RENTALS_FILE);
        } catch (IOException e) {
            System.err.println("Failed to save rentals: " + e.getMessage());
        }
    }

    public void loadRentals() {
        File file = new File(RENTALS_FILE);
        if (!file.exists()) {
            System.out.println("No rentals file found, starting with empty rental history");
            return;
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<Rental>>(){}.getType();
            List<Rental> rentals = GSON.fromJson(reader, listType);
            if (rentals != null) {
                for (Rental r : rentals) {
                    service.addExistingRental(r);
                }
                System.out.println("Loaded " + rentals.size() + " rentals from " + RENTALS_FILE);
            }
        } catch (IOException e) {
            System.err.println("Failed to load rentals: " + e.getMessage());
        }
    }

    // ============ SAVE ALL ============

    public void saveAll() {
        saveVehicles();
        saveCustomers();
        saveRentals();
    }

    public void loadAll() {
        loadVehicles();
        loadCustomers();
        loadRentals();
    }

    // ============ GSON TYPE ADAPTERS ============

    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(FORMATTER.format(src));
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return LocalDate.parse(json.getAsString(), FORMATTER);
        }
    }

    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(FORMATTER.format(src));
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return LocalDateTime.parse(json.getAsString(), FORMATTER);
        }
    }

    // Custom adapter for Vehicle polymorphism
    private static class VehicleTypeAdapter implements JsonSerializer<Vehicle>, JsonDeserializer<Vehicle> {
        @Override
        public JsonElement serialize(Vehicle src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject json = new JsonObject();
            json.addProperty("type", src.getClass().getSimpleName());
            json.add("data", context.serialize(src, src.getClass()));
            return json;
        }

        @Override
        public Vehicle deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            String type = obj.get("type").getAsString();
            JsonElement data = obj.get("data");

            return switch (type) {
                case "Sedan" -> context.deserialize(data, Sedan.class);
                case "SUV" -> context.deserialize(data, SUV.class);
                case "Van" -> context.deserialize(data, Van.class);
                case "Motorcycle" -> context.deserialize(data, Motorcycle.class);
                default -> throw new JsonParseException("Unknown vehicle type: " + type);
            };
        }
    }

    // Custom adapter for Rental to handle circular references
    private static class RentalTypeAdapter implements JsonSerializer<Rental>, JsonDeserializer<Rental> {
        @Override
        public JsonElement serialize(Rental src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject json = new JsonObject();
            json.addProperty("rentalId", src.getRentalId());
            json.addProperty("vehicleId", src.getVehicleId());
            json.addProperty("customerId", src.getCustomerId());
            json.addProperty("customerName", src.getCustomerName());
            json.addProperty("customerEmail", src.getCustomerEmail());
            json.addProperty("customerPhone", src.getCustomerPhone());
            json.addProperty("customerLicenseNumber", src.getCustomerLicenseNumber());
            json.addProperty("startDate", src.getStartDate().toString());
            json.addProperty("endDate", src.getEndDate().toString());
            if (src.getActualReturnDate() != null) {
                json.addProperty("actualReturnDate", src.getActualReturnDate().toString());
            }
            json.addProperty("rentalDays", src.getRentalDays());
            json.addProperty("baseCost", src.getBaseCost());
            json.addProperty("insuranceCost", src.getInsuranceCost());
            json.addProperty("additionalFees", src.getAdditionalFees());
            json.addProperty("discountAmount", src.getDiscountAmount());
            json.addProperty("totalCost", src.getTotalCost());
            json.addProperty("status", src.getStatus().name());
            json.addProperty("createdAt", src.getCreatedAt().toString());
            json.addProperty("updatedAt", src.getUpdatedAt().toString());
            json.addProperty("notes", src.getNotes());
            return json;
        }

        @Override
        public Rental deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            Rental rental = new Rental(
                    obj.get("vehicleId").getAsString(),
                    obj.get("customerId").getAsString(),
                    obj.get("customerName").getAsString(),
                    obj.get("customerEmail").getAsString(),
                    obj.get("customerPhone").getAsString(),
                    obj.get("customerLicenseNumber").getAsString(),
                    LocalDate.parse(obj.get("startDate").getAsString()),
                    LocalDate.parse(obj.get("endDate").getAsString())
            );
            rental.setRentalId(obj.get("rentalId").getAsString());
            if (obj.has("actualReturnDate")) {
                rental.setActualReturnDate(LocalDate.parse(obj.get("actualReturnDate").getAsString()));
            }
            rental.setRentalDays(obj.get("rentalDays").getAsInt());
            rental.setBaseCost(obj.get("baseCost").getAsDouble());
            rental.setInsuranceCost(obj.get("insuranceCost").getAsDouble());
            rental.setAdditionalFees(obj.get("additionalFees").getAsDouble());
            rental.setDiscountAmount(obj.get("discountAmount").getAsDouble());
            rental.setTotalCost(obj.get("totalCost").getAsDouble());
            rental.setStatus(Rental.RentalStatus.valueOf(obj.get("status").getAsString()));
            rental.setCreatedAt(LocalDateTime.parse(obj.get("createdAt").getAsString()));
            rental.setUpdatedAt(LocalDateTime.parse(obj.get("updatedAt").getAsString()));
            if (obj.has("notes")) {
                rental.setNotes(obj.get("notes").getAsString());
            }
            return rental;
        }
    }
}