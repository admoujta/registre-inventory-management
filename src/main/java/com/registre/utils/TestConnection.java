package com.registre.utils;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("Connexion MySQL réussie !");

        } catch (SQLException e) {

            System.err.println("Connexion impossible. Vérifiez la configuration JDBC.");

        }
    }
}