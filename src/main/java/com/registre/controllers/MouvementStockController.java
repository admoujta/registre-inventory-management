package com.registre.controllers;

import com.registre.enums.TypeMouvement;
import com.registre.models.*;
import com.registre.services.*;
import com.registre.services.impl.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MouvementStockController extends Ecran {
    @FXML private ComboBox<Produit> produitCombo;
    @FXML private ComboBox<TypeMouvement> typeCombo;
    @FXML private TextField quantiteField;
    @FXML private Label disponibleLabel, apresLabel;

    private final ProduitService produits = new ProduitServiceImpl();
    private final MouvementStockService mouvements = new MouvementStockServiceImpl();

    @FXML
    private void initialize() {
        verifierAcces(false);
        VueUtils.listeProduits(produitCombo);
        typeCombo.getItems().setAll(TypeMouvement.values());
        VueUtils.libelle(typeCombo, t -> t == TypeMouvement.ENTREE ? "Entrée" : "Sortie");
        typeCombo.setValue(TypeMouvement.ENTREE);
        quantiteField.textProperty().addListener((obs, avant, apres) -> apercu());
        actualiser();
    }

    @FXML
    private void actualiser() {
        Produit selection = produitCombo.getValue();
        charger(produits::findAll, liste -> {
            produitCombo.getItems().setAll(liste);
            if (selection != null) {
                produitCombo.getItems().stream().filter(p -> p.getId() == selection.getId())
                        .findFirst().ifPresent(produitCombo::setValue);
            }
            apercu();
        });
    }

    @FXML
    private void apercu() {
        Produit produit = produitCombo.getValue();
        disponibleLabel.setText(produit == null ? "—" : String.valueOf(produit.getQuantite()));
        apresLabel.setText("—");
        if (produit == null || typeCombo.getValue() == null) return;
        try {
            int q = Integer.parseInt(quantiteField.getText().strip());
            if (q <= 0) return;
            long total = (long) produit.getQuantite() + (typeCombo.getValue() == TypeMouvement.ENTREE ? q : -q);
            apresLabel.setText(total < 0 ? "Insuffisant" : String.valueOf(total));
        } catch (NumberFormatException ignored) {
            // Le formulaire peut être en cours de saisie.
        }
    }

    @FXML
    private void enregistrer() {
        valider( () -> {
            Produit produit = produitCombo.getValue();
            if (produit == null) throw new IllegalArgumentException("Sélectionnez un produit.");
            int quantite;
            try {
                quantite = Integer.parseInt(quantiteField.getText().strip());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Saisissez une quantité entière positive.");
            }
            if (quantite <= 0) throw new IllegalArgumentException("La quantité doit être positive.");
            TypeMouvement type = typeCombo.getValue();
            String libelle = type == TypeMouvement.ENTREE ? "Entrée" : "Sortie";
            if (!VueUtils.confirmer(page, libelle + " de " + quantite + " × " + produit.getNom() + " ?")) return;
            MouvementStock mouvement = new MouvementStock(type, quantite, produit, null);
            enregistrer(() -> mouvements.ajouter(mouvement), () -> {
                quantiteField.clear();
                actualiser();
            }, "Mouvement enregistré.");
        });
    }
}
