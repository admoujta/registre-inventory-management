package com.registre.controllers;

import com.registre.Main;
import com.registre.exceptions.AuthentificationException;
import com.registre.services.AuthService;
import com.registre.services.impl.AuthServiceImpl;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private final AuthService authService =
            new AuthServiceImpl();

    @FXML
    private void handleLogin() {

        messageLabel.setText("");

        try {

            authService.login(
                    emailField.getText(),
                    passwordField.getText()
            );

            Parent root = FXMLLoader.load(
                    Main.class.getResource("/views/main.fxml")
            );

            Stage stage = (Stage)
                    emailField.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.centerOnScreen();

        } catch (AuthentificationException e) {

            messageLabel.setText(e.getMessage());

        } catch (Exception e) {

            authService.logout();

            messageLabel.setText(
                    "Impossible d'ouvrir l'application"
            );

        } finally {

            passwordField.clear();
        }
    }
}