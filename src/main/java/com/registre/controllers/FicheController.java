package com.registre.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.List;

abstract class FicheController<T> extends Ecran {
    @FXML protected TextField rechercheField;
    @FXML protected VBox formulaire;
    @FXML protected Label nombreLabel;
    @FXML protected Button ficheButton;

    private List<T> lignes = List.of();
    private boolean ouverte = true;
    private TableView<T> tableau;

    protected abstract boolean correspond(T ligne);
    protected abstract void vider();

    protected void preparer(TableView<T> table) {
        tableau = table;
        rechercheField.textProperty().addListener((obs, avant, apres) -> rechercher());
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, selection) -> {
            if (selection != null && !ouverte) basculerFiche();
        });
    }

    @FXML
    protected void basculerFiche() {
        if (!ficheButton.isVisible()) return;
        ouverte = !ouverte;
        ficheButton.setText(ouverte ? "Masquer la fiche" : "Afficher la fiche");
        VueUtils.deplier(formulaire, ouverte);
    }

    protected void afficher(List<T> resultats) {
        lignes = resultats;
        rechercher();
    }

    @FXML
    protected void rechercher() {
        vider();
        tableau.getItems().setAll(lignes.stream().filter(this::correspond).toList());
        tableau.sort();
        nombreLabel.setText(String.valueOf(tableau.getItems().size()));
    }
}
