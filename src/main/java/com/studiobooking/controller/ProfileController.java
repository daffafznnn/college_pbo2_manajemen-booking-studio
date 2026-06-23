package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.model.User;
import com.studiobooking.util.DialogHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class ProfileController {

    public static void showProfileDialog(Runnable onProfileUpdated) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Profil Akun");
        dialog.setHeaderText(null);

        ButtonType closeType = new ButtonType("_close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeType);
        dialog.getDialogPane().lookupButton(closeType).setVisible(false);
        dialog.getDialogPane().lookupButton(closeType).setManaged(false);

        User user = Main.getCurrentUser();

        // Avatar icon
        SVGPath icon = new SVGPath();
        icon.setContent("M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z");
        icon.setFill(Color.WHITE);
        StackPane avatarPane = new StackPane(icon);
        avatarPane.setPrefSize(56, 56);
        avatarPane.setStyle("-fx-background-color: #4F8EF7; -fx-background-radius: 9999;");

        // Name
        Label lblName = new Label(user != null ? user.getFullName() : "-");
        lblName.setStyle("-fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: #0F172A;");
        lblName.setWrapText(true);

        // Email
        Label lblEmailTag = new Label("Email (Google)");
        lblEmailTag.getStyleClass().add("label-secondary");
        Label lblEmail = new Label(user != null ? user.getEmail() : "-");
        lblEmail.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");
        lblEmail.setWrapText(true);

        // Google ID
        Label lblGoogleIdTag = new Label("Google ID");
        lblGoogleIdTag.getStyleClass().add("label-secondary");
        Label lblGoogleId = new Label(user != null ? user.getGoogleId() : "-");
        lblGoogleId.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

        // Info note
        Label lblNote = new Label("Profil dikelola melalui akun Google Anda.");
        lblNote.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8; -fx-font-style: italic;");
        lblNote.setWrapText(true);

        Button btnClose = new Button("Tutup");
        btnClose.getStyleClass().add("btn-primary");
        btnClose.setDefaultButton(true);
        btnClose.setOnAction(e ->
                ((Stage) dialog.getDialogPane().getScene().getWindow()).close());

        HBox buttons = new HBox(btnClose);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(16);
        card.setPadding(new Insets(28));
        card.setPrefWidth(380);
        card.setAlignment(Pos.TOP_CENTER);
        card.getChildren().addAll(
                avatarPane,
                lblName,
                new javafx.scene.control.Separator(),
                new VBox(4, lblEmailTag, lblEmail),
                new VBox(4, lblGoogleIdTag, lblGoogleId),
                lblNote,
                buttons
        );

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(4));

        dialog.getDialogPane().setContent(wrapper);
        dialog.getDialogPane().setPrefSize(420, 380);
        dialog.getDialogPane().setStyle("-fx-background-color: transparent;");

        DialogHelper.applyStyle(dialog.getDialogPane());
        DialogHelper.showWithBackdrop(dialog);
    }
}
