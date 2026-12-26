package com.registre.controllers;

import com.registre.Main;
import com.registre.utils.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contentArea;

    @FXML
    private Label utilisateurLabel;

    @FXML
    private Button categoriesButton;

    @FXML
    private Button fournisseursButton;

    @FXML
    private Button utilisateursButton;

    @FXML
    public void initialize() {

        utilisateurLabel.setText(
                SessionManager.getUtilisateurConnecte().getNom()
                        + " - "
                        + SessionManager.getUtilisateurConnecte().getRole()
        );

        boolean admin = SessionManager.isAdmin();

        categoriesButton.setVisible(admin);
        categoriesButton.setManaged(admin);

        fournisseursButton.setVisible(admin);
        fournisseursButton.setManaged(admin);

        utilisateursButton.setVisible(admin);
        utilisateursButton.setManaged(admin);

        showDashboard();
    }

    private void loadView(String fichier) {

        try {
            Parent view = FXMLLoader.load(
                    Main.class.getResource("/views/" + fichier)
            );

            contentArea.getChildren().setAll(view);

        } catch (IOException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Erreur de navigation");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void showDashboard() {
        loadView("dashboard.fxml");
    }

    @FXML
    private void showProduits() {
        loadView("produits.fxml");
    }

    @FXML
    private void showCategories() {
        if (SessionManager.isAdmin()) {
            loadView("categories.fxml");
        }
    }

    @FXML
    private void showFournisseurs() {
        if (SessionManager.isAdmin()) {
            loadView("fournisseurs.fxml");
        }
    }

    @FXML
    private void showMouvements() {
        loadView("mouvements.fxml");
    }

    @FXML
    private void showHistorique() {
        loadView("historique.fxml");
    }

    @FXML
    private void showUtilisateurs() {
        if (SessionManager.isAdmin()) {
            loadView("utilisateurs.fxml");
        }
    }

    @FXML
    private void showAlertes() {
        loadView("alertes.fxml");
    }

    @FXML
    private void handleLogout() throws IOException {

        SessionManager.fermerSession();

        Parent root = FXMLLoader.load(
                Main.class.getResource("/views/login.fxml")
        );

        Stage stage = (Stage) contentArea.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.centerOnScreen();
    }
}