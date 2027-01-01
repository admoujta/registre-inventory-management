package com.registre.services.impl;

import com.registre.dao.DashboardDAO;
import com.registre.dao.impl.DashboardDAOImpl;
import com.registre.models.*;
import com.registre.enums.TypeMouvement;
import com.registre.services.MouvementStockService;
import com.registre.services.ProduitService;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import com.registre.services.DashboardService;
import com.registre.utils.SecurityUtils;
import java.sql.SQLException;

public class DashboardServiceImpl implements DashboardService {
    private final DashboardDAO dao = new DashboardDAOImpl();

    private final ProduitService produits = new ProduitServiceImpl();
    private final MouvementStockService mouvements = new MouvementStockServiceImpl();

    @Override
    public TableauDeBord tableau(int nombreJours) {
        if (nombreJours < 1 || nombreJours > 366) throw new IllegalArgumentException("Période invalide.");
        Statistiques statistiques = charger();
        var alertes = produits.findStockFaible().stream()
                .sorted(Comparator.comparingInt(Produit::getQuantite).thenComparing(Produit::getNom))
                .toList();
        var liste = mouvements.findAll(); // Ordre chronologique inverse du DAO
        LocalDate debut = LocalDate.now().minusDays(nombreJours - 1);
        long[] entrees = new long[nombreJours];
        long[] sorties = new long[nombreJours];
        for (MouvementStock mouvement : liste) {
            int i = (int) ChronoUnit.DAYS.between(debut, mouvement.getDate().toLocalDate());
            if (i < 0) break;
            if (i >= nombreJours) continue;
            if (mouvement.getType() == TypeMouvement.ENTREE) entrees[i] += mouvement.getQuantite();
            else sorties[i] += mouvement.getQuantite();
        }

        // Retirer la variation du jour pour retrouver le solde de la veille.
        var jours = new ArrayList<TableauDeBord.Jour>();
        long solde = statistiques.quantite();
        for (int i = nombreJours - 1; i >= 0; i--) {
            jours.add(new TableauDeBord.Jour(debut.plusDays(i), entrees[i], sorties[i], solde));
            solde -= entrees[i] - sorties[i];
        }
        return new TableauDeBord(statistiques, jours.reversed(), alertes, liste.stream().limit(5).toList());
    }

    @Override
    public Statistiques charger() {
        SecurityUtils.requireLogin();
        try {
            return dao.charger();
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de charger les statistiques.", e);
        }
    }
}
