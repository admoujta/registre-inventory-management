package com.registre.controllers;

import com.registre.models.*;
import com.registre.services.*;
import com.registre.services.impl.*;
import com.registre.utils.SessionManager;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.Locale;

public class ProduitController {

    @FXML private TableView<Produit> produitTable;

    @FXML private TableColumn<Produit, String> referenceColumn;
    @FXML private TableColumn<Produit, String> nomColumn;
    @FXML private TableColumn<Produit, String> prixColumn;
    @FXML private TableColumn<Produit, String> quantiteColumn;
    @FXML private TableColumn<Produit, String> seuilColumn;
    @FXML private TableColumn<Produit, String> categorieColumn;
    @FXML private TableColumn<Produit, String> fournisseurColumn;

    @FXML private TextField referenceField;
    @FXML private TextField nomField;
    @FXML private TextField prixField;
    @FXML private TextField seuilField;
    @FXML private TextField rechercheField;

    @FXML private ComboBox<Categorie> categorieCombo;
    @FXML private ComboBox<Fournisseur> fournisseurCombo;

    @FXML private Button supprimerButton;
    @FXML private Label messageLabel;

    private final ProduitService produitService =
            new ProduitServiceImpl();

    private final CategorieService categorieService =
            new CategorieServiceImpl();

    private final FournisseurService fournisseurService =
            new FournisseurServiceImpl();

    private Produit produitSelectionne;

    @FXML
    public void initialize() {

        referenceColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getReference()));

        nomColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getNom()));

        prixColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getPrix().toPlainString()));

        quantiteColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        String.valueOf(c.getValue().getQuantite())));

        seuilColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        String.valueOf(c.getValue().getSeuilAlerte())));

        categorieColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getCategorie().getNom()));

        fournisseurColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getFournisseur().getNom()));

        categorieCombo.setConverter(new StringConverter<Categorie>() {

            @Override
            public String toString(Categorie categorie) {
                return categorie == null ? "" : categorie.getNom();
            }

            @Override
            public Categorie fromString(String value) {
                return null;
            }
        });

        fournisseurCombo.setConverter(new StringConverter<Fournisseur>() {

            @Override
            public String toString(Fournisseur fournisseur) {
                return fournisseur == null ? "" : fournisseur.getNom();
            }

            @Override
            public Fournisseur fromString(String value) {
                return null;
            }
        });

        supprimerButton.setVisible(SessionManager.isAdmin());
        supprimerButton.setManaged(SessionManager.isAdmin());

        produitTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, ancien, nouveau) -> {
                    if (nouveau != null) {
                        selectionnerProduit(nouveau);
                    }
                });

        try {
            categorieCombo.setItems(
                    FXCollections.observableArrayList(
                            categorieService.findAll()));

            fournisseurCombo.setItems(
                    FXCollections.observableArrayList(
                            fournisseurService.findAll()));

            actualiser();

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void actualiser() {

        try {
            produitTable.setItems(
                    FXCollections.observableArrayList(
                            produitService.findAll()));

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void ajouter() {

        try {
            Produit produit = new Produit(
                    referenceField.getText(),
                    nomField.getText(),
                    new BigDecimal(prixField.getText().trim()),
                    Integer.parseInt(seuilField.getText().trim()),
                    categorieCombo.getValue(),
                    fournisseurCombo.getValue()
            );

            produitService.ajouter(produit);

            viderFormulaire();
            actualiser();

            messageLabel.setText("Produit ajoute avec succes");

        } catch (NumberFormatException e) {
            messageLabel.setText("Prix ou seuil invalide");

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void modifier() {

        if (produitSelectionne == null) {
            messageLabel.setText("Selectionnez un produit");
            return;
        }

        try {
            Produit produit = new Produit(
                    produitSelectionne.getId(),
                    referenceField.getText(),
                    nomField.getText(),
                    new BigDecimal(prixField.getText().trim()),
                    produitSelectionne.getQuantite(),
                    Integer.parseInt(seuilField.getText().trim()),
                    categorieCombo.getValue(),
                    fournisseurCombo.getValue()
            );

            produitService.modifier(produit);

            viderFormulaire();
            actualiser();

            messageLabel.setText("Produit modifie avec succes");

        } catch (NumberFormatException e) {
            messageLabel.setText("Prix ou seuil invalide");

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void supprimer() {

        if (produitSelectionne == null) {
            messageLabel.setText("Selectionnez un produit");
            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le produit ?");
        confirmation.setContentText(
                produitSelectionne.getNom());

        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            produitService.supprimer(produitSelectionne.getId());

            viderFormulaire();
            actualiser();

            messageLabel.setText("Produit supprime avec succes");

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void rechercher() {

        try {
            String recherche = rechercheField.getText()
                    .trim().toLowerCase(Locale.ROOT);

            var resultats = produitService.findAll()
                    .stream()
                    .filter(p ->
                            p.getNom().toLowerCase(Locale.ROOT)
                                    .contains(recherche)
                                    ||
                                    p.getReference().toLowerCase(Locale.ROOT)
                                            .contains(recherche))
                    .toList();

            produitTable.setItems(
                    FXCollections.observableArrayList(resultats));

            viderFormulaire();

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
        }
    }

    private void selectionnerProduit(Produit produit) {

        produitSelectionne = produit;

        referenceField.setText(produit.getReference());
        nomField.setText(produit.getNom());
        prixField.setText(produit.getPrix().toPlainString());

        seuilField.setText(
                String.valueOf(produit.getSeuilAlerte()));

        categorieCombo.getItems().stream()
                .filter(c -> c.getId() ==
                        produit.getCategorie().getId())
                .findFirst()
                .ifPresent(categorieCombo::setValue);

        fournisseurCombo.getItems().stream()
                .filter(f -> f.getId() ==
                        produit.getFournisseur().getId())
                .findFirst()
                .ifPresent(fournisseurCombo::setValue);
    }

    @FXML
    private void viderFormulaire() {

        produitSelectionne = null;

        referenceField.clear();
        nomField.clear();
        prixField.clear();
        seuilField.clear();

        categorieCombo.setValue(null);
        fournisseurCombo.setValue(null);

        produitTable.getSelectionModel().clearSelection();

        messageLabel.setText("");
    }
}