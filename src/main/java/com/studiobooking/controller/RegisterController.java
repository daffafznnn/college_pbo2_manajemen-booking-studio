package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.UserDAO;
import com.studiobooking.model.User;
import com.studiobooking.util.DialogHelper;
import com.studiobooking.util.PasswordToggleUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {
    @FXML private TextField txtFullName;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordPlain;
    @FXML private Button btnTogglePassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private TextField txtConfirmPasswordPlain;
    @FXML private Button btnToggleConfirmPassword;
    @FXML private Label lblFullNameError;
    @FXML private Label lblUsernameError;
    @FXML private Label lblPasswordError;
    @FXML private Label lblConfirmPasswordError;
    @FXML private Label lblGeneralError;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        PasswordToggleUtil.setupToggle(txtPassword, txtPasswordPlain, btnTogglePassword);
        PasswordToggleUtil.setupToggle(txtConfirmPassword, txtConfirmPasswordPlain, btnToggleConfirmPassword);
    }

    @FXML
    private void handleRegister() {
        clearErrors();
        boolean valid = true;

        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();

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

        // Validate password
        boolean passwordValid = true;
        javafx.scene.control.Control activePasswordField = txtPassword.isVisible() ? txtPassword : txtPasswordPlain;
        if (password.isEmpty()) {
            showFieldError(activePasswordField, lblPasswordError, "Password wajib diisi");
            valid = false;
            passwordValid = false;
        } else if (password.length() < 6) {
            showFieldError(activePasswordField, lblPasswordError, "Password minimal 6 karakter");
            valid = false;
            passwordValid = false;
        } else if (password.length() > 255) {
            showFieldError(activePasswordField, lblPasswordError, "Password maksimal 255 karakter");
            valid = false;
            passwordValid = false;
        }

        // Validate confirm password — hanya jika password lolos validasi
        if (passwordValid) {
            javafx.scene.control.Control activeConfirmField = txtConfirmPassword.isVisible() ? txtConfirmPassword : txtConfirmPasswordPlain;
            if (confirmPassword.isEmpty()) {
                showFieldError(activeConfirmField, lblConfirmPasswordError, "Konfirmasi password wajib diisi");
                valid = false;
            } else if (!confirmPassword.equals(password)) {
                showFieldError(activeConfirmField, lblConfirmPasswordError, "Konfirmasi password tidak cocok");
                valid = false;
            }
        }

        if (!valid) return;

        // Check duplicate username
        if (userDAO.existsByUsername(username)) {
            showFieldError(txtUsername, lblUsernameError, "Username sudah terdaftar");
            return;
        }

        // Save user
        User newUser = new User(fullName, username, com.studiobooking.util.PasswordUtil.hashPassword(password));
        userDAO.insert(newUser);

        showGeneralError(""); // clear
        DialogHelper.showSuccess(
            "Registrasi Berhasil",
            "Akun untuk \"" + fullName + "\" berhasil dibuat.\nSilakan login dengan username dan password Anda."
        );
        try {
            Main.showLogin();
        } catch (Exception e) {
            showGeneralError("Gagal membuka halaman login");
        }
    }

    @FXML
    private void handleGoToLogin() {
        try {
            Main.showLogin();
        } catch (Exception e) {
            showGeneralError("Gagal membuka halaman login");
        }
    }

    private void showFieldError(javafx.scene.control.Control field, Label label, String message) {
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void showGeneralError(String message) {
        if (message.isEmpty()) {
            lblGeneralError.setVisible(false);
            lblGeneralError.setManaged(false);
        } else {
            lblGeneralError.setText(message);
            lblGeneralError.setVisible(true);
            lblGeneralError.setManaged(true);
        }
    }

    private void clearErrors() {
        lblFullNameError.setVisible(false);
        lblFullNameError.setManaged(false);
        lblUsernameError.setVisible(false);
        lblUsernameError.setManaged(false);
        lblPasswordError.setVisible(false);
        lblPasswordError.setManaged(false);
        lblConfirmPasswordError.setVisible(false);
        lblConfirmPasswordError.setManaged(false);
        lblGeneralError.setVisible(false);
        lblGeneralError.setManaged(false);
        txtFullName.setStyle("");
        txtUsername.setStyle("");
        txtPassword.setStyle("");
        txtPasswordPlain.setStyle("");
        txtConfirmPassword.setStyle("");
        txtConfirmPasswordPlain.setStyle("");
    }
}
