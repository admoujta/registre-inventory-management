package com.registre.dao.impl;

import com.registre.dao.CategorieDAO;
import com.registre.models.Categorie;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAOImpl implements CategorieDAO {

    @Override
    public void ajouter(Categorie categorie) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            ajouter(conn, categorie);
        }
    }

    // Le propriétaire de la connexion pilote la transaction.
    public void ajouter(Connection conn, Categorie categorie) throws SQLException {
        String sql = "INSERT INTO categories (nom, description) VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categorie.getNom());
            ps.setString(2, categorie.getDescription());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    categorie.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public Categorie findById(int id) throws SQLException {

        String sql = "SELECT * FROM categories WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Categorie(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("description")
                    );
                }
            }
        }

        return null;
    }

    @Override
    public List<Categorie> findAll() throws SQLException {

        List<Categorie> categories = new ArrayList<>();

        String sql = "SELECT * FROM categories";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                categories.add(new Categorie(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description")
                ));
            }
        }

        return categories;
    }

    @Override
    public void modifier(Categorie categorie) throws SQLException {

        String sql = "UPDATE categories SET nom = ?, description = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, categorie.getNom());
            ps.setString(2, categorie.getDescription());
            ps.setInt(3, categorie.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {

        String sql = "DELETE FROM categories WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();
        }
    }
}
