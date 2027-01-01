package com.registre.controllers;

import com.registre.models.Utilisateur;
import com.registre.services.UtilisateurService;
import com.registre.services.impl.UtilisateurServiceImpl;
import com.registre.enums.Role;
import com.registre.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class UtilisateurController extends FicheController<Utilisateur> {
    @FXML private TableView<Utilisateur> table;
    @FXML private TableColumn<Utilisateur, String> nomColumn;
    @FXML private TableColumn<Utilisateur, String> emailColumn;
    @FXML private TextField nomField, emailField;
    @FXML private TableColumn<Utilisateur, Role> roleColumn;
    @FXML private TableColumn<Utilisateur, String> etatColumn;
    @FXML private ComboBox<Role> roleCombo;
    @FXML private PasswordField passwordField;
    @FXML private Button etatButton;

    private final UtilisateurService service = new UtilisateurServiceImpl();

    @FXML
    private void initialize() {
        verifierAcces(true);
        VueUtils.colonne(nomColumn, Utilisateur::getNom);
        VueUtils.colonne(emailColumn, Utilisateur::getEmail);
        VueUtils.colonne(roleColumn, Utilisateur::getRole);
        VueUtils.colonne(etatColumn, u -> u.isActif() ? "Actif" : "Inactif");
        VueUtils.badge(etatColumn, etat -> etat, etat -> etat.equals("Actif") ? "positif" : "negatif");
        roleCombo.getItems().setAll(Role.values());
        roleCombo.setValue(Role.GESTIONNAIRE);
        preparer(table);
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, ligne) -> {
            if (ligne == null) return;
            nomField.setText(ligne.getNom());
            emailField.setText(ligne.getEmail());
            roleCombo.setValue(ligne.getRole());
            passwordField.clear();
            etatButton.setText(ligne.isActif() ? "Désactiver" : "Activer");
        });
        actualiser();
    }

    @FXML
    private void actualiser() {
        charger(service::findAll, this::afficher);
    }

    @Override
    protected boolean correspond(Utilisateur ligne) {
        return VueUtils.correspond(rechercheField, ligne.getNom(), ligne.getEmail());
    }

    private Utilisateur lireFormulaire() {
        Utilisateur ligne = new Utilisateur();
        ligne.setNom(nomField.getText().strip());
        ligne.setEmail(emailField.getText().strip());
        ligne.setRole(roleCombo.getValue());
        return ligne;
    }

    private Utilisateur selection() {
        Utilisateur ligne = table.getSelectionModel().getSelectedItem();
        if (ligne == null) throw new IllegalArgumentException("Sélectionnez une ligne dans le tableau.");
        return ligne;
    }

    @FXML
    private void ajouter() {
        valider(() -> {
            Utilisateur ligne = lireFormulaire();
            String motDePasse = passwordField.getText();
            enregistrer(() -> service.ajouter(ligne, motDePasse), () -> {
                rechercheField.clear();
                actualiser();
            }, "Ajout effectué.");
        });
    }

    @FXML
    private void modifier() {
        valider(() -> {
            Utilisateur ligne = lireFormulaire();
            ligne.setId(selection().getId());
            if (!passwordField.getText().isEmpty()) {
                throw new IllegalArgumentException("Utilisez le bouton Mot de passe pour changer le mot de passe.");
            }
            if (ligne.getRole() != selection().getRole()) verifierAutreCompte();
            enregistrer(() -> service.modifier(ligne), this::actualiser, "Modifications enregistrées.");
        });
    }

    @FXML
    private void supprimer() {
        valider(() -> {
            Utilisateur ligne = selection();
            verifierAutreCompte();
            if (VueUtils.confirmer(page, "Supprimer « " + ligne.getNom() + " » ?")) {
                enregistrer(() -> service.supprimer(ligne.getId()), this::actualiser, "Suppression effectuée.");
            }
        });
    }

    private void verifierAutreCompte() {
        verifierAcces(true);
        if (selection().getId() == SessionManager.getUtilisateurConnecte().getId()) {
            throw new IllegalArgumentException("Cette action est indisponible sur le compte connecté.");
        }
    }

    @FXML
    private void changerEtat() {
        valider(() -> {
            verifierAutreCompte();
            Utilisateur ligne = selection();
            String verbe = ligne.isActif() ? "Désactiver" : "Activer";
            if (!VueUtils.confirmer(page, verbe + " le compte de " + ligne.getNom() + " ?")) return;
            enregistrer(() -> {
                if (ligne.isActif()) service.desactiver(ligne.getId());
                else service.activer(ligne.getId());
            }, this::actualiser, "État du compte mis à jour.");
        });
    }

    @FXML
    private void changerMotDePasse() {
        valider(() -> {
            Utilisateur ligne = selection();
            if (VueUtils.confirmer(page, "Changer le mot de passe de " + ligne.getNom() + " ?")) {
                String motDePasse = passwordField.getText();
                enregistrer(() -> service.changerMotDePasse(ligne.getId(), motDePasse),
                        passwordField::clear, "Mot de passe modifié.");
            }
        });
    }

    @FXML
    @Override
    protected void vider() {
        table.getSelectionModel().clearSelection();
        nomField.clear();
        emailField.clear();
        roleCombo.setValue(Role.GESTIONNAIRE);
        passwordField.clear();
        etatButton.setText("Activer / désactiver");
        message("");
    }
}
