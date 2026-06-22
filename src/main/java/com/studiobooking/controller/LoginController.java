package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.dao.UserDAO;
import com.studiobooking.model.User;
import com.studiobooking.util.PasswordToggleUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordPlain;
    @FXML private Button btnTogglePassword;
    @FXML private Label lblUsernameError;
    @FXML private Label lblPasswordError;
    @FXML private Label lblGeneralError;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        PasswordToggleUtil.setupToggle(txtPassword, txtPasswordPlain, btnTogglePassword);
    }

    @FXML
    private void handleLogin() {
        clearErrors();
        boolean valid = true;

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty()) {
            showError(txtUsername, lblUsernameError, "Username wajib diisi");
            valid = false;
        }

        if (password.isEmpty()) {
            showError(txtPassword.isVisible() ? txtPassword : txtPasswordPlain, lblPasswordError, "Password wajib diisi");
            valid = false;
        }

        if (!valid) return;

        User user = userDAO.getByUsername(username);
        if (user == null) {
            showGeneralError("Username tidak ditemukan");
            return;
        }

        if (!user.getPassword().equals(com.studiobooking.util.PasswordUtil.hashPassword(password))) {
            showGeneralError("Password salah");
            return;
        }

        Main.setCurrentUser(user);
        try {
            Main.showDashboard();
        } catch (Exception e) {
            showGeneralError("Gagal membuka dashboard: " + e.getMessage());
        }
    }

    @FXML
    private void handleGoToRegister() {
        try {
            Main.showRegister();
        } catch (Exception e) {
            showGeneralError("Gagal membuka halaman register");
        }
    }

    private void showError(javafx.scene.control.Control field, Label label, String message) {
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void showGeneralError(String message) {
        lblGeneralError.setText(message);
        lblGeneralError.setVisible(true);
        lblGeneralError.setManaged(true);
    }

    private void clearErrors() {
        lblUsernameError.setVisible(false);
        lblUsernameError.setManaged(false);
        lblPasswordError.setVisible(false);
        lblPasswordError.setManaged(false);
        lblGeneralError.setVisible(false);
        lblGeneralError.setManaged(false);
        txtUsername.setStyle("");
        txtPassword.setStyle("");
        txtPasswordPlain.setStyle("");
    }
}
