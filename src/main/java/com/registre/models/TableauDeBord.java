package com.registre.models;

import java.time.LocalDate;
import java.util.List;

public record TableauDeBord(Statistiques statistiques, List<Jour> jours,
                            List<Produit> alertes, List<MouvementStock> derniers) {
    public record Jour(LocalDate date, long entrees, long sorties, long stock) {}
}
