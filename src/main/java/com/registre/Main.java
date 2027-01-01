package com.registre;

import com.registre.utils.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static boolean sombre;

    public static boolean estSombre() {
        return sombre;
    }

    public static void changerTheme(Scene scene) {
        sombre = !sombre;
        appliquerTheme(scene.getRoot());
    }

    public static void appliquerTheme(Parent root) {
        root.getStyleClass().remove("sombre");
        if (sombre) root.getStyleClass().add("sombre");
    }

    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle(Boolean.getBoolean("registre.demo")
                ? "REGISTRE • Démonstration • registre_demo_db"
                : "REGISTRE • Gestion de stock");
        afficher(stage, "login.fxml");
        stage.show();
    }

    public static void afficher(Stage stage, String fichier) throws IOException {
        Parent root = FXMLLoader.load(Main.class.getResource("/views/" + fichier));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Main.class.getResource("/css/registre.css").toExternalForm());
        boolean connexion = fichier.equals("login.fxml");
        appliquerTheme(root);
        Rectangle2D ecran = Screen.getPrimary().getVisualBounds();
        stage.setMinWidth(Math.min(ecran.getWidth(), connexion ? 620 : 880));
        stage.setMinHeight(Math.min(ecran.getHeight(), connexion ? 545 : 625));
        stage.setScene(scene);
        stage.setWidth(Math.min(ecran.getWidth(), connexion ? 1040 : 1380));
        stage.setHeight(Math.min(ecran.getHeight(), connexion ? 680 : 900));
        stage.centerOnScreen();
    }

    @Override
    public void stop() {
        SessionManager.fermerSession();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
