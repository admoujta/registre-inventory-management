package com.registre.utils;

import com.registre.MySqlIsole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MySqlIsole.class)
class DemoDataInitializerTest {
    @Test
    void refuseUnAutreSchema() throws Exception {
        // Le schéma aléatoire de MySqlIsole ne doit pas être accepté par l'import.
        System.setProperty("registre.demo", "true");
        try {
            assertThrows(SQLException.class, () -> DemoDataInitializer.initialiser("a", "b"));
        } finally {
            System.clearProperty("registre.demo");
        }
        assertEquals(0, compter("utilisateurs"));
    }

    @Test
    void importAtomiqueEtSansDoublon() throws Exception {
        // Créer la démo exclusivement sur le serveur jetable des tests.
        Path configuration = Path.of(System.getProperty("registre.config"));
        String schema;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement()) {
            schema = conn.getCatalog();
            assertTrue(schema.matches("registre_test_[0-9a-f]{32}"));
            st.executeUpdate("CREATE DATABASE registre_demo_db");
        }
        Path fichier = configuration.resolveSibling("demo-test.properties");
        Files.writeString(fichier, Files.readString(configuration).replace("/" + schema, "/registre_demo_db"));
        System.setProperty("registre.config", fichier.toString());
        System.setProperty("registre.demo", "true");
        String admin = UUID.randomUUID().toString();
        String gestionnaire = UUID.randomUUID().toString();
        try {
            // L'échec de la seconde création doit aussi annuler le premier compte.
            assertThrows(IllegalArgumentException.class, () -> DemoDataInitializer.initialiser(admin, "court"));
            assertEquals(0, compter("utilisateurs"));
            assertTrue(DemoDataInitializer.initialiser(admin, gestionnaire));
            VerificationDemo.verifier(admin, gestionnaire);
            assertFalse(DemoDataInitializer.initialiser(gestionnaire, admin));
            VerificationDemo.verifier(admin, gestionnaire);
            assertEquals(150, compter("mouvements_stock"));
            assertEquals(10, compter("fournisseurs"));
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(DISTINCT sel) FROM utilisateurs")) {
                assertTrue(rs.next());
                assertEquals(2, rs.getInt(1));
            }
        } finally {
            System.clearProperty("registre.demo");
            System.setProperty("registre.config", configuration.toString());
        }
    }

    private int compter(String table) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }
}
