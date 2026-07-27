module com.vehiclerental {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires com.google.gson;
    requires org.slf4j;

    opens com.vehiclerental.ui to javafx.fxml;
    opens com.vehiclerental.model.vehicle to com.google.gson;
    opens com.vehiclerental.model.rental to com.google.gson;
    opens com.vehiclerental.persistence to com.google.gson;
    opens com.vehiclerental.service to com.google.gson;

    exports com.vehiclerental;
    exports com.vehiclerental.ui;
    exports com.vehiclerental.model.vehicle;
    exports com.vehiclerental.model.rental;
    exports com.vehiclerental.persistence;
    exports com.vehiclerental.service;
    exports com.vehiclerental.util;
}