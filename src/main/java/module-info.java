module com.studiobooking {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires io.github.cdimascio.dotenv.java;

    opens com.studiobooking to javafx.fxml;
    opens com.studiobooking.controller to javafx.fxml;
    opens com.studiobooking.model to javafx.base;

    exports com.studiobooking;
    exports com.studiobooking.model;
    exports com.studiobooking.dao;
    exports com.studiobooking.controller;
    exports com.studiobooking.util;
}
