package com.studiobooking.controller;

import com.studiobooking.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.io.IOException;

public class DashboardController {
    @FXML private Label lblUserName;
    @FXML private StackPane contentArea;
    @FXML private HBox userBox;

    @FXML private HBox menuDashboard;
    @FXML private HBox menuStudio;
    @FXML private HBox menuBooking;
    @FXML private HBox menuJadwal;

    @FXML
    public void initialize() {
        if (Main.getCurrentUser() != null) {
            lblUserName.setText(Main.getCurrentUser().getFullName());
        }
        addUserAvatar();
        setupUserBoxClick();
        handleMenuDashboard();
    }

    private void addUserAvatar() {
        String pictureUrl = Main.getCurrentUser() != null ? Main.getCurrentUser().getPictureUrl() : null;
        String fullName   = Main.getCurrentUser() != null ? Main.getCurrentUser().getFullName()   : "";

        if (pictureUrl != null && !pictureUrl.isBlank()) {
            // Show a blue placeholder circle immediately, then swap fill once async load finishes.
            // ImagePattern constructor throws IllegalArgumentException if the image isn't fully loaded
            // yet, so we must NOT pass it until progress == 1.0.
            Circle circle = new Circle(18);
            circle.setFill(Color.web("#3B82F6"));
            circle.setStroke(Color.web("#334155"));
            circle.setStrokeWidth(1.5);
            userBox.getChildren().add(0, circle);

            Image img = new Image(pictureUrl, 36, 36, true, true, true);
            img.progressProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.doubleValue() >= 1.0 && !img.isError()) {
                    circle.setFill(new ImagePattern(img));
                }
            });
            // Handle cached images that are already fully loaded
            if (img.getProgress() >= 1.0 && !img.isError()) {
                circle.setFill(new ImagePattern(img));
            }
        } else {
            // Fallback: coloured circle with initials
            Label lbl = new Label(getInitials(fullName));
            lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: white;");
            StackPane sp = new StackPane(lbl);
            sp.setPrefSize(36, 36);
            sp.setMinSize(36, 36);
            sp.setMaxSize(36, 36);
            sp.setStyle("-fx-background-color: #3B82F6; -fx-background-radius: 18;");
            userBox.getChildren().add(0, sp);
        }
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "U";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (String.valueOf(parts[0].charAt(0)) + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
    }

    private void setupUserBoxClick() {
        userBox.setOnMouseClicked(e -> handleEditProfile());
    }

    private void handleEditProfile() {
        ProfileController.showProfileDialog(() -> {
            if (Main.getCurrentUser() != null) {
                lblUserName.setText(Main.getCurrentUser().getFullName());
            }
        });
    }

    @FXML
    private void handleMenuDashboard() {
        setActiveMenu(menuDashboard);
        loadContent("/fxml/dashboard_content.fxml");
    }

    @FXML
    private void handleMenuStudio() {
        setActiveMenu(menuStudio);
        loadContent("/fxml/studio.fxml");
    }

    @FXML
    private void handleMenuBooking() {
        setActiveMenu(menuBooking);
        loadContent("/fxml/booking.fxml");
    }

    @FXML
    private void handleMenuJadwal() {
        setActiveMenu(menuJadwal);
        loadContent("/fxml/jadwal.fxml");
    }

    @FXML
    private void handleLogout() {
        Main.setCurrentUser(null);
        try {
            Main.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setActiveMenu(HBox active) {
        HBox[] menus = {menuDashboard, menuStudio, menuBooking, menuJadwal};
        for (HBox menu : menus) {
            menu.getStyleClass().removeAll("sidebar-menu-item-active");
            if (!menu.getStyleClass().contains("sidebar-menu-item")) {
                menu.getStyleClass().add("sidebar-menu-item");
            }
        }
        active.getStyleClass().removeAll("sidebar-menu-item");
        if (!active.getStyleClass().contains("sidebar-menu-item-active")) {
            active.getStyleClass().add("sidebar-menu-item-active");
        }
    }

    private void loadContent(String fxmlPath) {
        try {
            java.net.URL url = getClass().getResource(fxmlPath);
            if (url == null) throw new IOException("FXML resource not found: " + fxmlPath);
            FXMLLoader loader = new FXMLLoader(url);
            Parent content = loader.load();

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

            StackPane.setAlignment(scrollPane, javafx.geometry.Pos.TOP_LEFT);

            contentArea.getChildren().clear();
            contentArea.getChildren().add(scrollPane);
        } catch (Exception e) {
            e.printStackTrace();
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(new Label("Gagal memuat halaman: " + root.getMessage()));
        }
    }
}
