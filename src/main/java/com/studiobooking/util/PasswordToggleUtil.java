package com.studiobooking.util;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.geometry.Pos;

/**
 * Utility untuk membuat komponen password field dengan toggle show/hide
 * menggunakan ikon SVG mata yang konsisten di semua platform.
 */
public class PasswordToggleUtil {

    private static final String EYE_OPEN_PATH =
            "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z";

    private static final String EYE_CLOSED_PATH =
            "M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z";

    private static SVGPath createEyeIcon(String pathData) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.setFill(Color.web("#64748B"));
        svg.setScaleX(0.85);
        svg.setScaleY(0.85);
        return svg;
    }

    public static SVGPath createOpenEye() {
        return createEyeIcon(EYE_OPEN_PATH);
    }

    public static SVGPath createClosedEye() {
        return createEyeIcon(EYE_CLOSED_PATH);
    }

    /**
     * Membuat StackPane yang menumpuk PasswordField, TextField, dan Button toggle.
     * Bidirectional binding dilakukan secara otomatis.
     */
    public static StackPane createPasswordContainer(PasswordField passwordField, TextField plainTextField, Button toggleButton) {
        StackPane container = new StackPane();

        passwordField.setStyle("-fx-padding: 10 40 10 14;");
        plainTextField.setStyle("-fx-padding: 10 40 10 14;");
        plainTextField.setManaged(false);
        plainTextField.setVisible(false);
        plainTextField.textProperty().bindBidirectional(passwordField.textProperty());

        toggleButton.setGraphic(createOpenEye());
        toggleButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0 10 0 0;");
        toggleButton.setFocusTraversable(false);
        StackPane.setAlignment(toggleButton, Pos.CENTER_RIGHT);

        toggleButton.setOnAction(e -> {
            if (passwordField.isVisible()) {
                // Show password
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                plainTextField.setVisible(true);
                plainTextField.setManaged(true);
                toggleButton.setGraphic(createClosedEye());
            } else {
                // Hide password
                plainTextField.setVisible(false);
                plainTextField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                toggleButton.setGraphic(createOpenEye());
            }
        });

        container.getChildren().addAll(passwordField, plainTextField, toggleButton);
        return container;
    }

    /**
     * Setup toggle pada komponen yang sudah ada di FXML.
     * Tidak membuat StackPane baru -- hanya bind, set graphic, dan attach handler.
     */
    public static void setupToggle(PasswordField passwordField, TextField plainTextField, Button toggleButton) {
        plainTextField.setManaged(false);
        plainTextField.setVisible(false);
        plainTextField.textProperty().bindBidirectional(passwordField.textProperty());

        toggleButton.setGraphic(createOpenEye());
        toggleButton.setFocusTraversable(false);

        toggleButton.setOnAction(e -> {
            if (passwordField.isVisible()) {
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                plainTextField.setVisible(true);
                plainTextField.setManaged(true);
                toggleButton.setGraphic(createClosedEye());
            } else {
                plainTextField.setVisible(false);
                plainTextField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                toggleButton.setGraphic(createOpenEye());
            }
        });
    }
}
