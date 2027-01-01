package com.registre.dao.impl;

import com.registre.dao.UtilisateurDAO;
import com.registre.models.Utilisateur;
import com.registre.enums.Role;
import com.registre.exceptions.ValidationException;
import com.registre.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    @Override
    public void ajouter(Utilisateur utilisateur) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            ajouter(conn, utilisateur);
        }
    }

    @Override
    public void ajouterPremierAdmin(Utilisateur admin) throws SQLException {
        if (admin.getRole() != Role.ADMIN || !admin.isActif()) {
            throw new ValidationException("Le premier compte doit être administrateur actif.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM utilisateurs LIMIT 1 FOR UPDATE");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new ValidationException("Installation refusée. Des comptes existent déjà.");
                    }
                }
                ajouter(conn, admin);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void ajouter(Connection conn, Utilisateur utilisateur) throws SQLException {
        String sql = "INSERT INTO utilisateurs (nom, email, mot_de_passe_hash, sel, role, actif) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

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
    public boolean sessionValide(int id, Role role) throws SQLException {
        String sql = "SELECT 1 FROM utilisateurs WHERE id = ? AND role = ? AND actif = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, role.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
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

        String sql = "SELECT id, nom, email, role, actif FROM utilisateurs ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                utilisateurs.add(new Utilisateur(rs.getInt("id"), rs.getString("nom"),
                        rs.getString("email"), null, null, Role.valueOf(rs.getString("role")),
                        rs.getBoolean("actif")));
            }
        }

        return utilisateurs;
    }

    @Override
    public void modifier(Utilisateur utilisateur) throws SQLException {

        appliquerChangement(utilisateur.getId(), utilisateur);
    }

    @Override
    public void supprimer(int id) throws SQLException {
        appliquerChangement(id, null);
    }

    // Le verrou évite que deux administrateurs retirent simultanément les derniers accès.
    private void appliquerChangement(int id, Utilisateur nouveau) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (nouveau == null || !nouveau.isActif() || nouveau.getRole() != Role.ADMIN) {
                    verifierAutreAdmin(conn, id);
                }
                if (nouveau == null) {
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateurs WHERE id = ?")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                } else {
                    mettreAJour(conn, nouveau);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void verifierAutreAdmin(Connection conn, int id) throws SQLException {
        String sql = "SELECT id FROM utilisateurs WHERE role = 'ADMIN' AND actif = TRUE FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (rs.getInt("id") != id) {
                    return;
                }
            }
        }
        throw new ValidationException("Il faut conserver au moins un administrateur actif.");
    }

    private void mettreAJour(Connection conn, Utilisateur utilisateur) throws SQLException {
        String sql = "UPDATE utilisateurs SET nom = ?, email = ?, mot_de_passe_hash = ?, sel = ?, role = ?, actif = ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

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
