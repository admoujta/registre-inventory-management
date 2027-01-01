package com.registre.dao.impl;

import com.registre.dao.MouvementStockDAO;
import com.registre.models.MouvementStock;
import com.registre.models.Produit;
import com.registre.models.Utilisateur;
import com.registre.enums.TypeMouvement;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MouvementStockDAOImpl implements MouvementStockDAO {

    private static final String SELECT = """
            SELECT m.*, p.reference, p.nom AS produit_nom, u.nom AS auteur
            FROM mouvements_stock m
            JOIN produits p ON p.id = m.produit_id
            JOIN utilisateurs u ON u.id = m.utilisateur_id
            WHERE 1 = 1
            """;

    @Override
    public void ajouter(MouvementStock mouvement) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ajouter(conn, mouvement);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Le même couple UPDATE + INSERT est utilisé pour les imports transactionnels.
    public void ajouter(Connection conn, MouvementStock mouvement) throws SQLException {
        if (conn.getAutoCommit()) {
            throw new SQLException("Une transaction est obligatoire pour un mouvement.");
        }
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
                    WHERE id = ? AND quantite <= 2147483647 - ?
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

        int id;
        // Mise a jour du stock
        try (PreparedStatement ps =
                     conn.prepareStatement(sqlStock)) {

            ps.setInt(1, mouvement.getQuantite());
            ps.setInt(2, mouvement.getProduit().getId());

            ps.setInt(3, mouvement.getQuantite());

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "Quantité impossible ou produit introuvable"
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

        mouvement.setId(id);
        mouvement.setDate(date);
    }

    @Override
    public MouvementStock findById(int id) throws SQLException {

        List<MouvementStock> liste = filtrer(id, null, null, null, null, null);
        return liste.isEmpty() ? null : liste.getFirst();
    }

    @Override
    public List<MouvementStock> findAll() throws SQLException {
        return rechercher(null, null, null, null);
    }

    @Override
    public List<MouvementStock> findByProduit(int produitId) throws SQLException {
        return rechercher(produitId, null, null, null);
    }

    @Override
    public List<MouvementStock> findByUtilisateur(int utilisateurId) throws SQLException {
        return filtrer(null, utilisateurId, null, null, null, null);
    }

    @Override
    public List<MouvementStock> findByType(TypeMouvement type) throws SQLException {
        return rechercher(null, null, null, type);
    }

    @Override
    public List<MouvementStock> rechercher(Integer produitId, LocalDate debut, LocalDate fin,
                                          TypeMouvement type) throws SQLException {
        return filtrer(null, null, produitId, debut, fin, type);
    }

    private List<MouvementStock> filtrer(Integer id, Integer utilisateurId, Integer produitId,
                                         LocalDate debut, LocalDate fin, TypeMouvement type) throws SQLException {
        String sql = SELECT;
        if (id != null) sql += " AND m.id = ?";
        if (utilisateurId != null) sql += " AND m.utilisateur_id = ?";
        if (produitId != null) sql += " AND m.produit_id = ?";
        if (debut != null) sql += " AND m.date >= ?";
        if (fin != null) sql += " AND m.date < ?";
        if (type != null) sql += " AND m.type = ?";
        sql += " ORDER BY m.date DESC, m.id DESC";

        List<MouvementStock> mouvements = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            if (id != null) ps.setInt(i++, id);
            if (utilisateurId != null) ps.setInt(i++, utilisateurId);
            if (produitId != null) ps.setInt(i++, produitId);
            if (debut != null) ps.setObject(i++, debut.atStartOfDay());
            if (fin != null) ps.setObject(i++, fin.plusDays(1).atStartOfDay());
            if (type != null) ps.setString(i, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mouvements.add(mapMouvement(rs));
                }
            }
        }
        return mouvements;
    }

    private MouvementStock mapMouvement(ResultSet rs) throws SQLException {
        Produit produit = new Produit();
        produit.setId(rs.getInt("produit_id"));
        produit.setReference(rs.getString("reference"));
        produit.setNom(rs.getString("produit_nom"));
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(rs.getInt("utilisateur_id"));
        utilisateur.setNom(rs.getString("auteur"));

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
