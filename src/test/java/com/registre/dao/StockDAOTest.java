package com.registre.dao;

import com.registre.BaseMySqlTest;
import com.registre.dao.impl.*;
import com.registre.enums.TypeMouvement;
import com.registre.models.*;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class StockDAOTest extends BaseMySqlTest {
    private final MouvementStockDAO dao = new MouvementStockDAOImpl();

    @Test
    void rollbackSiInsertionHistoriqueEchoue() {
        admin();
        Produit p = produit();
        Utilisateur inconnu = new Utilisateur();
        inconnu.setId(-1);
        MouvementStock invalide = new MouvementStock(TypeMouvement.ENTREE, 9, p, inconnu);
        SQLException erreur = assertThrows(SQLException.class, () -> dao.ajouter(invalide));
        assertEquals(1452, erreur.getErrorCode());
        assertEquals(0, produits.findById(p.getId()).getQuantite());
        assertTrue(mouvements.findAll().isEmpty());
    }

    @Test
    void transactionEtSortieConditionnelle() throws SQLException {
        Utilisateur admin = admin();
        Produit p = produit();
        MouvementStock entree = new MouvementStock(TypeMouvement.ENTREE, 4, p, admin);
        dao.ajouter(entree);
        assertTrue(entree.getId() > 0);
        assertEquals(4, produits.findById(p.getId()).getQuantite());
        assertThrows(SQLException.class, () -> dao.ajouter(new MouvementStock(TypeMouvement.SORTIE, 5, p, admin)));
        assertEquals(4, produits.findById(p.getId()).getQuantite());
        assertEquals(1, dao.findByProduit(p.getId()).size());
        assertEquals(admin.getId(), dao.findById(entree.getId()).getUtilisateur().getId());
    }

    @Test
    void deuxSortiesConcurrentesNePeuventPasEpuiserDeuxFoisLeStock() throws Exception {
        Utilisateur admin = admin();
        Produit p = produit();
        dao.ajouter(new MouvementStock(TypeMouvement.ENTREE, 5, p, admin));
        CountDownLatch depart = new CountDownLatch(1);
        Callable<Boolean> sortir = () -> {
            depart.await();
            try {
                dao.ajouter(new MouvementStock(TypeMouvement.SORTIE, 4, p, admin));
                return true;
            } catch (SQLException e) {
                if (!"Quantité impossible ou produit introuvable".equals(e.getMessage())) throw e;
                return false;
            }
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var premier = pool.submit(sortir);
            var second = pool.submit(sortir);
            depart.countDown();
            assertNotEquals(premier.get(), second.get());
        }
        assertEquals(1, produits.findById(p.getId()).getQuantite());
        assertEquals(1, dao.findByType(TypeMouvement.SORTIE).size());
    }

    @Test
    void historiqueDatesInclusivesEtOrdre() throws SQLException {
        Utilisateur admin = admin();
        Produit p = produit();
        LocalDateTime fin = LocalDateTime.of(2026, 12, 20, 23, 59, 59);
        MouvementStock a = new MouvementStock(TypeMouvement.ENTREE, 4, p, admin);
        a.setDate(fin);
        dao.ajouter(a);
        MouvementStock b = new MouvementStock(TypeMouvement.SORTIE, 2, p, admin);
        b.setDate(fin.plusSeconds(1));
        dao.ajouter(b);
        assertEquals(b.getId(), dao.findAll().getFirst().getId());
        var liste = dao.rechercher(p.getId(), fin.toLocalDate(), fin.toLocalDate(), TypeMouvement.ENTREE);
        assertEquals(1, liste.size());
        assertEquals(a.getId(), liste.getFirst().getId());
        assertTrue(dao.rechercher(p.getId(), null, fin.toLocalDate(), TypeMouvement.SORTIE).isEmpty());
        assertTrue(dao.rechercher(-1, null, null, null).isEmpty());
    }
}
