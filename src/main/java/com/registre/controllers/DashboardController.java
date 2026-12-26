package com.registre.controllers;

import com.registre.services.*;
import com.registre.services.impl.*;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML
    private Label totalProduitsLabel;

    @FXML
    private Label totalCategoriesLabel;

    @FXML
    private Label totalFournisseursLabel;

    @FXML
    private Label stockFaibleLabel;

    @FXML
    private Label totalMouvementsLabel;

    @FXML
    private Label totalQuantiteLabel;

    @FXML
    private Label messageLabel;

    private final ProduitService produitService =
            new ProduitServiceImpl();

    private final CategorieService categorieService =
            new CategorieServiceImpl();

    private final FournisseurService fournisseurService =
            new FournisseurServiceImpl();

    private final MouvementStockService mouvementService =
            new MouvementStockServiceImpl();

    @FXML
    public void initialize() {
        actualiser();
    }

    @FXML
    private void actualiser() {

        try {

            messageLabel.setText("");

            var produits = produitService.findAll();

            totalProduitsLabel.setText(
                    String.valueOf(produits.size())
            );

            totalCategoriesLabel.setText(
                    String.valueOf(categorieService.findAll().size())
            );

            totalFournisseursLabel.setText(
                    String.valueOf(fournisseurService.findAll().size())
            );

            stockFaibleLabel.setText(
                    String.valueOf(produitService.findStockFaible().size())
            );

            totalMouvementsLabel.setText(
                    String.valueOf(mouvementService.findAll().size())
            );

            long totalQuantite = produits.stream()
                    .mapToLong(p -> p.getQuantite())
                    .sum();

            totalQuantiteLabel.setText(
                    String.valueOf(totalQuantite)
            );

        } catch (Exception e) {

            messageLabel.setText(
                    "Impossible de charger les statistiques."
            );
        }
    }
}