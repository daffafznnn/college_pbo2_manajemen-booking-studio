package com.studiobooking.util;

import com.studiobooking.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DialogHelper {

    public enum Type { INFO, SUCCESS, WARNING, DANGER, CONFIRM }

    /**
     * Tampilkan dialog informasi (OK saja).
     */
    public static void showInfo(String title, String message) {
        showSimple(title, message, Type.INFO);
    }

    public static void showSuccess(String title, String message) {
        showSimple(title, message, Type.SUCCESS);
    }

    public static void showWarning(String title, String message) {
        showSimple(title, message, Type.WARNING);
    }

    /**
     * Tampilkan dialog konfirmasi. Return true jika user klik "Ya".
     */
    public static boolean showConfirm(String title, String message) {
        return showConfirmDanger(title, message, false);
    }

    /**
     * Tampilkan dialog konfirmasi hapus. Return true jika user klik "Hapus".
     */
    public static boolean showConfirmDanger(String title, String message, boolean isDanger) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType confirmType = new ButtonType("_confirm", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(confirmType);
        dialog.getDialogPane().lookupButton(confirmType).setVisible(false);
        dialog.getDialogPane().lookupButton(confirmType).setManaged(false);

        // Title
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size:17px; -fx-font-weight:700; -fx-text-fill:#0F172A;");
        lblTitle.setWrapText(true);

        // Separator line
        javafx.scene.control.Separator sep = new javafx.scene.control.Separator();
        sep.setStyle("-fx-background-color: #F1F5F9;");

        // Message
        Label lblMessage = new Label(message);
        lblMessage.setStyle("-fx-font-size:14px; -fx-text-fill:#475569;");
        lblMessage.setWrapText(true);
        lblMessage.setMaxWidth(340);

        // Buttons
        Button btnYes = new Button(isDanger ? "Ya, Hapus" : "Ya");
        btnYes.getStyleClass().add(isDanger ? "btn-danger" : "btn-primary");
        btnYes.setDefaultButton(true);

        Button btnNo = new Button("Batal");
        btnNo.getStyleClass().add("btn-secondary");
        btnNo.setCancelButton(true);

        HBox buttons = new HBox(12, btnNo, btnYes);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        btnNo.setOnAction(e -> {
            dialog.setResult(false);
            ((Stage) dialog.getDialogPane().getScene().getWindow()).close();
        });
        btnYes.setOnAction(e -> {
            dialog.setResult(true);
            dialog.close();
        });

        VBox card = new VBox(16);
        card.setPadding(new Insets(28));
        card.setPrefWidth(400);
        card.getChildren().addAll(lblTitle, sep, lblMessage, buttons);

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(wrapper);
        dialog.getDialogPane().setStyle("-fx-background-color: transparent;");

        applyStyle(dialog.getDialogPane());
        showWithBackdrop(dialog);

        Boolean result = dialog.getResult();
        return Boolean.TRUE.equals(result);
    }

    private static void showSimple(String title, String message, Type type) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType closeType = new ButtonType("_close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeType);
        dialog.getDialogPane().lookupButton(closeType).setVisible(false);
        dialog.getDialogPane().lookupButton(closeType).setManaged(false);

        // Icon + Title row
        String iconText;
        String iconColor;
        String iconBg;
        switch (type) {
            case SUCCESS -> { iconText = "✓"; iconColor = "#065F46"; iconBg = "#D1FAE5"; }
            case WARNING -> { iconText = "!"; iconColor = "#92400E"; iconBg = "#FEF3C7"; }
            case DANGER  -> { iconText = "✕"; iconColor = "#991B1B"; iconBg = "#FEE2E2"; }
            default      -> { iconText = "i"; iconColor = "#1D4ED8"; iconBg = "#DBEAFE"; }
        }

        Label iconLabel = new Label(iconText);
        iconLabel.setStyle(
            "-fx-background-color: " + iconBg + ";" +
            "-fx-text-fill: " + iconColor + ";" +
            "-fx-font-size:14px; -fx-font-weight:700;" +
            "-fx-background-radius:9999;" +
            "-fx-padding: 4 10;"
        );

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size:17px; -fx-font-weight:700; -fx-text-fill:#0F172A;");

        HBox titleRow = new HBox(10, iconLabel, lblTitle);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        javafx.scene.control.Separator sep = new javafx.scene.control.Separator();

        Label lblMessage = new Label(message);
        lblMessage.setStyle("-fx-font-size:14px; -fx-text-fill:#475569;");
        lblMessage.setWrapText(true);
        lblMessage.setMaxWidth(340);

        Button btnOk = new Button("OK");
        btnOk.getStyleClass().add("btn-primary");
        btnOk.setDefaultButton(true);
        btnOk.setOnAction(e -> {
            dialog.setResult(null);
            ((Stage) dialog.getDialogPane().getScene().getWindow()).close();
        });

        HBox buttons = new HBox(btnOk);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(16);
        card.setPadding(new Insets(28));
        card.setPrefWidth(400);
        card.getChildren().addAll(titleRow, sep, lblMessage, buttons);

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(wrapper);
        dialog.getDialogPane().setStyle("-fx-background-color: transparent;");

        applyStyle(dialog.getDialogPane());
        showWithBackdrop(dialog);
    }

    public static void applyStyle(DialogPane pane) {
        pane.getStylesheets().add(
            DialogHelper.class.getResource("/css/style.css").toExternalForm()
        );
        Rectangle clip = new Rectangle();
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        pane.setClip(clip);
        pane.setStyle("-fx-background-color: #FFFFFF; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 24, 0, 0, 8);");
        clip.widthProperty().bind(pane.widthProperty());
        clip.heightProperty().bind(pane.heightProperty());
        pane.setBackground(null);
    }

    public static void showWithBackdrop(Dialog<?> dialog) {
        Stage owner = Main.getPrimaryStage();

        StackPane backdrop = new StackPane();
        backdrop.setStyle("-fx-background-color: rgba(15, 23, 42, 0.5);");
        backdrop.getChildren().add(new StackPane());

        Stage backdropStage = new Stage();
        backdropStage.initOwner(owner);
        backdropStage.initModality(Modality.APPLICATION_MODAL);
        backdropStage.initStyle(StageStyle.TRANSPARENT);
        backdropStage.setScene(new Scene(backdrop, Color.TRANSPARENT));
        backdropStage.setWidth(owner.getWidth());
        backdropStage.setHeight(owner.getHeight());
        backdropStage.setX(owner.getX());
        backdropStage.setY(owner.getY());

        dialog.initOwner(backdropStage);
        dialog.initModality(Modality.APPLICATION_MODAL);

        backdropStage.show();
        dialog.showAndWait();
        backdropStage.close();
    }
}
