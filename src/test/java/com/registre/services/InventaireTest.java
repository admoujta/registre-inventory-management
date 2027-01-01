package com.registre.services;

import com.registre.BaseMySqlTest;
import com.registre.exceptions.*;
import com.registre.models.*;
import com.registre.services.impl.DashboardServiceImpl;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static com.registre.enums.TypeMouvement.*;
import static org.junit.jupiter.api.Assertions.*;

class InventaireTest extends BaseMySqlTest {
    @Test
    void creationEtSuppressionRestrictive() {
        admin();
        Produit p = produit();
        assertEquals(0, produits.findById(p.getId()).getQuantite());
        assertThrows(DuplicateException.class, () -> produits.ajouter(p));
        assertThrows(DuplicateException.class, () -> categories.ajouter(new Categorie("Papeterie", "")));
        assertThrows(ValidationException.class, () -> categories.supprimer(p.getCategorie().getId()));
        assertThrows(ValidationException.class, () -> fournisseurs.supprimer(p.getFournisseur().getId()));
        p.setQuantite(100);
        p.setNom("Stylo bleu");
        produits.modifier(p);
        assertEquals(0, produits.findById(p.getId()).getQuantite());
        assertEquals("Stylo bleu", produits.findById(p.getId()).getNom());
        Categorie c = p.getCategorie();
        c.setNom("Écriture");
        categories.modifier(c);
        assertEquals(c.getNom(), produits.findById(p.getId()).getCategorie().getNom());
        produits.supprimer(p.getId());
        categories.supprimer(c.getId());
        fournisseurs.supprimer(p.getFournisseur().getId());
        assertTrue(produits.findAll().isEmpty());
        assertTrue(categories.findAll().isEmpty());
    }

    @Test
    void validationFormulaires() {
        admin();
        Produit p = produit();
        for (String prix : new String[]{"0", "-1", "1.125", "100000000"}) {
            p.setPrix(new BigDecimal(prix));
            assertThrows(ValidationException.class, () -> produits.modifier(p));
        }
        p.setPrix(BigDecimal.TEN);
        p.setSeuilAlerte(-1);
        assertThrows(ValidationException.class, () -> produits.modifier(p));
        p.setSeuilAlerte(0);
        p.setCategorie(null);
        assertThrows(ValidationException.class, () -> produits.modifier(p));
        assertThrows(ValidationException.class, () -> fournisseurs.ajouter(new Fournisseur("Atlas", "", "invalide", "")));
        assertThrows(ValidationException.class, () -> categories.ajouter(new Categorie(" ", "")));
        assertThrows(ValidationException.class, () -> mouvements.ajouter(new MouvementStock(ENTREE, 0, p, null)));
        assertThrows(ValidationException.class, () -> mouvements.rechercher(null, LocalDate.now(), LocalDate.now().minusDays(1), null));
    }

    @Test
    void stockHistoriqueAlertesEtValeur() {
        Utilisateur a = admin();
        Produit p = produit();
        Utilisateur g = gestionnaire();
        DashboardService dashboard = new DashboardServiceImpl();
        assertEquals(1, dashboard.charger().ruptures());
        mouvements.ajouter(new MouvementStock(ENTREE, 10, p, null));
        auth.login(GESTION, motDePasse);
        assertTrue(produits.findStockFaible().isEmpty());
        assertThrows(ValidationException.class, () -> mouvements.ajouter(
                new MouvementStock(ENTREE, Integer.MAX_VALUE, p, null)));
        mouvements.ajouter(new MouvementStock(ENTREE, 2, p, a));
        mouvements.ajouter(new MouvementStock(SORTIE, 9, p, a));
        assertThrows(StockInsuffisantException.class, () -> mouvements.ajouter(new MouvementStock(SORTIE, 4, p, null)));
        assertEquals(3, produits.findById(p.getId()).getQuantite());
        assertEquals(1, produits.findStockFaible().size());
        assertEquals(2, mouvements.findByUtilisateur(g.getId()).size());
        assertEquals(1, mouvements.findByType(SORTIE).size());
        Statistiques chiffres = dashboard.charger();
        assertEquals(3, chiffres.mouvements());
        assertEquals(0, chiffres.ruptures());
        assertEquals(1, chiffres.faibles());
        assertEquals(0, new BigDecimal("37.50").compareTo(chiffres.valeur()));
        mouvements.ajouter(new MouvementStock(SORTIE, 3, p, null));
        assertEquals(1, dashboard.charger().ruptures());
        auth.login(ADMIN, motDePasse);
        assertThrows(ValidationException.class, () -> produits.supprimer(p.getId()));
        assertThrows(ValidationException.class, () -> comptes.supprimer(g.getId()));
        assertEquals(4, mouvements.findAll().size());
    }
}
