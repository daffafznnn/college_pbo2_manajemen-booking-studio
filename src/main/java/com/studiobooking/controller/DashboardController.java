package com.studiobooking.controller;

import com.studiobooking.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.io.IOException;

public class DashboardController {
    @FXML private Label lblUserName;
    @FXML private StackPane contentArea;
    @FXML private HBox userBox;

    @FXML private Label menuDashboard;
    @FXML private Label menuStudio;
    @FXML private Label menuBooking;
    @FXML private Label menuJadwal;
    @FXML private Label menuLogout;

    @FXML
    public void initialize() {
        if (Main.getCurrentUser() != null) {
            lblUserName.setText(Main.getCurrentUser().getFullName());
        }
        addUserIcon();
        setupUserBoxClick();
        handleMenuDashboard();
    }

    private void addUserIcon() {
        SVGPath icon = new SVGPath();
        icon.setContent("M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z");
        icon.setFill(Color.WHITE);
        icon.setScaleX(1.1);
        icon.setScaleY(1.1);
        StackPane iconPane = new StackPane(icon);
        iconPane.setPrefSize(28, 28);
        userBox.getChildren().add(0, iconPane);
    }

    private void setupUserBoxClick() {
        userBox.setStyle("-fx-cursor: hand;");
        userBox.setOnMouseClicked(e -> handleEditProfile());
    }

    private void handleEditProfile() {
        ProfileController.showProfileDialog(() -> {
            // Callback: update nama user di sidebar setelah profile diubah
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

    private void setActiveMenu(Label active) {
        Label[] menus = {menuDashboard, menuStudio, menuBooking, menuJadwal};
        for (Label menu : menus) {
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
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
        } catch (IOException e) {
            e.printStackTrace();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(new Label("Gagal memuat halaman: " + e.getMessage()));
        }
    }
}
