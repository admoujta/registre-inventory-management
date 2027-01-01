package com.registre.dao.impl;

import com.registre.dao.DashboardDAO;
import com.registre.models.Statistiques;
import com.registre.utils.DatabaseConnection;
import java.sql.*;

public class DashboardDAOImpl implements DashboardDAO {
    @Override
    public Statistiques charger() throws SQLException {
        String sql = """
                SELECT COUNT(*) AS produits,
                       (SELECT COUNT(*) FROM categories) AS categories,
                       (SELECT COUNT(*) FROM fournisseurs) AS fournisseurs,
                       (SELECT COUNT(*) FROM mouvements_stock) AS mouvements,
                       COALESCE(SUM(quantite), 0) AS quantite,
                       COUNT(CASE WHEN quantite BETWEEN 1 AND seuil_alerte THEN 1 END) AS faibles,
                       COUNT(CASE WHEN quantite = 0 THEN 1 END) AS ruptures,
                       COALESCE(SUM(prix * quantite), 0) AS valeur
                FROM produits
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new Statistiques(rs.getLong("produits"), rs.getLong("categories"),
                    rs.getLong("fournisseurs"), rs.getLong("mouvements"),
                    rs.getLong("quantite"), rs.getLong("faibles"),
                    rs.getLong("ruptures"), rs.getBigDecimal("valeur"));
        }
    }
}
