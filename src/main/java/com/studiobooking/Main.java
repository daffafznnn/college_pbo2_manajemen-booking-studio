package com.studiobooking;

import com.studiobooking.model.User;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {

    private static User currentUser;
    private static Stage primaryStage;
    private static Scene mainScene;
    private static StackPane rootContainer;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        rootContainer = new StackPane();
        mainScene = new Scene(rootContainer);
        mainScene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        stage.setTitle("Studio Musik Booking");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(mainScene);
        stage.setMaximized(true);
        stage.show();

        showLogin();
    }

    public static void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/login.fxml"));
        Parent root = loader.load();
        transitionTo(root);
        primaryStage.setTitle("Login — Studio Musik Booking");
    }

    public static void showRegister() throws Exception {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/register.fxml"));
        Parent root = loader.load();
        transitionTo(root);
        primaryStage.setTitle("Register — Studio Musik Booking");
    }

    public static void showDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/dashboard.fxml"));
        Parent root = loader.load();
        transitionTo(root);
        primaryStage.setTitle("Dashboard — Studio Musik Booking");
    }

    private static void transitionTo(Parent newRoot) {
        rootContainer.getChildren().clear();
        newRoot.setOpacity(0);
        rootContainer.getChildren().add(newRoot);

        FadeTransition ft = new FadeTransition(Duration.millis(200), newRoot);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
