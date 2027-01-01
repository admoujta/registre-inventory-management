package com.registre.utils;

import com.registre.dao.impl.*;
import com.registre.enums.Role;
import com.registre.enums.TypeMouvement;
import com.registre.models.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static com.registre.enums.TypeMouvement.*;

public final class DemoDataInitializer {
    static final String ADMIN = "admin@register.com";
    static final String GESTION = "gestionnaire@register.com";

    private DemoDataInitializer() {}

    public static void main(String[] args) {
        System.setProperty("registre.demo", "true");
        try {
            boolean verifierSeulement = args.length == 1 && "--verify".equals(args[0]);
            if (args.length > 0 && !verifierSeulement) {
                throw new IllegalArgumentException("Option possible : --verify");
            }
            String admin = lireSecret("REGISTRE_DEMO_ADMIN", "ADMIN");
            String gestion = lireSecret("REGISTRE_DEMO_GESTION", "GESTIONNAIRE");
            if (!verifierSeulement) {
                boolean cree = initialiser(admin, gestion);
                System.out.println(cree ? "Import validé." : "Base déjà remplie. Aucune donnée modifiée.");
            }
            VerificationDemo.verifier(admin, gestion);
        } catch (SQLException e) {
            System.err.println("Échec JDBC de la démonstration. Code MySQL " + e.getErrorCode()
                    + ". Vérifiez l’instance locale et la configuration de démonstration.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Exécutez la commande depuis la racine du projet avec database/schema.sql.");
            System.exit(1);
        } catch (RuntimeException e) {
            System.err.println("Échec de la démonstration. " + e.getMessage());
            System.exit(1);
        }
    }

    private static String lireSecret(String variable, String role) {
        String valeur = System.getenv(variable);
        if (valeur != null) return valeur;
        if (System.console() == null) {
            throw new IllegalStateException("Utilisez un terminal interactif ou renseignez " + variable + ".");
        }
        char[] saisie = System.console().readPassword("Mot de passe de démonstration %s : ", role);
        if (saisie == null) throw new IllegalArgumentException("Saisie interrompue.");
        try {
            return new String(saisie);
        } finally {
            Arrays.fill(saisie, '\0');
        }
    }

    static boolean initialiser(String mdpAdmin, String mdpGestion) throws IOException, SQLException {
        if (!Boolean.getBoolean("registre.demo")) {
            throw new IllegalStateException("Le mode de démonstration est obligatoire.");
        }
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT DATABASE()")) {
                if (!rs.next() || !"registre_demo_db".equals(rs.getString(1))) {
                    throw new IllegalStateException("Base non autorisée.");
                }
            }
            // Le verrou est libéré à la fermeture de la connexion, même sur erreur.
            try (ResultSet rs = st.executeQuery("SELECT GET_LOCK('registre_demo_db.initialisation', 10)")) {
                if (!rs.next() || rs.getInt(1) != 1) {
                    throw new IllegalStateException("Une autre initialisation est en cours.");
                }
            }

            // Le DDL MySQL valide implicitement les transactions. Créer les tables avant l'import.
            // Ne jamais exécuter les directives CREATE DATABASE ou USE du script principal.
            for (String sql : Files.readString(Path.of("database/schema.sql")).split(";")) {
                if (sql.strip().startsWith("CREATE TABLE IF NOT EXISTS ")) st.executeUpdate(sql);
            }
            for (String table : List.of("utilisateurs", "categories", "fournisseurs", "produits", "mouvements_stock")) {
                try (ResultSet rs = st.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {
                    if (rs.next()) return false;
                }
            }

            conn.setAutoCommit(false);
            try {
                Utilisateur admin = compte(conn, "Salma El Idrissi", ADMIN, Role.ADMIN, mdpAdmin);
                Utilisateur gestion = compte(conn, "Yassine Amrani", GESTION, Role.GESTIONNAIRE, mdpGestion);
                CatalogueDemo catalogue = new CatalogueDemo();
                insererCatalogue(conn, catalogue);
                enregistrerMouvements(conn, catalogue, admin, gestion);
                verifierStocks(conn, catalogue);
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static Utilisateur compte(Connection conn, String nom, String email, Role role, String mdp)
            throws SQLException {
        if (mdp == null || mdp.isBlank() || mdp.length() < 12) {
            throw new IllegalArgumentException("Mot de passe de démonstration invalide (12 caractères minimum).");
        }
        String sel = PasswordUtils.generateSalt();
        Utilisateur u = new Utilisateur(nom, email, PasswordUtils.hashPassword(mdp, sel), sel, role);
        new UtilisateurDAOImpl().ajouter(conn, u);
        return u;
    }

    private static void insererCatalogue(Connection conn, CatalogueDemo catalogue) throws SQLException {
        CategorieDAOImpl categories = new CategorieDAOImpl();
        FournisseurDAOImpl fournisseurs = new FournisseurDAOImpl();
        ProduitDAOImpl produits = new ProduitDAOImpl();
        for (Categorie c : catalogue.categories) categories.ajouter(conn, c);
        for (Fournisseur f : catalogue.fournisseurs) fournisseurs.ajouter(conn, f);
        for (CatalogueDemo.Article article : catalogue.articles) {
            produits.ajouter(conn, article.produit());
        }
    }

    private static void enregistrerMouvements(Connection conn, CatalogueDemo catalogue,
                                              Utilisateur admin, Utilisateur gestion) throws SQLException {
        LocalDate fin = LocalDate.now().minusDays(1);
        LocalDate debut = LocalDate.now().minusMonths(3).plusDays(1);
        int jours = (int) ChronoUnit.DAYS.between(debut, fin);
        Random hasard = new Random(2027);
        List<MouvementStock> historique = new ArrayList<>();

        for (CatalogueDemo.Article article : catalogue.articles) {
            Produit p = article.produit();
            int cible = article.stockCible();
            int lot = p.getSeuilAlerte() + hasard.nextInt(1, 6);
            int premierJour = hasard.nextInt(0, 29);
            int secondJour = premierJour + hasard.nextInt(4, 32);
            int dernierJour = hasard.nextInt(secondJour + 3, jours + 1);
            boolean reappro = cible > p.getSeuilAlerte() && hasard.nextBoolean();

            // Deux scénarios, tous deux sans stock négatif et avec trois opérations par référence.
            if (reappro) {
                int reste = cible / 2;
                historique.add(operation(p, admin, ENTREE, reste + lot, debut.plusDays(premierJour), hasard));
                historique.add(operation(p, gestion, SORTIE, lot, debut.plusDays(secondJour), hasard));
                historique.add(operation(p, gestion, ENTREE, cible - reste, debut.plusDays(dernierJour), hasard));
            } else {
                int sortie = hasard.nextInt(1, lot + 1);
                historique.add(operation(p, gestion, ENTREE, cible + lot + sortie, debut.plusDays(premierJour), hasard));
                historique.add(operation(p, admin, SORTIE, sortie, debut.plusDays(secondJour), hasard));
                historique.add(operation(p, gestion, SORTIE, lot, debut.plusDays(dernierJour), hasard));
            }
        }
        historique.sort(Comparator.comparing(MouvementStock::getDate));
        MouvementStockDAOImpl dao = new MouvementStockDAOImpl();
        for (MouvementStock m : historique) dao.ajouter(conn, m);
    }

    private static MouvementStock operation(Produit p, Utilisateur auteur, TypeMouvement type,
                                             int quantite, LocalDate jour, Random hasard) {
        MouvementStock m = new MouvementStock(type, quantite, p, auteur);
        m.setDate(jour.atTime(hasard.nextInt(8, 18), hasard.nextInt(60)));
        return m;
    }

    private static void verifierStocks(Connection conn, CatalogueDemo catalogue) throws SQLException {
        String sql = """
                SELECT p.quantite, COUNT(m.id) AS operations,
                       SUM(CASE WHEN m.type = 'ENTREE' THEN m.quantite ELSE -m.quantite END) AS solde
                FROM produits p JOIN mouvements_stock m ON m.produit_id = p.id
                WHERE p.id = ? GROUP BY p.id, p.quantite
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (CatalogueDemo.Article a : catalogue.articles) {
                ps.setInt(1, a.produit().getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt("operations") != 3 || rs.getInt("quantite") != a.stockCible()
                            || rs.getInt("solde") != a.stockCible()) {
                        throw new IllegalStateException("Solde incohérent pour " + a.produit().getReference());
                    }
                }
            }
        }
    }
}
