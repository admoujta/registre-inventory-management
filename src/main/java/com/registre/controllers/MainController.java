package com.registre.controllers;

import com.registre.Main;
import com.registre.models.Utilisateur;
import com.registre.services.AuthService;
import com.registre.services.impl.AuthServiceImpl;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class MainController {
    @FXML private StackPane contentArea, racine;
    @FXML private VBox sidebar, groupeCatalogue, groupeStock, groupeAdmin, identite;
    @FXML private Label utilisateurLabel, roleLabel, avatar, marque, rubrique, dateLabel, demoLabel;
    @FXML private Button categoriesButton, utilisateursButton, dashboardButton, alertesButton, historiqueButton;
    @FXML private Button catalogueTitre, stockTitre, adminTitre, themeButton, logoutButton;
    @FXML private ProgressBar progression;

    private final AuthService auth = new AuthServiceImpl();
    private Button actif;
    private boolean reduit;
    private Timeline animationMenu;

    @FXML
    private void initialize() {
        Utilisateur u = auth.getUtilisateurConnecte();
        if (u == null) throw new IllegalStateException("Session absente");
        utilisateurLabel.setText(u.getNom());
        roleLabel.setText(auth.isAdmin() ? "Administrateur" : "Gestionnaire");
        String[] noms = u.getNom().trim().split("\\s+");
        avatar.setText((noms[0].substring(0, 1) + (noms.length > 1 ? noms[noms.length-1].substring(0, 1) : ""))
                .toUpperCase(Locale.ROOT));
        VueUtils.visible(categoriesButton, auth.isAdmin());
        VueUtils.visible(utilisateursButton, auth.isAdmin());
        VueUtils.visible(groupeAdmin, auth.isAdmin());
        VueUtils.visible(adminTitre, auth.isAdmin());
        VueUtils.visible(demoLabel, Boolean.getBoolean("registre.demo"));
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH)));
        VueUtils.theme(themeButton);
        progression.visibleProperty().bind(Ecran.enCours.greaterThan(0));
        logoutButton.disableProperty().bind(progression.visibleProperty());
        for (Button titre : List.of(catalogueTitre, stockTitre, adminTitre)) {
            titre.setOnAction(e -> basculerGroupe(titre));
        }
        racine.widthProperty().addListener((obs, avant, apres) -> {
            double w = apres.doubleValue();
            if (w > 0 && w < 1110 && !reduit) largeurMenu(true);
            if (w >= 1110 && avant.doubleValue() < 1110 && reduit) largeurMenu(false);
            VueUtils.visible(dateLabel, w >= 1000);
        });
        charger(dashboardButton);
    }

    private VBox groupe(Button titre) {
        if (titre == catalogueTitre) return groupeCatalogue;
        return titre == stockTitre ? groupeStock : groupeAdmin;
    }

    private void basculerGroupe(Button titre) {
        boolean ouvrir = !titre.getStyleClass().contains("ouvert");
        if (ouvrir) titre.getStyleClass().add("ouvert");
        else titre.getStyleClass().remove("ouvert");
        VueUtils.deplier(groupe(titre), ouvrir);
    }

    @FXML
    private void hamburger() {
        largeurMenu(!reduit);
    }

    private void largeurMenu(boolean compact) {
        reduit = compact;
        if (animationMenu != null) animationMenu.stop();
        VueUtils.visible(marque, !compact);
        VueUtils.visible(identite, !compact);
        for (Button titre : List.of(catalogueTitre, stockTitre, adminTitre)) {
            if (titre == adminTitre && !auth.isAdmin()) continue;
            VueUtils.visible(titre, !compact);
            if (compact && !titre.getStyleClass().contains("ouvert")) basculerGroupe(titre);
        }
        for (var node : sidebar.lookupAll(".navigation")) {
            Button bouton = (Button) node;
            bouton.setContentDisplay(compact ? ContentDisplay.GRAPHIC_ONLY : ContentDisplay.LEFT);
            bouton.setAlignment(compact ? Pos.CENTER : Pos.CENTER_LEFT);
            bouton.setTooltip(compact ? new Tooltip(bouton.getText()) : null);
        }
        animationMenu = new Timeline(new KeyFrame(Duration.millis(240),
                new KeyValue(sidebar.prefWidthProperty(), compact ? 78 : 230, Interpolator.EASE_BOTH)));
        animationMenu.play();
    }

    @FXML
    private void changerTheme() {
        Main.changerTheme(racine.getScene());
        VueUtils.theme(themeButton);
    }

    @FXML
    private void naviguer(ActionEvent event) {
        charger((Button) event.getSource());
    }

    @FXML
    private void alertes() {
        charger(alertesButton);
    }

    private void charger(Button bouton) {
        if (!auth.isConnecte()) {
            handleLogout();
            return;
        }
        if (!auth.isAdmin() && (bouton == categoriesButton || bouton == utilisateursButton)) return;
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/views/" + bouton.getUserData()));
            Parent vue = loader.load();
            if (loader.getController() instanceof DashboardController dashboard) {
                dashboard.navigation(this::alertes, () -> charger(historiqueButton));
            }
            for (Button titre : List.of(catalogueTitre, stockTitre, adminTitre)) {
                if (groupe(titre).getChildren().contains(bouton) && !titre.getStyleClass().contains("ouvert")) {
                    basculerGroupe(titre);
                }
            }
            // Le fondu porte sur le conteneur, indépendant du style :disabled de la vue.
            StackPane transition = new StackPane(vue);
            transition.setMinSize(0, 0);
            contentArea.getChildren().setAll(transition);
            if (actif != null) actif.getStyleClass().remove("actif");
            actif = bouton;
            actif.getStyleClass().add("actif");
            rubrique.setText(bouton.getText());
            VueUtils.apparition(transition);
        } catch (IOException | RuntimeException e) {
            if (actif == null) throw new IllegalStateException("Tableau de bord indisponible", e);
            VueUtils.toast(racine, "Impossible d’ouvrir cette rubrique.");
        }
    }

    @FXML
    private void handleLogout() {
        Stage stage = (Stage) racine.getScene().getWindow();
        auth.logout();
        try {
            Main.afficher(stage, "login.fxml");
        } catch (IOException e) {
            stage.close();
        }
    }
}
