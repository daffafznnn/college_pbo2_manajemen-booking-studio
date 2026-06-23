package com.studiobooking.controller;

import com.studiobooking.Main;
import com.studiobooking.auth.GoogleOAuthService;
import com.studiobooking.auth.GoogleProfile;
import com.studiobooking.dao.UserDAO;
import com.studiobooking.exception.AuthenticationException;
import com.studiobooking.model.User;
import com.studiobooking.util.DialogHelper;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

public class LoginController {

    @FXML private Button btnGoogleSignIn;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label lblStatus;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleGoogleSignIn() {
        setAuthInProgress(true);

        Task<User> authTask = new Task<>() {
            @Override
            protected User call() {
                GoogleOAuthService oauthService = new GoogleOAuthService(Main.getAppHostServices());
                GoogleProfile profile = oauthService.authenticate();
                return userDAO.upsertByGoogleId(profile);
            }
        };

        authTask.setOnSucceeded(e -> {
            User user = authTask.getValue();
            Main.setCurrentUser(user);
            try {
                Main.showDashboard();
            } catch (Exception ex) {
                setAuthInProgress(false);
                ex.printStackTrace();
                Throwable root = ex;
                while (root.getCause() != null) root = root.getCause();
                DialogHelper.showWarning("Error",
                        "Gagal membuka dashboard:\n" + root.getClass().getSimpleName() + ": " + root.getMessage());
            }
        });

        authTask.setOnFailed(e -> {
            setAuthInProgress(false);
            Throwable cause = authTask.getException();
            cause.printStackTrace();
            String message = (cause instanceof AuthenticationException)
                    ? cause.getMessage()
                    : "Terjadi kesalahan: " + cause.getMessage();
            DialogHelper.showWarning("Login Gagal", message);
        });

        Thread thread = new Thread(authTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void setAuthInProgress(boolean inProgress) {
        Platform.runLater(() -> {
            btnGoogleSignIn.setDisable(inProgress);
            progressIndicator.setVisible(inProgress);
            progressIndicator.setManaged(inProgress);
            lblStatus.setText(inProgress ? "Menunggu autentikasi Google..." : "");
            lblStatus.setVisible(inProgress);
            lblStatus.setManaged(inProgress);
        });
    }
}
