package com.registre.dao.impl;

import com.registre.dao.ProduitDAO;
import com.registre.models.Produit;
import com.registre.models.Categorie;
import com.registre.models.Fournisseur;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAOImpl implements ProduitDAO {

    private static final String SELECT_SQL = """
            SELECT p.*,
                   c.nom AS categorie_nom,
                   c.description AS categorie_description,
                   f.nom AS fournisseur_nom,
                   f.telephone AS fournisseur_telephone,
                   f.email AS fournisseur_email,
                   f.adresse AS fournisseur_adresse
            FROM produits p
            JOIN categories c ON p.categorie_id = c.id
            JOIN fournisseurs f ON p.fournisseur_id = f.id
            """;

    @Override
    public void ajouter(Produit produit) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            ajouter(conn, produit);
        }
    }

    // Le propriétaire de la connexion pilote la transaction.
    public void ajouter(Connection conn, Produit produit) throws SQLException {
        String sql = """
                INSERT INTO produits
                (reference, nom, prix, quantite, seuil_alerte,
                 categorie_id, fournisseur_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getReference());
            ps.setString(2, produit.getNom());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getQuantite());
            ps.setInt(5, produit.getSeuilAlerte());
            ps.setInt(6, produit.getCategorie().getId());
            ps.setInt(7, produit.getFournisseur().getId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public Produit findById(int id) throws SQLException {

        String sql = SELECT_SQL + " WHERE p.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduit(rs);
                }
            }
        }

        return null;
    }

    @Override
    public Produit findByReference(String reference) throws SQLException {

        String sql = SELECT_SQL + " WHERE p.reference = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reference);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduit(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Produit> findAll() throws SQLException {

        List<Produit> produits = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(mapProduit(rs));
            }
        }

        return produits;
    }

    @Override
    public List<Produit> findByCategorie(int categorieId) throws SQLException {

        List<Produit> produits = new ArrayList<>();

        String sql = SELECT_SQL + " WHERE p.categorie_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categorieId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(mapProduit(rs));
                }
            }
        }

        return produits;
    }

    @Override
    public List<Produit> findByFournisseur(int fournisseurId) throws SQLException {

        List<Produit> produits = new ArrayList<>();

        String sql = SELECT_SQL + " WHERE p.fournisseur_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fournisseurId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(mapProduit(rs));
                }
            }
        }

        return produits;
    }

    @Override
    public List<Produit> findStockFaible() throws SQLException {

        List<Produit> produits = new ArrayList<>();

        String sql = SELECT_SQL
                + " WHERE p.quantite <= p.seuil_alerte";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(mapProduit(rs));
            }
        }

        return produits;
    }

    @Override
    public void modifier(Produit produit) throws SQLException {

        String sql = """
                UPDATE produits
                SET reference = ?, nom = ?, prix = ?,
                    seuil_alerte = ?, categorie_id = ?,
                    fournisseur_id = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, produit.getReference());
            ps.setString(2, produit.getNom());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getSeuilAlerte());
            ps.setInt(5, produit.getCategorie().getId());
            ps.setInt(6, produit.getFournisseur().getId());
            ps.setInt(7, produit.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {

        String sql = "DELETE FROM produits WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Produit mapProduit(ResultSet rs) throws SQLException {

        Categorie categorie = new Categorie(
                rs.getInt("categorie_id"),
                rs.getString("categorie_nom"),
                rs.getString("categorie_description")
        );

        Fournisseur fournisseur = new Fournisseur(
                rs.getInt("fournisseur_id"),
                rs.getString("fournisseur_nom"),
                rs.getString("fournisseur_telephone"),
                rs.getString("fournisseur_email"),
                rs.getString("fournisseur_adresse")
        );

        return new Produit(
                rs.getInt("id"),
                rs.getString("reference"),
                rs.getString("nom"),
                rs.getBigDecimal("prix"),
                rs.getInt("quantite"),
                rs.getInt("seuil_alerte"),
                categorie,
                fournisseur
        );
    }
}
