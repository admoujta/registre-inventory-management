package com.registre.utils;

import com.registre.enums.TypeMouvement;
import com.registre.exceptions.AutorisationException;
import com.registre.models.*;
import com.registre.services.impl.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static com.registre.utils.DemoDataInitializer.ADMIN;
import static com.registre.utils.DemoDataInitializer.GESTION;

final class VerificationDemo {
    private VerificationDemo() {}

    static void verifier(String mdpAdmin, String mdpGestion) {
        AuthServiceImpl auth = new AuthServiceImpl();
        ProduitServiceImpl produits = new ProduitServiceImpl();
        UtilisateurServiceImpl comptes = new UtilisateurServiceImpl();
        CategorieServiceImpl categories = new CategorieServiceImpl();
        DashboardServiceImpl dashboard = new DashboardServiceImpl();
        try {
            Utilisateur admin = auth.login(ADMIN, mdpAdmin);
            exiger(auth.isAdmin() && comptes.findAll().size() == 2, "Comptes ou accès ADMIN incorrects.");
            exiger(categories.findAll().size() == 8, "Catégories incorrectes.");
            Statistiques stats = dashboard.charger();
            exiger(stats.produits() == 50 && stats.categories() == 8 && stats.fournisseurs() == 10
                    && stats.mouvements() == 150 && stats.faibles() == 5 && stats.ruptures() == 3,
                    "Les indicateurs diffèrent du jeu initial.");
            auth.logout();

            Utilisateur gestion = auth.login(GESTION, mdpGestion);
            exiger(auth.isGestionnaire(), "Rôle GESTIONNAIRE incorrect.");
            accesRefuse(comptes::findAll);
            accesRefuse(categories::findAll);
            accesRefuse(() -> produits.ajouter(null));
            exiger(new FournisseurServiceImpl().findAll().size() == 10, "Fournisseurs incorrects.");
            exiger(stats.equals(dashboard.charger()), "Tableaux de bord différents.");
            List<Produit> alertes = produits.findStockFaible();
            exiger(alertes.size() == 8 && alertes.stream().filter(p -> p.getQuantite() == 0).count() == 3,
                    "Nombre d’alertes incorrect.");
            verifierHistorique(produits.findAll(), stats, admin.getId(), gestion.getId());
            System.out.println("Deux comptes, rôles et accès vérifiés. 8 alertes dont 3 ruptures.");
            System.out.println(stats);
        } finally {
            auth.logout();
        }
    }

    private static void verifierHistorique(List<Produit> produits, Statistiques stats, int admin, int gestion) {
        List<MouvementStock> liste = new MouvementStockServiceImpl().findAll().reversed();
        exiger(liste.size() == 150, "Historique incomplet.");
        LocalDateTime maintenant = LocalDateTime.now();
        Map<Integer, Integer> soldes = new HashMap<>();
        Set<Integer> auteurs = new HashSet<>();
        int entrees = 0;
        for (MouvementStock m : liste) {
            exiger(!m.getDate().isBefore(maintenant.minusMonths(3)) && !m.getDate().isAfter(maintenant),
                    "Date hors des trois derniers mois. La démonstration est conservée sans réécriture.");
            auteurs.add(m.getUtilisateur().getId());
            boolean entree = m.getType() == TypeMouvement.ENTREE;
            if (entree) entrees++;
            int variation = entree ? m.getQuantite() : -m.getQuantite();
            int quantite = soldes.merge(m.getProduit().getId(), variation, Integer::sum);
            exiger(m.getQuantite() > 0 && quantite >= 0, "Variation de stock incorrecte.");
        }
        exiger(auteurs.equals(Set.of(admin, gestion)), "Auteurs incorrects.");
        BigDecimal valeur = BigDecimal.ZERO;
        long total = 0;
        for (Produit p : produits) {
            exiger(soldes.getOrDefault(p.getId(), -1) == p.getQuantite(), "Stock différent de l’historique.");
            total += p.getQuantite();
            valeur = valeur.add(p.getPrix().multiply(BigDecimal.valueOf(p.getQuantite())));
        }
        exiger(total == stats.quantite() && valeur.compareTo(stats.valeur()) == 0, "Valeur du stock incorrecte.");
        System.out.printf("Du %s au %s, %d entrées et %d sorties.%n",
                liste.getFirst().getDate(), liste.getLast().getDate(), entrees, liste.size() - entrees);
    }

    private static void accesRefuse(Runnable action) {
        try {
            action.run();
        } catch (AutorisationException attendu) {
            return;
        }
        throw new IllegalStateException("Accès non autorisé accordé.");
    }

    private static void exiger(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }
}
