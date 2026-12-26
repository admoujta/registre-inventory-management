package com.registre.utils;

import com.registre.dao.CategorieDAO;
import com.registre.dao.impl.CategorieDAOImpl;
import com.registre.models.Categorie;

public class TestCategorieDAO {

    public static void main(String[] args) throws Exception {

        CategorieDAO dao = new CategorieDAOImpl();

        // CREATE
        Categorie categorie = new Categorie(
                "Informatique-Test",
                "Materiel informatique"
        );

        dao.ajouter(categorie);
        System.out.println("Categorie ajoutee : " + categorie.getId());

        // READ
        Categorie resultat = dao.findById(categorie.getId());
        System.out.println("Categorie trouvee : " + resultat.getNom());

        // UPDATE
        categorie.setDescription("Ordinateurs et accessoires");
        dao.modifier(categorie);
        System.out.println("Categorie modifiee");

        // READ ALL
        for (Categorie c : dao.findAll()) {
            System.out.println(
                    c.getId() + " | " +
                            c.getNom() + " | " +
                            c.getDescription()
            );
        }

        // DELETE
        dao.supprimer(categorie.getId());
        System.out.println("Categorie supprimee");
    }
}