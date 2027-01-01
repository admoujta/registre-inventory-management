package com.registre.services;

import com.registre.models.Statistiques;
import com.registre.models.TableauDeBord;

public interface DashboardService {
    Statistiques charger();
    TableauDeBord tableau(int nombreJours);
}
