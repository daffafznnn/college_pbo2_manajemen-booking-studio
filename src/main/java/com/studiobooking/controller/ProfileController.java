package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.UserDAO;
import com.studiobooking.model.User;
import com.studiobooking.util.DialogHelper;
import com.studiobooking.util.PasswordToggleUtil;
import com.studiobooking.util.PasswordUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ProfileController {

    private static final UserDAO userDAO = new UserDAO();

    public static void showProfileDialog(Runnable onProfileUpdated) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText(null);

        ButtonType closeType = new ButtonType("_close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeType);
        dialog.getDialogPane().lookupButton(closeType).setVisible(false);
        dialog.getDialogPane().lookupButton(closeType).setManaged(false);

        User currentUser = Main.getCurrentUser();

        // ============================================================
        // TAB 1: Profile
        // ============================================================
        TextField txtFullName = new TextField(currentUser.getFullName());
        txtFullName.setPromptText("Masukkan nama lengkap");

        TextField txtUsername = new TextField(currentUser.getUsername());
        txtUsername.setPromptText("Masukkan username");

        Label lblFullNameError = new Label();
        lblFullNameError.getStyleClass().add("label-error");
        lblFullNameError.setVisible(false);
        lblFullNameError.setManaged(false);

        Label lblUsernameError = new Label();
        lblUsernameError.getStyleClass().add("label-error");
        lblUsernameError.setVisible(false);
        lblUsernameError.setManaged(false);

        Button btnSaveProfile = new Button("Simpan");
        btnSaveProfile.getStyleClass().add("btn-primary");
        btnSaveProfile.setDefaultButton(true);

        Button btnCancelProfile = new Button("Batal");
        btnCancelProfile.getStyleClass().add("btn-secondary");
        btnCancelProfile.setOnAction(e ->
                ((Stage) dialog.getDialogPane().getScene().getWindow()).close());

        HBox profileButtons = new HBox(12, btnCancelProfile, btnSaveProfile);
        profileButtons.setAlignment(Pos.CENTER_RIGHT);
        profileButtons.setPadding(new Insets(4, 0, 0, 0));

        VBox profileForm = new VBox(10);
        profileForm.setPadding(new Insets(12));

        Label lblFN = new Label("Nama Lengkap");
        lblFN.getStyleClass().add("label-secondary");
        Label lblUN = new Label("Username");
        lblUN.getStyleClass().add("label-secondary");

        profileForm.getChildren().addAll(
                new VBox(6, lblFN, txtFullName, lblFullNameError),
                new VBox(6, lblUN, txtUsername, lblUsernameError),
                profileButtons
        );

        btnSaveProfile.setOnAction(e -> {
            // Clear errors
            lblFullNameError.setVisible(false);
            lblFullNameError.setManaged(false);
            lblUsernameError.setVisible(false);
            lblUsernameError.setManaged(false);
            txtFullName.setStyle("");
            txtUsername.setStyle("");

            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            boolean valid = true;

            // Validate fullName
            if (fullName.isEmpty()) {
                showFieldError(txtFullName, lblFullNameError, "Nama lengkap wajib diisi");
                valid = false;
            } else if (fullName.length() < 3) {
                showFieldError(txtFullName, lblFullNameError, "Nama lengkap minimal 3 karakter");
                valid = false;
            } else if (fullName.length() > 100) {
                showFieldError(txtFullName, lblFullNameError, "Nama lengkap maksimal 100 karakter");
                valid = false;
            } else if (!fullName.matches("[a-zA-Z\\s]+")) {
                showFieldError(txtFullName, lblFullNameError, "Nama lengkap hanya boleh berisi huruf dan spasi");
                valid = false;
            }

            // Validate username
            if (username.isEmpty()) {
                showFieldError(txtUsername, lblUsernameError, "Username wajib diisi");
                valid = false;
            } else if (username.length() < 4) {
                showFieldError(txtUsername, lblUsernameError, "Username minimal 4 karakter");
                valid = false;
            } else if (username.length() > 50) {
                showFieldError(txtUsername, lblUsernameError, "Username maksimal 50 karakter");
                valid = false;
            } else if (!username.matches("[a-zA-Z0-9_]+")) {
                showFieldError(txtUsername, lblUsernameError, "Username hanya boleh berisi huruf, angka, atau underscore");
                valid = false;
            }

            if (!valid) return;

            // Check username uniqueness (exclude current user)
            if (!username.equals(currentUser.getUsername()) &&
                    userDAO.existsByUsernameExcludeId(username, currentUser.getId())) {
                showFieldError(txtUsername, lblUsernameError, "Username sudah digunakan");
                return;
            }

            // Update profile
            currentUser.setFullName(fullName);
            currentUser.setUsername(username);
            userDAO.update(currentUser);

            ((Stage) dialog.getDialogPane().getScene().getWindow()).close();
            if (onProfileUpdated != null) {
                onProfileUpdated.run();
            }
            DialogHelper.showSuccess("Profil Diperbarui", "Data profil Anda berhasil diperbarui.");
        });

        // ============================================================
        // TAB 2: Ubah Password
        // ============================================================
        PasswordField txtOldPassword = new PasswordField();
        txtOldPassword.setPromptText("Masukkan password lama");
        TextField txtOldPasswordPlain = new TextField();
        txtOldPasswordPlain.setPromptText("Masukkan password lama");
        Button btnToggleOld = new Button();
        StackPane containerOld = PasswordToggleUtil.createPasswordContainer(txtOldPassword, txtOldPasswordPlain, btnToggleOld);

        PasswordField txtNewPassword = new PasswordField();
        txtNewPassword.setPromptText("Masukkan password baru");
        TextField txtNewPasswordPlain = new TextField();
        txtNewPasswordPlain.setPromptText("Masukkan password baru");
        Button btnToggleNew = new Button();
        StackPane containerNew = PasswordToggleUtil.createPasswordContainer(txtNewPassword, txtNewPasswordPlain, btnToggleNew);

        PasswordField txtConfirmPassword = new PasswordField();
        txtConfirmPassword.setPromptText("Ulangi password baru");
        TextField txtConfirmPasswordPlain = new TextField();
        txtConfirmPasswordPlain.setPromptText("Ulangi password baru");
        Button btnToggleConfirm = new Button();
        StackPane containerConfirm = PasswordToggleUtil.createPasswordContainer(txtConfirmPassword, txtConfirmPasswordPlain, btnToggleConfirm);

        Label lblOldPasswordError = new Label();
        lblOldPasswordError.getStyleClass().add("label-error");
        lblOldPasswordError.setVisible(false);
        lblOldPasswordError.setManaged(false);

        Label lblNewPasswordError = new Label();
        lblNewPasswordError.getStyleClass().add("label-error");
        lblNewPasswordError.setVisible(false);
        lblNewPasswordError.setManaged(false);

        Label lblConfirmPasswordError = new Label();
        lblConfirmPasswordError.getStyleClass().add("label-error");
        lblConfirmPasswordError.setVisible(false);
        lblConfirmPasswordError.setManaged(false);

        Button btnSavePassword = new Button("Simpan");
        btnSavePassword.getStyleClass().add("btn-primary");

        Button btnCancelPassword = new Button("Batal");
        btnCancelPassword.getStyleClass().add("btn-secondary");
        btnCancelPassword.setOnAction(e ->
                ((Stage) dialog.getDialogPane().getScene().getWindow()).close());

        HBox passwordButtons = new HBox(12, btnCancelPassword, btnSavePassword);
        passwordButtons.setAlignment(Pos.CENTER_RIGHT);
        passwordButtons.setPadding(new Insets(4, 0, 0, 0));

        Label lblOP = new Label("Password Lama");
        lblOP.getStyleClass().add("label-secondary");
        Label lblNP = new Label("Password Baru");
        lblNP.getStyleClass().add("label-secondary");
        Label lblCP = new Label("Konfirmasi Password Baru");
        lblCP.getStyleClass().add("label-secondary");

        VBox passwordForm = new VBox(10);
        passwordForm.setPadding(new Insets(12));
        passwordForm.getChildren().addAll(
                new VBox(6, lblOP, containerOld, lblOldPasswordError),
                new VBox(6, lblNP, containerNew, lblNewPasswordError),
                new VBox(6, lblCP, containerConfirm, lblConfirmPasswordError),
                passwordButtons
        );

        btnSavePassword.setOnAction(e -> {
            // Clear errors
            lblOldPasswordError.setVisible(false);
            lblOldPasswordError.setManaged(false);
            lblNewPasswordError.setVisible(false);
            lblNewPasswordError.setManaged(false);
            lblConfirmPasswordError.setVisible(false);
            lblConfirmPasswordError.setManaged(false);
            txtOldPassword.setStyle("");
            txtOldPasswordPlain.setStyle("");
            txtNewPassword.setStyle("");
            txtNewPasswordPlain.setStyle("");
            txtConfirmPassword.setStyle("");
            txtConfirmPasswordPlain.setStyle("");

            String oldPassword = txtOldPassword.getText();
            String newPassword = txtNewPassword.getText();
            String confirmPassword = txtConfirmPassword.getText();
            boolean valid = true;

            // Validate old password
            Control activeOld = txtOldPassword.isVisible() ? txtOldPassword : txtOldPasswordPlain;
            if (oldPassword.isEmpty()) {
                showFieldError(activeOld, lblOldPasswordError, "Password lama wajib diisi");
                valid = false;
            }

            // Validate new password
            boolean newPasswordValid = true;
            Control activeNew = txtNewPassword.isVisible() ? txtNewPassword : txtNewPasswordPlain;
            if (newPassword.isEmpty()) {
                showFieldError(activeNew, lblNewPasswordError, "Password baru wajib diisi");
                valid = false;
                newPasswordValid = false;
            } else if (newPassword.length() < 6) {
                showFieldError(activeNew, lblNewPasswordError, "Password baru minimal 6 karakter");
                valid = false;
                newPasswordValid = false;
            } else if (newPassword.equals(oldPassword)) {
                showFieldError(activeNew, lblNewPasswordError, "Password baru tidak boleh sama dengan password lama");
                valid = false;
                newPasswordValid = false;
            }

            // Validate confirm password
            if (newPasswordValid) {
                Control activeConfirm = txtConfirmPassword.isVisible() ? txtConfirmPassword : txtConfirmPasswordPlain;
                if (confirmPassword.isEmpty()) {
                    showFieldError(activeConfirm, lblConfirmPasswordError, "Konfirmasi password wajib diisi");
                    valid = false;
                } else if (!confirmPassword.equals(newPassword)) {
                    showFieldError(activeConfirm, lblConfirmPasswordError, "Konfirmasi password tidak cocok");
                    valid = false;
                }
            }

            if (!valid) return;

            // Verify old password
            String oldPasswordHash = PasswordUtil.hashPassword(oldPassword);
            if (!userDAO.verifyPassword(currentUser.getId(), oldPasswordHash)) {
                showFieldError(activeOld, lblOldPasswordError, "Password lama salah");
                return;
            }

            // Update password
            String newPasswordHash = PasswordUtil.hashPassword(newPassword);
            userDAO.updatePassword(currentUser.getId(), newPasswordHash);

            // Update current user's password in memory
            currentUser.setPassword(newPasswordHash);

            // Clear fields
            txtOldPassword.clear();
            txtNewPassword.clear();
            txtConfirmPassword.clear();

            DialogHelper.showSuccess("Password Diubah", "Password berhasil diubah.");
        });

        // ============================================================
        // TAB PANE
        // ============================================================
        ScrollPane scrollProfile = new ScrollPane(profileForm);
        scrollProfile.setFitToWidth(true);
        scrollProfile.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollProfile.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollProfile.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        ScrollPane scrollPassword = new ScrollPane(passwordForm);
        scrollPassword.setFitToWidth(true);
        scrollPassword.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPassword.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPassword.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        Tab tabProfile = new Tab("Profile", scrollProfile);
        tabProfile.setClosable(false);

        Tab tabPassword = new Tab("Ubah Password", scrollPassword);
        tabPassword.setClosable(false);

        TabPane tabPane = new TabPane(tabProfile, tabPassword);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Dialog title
        Label lblTitle = new Label("Edit Profile");
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: #0F172A;");

        VBox card = new VBox(10, lblTitle, tabPane);
        card.setPadding(new Insets(20));
        card.setPrefWidth(440);

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(4));

        dialog.getDialogPane().setContent(wrapper);
        dialog.getDialogPane().setPrefSize(480, 420);
        dialog.getDialogPane().setStyle("-fx-background-color: transparent;");

        DialogHelper.applyStyle(dialog.getDialogPane());
        DialogHelper.showWithBackdrop(dialog);
    }

    private static void showFieldError(Control field, Label label, String message) {
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }
}
