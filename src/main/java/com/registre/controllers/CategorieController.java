package com.registre.controllers;

import com.registre.models.Categorie;
import com.registre.services.CategorieService;
import com.registre.services.impl.CategorieServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CategorieController extends FicheController<Categorie> {
    @FXML private TableView<Categorie> table;
    @FXML private TableColumn<Categorie, String> nomColumn;
    @FXML private TableColumn<Categorie, String> descriptionColumn;
    @FXML private TextField nomField, descriptionField;

    private final CategorieService service = new CategorieServiceImpl();

    @FXML
    private void initialize() {
        verifierAcces(true);
        VueUtils.colonne(nomColumn, Categorie::getNom);
        VueUtils.colonne(descriptionColumn, Categorie::getDescription);
        preparer(table);
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, ligne) -> {
            if (ligne == null) return;
            nomField.setText(ligne.getNom());
            descriptionField.setText(ligne.getDescription());
        });
        actualiser();
    }

    @FXML
    private void actualiser() {
        charger(service::findAll, this::afficher);
    }

    @Override
    protected boolean correspond(Categorie ligne) {
        return VueUtils.correspond(rechercheField, ligne.getNom(), ligne.getDescription());
    }

    private Categorie lireFormulaire() {
        Categorie ligne = new Categorie();
        ligne.setNom(nomField.getText().strip());
        ligne.setDescription(descriptionField.getText() == null ? "" : descriptionField.getText().strip());
        return ligne;
    }

    private Categorie selection() {
        Categorie ligne = table.getSelectionModel().getSelectedItem();
        if (ligne == null) throw new IllegalArgumentException("Sélectionnez une ligne dans le tableau.");
        return ligne;
    }

    @FXML
    private void ajouter() {
        valider(() -> {
            Categorie ligne = lireFormulaire();
            enregistrer(() -> service.ajouter(ligne), () -> {
                rechercheField.clear();
                actualiser();
            }, "Ajout effectué.");
        });
    }

    @FXML
    private void modifier() {
        valider(() -> {
            Categorie ligne = lireFormulaire();
            ligne.setId(selection().getId());
            enregistrer(() -> service.modifier(ligne), this::actualiser, "Modifications enregistrées.");
        });
    }

    @FXML
    private void supprimer() {
        valider(() -> {
            Categorie ligne = selection();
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
        descriptionField.clear();
        message("");
    }
}
