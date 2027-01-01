package com.registre.controllers;

import com.registre.models.Fournisseur;
import com.registre.services.FournisseurService;
import com.registre.services.impl.FournisseurServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FournisseurController extends FicheController<Fournisseur> {
    @FXML private TableView<Fournisseur> table;
    @FXML private TableColumn<Fournisseur, String> nomColumn;
    @FXML private TableColumn<Fournisseur, String> telephoneColumn;
    @FXML private TableColumn<Fournisseur, String> emailColumn;
    @FXML private TableColumn<Fournisseur, String> adresseColumn;
    @FXML private TextField nomField, telephoneField, emailField, adresseField;

    private final FournisseurService service = new FournisseurServiceImpl();

    @FXML
    private void initialize() {
        verifierAcces(false);
        VueUtils.colonne(nomColumn, Fournisseur::getNom);
        VueUtils.colonne(telephoneColumn, Fournisseur::getTelephone);
        VueUtils.colonne(emailColumn, Fournisseur::getEmail);
        VueUtils.colonne(adresseColumn, Fournisseur::getAdresse);
        preparer(table);
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, ligne) -> {
            if (ligne == null) return;
            nomField.setText(ligne.getNom());
            telephoneField.setText(ligne.getTelephone());
            emailField.setText(ligne.getEmail());
            adresseField.setText(ligne.getAdresse());
        });
        actualiser();
    }

    @FXML
    private void actualiser() {
        charger(service::findAll, this::afficher);
    }

    @Override
    protected boolean correspond(Fournisseur ligne) {
        return VueUtils.correspond(rechercheField, ligne.getNom(), ligne.getTelephone(), ligne.getEmail(), ligne.getAdresse());
    }

    private Fournisseur lireFormulaire() {
        Fournisseur ligne = new Fournisseur();
        ligne.setNom(nomField.getText().strip());
        ligne.setTelephone(telephoneField.getText() == null ? "" : telephoneField.getText().strip());
        ligne.setEmail(emailField.getText() == null ? "" : emailField.getText().strip());
        ligne.setAdresse(adresseField.getText() == null ? "" : adresseField.getText().strip());
        return ligne;
    }

    private Fournisseur selection() {
        Fournisseur ligne = table.getSelectionModel().getSelectedItem();
        if (ligne == null) throw new IllegalArgumentException("Sélectionnez une ligne dans le tableau.");
        return ligne;
    }

    @FXML
    private void ajouter() {
        valider(() -> {
            Fournisseur ligne = lireFormulaire();
            enregistrer(() -> service.ajouter(ligne), () -> {
                rechercheField.clear();
                actualiser();
            }, "Ajout effectué.");
        });
    }

    @FXML
    private void modifier() {
        valider(() -> {
            Fournisseur ligne = lireFormulaire();
            ligne.setId(selection().getId());
            enregistrer(() -> service.modifier(ligne), this::actualiser, "Modifications enregistrées.");
        });
    }

    @FXML
    private void supprimer() {
        valider(() -> {
            Fournisseur ligne = selection();
            if (VueUtils.confirmer(page, "Supprimer « " + ligne.getNom() + " » ?")) {
                enregistrer(() -> service.supprimer(ligne.getId()), this::actualiser, "Suppression effectuée.");
            }
        });
    }

    @FXML
    @Override
    protected void vider() {
        table.getSelectionModel().clearSelection();
        nomField.clear();
        telephoneField.clear();
        emailField.clear();
        adresseField.clear();
        message("");
    }
}
