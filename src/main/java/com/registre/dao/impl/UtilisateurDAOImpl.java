package com.registre.dao.impl;

import com.registre.dao.UtilisateurDAO;
import com.registre.models.Utilisateur;
import com.registre.enums.Role;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    @Override
    public void ajouter(Utilisateur utilisateur) throws SQLException {

        String sql = "INSERT INTO utilisateurs (nom, email, mot_de_passe_hash, sel, role, actif) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getEmail());
            ps.setString(3, utilisateur.getMotDePasseHash());
            ps.setString(4, utilisateur.getSel());
            ps.setString(5, utilisateur.getRole().name());
            ps.setBoolean(6, utilisateur.isActif());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    utilisateur.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public Utilisateur findById(int id) throws SQLException {

        String sql = "SELECT * FROM utilisateurs WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUtilisateur(rs);
                }
            }
        }

        return null;
    }

    @Override
    public Utilisateur findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM utilisateurs WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUtilisateur(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Utilisateur> findAll() throws SQLException {

        List<Utilisateur> utilisateurs = new ArrayList<>();

        String sql = "SELECT * FROM utilisateurs";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                utilisateurs.add(mapUtilisateur(rs));
            }
        }

        return utilisateurs;
    }

    @Override
    public void modifier(Utilisateur utilisateur) throws SQLException {

        String sql = "UPDATE utilisateurs SET nom = ?, email = ?, mot_de_passe_hash = ?, sel = ?, role = ?, actif = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getEmail());
            ps.setString(3, utilisateur.getMotDePasseHash());
            ps.setString(4, utilisateur.getSel());
            ps.setString(5, utilisateur.getRole().name());
            ps.setBoolean(6, utilisateur.isActif());
            ps.setInt(7, utilisateur.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {

        String sql = "DELETE FROM utilisateurs WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {

        return new Utilisateur(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("email"),
                rs.getString("mot_de_passe_hash"),
                rs.getString("sel"),
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("actif")
        );
    }
}