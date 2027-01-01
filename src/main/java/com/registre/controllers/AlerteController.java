package com.registre.controllers;

import com.registre.models.Produit;
import com.registre.services.ProduitService;
import com.registre.services.impl.ProduitServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AlerteController extends Ecran {
    @FXML private TableView<Produit> table;
    @FXML private TableColumn<Produit, String> referenceColumn, nomColumn, fournisseurColumn, etatColumn;
    @FXML private TableColumn<Produit, Integer> quantiteColumn, seuilColumn;
    @FXML private CheckBox rupturesCheck;

    private final ProduitService service = new ProduitServiceImpl();

    @FXML
    private void initialize() {
        verifierAcces(false);
        VueUtils.colonne(referenceColumn, Produit::getReference);
        VueUtils.colonne(nomColumn, Produit::getNom);
        VueUtils.colonne(fournisseurColumn, p -> p.getFournisseur().getNom());
        VueUtils.colonne(quantiteColumn, Produit::getQuantite);
        VueUtils.colonne(seuilColumn, Produit::getSeuilAlerte);
        VueUtils.colonne(etatColumn, p -> p.getQuantite() == 0 ? "Rupture" : "Stock faible");
        VueUtils.badge(etatColumn, etat -> etat, etat -> etat.equals("Rupture") ? "negatif" : "attention");
        actualiser();
    }

    @FXML
    private void actualiser() {
        boolean ruptures = rupturesCheck.isSelected();
        charger(service::findStockFaible, liste -> {
            table.getItems().setAll(liste.stream().filter(p -> !ruptures || p.getQuantite() == 0).toList());
            message("Produits à réapprovisionner · " + table.getItems().size());
        });
    }
}
