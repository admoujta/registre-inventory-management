package com.registre;

import javafx.application.Platform;
import javafx.animation.*;
import javafx.util.Duration;
import java.util.function.BooleanSupplier;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Window;
import com.registre.enums.TypeMouvement;
import java.time.LocalDate;
import org.junit.jupiter.api.*;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class VuesTest extends BaseMySqlTest {
    @BeforeAll
    static void demarrerJavaFX() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    @AfterAll
    static void arreterJavaFX() {
        Platform.exit();
    }

    @Test
    void dixVuesEtNavigationAdmin() throws Exception {
        admin();
        produit();
        auth.logout();
        surJavaFX(() -> {
            Stage stage = new Stage();
            try {
                new Main().start(stage);
                connecter(stage, ADMIN);
                assertTrue(auth.isAdmin());
                assertNotNull(stage.getScene().lookup("#valeurLabel"));
                for (String vue : new String[]{"dashboard", "categories", "produits", "utilisateurs",
                        "fournisseurs", "mouvements", "historique", "alertes"}) {
                    // Vérifier séparément le chargement pour localiser les erreurs de FXML.
                    Parent racine = FXMLLoader.load(Main.class.getResource("/views/" + vue + ".fxml"));
                    assertNotNull(racine);
                    ouvrir(stage, vue);
                }
                deconnecter(stage);
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void navigationGestionnaire() throws Exception {
        admin();
        produit();
        gestionnaire();
        auth.logout();
        surJavaFX(() -> {
            Stage stage = new Stage();
            try {
                new Main().start(stage);
                connecter(stage, GESTION);
                assertTrue(auth.isGestionnaire());
                assertFalse(stage.getScene().lookup("#categoriesButton").isVisible());
                assertFalse(stage.getScene().lookup("#utilisateursButton").isVisible());
                for (String vue : new String[]{"dashboard", "fournisseurs", "mouvements", "historique", "alertes", "produits"}) {
                    ouvrir(stage, vue);
                }
                assertFalse(stage.getScene().lookup("#formulaire").isManaged());
                TextField recherche = (TextField) stage.getScene().lookup("#rechercheField");
                recherche.setText("st-01");
                recherche.fireEvent(new javafx.event.ActionEvent());
                TableView<?> table = (TableView<?>) stage.getScene().lookup("#produitTable");
                assertEquals(1, table.getItems().size());
                recherche.setText("absent");
                recherche.fireEvent(new javafx.event.ActionEvent());
                assertTrue(table.getItems().isEmpty());
                deconnecter(stage);
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void parcoursDesFormulaires() throws Exception {
        admin();
        gestionnaire();
        auth.logout();
        surJavaFX(() -> {
            Stage stage = new Stage();
            try {
                new Main().start(stage);
                connecter(stage, ADMIN);
                ouvrir(stage, "categories");
                saisir(stage, "nomField", "Bureau");
                cliquer(stage, "Ajouter");
                Label toast = (Label) stage.getScene().lookup("#toast");
                assertTrue(toast.isVisible());
                assertFalse(toast.getText().isBlank());
                ouvrir(stage, "fournisseurs");
                saisir(stage, "nomField", "Fournisseur test");
                cliquer(stage, "Ajouter");
                ouvrir(stage, "produits");
                saisir(stage, "referenceField", "T-1");
                saisir(stage, "nomField", "Cahier");
                saisir(stage, "prixField", "10,50");
                saisir(stage, "seuilField", "2");
                choisirPremier(stage, "categorieCombo");
                choisirPremier(stage, "fournisseurCombo");
                cliquer(stage, "Ajouter");
                TableView<?> produitsUi = (TableView<?>) stage.getScene().lookup("#produitTable");
                assertEquals(1, produitsUi.getItems().size());
                assertEquals(0, ((com.registre.models.Produit) produitsUi.getItems().getFirst()).getQuantite());
                deconnecter(stage);

                connecter(stage, GESTION);
                ouvrir(stage, "mouvements");
                choisirPremier(stage, "produitCombo");
                saisir(stage, "quantiteField", "7");
                confirmerMouvement(stage);
                ComboBox<?> type = (ComboBox<?>) stage.getScene().lookup("#typeCombo");
                type.getSelectionModel().select(1);
                assertEquals(TypeMouvement.SORTIE, type.getValue());
                saisir(stage, "quantiteField", "5");
                confirmerMouvement(stage);
                assertEquals("2", ((Label) stage.getScene().lookup("#disponibleLabel")).getText());
                ouvrir(stage, "historique");
                choisirPremier(stage, "typeCombo");
                choisirPremier(stage, "produitCombo");
                ((DatePicker) stage.getScene().lookup("#debutPicker")).setValue(LocalDate.now());
                ((DatePicker) stage.getScene().lookup("#finPicker")).setValue(LocalDate.now());
                cliquer(stage, "Filtrer");
                TableView<?> table = (TableView<?>) stage.getScene().lookup("#table");
                assertEquals(1, table.getItems().size());
                cliquer(stage, "Réinitialiser");
                assertEquals(2, table.getItems().size());
                ouvrir(stage, "alertes");
                assertEquals(1, ((TableView<?>) stage.getScene().lookup("#table")).getItems().size());
                ouvrir(stage, "dashboard");
                attendre(() -> "21,00 MAD".equals(((Label) stage.getScene().lookup("#valeurLabel")).getText()));
                assertEquals("21,00 MAD", ((Label) stage.getScene().lookup("#valeurLabel")).getText());
                deconnecter(stage);
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void themeMenuGraphiquesEtRedimensionnement() throws Exception {
        var compte = admin();
        var p = produit();
        var dao = new com.registre.dao.impl.MouvementStockDAOImpl();
        for (int i = 0; i < 90; i += 2) {
            var type = i % 6 == 0 ? TypeMouvement.ENTREE : TypeMouvement.SORTIE;
            int q = type == TypeMouvement.ENTREE ? 16 : 5;
            var m = new com.registre.models.MouvementStock(type, q, p, compte);
            m.setDate(LocalDate.now().minusDays(89 - i).atTime(9, 0));
            dao.ajouter(m);
        }
        auth.logout();
        surJavaFX(() -> {
            Stage stage = new Stage();
            try {
                new Main().start(stage);
                Scene login = stage.getScene();
                stage.setWidth(690);
                stage.setHeight(555);
                attendre(() -> !login.lookup("#illustration").isManaged());
                bouton(stage, "connexionButton");
                attendre(() -> !login.lookup("#page").isDisable());
                assertTrue(login.lookup("#messageLabel").getStyleClass().contains("erreur"));
                assertFalse(auth.isConnecte());
                bouton(stage, "oeilButton");
                assertTrue(login.lookup("#visibleField").isVisible());
                bouton(stage, "oeilButton");
                bouton(stage, "themeButton");
                assertTrue(login.getRoot().getStyleClass().contains("sombre"));
                bouton(stage, "themeButton");
                connecter(stage, ADMIN);
                Scene scene = stage.getScene();
                attendre(() -> "90".equals(((Label) scene.lookup("#totalQuantiteLabel")).getText()));
                var courbe = (javafx.scene.chart.AreaChart<?, ?>) scene.lookup("#evolution");
                var soldes = courbe.getData().getFirst().getData();
                assertEquals(16L, soldes.getFirst().getYValue());
                assertEquals(16L, soldes.get(1).getYValue());
                assertEquals(11L, soldes.get(2).getYValue());
                assertEquals(90L, soldes.getLast().getYValue());
                var flux = (javafx.scene.chart.BarChart<?, ?>) scene.lookup("#flux");
                var etats = (javafx.scene.chart.PieChart) scene.lookup("#etats");
                assertEquals(90, courbe.getData().getFirst().getData().size());
                assertEquals(2, flux.getData().size());
                assertEquals(3, etats.getData().size());
                assertEquals(1, etats.getData().getFirst().getPieValue());
                ((ComboBox<?>) scene.lookup("#periodeCombo")).getSelectionModel().select(1);
                attendreChargement(stage);
                assertEquals(30, courbe.getData().getFirst().getData().size());
                assertEquals(10, flux.getData().getFirst().getData().size());
                choisirPremier(stage, "periodeCombo");
                attendreChargement(stage);
                assertEquals(7, courbe.getData().getFirst().getData().size());
                assertEquals("Entrées  16", ((Label) scene.lookup("#totalEntrees")).getText());
                assertEquals("Sorties  10", ((Label) scene.lookup("#totalSorties")).getText());
                assertEquals(1, scene.lookup("#page").getOpacity(), 0.001);
                bouton(stage, "themeButton");
                assertTrue(scene.getRoot().getStyleClass().contains("sombre"));
                if (scene.getWidth() < 1110) {
                    attendre(() -> scene.lookup("#sidebar").getBoundsInParent().getWidth() <= 80);
                    bouton(stage, "hamburgerButton");
                    attendre(() -> scene.lookup("#sidebar").getBoundsInParent().getWidth() >= 225);
                }
                bouton(stage, "stockTitre");
                attendre(() -> !scene.lookup("#groupeStock").isManaged());
                bouton(stage, "stockTitre");
                attendre(() -> scene.lookup("#groupeStock").getOpacity() == 1);
                bouton(stage, "hamburgerButton");
                attendre(() -> scene.lookup("#sidebar").getBoundsInParent().getWidth() <= 80);
                bouton(stage, "hamburgerButton");
                attendre(() -> scene.lookup("#sidebar").getBoundsInParent().getWidth() >= 225);
                bouton(stage, "toutesAlertes");
                attendreChargement(stage);
                assertTrue(scene.lookup("#alertesButton").getStyleClass().contains("actif"));
                ouvrir(stage, "dashboard");
                bouton(stage, "toutHistorique");
                attendreChargement(stage);
                assertTrue(scene.lookup("#historiqueButton").getStyleClass().contains("actif"));
                bouton(stage, "clocheButton");
                attendreChargement(stage);
                assertTrue(scene.lookup("#alertesButton").getStyleClass().contains("actif"));
                stage.setWidth(915);
                stage.setHeight(655);
                attendre(() -> scene.lookup("#sidebar").getBoundsInParent().getWidth() <= 80);
                ouvrir(stage, "produits");
                bouton(stage, "ficheButton");
                attendre(() -> !scene.lookup("#formulaire").isManaged());
                bouton(stage, "ficheButton");
                attendre(() -> scene.lookup("#formulaire").getOpacity() == 1);
                assertTrue(scene.lookup("#formulaire").isVisible());
                bouton(stage, "themeButton");
                deconnecter(stage);
            } finally {
                if (Main.estSombre()) Main.changerTheme(stage.getScene());
                stage.close();
            }
        });
    }

    private void bouton(Stage stage, String id) {
        ((Button) stage.getScene().lookup("#" + id)).fire();
    }

    private void saisir(Stage stage, String champ, String texte) {
        ((TextField) stage.getScene().lookup("#" + champ)).setText(texte);
    }

    private void choisirPremier(Stage stage, String champ) {
        ((ComboBox<?>) stage.getScene().lookup("#" + champ)).getSelectionModel().selectFirst();
    }

    private void cliquer(Stage stage, String texte) {
        stage.getScene().getRoot().lookupAll(".button").stream().filter(Button.class::isInstance)
                .map(Button.class::cast).filter(b -> texte.equals(b.getText()))
                .findFirst().orElseThrow().fire();
        attendreChargement(stage);
    }

    private void confirmerMouvement(Stage stage) {
        Platform.runLater(() -> {
            for (Window fenetre : Window.getWindows()) {
                if (fenetre.getScene().getRoot() instanceof DialogPane dialogue) {
                    ((Button) dialogue.lookupButton(ButtonType.OK)).fire();
                    return;
                }
            }
        });
        cliquer(stage, "Enregistrer le mouvement");
    }

    private void connecter(Stage stage, String email) {
        Scene scene = stage.getScene();
        ((TextField) scene.lookup("#emailField")).setText(email);
        ((PasswordField) scene.lookup("#passwordField")).setText(motDePasse);
        ((Button) scene.lookup("#connexionButton")).fire();
        attendre(() -> stage.getScene() != scene || !scene.lookup("#page").isDisable());
        attendreChargement(stage);
        assertTrue(auth.isConnecte(), () -> ((Label) scene.lookup("#messageLabel")).getText());
    }

    private void ouvrir(Stage stage, String nom) {
        Scene scene = stage.getScene();
        Button bouton = (Button) scene.lookup("#" + nom + "Button");
        assertTrue(bouton.isVisible());
        bouton.fire();
        attendreChargement(stage);
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        assertTrue(bouton.getStyleClass().contains("actif"), nom);
        Label message = (Label) scene.lookup("#messageLabel");
        assertFalse(message.getStyleClass().contains("erreur"), message.getText());
    }

    private void deconnecter(Stage stage) {
        stage.getScene().getRoot().lookupAll(".navigation").stream().map(Button.class::cast)
                .filter(b -> b.getText().equals("Déconnexion")).findFirst().orElseThrow().fire();
        assertFalse(auth.isConnecte());
        assertNotNull(stage.getScene().lookup("#emailField"));
    }

    private void attendreChargement(Stage stage) {
        attendre(() -> {
            Node progression = stage.getScene().lookup("#progression");
            return progression == null || !progression.isVisible();
        });
    }

    // Continuer à traiter les événements JavaFX pendant les tâches JDBC et les animations.
    private void attendre(BooleanSupplier pret) {
        if (pret.getAsBoolean()) return;
        Object cle = new Object();
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(6);
        PauseTransition suivi = new PauseTransition(Duration.millis(20));
        suivi.setOnFinished(e -> {
            if (pret.getAsBoolean() || System.nanoTime() > limite) {
                Platform.runLater(() -> Platform.exitNestedEventLoop(cle, null));
            } else {
                suivi.playFromStart();
            }
        });
        suivi.play();
        Platform.enterNestedEventLoop(cle);
        assertTrue(pret.getAsBoolean(), "Délai dépassé en attendant JavaFX");
    }

    private void surJavaFX(org.junit.jupiter.api.function.Executable action) throws Exception {
        FutureTask<Void> tache = new FutureTask<>(() -> {
            try {
                action.execute();
            } catch (Throwable erreur) {
                throw new AssertionError(erreur);
            }
            return null;
        });
        Platform.runLater(tache);
        tache.get(45, TimeUnit.SECONDS);
    }
}
