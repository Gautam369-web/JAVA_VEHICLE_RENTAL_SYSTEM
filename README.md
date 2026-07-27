# 🚗 Vehicle Rental Management System

![Java 17+](https://img.shields.io/badge/Java-17%2B-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-2C3E50?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9%2B-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

A high-performance, modular **JavaFX 21 desktop application** designed for vehicle rental fleet management, customer membership tracking, rental lifecycle state management, and real-time business analytics.

Built with Java 17+, Maven, and a custom **High-Contrast Dark Theme CSS design system**.

---

## 🌟 Application Screenshots & Feature Overview

### 1. 📊 Interactive Dashboard
Overview of key performance indicators (KPIs), real-time fleet distribution, revenue analytics, and recent activity logs.

![Dashboard Overview](docs/images/dashboard.png)

- **Live KPI Cards**: Instant stats for Total Vehicles, Available Fleet, Active Rentals, Total Revenue, Customers, and Overdue Rentals.
- **Fleet Distribution Chart**: Interactive pie chart displaying vehicle distribution across categories.
- **Revenue Bar Chart**: Visual revenue breakdown by vehicle type.
- **Recent Activity Log**: Chronological feed of rental events.

---

### 2. 🚗 Vehicle Fleet Management
Polymorphic vehicle management supporting Sedans, SUVs, Commercial Vans, and Motorcycles with category-specific attributes.

![Vehicles Management](docs/images/vehicles.png)

- **Polymorphic Fleet Support**: Category-specific pricing logic for Sedans, SUVs, Vans, and Motorcycles.
- **Live Search & Category Filtering**: Real-time table filtering by brand, model, license plate, ID, or vehicle type.
- **Add / Edit / Delete Dialogs**: Modal dialogs for adding new vehicles, editing rates/mileage, or deleting fleet items.
- **Availability Status**: Clear visual indicators (`AVAILABLE` / `RENTED`).

---

### 3. 📋 Rental Lifecycle Workflow
End-to-end rental management with state transitions, automated cost calculation, and late return fee handling.

![Rentals Workflow](docs/images/rentals.png)

- **State Machine Workflow**: Manage rentals across states: `PENDING` ➔ `CONFIRMED` ➔ `ACTIVE` ➔ `COMPLETED` / `CANCELLED`.
- **Automated Cost Calculation**: Base rate + insurance rate + tier discounts - late return fees ($50/day overdue).
- **Return Processing**: Interactive return date picker for completing active rentals.

---

### 4. 👥 Customer Management & Loyalty Tiers
Customer profiling with membership tier calculation based on cumulative spend.

![Customer Management](docs/images/customers.png)

- **Customer Profiles**: Full contact details, driver's license numbers, and rental history.
- **Membership Tiers**: Auto-updated loyalty levels (**Bronze**, **Silver**, **Gold**, **Platinum**) with tier-based rental discounts.
- **Live Customer Search**: Instant filtering by customer name, email, phone, or license number.

---

### 5. 📈 Business Analytics & Reports
In-depth business intelligence and fleet utilization metrics.

![Business Reports](docs/images/reports.png)

- **Revenue Analytics**: Visual financial comparison by vehicle category.
- **Fleet Utilization Rate (%)**: Calculates rental usage efficiency based on total days rented vs fleet age.
- **Vehicle Performance Table**: Summary metrics for total rentals completed and revenue generated per vehicle.

---

## 🛠️ Architecture & Core Concepts

```
com.vehiclerental
├── Main.java                        # JavaFX Main Entry Point
├── model
│   ├── vehicle                      # Vehicle Domain Models
│   │   ├── Vehicle.java             # Abstract Base Class
│   │   ├── Sedan.java               # Sedan Implementation
│   │   ├── SUV.java                 # SUV Implementation
│   │   ├── Van.java                 # Van Implementation
│   │   └── Motorcycle.java          # Motorcycle Implementation
│   └── rental
│       ├── Customer.java            # Customer Domain Model
│       └── Rental.java              # Rental Transaction & Status Enum
├── persistence
│   └── JsonPersistenceService.java  # JSON Storage Layer (Gson)
├── service
│   └── VehicleRentalService.java    # Service Layer & Business Logic
├── ui
│   └── VehicleRentalApp.java        # JavaFX UI Application Layout
└── util
    ├── FormatUtils.java             # Formatting Utilities
    └── SampleDataGenerator.java     # Test Data Generator
```

### Key Technical Highlights
- **Object-Oriented Design (OOP)**: Inheritance and polymorphism used in abstract `Vehicle` class; subclasses override `calculateRentalCost()` and `getInsuranceRatePerDay()` with custom formulas.
- **JSON File Persistence**: Powered by `Gson` with custom type adapters for polymorphic `Vehicle` serialization/deserialization.
- **Modular Java (JPMS)**: Standard Java 17 module system (`module-info.java`).
- **Custom CSS Design System**: Clean, high-contrast dark theme stylesheet (`styles.css`) tailored specifically for JavaFX controls.

---

## 🚀 Getting Started

### Prerequisites
- **Java JDK 17** or higher (OpenJDK 17+, Temurin, Oracle JDK)
- **Apache Maven 3.8+**

---

### Installation & Execution

1. **Clone the Repository**:
   ```bash
   git clone https.github.com/Gautam369-web/JAVA_VEHICLE_RENTAL_SYSTEM.git
   cd JAVA_VEHICLE_RENTAL_SYSTEM
   ```

2. **Compile & Run using Maven**:
   ```bash
   mvn clean javafx:run
   ```

3. **Build Executable JAR Package**:
   ```bash
   mvn clean package
   ```

---

## 💻 Tech Stack

- **Language**: Java 17+
- **GUI Framework**: JavaFX 21 (Controls, Charts, FXML)
- **JSON Engine**: Gson 2.10.1
- **Logging**: SLF4J
- **Build Tool**: Apache Maven

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
