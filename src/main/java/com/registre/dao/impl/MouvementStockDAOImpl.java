package com.registre.dao.impl;

import com.registre.dao.MouvementStockDAO;
import com.registre.dao.ProduitDAO;
import com.registre.dao.UtilisateurDAO;
import com.registre.models.MouvementStock;
import com.registre.models.Produit;
import com.registre.models.Utilisateur;
import com.registre.enums.TypeMouvement;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MouvementStockDAOImpl implements MouvementStockDAO {

    private final ProduitDAO produitDAO = new ProduitDAOImpl();

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAOImpl();

    @Override
    public void ajouter(MouvementStock mouvement) throws SQLException {

        String sqlMouvement = """
                INSERT INTO mouvements_stock
                (type, quantite, date, produit_id, utilisateur_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        if (mouvement.getQuantite() <= 0) {
            throw new SQLException("Quantite invalide");
        }

        if (mouvement.getType() == null) {
            throw new SQLException("Type de mouvement invalide");
        }

        String sqlStock;

        if (mouvement.getType() == TypeMouvement.ENTREE) {

            sqlStock = """
                    UPDATE produits
                    SET quantite = quantite + ?
                    WHERE id = ?
                    """;

        } else {

            sqlStock = """
                    UPDATE produits
                    SET quantite = quantite - ?
                    WHERE id = ? AND quantite >= ?
                    """;
        }

        LocalDateTime date = mouvement.getDate();

        if (date == null) {
            date = LocalDateTime.now();
        }

        int id = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Mise a jour du stock
                try (PreparedStatement ps =
                             conn.prepareStatement(sqlStock)) {

                    ps.setInt(1, mouvement.getQuantite());
                    ps.setInt(2, mouvement.getProduit().getId());

                    if (mouvement.getType() == TypeMouvement.SORTIE) {
                        ps.setInt(3, mouvement.getQuantite());
                    }

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "Stock insuffisant ou produit introuvable"
                        );
                    }
                }

                // Enregistrement du mouvement
                try (PreparedStatement ps = conn.prepareStatement(
                        sqlMouvement, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, mouvement.getType().name());
                    ps.setInt(2, mouvement.getQuantite());
                    ps.setTimestamp(3, Timestamp.valueOf(date));
                    ps.setInt(4, mouvement.getProduit().getId());
                    ps.setInt(5, mouvement.getUtilisateur().getId());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            id = rs.getInt(1);
                        } else {
                            throw new SQLException("Identifiant introuvable");
                        }
                    }
                }

                conn.commit();

                mouvement.setId(id);
                mouvement.setDate(date);

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public MouvementStock findById(int id) throws SQLException {

        String sql = "SELECT * FROM mouvements_stock WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapMouvement(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<MouvementStock> findAll() throws SQLException {

        List<MouvementStock> mouvements = new ArrayList<>();

        String sql = """
                SELECT * FROM mouvements_stock
                ORDER BY date DESC, id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mouvements.add(mapMouvement(rs));
            }
        }

        return mouvements;
    }

    @Override
    public List<MouvementStock> findByProduit(int produitId)
            throws SQLException {

        List<MouvementStock> mouvements = new ArrayList<>();

        String sql = """
                SELECT * FROM mouvements_stock
                WHERE produit_id = ?
                ORDER BY date DESC, id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, produitId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    mouvements.add(mapMouvement(rs));
                }
            }
        }

        return mouvements;
    }

    @Override
    public List<MouvementStock> findByUtilisateur(int utilisateurId)
            throws SQLException {

        List<MouvementStock> mouvements = new ArrayList<>();

        String sql = """
                SELECT * FROM mouvements_stock
                WHERE utilisateur_id = ?
                ORDER BY date DESC, id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, utilisateurId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    mouvements.add(mapMouvement(rs));
                }
            }
        }

        return mouvements;
    }

    @Override
    public List<MouvementStock> findByType(TypeMouvement type)
            throws SQLException {

        List<MouvementStock> mouvements = new ArrayList<>();

        String sql = """
                SELECT * FROM mouvements_stock
                WHERE type = ?
                ORDER BY date DESC, id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, type.name());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    mouvements.add(mapMouvement(rs));
                }
            }
        }

        return mouvements;
    }

    private MouvementStock mapMouvement(ResultSet rs)
            throws SQLException {

        Produit produit = produitDAO.findById(
                rs.getInt("produit_id")
        );

        Utilisateur utilisateur = utilisateurDAO.findById(
                rs.getInt("utilisateur_id")
        );

        return new MouvementStock(
                rs.getInt("id"),
                TypeMouvement.valueOf(rs.getString("type")),
                rs.getInt("quantite"),
                rs.getTimestamp("date").toLocalDateTime(),
                produit,
                utilisateur
        );
    }
}