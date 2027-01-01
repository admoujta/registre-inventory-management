package com.registre.controllers;

import com.registre.exceptions.AutorisationException;
import com.registre.utils.SessionManager;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.layout.Region;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Les contrôleurs lisent les champs avant de soumettre le travail à ce fil unique. */
abstract class Ecran {
    private static final ExecutorService BASE = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("registre-jdbc").factory());
    static final IntegerProperty enCours = new SimpleIntegerProperty();

    @FXML protected Region page;
    @FXML protected Label messageLabel;

    protected void verifierAcces(boolean admin) {
        if (!SessionManager.isConnecte() || (admin && !SessionManager.isAdmin())) {
            throw new AutorisationException("Accès non autorisé.");
        }
    }

    protected void valider(Runnable action) {
        message("");
        try {
            action.run();
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    protected <T> void charger(Supplier<T> travail, Consumer<T> afficher) {
        if (page.isDisable()) return;
        page.setDisable(true);
        enCours.set(enCours.get() + 1);
        message("Chargement…");
        Task<T> tache = new Task<>() {
            @Override protected T call() {
                return travail.get();
            }
        };
        tache.setOnSucceeded(event -> {
            terminer();
            valider(() -> afficher.accept(tache.getValue()));
        });
        tache.setOnFailed(event -> {
            terminer();
            erreur(tache.getException());
        });
        BASE.execute(tache);
    }

    protected void enregistrer(Runnable operation, Runnable recharger, String texte) {
        charger(() -> {
            operation.run();
            return texte;
        }, succes -> {
            VueUtils.toast(page, succes);
            recharger.run();
        });
    }

    private void terminer() {
        page.setDisable(false);
        enCours.set(enCours.get() - 1);
    }

    protected void message(String texte) {
        messageLabel.getStyleClass().remove("erreur");
        messageLabel.setText(texte);
        VueUtils.visible(messageLabel, !texte.isBlank());
    }

    private void erreur(Throwable e) {
        if (e instanceof AutorisationException && !SessionManager.isConnecte() && page.getScene() != null) {
            Button sortie = (Button) page.getScene().lookup("#logoutButton");
            if (sortie != null) sortie.fire();
        }
        message(e.getMessage() == null ? "Opération impossible. Veuillez réessayer." : e.getMessage());
        messageLabel.getStyleClass().add("erreur");
        VueUtils.apparition(messageLabel);
    }
}
