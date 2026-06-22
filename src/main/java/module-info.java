module com.studiobooking {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires java.net.http;
    requires io.github.cdimascio.dotenv.java;
    requires com.google.gson;

    opens com.studiobooking to javafx.fxml;
    opens com.studiobooking.controller to javafx.fxml;
    opens com.studiobooking.model to javafx.base;
    opens com.studiobooking.auth to com.google.gson;

    exports com.studiobooking;
    exports com.studiobooking.model;
    exports com.studiobooking.dao;
    exports com.studiobooking.controller;
    exports com.studiobooking.util;
    exports com.studiobooking.exception;
    exports com.studiobooking.auth;
}
