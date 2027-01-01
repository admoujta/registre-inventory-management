package com.registre;

import com.registre.utils.DatabaseConnection;
import org.junit.jupiter.api.extension.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.*;
import java.sql.*;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

// Une instance MySQL jetable pour toute la suite, un nouveau schéma par test.
public class MySqlIsole implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext contexte) throws Exception {
        var ressources = contexte.getRoot().getStore(ExtensionContext.Namespace.create(MySqlIsole.class));
        Serveur serveur = ressources.getOrComputeIfAbsent(Serveur.class, cle -> new Serveur(), Serveur.class);
        serveur.preparerBase();
    }

    @Override
    public void afterEach(ExtensionContext contexte) {
        System.clearProperty("registre.config");
    }

    private static class Serveur implements ExtensionContext.Store.CloseableResource {
        private Path dossier;
        private Process processus;
        private String url;
        private final String secret = UUID.randomUUID().toString();

        Serveur() {
            try {
                demarrer();
            } catch (Exception e) {
                close();
                throw new IllegalStateException("Démarrage de MySQL de test impossible. Vérifiez mysqld.", e);
            }
        }

        private void demarrer() throws Exception {
            dossier = Files.createTempDirectory("registre-");
            String executable = System.getProperty("registre.mysqld", "mysqld");
            String donnees = "--datadir=" + dossier.resolve("data");
            Path journal = dossier.resolve("mysql.log");
            Process init = new ProcessBuilder(executable, "--no-defaults", donnees, "--initialize-insecure")
                    .redirectErrorStream(true).redirectOutput(journal.toFile()).start();
            if (init.waitFor() != 0) throw new IOException("Initialisation de MySQL impossible.");

            int port;
            try (ServerSocket socket = new ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1"))) {
                port = socket.getLocalPort();
            }
            url = "jdbc:mysql://127.0.0.1:" + port + "/";
            Path installation = dossier.resolve("installation.sql");
            Files.writeString(installation, "ALTER USER 'root'@'localhost' IDENTIFIED BY '" + secret + "';\n");
            processus = new ProcessBuilder(executable, "--no-defaults", donnees, "--bind-address=127.0.0.1",
                    "--port=" + port, "--mysqlx=OFF", "--socket=" + dossier.resolve("test.sock"),
                    "--pid-file=" + dossier.resolve("test.pid"), "--init-file=" + installation)
                    .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.appendTo(journal.toFile())).start();
            for (int tentative = 0; tentative < 150 && processus.isAlive(); tentative++) {
                try (Connection connexion = DriverManager.getConnection(url, "root", secret)) {
                    Files.delete(installation);
                    return;
                } catch (SQLException e) {
                    Thread.sleep(200);
                }
            }
            throw new IOException("Serveur de test indisponible.");
        }

        void preparerBase() throws Exception {
            String schema = "registre_test_" + UUID.randomUUID().toString().replace("-", "");
            try (Connection conn = DriverManager.getConnection(url, "root", secret);
                 Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE DATABASE " + schema);
            }
            Path fichier = dossier.resolve("test.properties");
            Files.writeString(fichier, "db.url=" + url + schema + "\ndb.username=root\ndb.password=" + secret);
            System.setProperty("registre.config", fichier.toString());
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("SELECT DATABASE()")) {
                    if (!rs.next() || !schema.equals(rs.getString(1))) {
                        throw new IllegalStateException("Connexion de test non isolée.");
                    }
                }
                // Ignorer CREATE DATABASE et USE du script d'installation.
                for (String requete : Files.readString(Path.of("database/schema.sql")).split(";")) {
                    if (requete.strip().startsWith("CREATE TABLE")) st.executeUpdate(requete);
                }
            }
        }

        @Override
        public void close() {
            System.clearProperty("registre.config");
            if (dossier == null) return;
            try {
                if (processus != null) {
                    processus.destroy();
                    if (!processus.waitFor(20, TimeUnit.SECONDS)) {
                        processus.destroyForcibly().waitFor();
                    }
                }
                try (var fichiers = Files.walk(dossier)) {
                    for (Path p : fichiers.sorted(Comparator.reverseOrder()).toList()) {
                        Files.deleteIfExists(p);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            } catch (IOException e) {
                throw new IllegalStateException("Nettoyage du dossier de test impossible.", e);
            }
        }
    }
}
