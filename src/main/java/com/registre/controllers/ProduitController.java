package com.registre.controllers;

import com.registre.models.*;
import com.registre.services.*;
import com.registre.services.impl.*;
import com.registre.utils.SessionManager;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;

public class ProduitController extends FicheController<Produit> {

    @FXML private TableView<Produit> produitTable;

    @FXML private TableColumn<Produit, String> referenceColumn;
    @FXML private TableColumn<Produit, String> nomColumn;
    @FXML private TableColumn<Produit, BigDecimal> prixColumn;
    @FXML private TableColumn<Produit, Integer> quantiteColumn;
    @FXML private TableColumn<Produit, Integer> seuilColumn;
    @FXML private TableColumn<Produit, String> categorieColumn;
    @FXML private TableColumn<Produit, String> fournisseurColumn;

    @FXML private TextField referenceField;
    @FXML private TextField nomField;
    @FXML private TextField prixField;
    @FXML private TextField seuilField;

    @FXML private ComboBox<Categorie> categorieCombo;
    @FXML private ComboBox<Fournisseur> fournisseurCombo;


    private final ProduitService produitService =
            new ProduitServiceImpl();

    private final CategorieService categorieService =
            new CategorieServiceImpl();

    private final FournisseurService fournisseurService =
            new FournisseurServiceImpl();

    private Produit produitSelectionne;

    @FXML
    public void initialize() {

        verifierAcces(false);
        preparer(produitTable);
        VueUtils.colonne(referenceColumn, Produit::getReference);
        VueUtils.colonne(nomColumn, Produit::getNom);
        VueUtils.colonne(prixColumn, Produit::getPrix);
        VueUtils.colonne(quantiteColumn, Produit::getQuantite);
        VueUtils.colonne(seuilColumn, Produit::getSeuilAlerte);
        VueUtils.colonne(categorieColumn, p -> p.getCategorie().getNom());
        VueUtils.colonne(fournisseurColumn, p -> p.getFournisseur().getNom());

        VueUtils.visible(ficheButton, SessionManager.isAdmin());
        VueUtils.visible(formulaire, SessionManager.isAdmin());
        if (!SessionManager.isAdmin()) {
            actualiser();
            return;
        }

        VueUtils.libelle(categorieCombo, Categorie::getNom);
        VueUtils.libelle(fournisseurCombo, Fournisseur::getNom);
        produitTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, ancien, nouveau) -> {
                    produitSelectionne = nouveau;
                    if (nouveau != null) {
                        selectionnerProduit(nouveau);
                    }
                });

        actualiser();
    }

    private record Catalogue(List<Produit> produits, List<Categorie> categories,
                             List<Fournisseur> fournisseurs) {}

    @FXML
    private void actualiser() {
        boolean admin = SessionManager.isAdmin();
        charger(() -> new Catalogue(produitService.findAll(),
                admin ? categorieService.findAll() : List.of(),
                admin ? fournisseurService.findAll() : List.of()), catalogue -> {
            categorieCombo.getItems().setAll(catalogue.categories());
            fournisseurCombo.getItems().setAll(catalogue.fournisseurs());
            afficher(catalogue.produits());
        });
    }

    @Override
    protected boolean correspond(Produit produit) {
        return VueUtils.correspond(rechercheField, produit.getNom(), produit.getReference(),
                produit.getCategorie().getNom(), produit.getFournisseur().getNom());
    }

    private Produit lireProduit() {
        try {
            return new Produit(
                    referenceField.getText(),
                    nomField.getText(),
                    new BigDecimal(prixField.getText().trim().replace(',', '.')),
                    Integer.parseInt(seuilField.getText().trim()),
                    categorieCombo.getValue(),
                    fournisseurCombo.getValue()
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Prix ou seuil invalide.");
        }
    }

    private int idSelectionne() {
        if (produitSelectionne == null) {
            throw new IllegalArgumentException("Sélectionnez un produit.");
        }
        return produitSelectionne.getId();
    }

    @FXML
    private void ajouter() {
        valider(() -> {
            verifierAcces(true);
            Produit produit = lireProduit();
            enregistrer(() -> produitService.ajouter(produit), () -> {
                rechercheField.clear();
                actualiser();
            }, "Produit ajouté.");
        });
    }

    @FXML
    private void modifier() {
        valider(() -> {
            verifierAcces(true);
            int id = idSelectionne();
            Produit produit = lireProduit();
            produit.setId(id);
            enregistrer(() -> produitService.modifier(produit), this::actualiser, "Produit modifié.");
        });
    }

    @FXML
    private void supprimer() {
        valider(() -> {
            verifierAcces(true);
            int id = idSelectionne();
            if (VueUtils.confirmer(page, "Supprimer « " + produitSelectionne.getNom() + " » ?")) {
                enregistrer(() -> produitService.supprimer(id), this::actualiser, "Produit supprimé.");
            }
        });
    }

    private void selectionnerProduit(Produit produit) {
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
    @Override
    protected void vider() {

        produitSelectionne = null;

        referenceField.clear();
        nomField.clear();
        prixField.clear();
        seuilField.clear();

        categorieCombo.setValue(null);
        fournisseurCombo.setValue(null);

        produitTable.getSelectionModel().clearSelection();

        message("");
    }
}
