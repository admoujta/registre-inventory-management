package com.registre.dao.impl;

import com.registre.dao.FournisseurDAO;
import com.registre.models.Fournisseur;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAOImpl implements FournisseurDAO {

    @Override
    public void ajouter(Fournisseur fournisseur) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            ajouter(conn, fournisseur);
        }
    }

    // Le propriétaire de la connexion pilote la transaction.
    public void ajouter(Connection conn, Fournisseur fournisseur) throws SQLException {
        String sql = "INSERT INTO fournisseurs (nom, telephone, email, adresse) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, fournisseur.getNom());
            ps.setString(2, fournisseur.getTelephone());
            ps.setString(3, fournisseur.getEmail());
            ps.setString(4, fournisseur.getAdresse());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    fournisseur.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public Fournisseur findById(int id) throws SQLException {

        String sql = "SELECT * FROM fournisseurs WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Fournisseur(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("telephone"),
                            rs.getString("email"),
                            rs.getString("adresse")
                    );
                }
            }
        }

        return null;
    }

    @Override
    public List<Fournisseur> findAll() throws SQLException {

        List<Fournisseur> fournisseurs = new ArrayList<>();

        String sql = "SELECT * FROM fournisseurs";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                fournisseurs.add(new Fournisseur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("telephone"),
                        rs.getString("email"),
                        rs.getString("adresse")
                ));
            }
        }

        return fournisseurs;
    }

    @Override
    public void modifier(Fournisseur fournisseur) throws SQLException {

        String sql = "UPDATE fournisseurs SET nom = ?, telephone = ?, email = ?, adresse = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fournisseur.getNom());
            ps.setString(2, fournisseur.getTelephone());
            ps.setString(3, fournisseur.getEmail());
            ps.setString(4, fournisseur.getAdresse());
            ps.setInt(5, fournisseur.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {

        String sql = "DELETE FROM fournisseurs WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
