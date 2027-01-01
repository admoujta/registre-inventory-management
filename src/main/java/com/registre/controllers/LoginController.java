package com.registre.controllers;

import com.registre.Main;
import com.registre.services.AuthService;
import com.registre.services.impl.AuthServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController extends Ecran {
    @FXML private TextField emailField, visibleField;
    @FXML private PasswordField passwordField;
    @FXML private Button connexionButton, themeButton, oeilButton;
    @FXML private VBox illustration, panneau;
    @FXML private ProgressIndicator attente;

    private final AuthService authService = new AuthServiceImpl();

    @FXML
    private void initialize() {
        VueUtils.theme(themeButton);
        visibleField.textProperty().bindBidirectional(passwordField.textProperty());
        illustration.visibleProperty().bind(page.widthProperty().greaterThanOrEqualTo(940)
                .and(page.heightProperty().greaterThanOrEqualTo(610)));
        illustration.managedProperty().bind(illustration.visibleProperty());
        attente.visibleProperty().bind(page.disableProperty());
        attente.managedProperty().bind(attente.visibleProperty());
        VueUtils.apparition(panneau);
    }

    @FXML
    private void changerTheme() {
        Main.changerTheme(page.getScene());
        VueUtils.theme(themeButton);
    }

    @FXML
    private void afficherMotDePasse() {
        boolean afficher = passwordField.isVisible();
        VueUtils.visible(visibleField, afficher);
        VueUtils.visible(passwordField, !afficher);
        oeilButton.setAccessibleText(afficher ? "Masquer le mot de passe" : "Afficher le mot de passe");
        TextField actif = afficher ? visibleField : passwordField;
        actif.requestFocus();
        actif.end();
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String motDePasse = passwordField.getText();
        passwordField.clear();
        if (visibleField.isVisible()) afficherMotDePasse();
        charger(() -> authService.login(email, motDePasse), compte -> {
            try {
                Main.afficher((Stage) page.getScene().getWindow(), "main.fxml");
            } catch (IOException | RuntimeException e) {
                authService.logout();
                throw new IllegalStateException("Impossible d’ouvrir votre espace de travail.", e);
            }
        });
    }
}
