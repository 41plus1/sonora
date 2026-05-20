package com.sonora.controller;

import com.sonora.dao.json.DAOFactory;
import com.sonora.model.person.User;
import com.sonora.model.person.UserTier;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Optional;

public class LoginController {
    private Stage stage;
    private Main mainController;
    private boolean loginSuccessful = false;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Button registerButton;
    @FXML private CheckBox premiumCheckBox;

    public LoginController() {
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setMainController(Main mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        loginButton.setOnAction(event -> handleLogin());
        registerButton.setOnAction(event -> handleRegister());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Validation Error", "Please fill all the fields");
            return;
        }

        Optional<User> user = findUserByUsernameAndPassword(username, password);

        if (user.isPresent()) {
            UserSession.getInstance().setCurrentUser(user.get());
            loginSuccessful = true;
            stage.close();
        } else {
            showAlert("Login Failed", "Invalid username or password");
            passwordField.clear();
        }
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Validation Error", "Please fill all the fields");
            return;
        }

        // Check if user already exists
        if (findUserByUsername(username).isPresent()) {
            showAlert("Registration Error", "This username is already registered");
            return;
        }

        // Create new user
        int newId = getNextId();
        UserTier tier = premiumCheckBox != null && premiumCheckBox.isSelected()
            ? UserTier.PREMIUM
            : UserTier.FREE;
        User newUser = new User(
                newId,
                username,
                password,
                "", // Empty photo
                new java.util.ArrayList<>(),
                new java.util.ArrayList<>(),
                new java.util.ArrayList<>(),
                new java.util.ArrayList<>(),
            new java.util.ArrayList<>(),
            tier
        );

        DAOFactory.getUserRepository().save(newUser);
        UserSession.getInstance().setCurrentUser(newUser);
        loginSuccessful = true;
        showAlert("Success", "Account created successfully!");
        stage.close();
    }

    private Optional<User> findUserByUsernameAndPassword(String username, String password) {
        return DAOFactory.getUserRepository().findAll().stream()
                .filter(user -> user.getUsername().equals(username) && user.getPassword().equals(password))
                .findFirst();
    }

    private Optional<User> findUserByUsername(String username) {
        return DAOFactory.getUserRepository().findAll().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }

    private int getNextId() {
        int maxId = 0;
        for (User user : DAOFactory.getUserRepository().findAll()) {
            if (user.getId() > maxId) {
                maxId = user.getId();
            }
        }
        return maxId + 1;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public boolean isLoginSuccessful() {
        return loginSuccessful;
    }
}
