package com.registre.dao;

import com.registre.BaseMySqlTest;
import com.registre.dao.impl.CategorieDAOImpl;
import com.registre.models.Categorie;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class CategorieDAOTest extends BaseMySqlTest {

    @Test
    void cycleCategorie() throws SQLException {

        CategorieDAO dao = new CategorieDAOImpl();

        // CREATE
        Categorie categorie = new Categorie(
                "Informatique-Test",
                "Materiel informatique"
        );

        dao.ajouter(categorie);
        assertTrue(categorie.getId() > 0);

        // READ
        Categorie resultat = dao.findById(categorie.getId());
        assertEquals(categorie.getNom(), resultat.getNom());

        // UPDATE
        categorie.setDescription("Ordinateurs et accessoires");
        dao.modifier(categorie);
        assertEquals(categorie.getDescription(), dao.findById(categorie.getId()).getDescription());

        // READ ALL
        assertEquals(1, dao.findAll().size());

        // DELETE
        dao.supprimer(categorie.getId());
        assertNull(dao.findById(categorie.getId()));
    }
}
