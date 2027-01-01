package com.registre.controllers;

import com.registre.Main;
import com.registre.models.Produit;
import javafx.animation.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.util.StringConverter;
import java.util.Locale;
import java.util.function.Function;

final class VueUtils {
    private VueUtils() {}

    static void visible(Node node, boolean afficher) {
        node.setVisible(afficher);
        node.setManaged(afficher);
    }

    static <T, V> void colonne(TableColumn<T, V> colonne, Function<T, V> valeur) {
        colonne.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(valeur.apply(c.getValue())));
    }

    static <T, V> void badge(TableColumn<T, V> colonne, Function<V, String> texte, Function<V, String> classe) {
        colonne.setCellFactory(c -> new TableCell<>() {
            private final Label label = new Label();
            @Override protected void updateItem(V valeur, boolean vide) {
                super.updateItem(valeur, vide);
                if (vide || valeur == null) {
                    setGraphic(null);
                    return;
                }
                label.setText(texte.apply(valeur));
                label.getStyleClass().setAll("label", "badge", classe.apply(valeur));
                setGraphic(label);
            }
        });
    }

    static <T> void libelle(ComboBox<T> combo, Function<T, String> afficher) {
        combo.setConverter(new StringConverter<>() {
            public String toString(T valeur) { return valeur == null ? "" : afficher.apply(valeur); }
            public T fromString(String texte) { return null; }
        });
    }

    static void listeProduits(ComboBox<Produit> combo) {
        libelle(combo, p -> p.getReference() + " · " + p.getNom());
    }

    static boolean correspond(TextField champ, String... valeurs) {
        String filtre = champ.getText().strip().toLowerCase(Locale.ROOT);
        for (String valeur : valeurs) {
            if (valeur != null && valeur.toLowerCase(Locale.ROOT).contains(filtre)) return true;
        }
        return false;
    }

    static boolean confirmer(Node source, String texte) {
        Alert alerte = new Alert(Alert.AlertType.CONFIRMATION);
        alerte.initOwner(source.getScene().getWindow());
        alerte.setTitle("REGISTRE");
        alerte.setHeaderText(texte);
        alerte.setGraphic(null);
        DialogPane panneau = alerte.getDialogPane();
        panneau.getStylesheets().addAll(source.getScene().getStylesheets());
        Main.appliquerTheme(panneau);
        Button ok = (Button) panneau.lookupButton(ButtonType.OK);
        ok.setText("Confirmer");
        ok.getStyleClass().add("primaire");
        ((Button) panneau.lookupButton(ButtonType.CANCEL)).setText("Annuler");
        alerte.setOnShown(event -> apparition(panneau));
        return alerte.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    static void apparition(Node node) {
        FadeTransition fondu = new FadeTransition(Duration.millis(220), node);
        fondu.setFromValue(0);
        fondu.setToValue(1);
        TranslateTransition glissement = new TranslateTransition(Duration.millis(240), node);
        glissement.setFromY(9);
        glissement.setToY(0);
        new ParallelTransition(fondu, glissement).play();
    }

    static void toast(Node source, String texte) {
        if (source.getScene() == null) return;
        Label toast = (Label) source.getScene().lookup("#toast");
        if (toast == null) return;
        if (toast.getUserData() instanceof Animation precedente) precedente.stop();
        toast.setText(texte);
        toast.setVisible(true);
        apparition(toast);
        FadeTransition sortie = new FadeTransition(Duration.millis(240), toast);
        sortie.setToValue(0);
        sortie.setDelay(Duration.seconds(2.6));
        sortie.setOnFinished(event -> toast.setVisible(false));
        toast.setUserData(sortie);
        sortie.play();
    }

    static void deplier(Region zone, boolean ouvrir) {
        Animation ancienne = (Animation) zone.getProperties().get("transition");
        if (ancienne != null) ancienne.stop();
        double hauteur = zone.isManaged() ? zone.getHeight() : 0;
        visible(zone, true);
        zone.setMinHeight(0);
        Rectangle masque = new Rectangle();
        masque.widthProperty().bind(zone.widthProperty());
        masque.heightProperty().bind(zone.heightProperty());
        zone.setClip(masque);
        zone.setMaxHeight(hauteur);
        Timeline animation = new Timeline(new KeyFrame(Duration.millis(200),
                new KeyValue(zone.maxHeightProperty(), ouvrir ? zone.prefHeight(zone.getWidth()) : 0,
                        Interpolator.EASE_BOTH),
                new KeyValue(zone.opacityProperty(), ouvrir ? 1 : 0)));
        animation.setOnFinished(e -> {
            visible(zone, ouvrir);
            zone.setClip(null);
            zone.setMaxHeight(Region.USE_PREF_SIZE);
            zone.setMinHeight(Region.USE_COMPUTED_SIZE);
            zone.getProperties().remove("transition");
        });
        zone.getProperties().put("transition", animation);
        animation.play();
    }

    static void theme(Button bouton) {
        boolean sombre = Main.estSombre();
        bouton.setTooltip(new Tooltip(sombre ? "Mode clair" : "Mode sombre"));
        bouton.setAccessibleText(bouton.getTooltip().getText());
        ((javafx.scene.shape.SVGPath) bouton.getGraphic()).setContent(sombre
                ? "M5 10 a5 5 0 1 0 10 0 a5 5 0 1 0 -10 0 M10 0 V2 M10 18 V20 M0 10 H2 M18 10 H20 M3 3 L4 4 M16 16 L17 17 M3 17 L4 16 M16 4 L17 3"
                : "M18 13 A9 9 0 0 1 7 2 A9 9 0 1 0 18 13 Z");
    }
}
