package com.registre.controllers;

import com.registre.enums.TypeMouvement;
import com.registre.models.*;
import com.registre.services.DashboardService;
import com.registre.services.impl.DashboardServiceImpl;
import javafx.animation.*;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardController extends Ecran {
    @FXML private Label totalProduitsLabel, totalCategoriesLabel, totalFournisseursLabel;
    @FXML private Label stockFaibleLabel, totalMouvementsLabel, totalQuantiteLabel;
    @FXML private Label rupturesLabel, valeurLabel, disponiblesLabel, alertesLabel, centreLabel;
    @FXML private Label totalEntrees, totalSorties, periodeFlux, uniteCentre;
    @FXML private AreaChart<Number, Number> evolution;
    @FXML private NumberAxis dates;
    @FXML private BarChart<String, Number> flux;
    @FXML private PieChart etats;
    @FXML private ComboBox<Integer> periodeCombo;
    @FXML private VBox listeAlertes, listeRecente;
    @FXML private Button toutesAlertes, toutHistorique;
    @FXML private HBox indicateurs;
    private Timeline compteurs;
    private final DashboardService service = new DashboardServiceImpl();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM");

    @FXML
    private void initialize() {
        verifierAcces(false);
        VueUtils.libelle(periodeCombo, jours -> jours + " derniers jours");
        periodeCombo.getItems().setAll(7, 30, 90);
        periodeCombo.setValue(90);
        periodeCombo.setOnAction(e -> actualiser());
        for (var carte : indicateurs.getChildren()) {
            TranslateTransition survol = new TranslateTransition(Duration.millis(145), carte);
            carte.hoverProperty().addListener((obs, avant, actif) -> {
                survol.stop();
                survol.setToY(actif ? -3 : 0);
                survol.play();
            });
        }
        actualiser();
    }

    void navigation(Runnable alertes, Runnable historique) {
        toutesAlertes.setOnAction(e -> alertes.run());
        toutHistorique.setOnAction(e -> historique.run());
    }

    @FXML
    private void actualiser() {
        int periode = periodeCombo.getValue();
        charger(() -> service.tableau(periode), bilan -> {
            indicateurs(bilan.statistiques());
            graphiqueStock(bilan.jours());
            graphiqueFlux(bilan.jours());
            listeAlertes.getChildren().clear();
            bilan.alertes().stream().limit(5).forEach(p -> ligne(listeAlertes, p.getNom(),
                    p.getReference() + "   ·   Seuil " + p.getSeuilAlerte(),
                    p.getQuantite() == 0 ? "Rupture" : p.getQuantite() + " en stock",
                    p.getQuantite() == 0 ? "negatif" : "attention"));
            if (bilan.alertes().isEmpty()) vide(listeAlertes, "Aucun réapprovisionnement nécessaire.");
            listeRecente.getChildren().clear();
            for (MouvementStock m : bilan.derniers()) {
                boolean entree = m.getType() == TypeMouvement.ENTREE;
                ligne(listeRecente, m.getProduit().getNom(), DATE.format(m.getDate()) + "   ·   "
                        + m.getUtilisateur().getNom(), (entree ? "+ " : "− ") + m.getQuantite(),
                        entree ? "positif" : "neutre");
            }
            if (bilan.derniers().isEmpty()) vide(listeRecente, "Aucun mouvement enregistré.");
        });
    }

    private void indicateurs(Statistiques stats) {
        long disponibles = stats.produits() - stats.ruptures() - stats.faibles();
        totalCategoriesLabel.setText(stats.categories() + (stats.categories() == 1 ? " catégorie" : " catégories"));
        totalFournisseursLabel.setText(stats.fournisseurs() + (stats.fournisseurs() == 1 ? " fournisseur" : " fournisseurs"));
        stockFaibleLabel.setText(String.valueOf(stats.faibles()));
        rupturesLabel.setText(String.valueOf(stats.ruptures()));
        disponiblesLabel.setText(String.valueOf(disponibles));
        uniteCentre.setText(stats.produits() == 1 ? "produit" : "produits");
        centreLabel.setText(String.valueOf(stats.produits()));
        etats.getData().setAll(new PieChart.Data("Disponible", disponibles),
                new PieChart.Data("Stock faible", stats.faibles()), new PieChart.Data("Rupture", stats.ruptures()));
        for (PieChart.Data part : etats.getData()) {
            Tooltip.install(part.getNode(), new Tooltip(part.getName() + " · " + (long) part.getPieValue()));
        }
        NumberFormat prix = NumberFormat.getNumberInstance(Locale.FRANCE);
        prix.setMinimumFractionDigits(2);
        prix.setMaximumFractionDigits(2);
        if (compteurs != null) compteurs.stop();
        SimpleDoubleProperty progression = new SimpleDoubleProperty(0);
        progression.addListener((obs, avant, valeur) -> {
            double k = valeur.doubleValue();
            valeurLabel.setText(prix.format(k == 1 ? stats.valeur() : stats.valeur().doubleValue() * k) + " MAD");
            totalProduitsLabel.setText(String.valueOf(Math.round(stats.produits() * k)));
            totalMouvementsLabel.setText(String.valueOf(Math.round(stats.mouvements() * k)));
            totalQuantiteLabel.setText(String.valueOf(Math.round(stats.quantite() * k)));
            alertesLabel.setText(String.valueOf(Math.round((stats.ruptures() + stats.faibles()) * k)));
        });
        compteurs = new Timeline(new KeyFrame(Duration.millis(680),
                new KeyValue(progression, 1, Interpolator.EASE_OUT)));
        compteurs.play();
    }

    private void graphiqueStock(List<TableauDeBord.Jour> jours) {
        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        for (int i = 0; i < jours.size(); i++) {
            serie.getData().add(new XYChart.Data<>(i, jours.get(i).stock()));
        }
        dates.setTickLabelFormatter(new StringConverter<>() {
            public String toString(Number n) {
                int i = n.intValue();
                return i >= 0 && i < jours.size() ? DATE.format(jours.get(i).date()) : "";
            }
            public Number fromString(String s) { return null; }
        });
        dates.setUpperBound(jours.size() - 1);
        dates.setTickUnit(Math.ceil((jours.size() - 1) / 6.0));
        evolution.getData().setAll(List.of(serie));
        VueUtils.apparition(evolution);
    }

    private void graphiqueFlux(List<TableauDeBord.Jour> jours) {
        XYChart.Series<String, Number> entrees = new XYChart.Series<>();
        XYChart.Series<String, Number> sorties = new XYChart.Series<>();
        int pas = jours.size() <= 7 ? 1 : jours.size() / 10;
        periodeFlux.setText(pas == 1 ? "Unités par jour" : "Unités par tranche de " + pas + " jours");
        long totalIn = 0, totalOut = 0;
        for (int i = 0; i < jours.size(); i += pas) {
            long in = 0, out = 0;
            int fin = Math.min(i + pas, jours.size());
            for (int j = i; j < fin; j++) {
                in += jours.get(j).entrees();
                out += jours.get(j).sorties();
            }
            totalIn += in;
            totalOut += out;
            String date = DATE.format(jours.get(i).date());
            entrees.getData().add(new XYChart.Data<>(date, in));
            sorties.getData().add(new XYChart.Data<>(date, out));
        }
        totalEntrees.setText("Entrées  " + totalIn);
        totalSorties.setText("Sorties  " + totalOut);
        flux.getData().setAll(List.of(entrees, sorties));
        for (var serie : flux.getData()) {
            for (var barre : serie.getData()) {
                Tooltip.install(barre.getNode(), new Tooltip(barre.getYValue() + " unités"));
            }
        }
        VueUtils.apparition(flux);
    }

    private void ligne(VBox liste, String titre, String detail, String valeur, String style) {
        Label nom = new Label(titre);
        nom.getStyleClass().add("gras");
        nom.setTooltip(new Tooltip(titre));
        Label info = new Label(detail);
        info.getStyleClass().add("petit");
        VBox contenu = new VBox(3, nom, info);
        contenu.setMinWidth(0);
        HBox.setHgrow(contenu, Priority.ALWAYS);
        Label chiffre = new Label(valeur);
        chiffre.getStyleClass().addAll("badge", style);
        chiffre.setMinWidth(Region.USE_PREF_SIZE);
        HBox ligne = new HBox(10, contenu, chiffre);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("ligne");
        liste.getChildren().add(ligne);
    }

    private void vide(VBox liste, String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("secondaire");
        liste.getChildren().add(label);
    }
}
