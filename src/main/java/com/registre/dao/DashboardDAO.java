package com.registre.dao;

import com.registre.models.Statistiques;
import java.sql.SQLException;

public interface DashboardDAO {
    Statistiques charger() throws SQLException;
}
