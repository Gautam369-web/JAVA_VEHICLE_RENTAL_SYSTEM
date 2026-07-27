package com.vehiclerental.util;

import com.vehiclerental.model.vehicle.*;
import com.vehiclerental.model.rental.*;
import com.vehiclerental.service.VehicleRentalService;
import java.time.LocalDate;
import java.util.*;

/**
 * Sample data generator for the Vehicle Rental System
 * Creates realistic test data demonstrating polymorphism and business logic
 * Updated to use new constructor signatures (auto-generated UUIDs)
 */
public class SampleDataGenerator {

    private final VehicleRentalService service;
    private final Random random = new Random();

    // Vehicle makes/models data
    private static final Map<String, List<String>> MAKES_MODELS = Map.of(
        "Toyota", List.of("Camry", "Corolla", "RAV4", "Highlander", "Prius", "Sienna"),
        "Honda", List.of("Accord", "Civic", "CR-V", "Pilot", "Odyssey", "HR-V"),
        "Ford", List.of("F-150", "Escape", "Explorer", "Mustang", "Transit", "Bronco"),
        "Chevrolet", List.of("Silverado", "Equinox", "Tahoe", "Suburban", "Malibu", "Traverse"),
        "BMW", List.of("3 Series", "5 Series", "X3", "X5", "X7", "i4"),
        "Mercedes-Benz", List.of("C-Class", "E-Class", "GLC", "GLE", "Sprinter", "GLS"),
        "Tesla", List.of("Model 3", "Model Y", "Model S", "Model X", "Cybertruck"),
        "Harley-Davidson", List.of("Street Glide", "Road King", "Fat Boy", "Sportster", "Pan America"),
        "Yamaha", List.of("MT-07", "YZF-R6", "Tracer 9", "XSR900", "WR250R"),
        "Ducati", List.of("Panigale V4", "Monster", "Multistrada", "DesertX", "Diavel")
    );

    private static final List<String> COLORS = List.of(
        "Pearl White", "Onyx Black", "Midnight Blue", "Ruby Red",
        "Silver Metallic", "Titanium Gray", "Forest Green", "Arctic White",
        "Racing Yellow", "Deep Purple", "Copper Bronze", "Matte Black"
    );

    private static final List<String> FUEL_TYPES = List.of("GASOLINE", "DIESEL", "HYBRID", "ELECTRIC");

    private static final List<String> SIZE_CATEGORIES = List.of("COMPACT", "MID_SIZE", "FULL_SIZE");

    public SampleDataGenerator(VehicleRentalService service) {
        this.service = service;
    }

    public void generateSampleData(int vehicleCount, int customerCount, int rentalCount) {
        generateVehicles(vehicleCount);
        generateCustomers(customerCount);
        generateRentals(rentalCount);
    }

    private void generateVehicles(int count) {
        int[] distribution = distributeCount(count, 4); // 4 vehicle types

        // Sedans
        for (int i = 0; i < distribution[0]; i++) {
            service.addVehicle(createRandomSedan());
        }

        // SUVs
        for (int i = 0; i < distribution[1]; i++) {
            service.addVehicle(createRandomSUV());
        }

        // Vans
        for (int i = 0; i < distribution[2]; i++) {
            service.addVehicle(createRandomVan());
        }

        // Motorcycles
        for (int i = 0; i < distribution[3]; i++) {
            service.addVehicle(createRandomMotorcycle());
        }
    }

    private int[] distributeCount(int total, int buckets) {
        int[] result = new int[buckets];
        int base = total / buckets;
        int remainder = total % buckets;
        for (int i = 0; i < buckets; i++) {
            result[i] = base + (i < remainder ? 1 : 0);
        }
        return result;
    }

    private Sedan createRandomSedan() {
        String[] makes = MAKES_MODELS.keySet().toArray(new String[0]);
        String make = makes[random.nextInt(makes.length)];
        String model = MAKES_MODELS.get(make).get(random.nextInt(MAKES_MODELS.get(make).size()));
        int year = 2020 + random.nextInt(5);
        String plate = generatePlate();
        double rate = 45 + random.nextDouble() * 60; // $45-105/day
        String color = COLORS.get(random.nextInt(COLORS.size()));
        String fuelType = FUEL_TYPES.get(random.nextInt(FUEL_TYPES.size()));
        int doors = random.nextBoolean() ? 4 : 2;
        String bodyStyle = random.nextBoolean() ? "SEDAN" : (random.nextBoolean() ? "COUPE" : "HATCHBACK");
        String transmission = random.nextBoolean() ? "AUTOMATIC" : "MANUAL";
        boolean sunroof = random.nextDouble() < 0.4;
        boolean leather = random.nextDouble() < 0.5;

        return new Sedan(
                make, model, year, plate, rate, color, random.nextInt(50000), fuelType,
                doors, bodyStyle, transmission, sunroof, leather
        );
    }

    private SUV createRandomSUV() {
        String[] makes = MAKES_MODELS.keySet().toArray(new String[0]);
        String make = makes[random.nextInt(makes.length)];
        String model = MAKES_MODELS.get(make).get(random.nextInt(MAKES_MODELS.get(make).size()));
        int year = 2020 + random.nextInt(5);
        String plate = generatePlate();
        double rate = 70 + random.nextDouble() * 100; // $70-170/day
        String color = COLORS.get(random.nextInt(COLORS.size()));
        String fuelType = FUEL_TYPES.get(random.nextInt(FUEL_TYPES.size()));
        String sizeCategory = random.nextBoolean() ? "MID_SIZE" : (random.nextBoolean() ? "COMPACT" : "FULL_SIZE");
        boolean awd = random.nextDouble() < 0.6;
        boolean thirdRow = "FULL_SIZE".equals(sizeCategory) || random.nextDouble() < 0.3;
        boolean roofRack = random.nextDouble() < 0.4;
        int towing = awd ? 3500 + random.nextInt(5500) : 0;

        return new SUV(
            make, model, year, plate, rate, color, random.nextInt(60000), fuelType,
            sizeCategory, awd, thirdRow, roofRack, towing
        );
    }

    private Van createRandomVan() {
        String[] makes = MAKES_MODELS.keySet().toArray(new String[0]);
        String make = makes[random.nextInt(makes.length)];
        String model = MAKES_MODELS.get(make).get(random.nextInt(MAKES_MODELS.get(make).size()));
        int year = 2019 + random.nextInt(5);
        String plate = generatePlate();
        double rate = 80 + random.nextDouble() * 80; // $80-160/day
        String color = COLORS.get(random.nextInt(COLORS.size()));
        String fuelType = random.nextDouble() < 0.3 ? "DIESEL" : "GASOLINE";
        int cargoCap = 200 + random.nextInt(200);
        int seats = random.nextBoolean() ? 2 : (8 + random.nextInt(7));
        boolean sliding = random.nextDouble() < 0.7;
        boolean rearAC = random.nextDouble() < 0.5;
        String vanType = seats > 5 ? "PASSENGER" : "CARGO";

        return new Van(
            make, model, year, plate, rate, color, random.nextInt(80000), fuelType,
            cargoCap, seats, sliding, rearAC, vanType
        );
    }

    private Motorcycle createRandomMotorcycle() {
        String[] makes = MAKES_MODELS.keySet().toArray(new String[0]);
        String make = makes[random.nextInt(makes.length)];
        String model = MAKES_MODELS.get(make).get(random.nextInt(MAKES_MODELS.get(make).size()));
        int year = 2021 + random.nextInt(3);
        String plate = generatePlate();
        double rate = 55 + random.nextDouble() * 60; // $55-115/day
        String color = COLORS.get(random.nextInt(COLORS.size()));
        String fuelType = "GASOLINE";
        int engineCC = 300 + random.nextInt(1700);
        String mcType = random.nextBoolean() ? "SPORT" : (random.nextBoolean() ? "CRUISER" : "TOURING");
        boolean abs = random.nextDouble() < 0.8;
        boolean sidecar = random.nextDouble() < 0.05;

        return new Motorcycle(
            make, model, year, plate, rate, color, random.nextInt(30000), fuelType,
            engineCC, mcType, abs, sidecar
        );
    }

    private String generatePlate() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String numbers = "0123456789";
        StringBuilder plate = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            plate.append(letters.charAt(random.nextInt(letters.length())));
        }
        for (int i = 0; i < 4; i++) {
            plate.append(numbers.charAt(random.nextInt(numbers.length())));
        }
        return plate.toString();
    }

    private void generateCustomers(int count) {
        String[] firstNames = {"James", "Mary", "Robert", "Patricia", "John", "Jennifer", "Michael", "Linda",
            "David", "Elizabeth", "William", "Barbara", "Richard", "Susan", "Joseph", "Jessica",
            "Thomas", "Sarah", "Christopher", "Karen", "Charles", "Nancy", "Daniel", "Lisa"};

        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis",
            "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas",
            "Taylor", "Moore", "Jackson", "Martin", "Lee", "Perez", "Thompson", "White"};

        String[] domains = {"gmail.com", "yahoo.com", "outlook.com", "hotmail.com", "icloud.com"};

        for (int i = 0; i < count; i++) {
            String firstName = firstNames[random.nextInt(firstNames.length)];
            String lastName = lastNames[random.nextInt(lastNames.length)];
            String email = firstName.toLowerCase() + "." + lastName.toLowerCase() +
                          random.nextInt(1000) + "@" + domains[random.nextInt(domains.length)];
            String phone = String.format("555-%04d", random.nextInt(10000));
            String license = "DL" + String.format("%08d", random.nextInt(100000000));

            Customer customer = new Customer(
                "C" + String.format("%05d", service.getAllCustomers().size() + 1),
                firstName + " " + lastName,
                email,
                phone,
                license
            );

            // Random member since date (1-5 years ago)
            customer.setMemberSince(LocalDate.now().minusYears(1 + random.nextInt(5)).minusDays(random.nextInt(365)));
            service.addCustomer(customer);
        }
    }

    private void generateRentals(int count) {
        List<Vehicle> vehicles = service.getAllVehicles();
        List<Customer> customers = service.getAllCustomers();

        if (vehicles.isEmpty() || customers.isEmpty()) return;

        for (int i = 0; i < count; i++) {
            Vehicle vehicle = vehicles.get(random.nextInt(vehicles.size()));
            Customer customer = customers.get(random.nextInt(customers.size()));

            // Random dates within past/near future
            LocalDate start = LocalDate.now().minusDays(random.nextInt(60)).plusDays(random.nextInt(30));
            LocalDate end = start.plusDays(1 + random.nextInt(14));

            try {
                service.createRental(customer.getId(), vehicle.getId(), start, end);
            } catch (Exception e) {
                // Skip if vehicle not available
            }
        }
    }
}