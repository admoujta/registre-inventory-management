package com.registre.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {

        boolean demo = Boolean.getBoolean("registre.demo");
        String fichier = demo ? "database/.demo/db.properties" : "database/db.properties";
        Properties properties = new Properties();

        try (FileInputStream file = new FileInputStream(
                System.getProperty("registre.config", fichier))) {
            properties.load(file);
        } catch (IOException e) {
            throw new SQLException("Erreur de configuration", e);
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");
        if (url == null || !url.startsWith("jdbc:mysql://") || username == null || password == null) {
            throw new SQLException("Configuration JDBC incomplète.");
        }

        if (demo && !url.matches("jdbc:mysql://127[.]0[.]0[.]1:[0-9]+/registre_demo_db")) {
            throw new SQLException("La démonstration nécessite une base locale registre_demo_db.");
        }
        return DriverManager.getConnection(url, username, password);
    }
}
