package com.registre.controllers;

import com.registre.enums.TypeMouvement;
import com.registre.models.*;
import com.registre.services.*;
import com.registre.services.impl.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoriqueController extends Ecran {
    @FXML private TableView<MouvementStock> table;
    @FXML private TableColumn<MouvementStock, String> produitColumn, auteurColumn;
    @FXML private TableColumn<MouvementStock, TypeMouvement> typeColumn;
    @FXML private TableColumn<MouvementStock, Integer> quantiteColumn;
    @FXML private TableColumn<MouvementStock, LocalDateTime> dateColumn;
    @FXML private ComboBox<Produit> produitCombo;
    @FXML private ComboBox<TypeMouvement> typeCombo;
    @FXML private DatePicker debutPicker, finPicker;

    private final MouvementStockService mouvements = new MouvementStockServiceImpl();
    private final ProduitService produits = new ProduitServiceImpl();

    @FXML
    private void initialize() {
        verifierAcces(false);
        VueUtils.listeProduits(produitCombo);
        typeCombo.getItems().setAll(TypeMouvement.values());
        VueUtils.libelle(typeCombo, t -> t == TypeMouvement.ENTREE ? "Entrée" : "Sortie");
        VueUtils.badge(typeColumn, t -> t == TypeMouvement.ENTREE ? "Entrée" : "Sortie",
                t -> t == TypeMouvement.ENTREE ? "positif" : "neutre");
        VueUtils.colonne(produitColumn, m -> m.getProduit().getReference() + " · " + m.getProduit().getNom());
        VueUtils.colonne(auteurColumn, m -> m.getUtilisateur().getNom());
        VueUtils.colonne(typeColumn, MouvementStock::getType);
        VueUtils.colonne(quantiteColumn, MouvementStock::getQuantite);
        VueUtils.colonne(dateColumn, MouvementStock::getDate);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        dateColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime date, boolean vide) {
                super.updateItem(date, vide);
                setText(vide || date == null ? null : format.format(date));
            }
        });
        charger(produits::findAll, liste -> {
            produitCombo.getItems().setAll(liste);
            rechercher();
        });
    }

    @FXML
    private void rechercher() {
        Produit produit = produitCombo.getValue();
        Integer id = produit == null ? null : produit.getId();
        var debut = debutPicker.getValue();
        var fin = finPicker.getValue();
        TypeMouvement type = typeCombo.getValue();
        charger(() -> mouvements.rechercher(id, debut, fin, type), resultats -> {
            table.getItems().setAll(resultats);
            message("Mouvements trouvés · " + resultats.size());
        });
    }

    @FXML
    private void vider() {
        produitCombo.setValue(null);
        typeCombo.setValue(null);
        debutPicker.setValue(null);
        finPicker.setValue(null);
        rechercher();
    }
}
