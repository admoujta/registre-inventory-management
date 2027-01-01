package com.registre.services.impl;

import com.registre.services.CategorieService;
import com.registre.dao.CategorieDAO;
import com.registre.dao.impl.CategorieDAOImpl;
import com.registre.models.Categorie;
import com.registre.exceptions.*;

import java.sql.SQLException;
import java.util.List;
import com.registre.utils.SecurityUtils;

public class CategorieServiceImpl implements CategorieService {

    private final CategorieDAO categorieDAO =
            new CategorieDAOImpl();

    @Override
    public void ajouter(Categorie categorie) {

        SecurityUtils.requireAdmin();
        valider(categorie);
        verifierDoublon(categorie);

        try {
            categorieDAO.ajouter(categorie);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateException(
                        "Cette catégorie existe déjà"
                );
            }

            throw new RuntimeException(
                    "Erreur lors de l'ajout", e
            );
        }
    }

    @Override
    public Categorie findById(int id) {
        SecurityUtils.requireAdmin();

        try {
            Categorie categorie = categorieDAO.findById(id);

            if (categorie == null) {
                throw new EntiteIntrouvableException(
                        "Catégorie introuvable"
                );
            }

            return categorie;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public List<Categorie> findAll() {

        SecurityUtils.requireAdmin();
        try {
            return categorieDAO.findAll();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de récupération", e
            );
        }
    }

    @Override
    public void modifier(Categorie categorie) {

        SecurityUtils.requireAdmin();
        valider(categorie);
        findById(categorie.getId());
        verifierDoublon(categorie);

        try {
            categorieDAO.modifier(categorie);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateException(
                        "Cette catégorie existe déjà"
                );
            }

            throw new RuntimeException(
                    "Erreur de modification", e
            );
        }
    }

    @Override
    public void supprimer(int id) {

        SecurityUtils.requireAdmin();
        findById(id);

        try {
            categorieDAO.supprimer(id);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {
                throw new ValidationException(
                        "Cette catégorie contient des produits"
                );
            }

            throw new RuntimeException(
                    "Erreur de suppression", e
            );
        }
    }

    private void valider(Categorie categorie) {


        if (categorie == null) {
            throw new ValidationException(
                    "Catégorie obligatoire"
            );
        }

        if (categorie.getNom() == null ||
                categorie.getNom().isBlank()) {

            throw new ValidationException(
                    "Le nom est obligatoire"
            );
        }

        categorie.setNom(categorie.getNom().trim());

        if (categorie.getNom().length() > 100) {
            throw new ValidationException(
                    "Le nom est trop long"
            );
        }
    }

    private void verifierDoublon(Categorie categorie) {

        for (Categorie c : findAll()) {

            if (c.getNom().equalsIgnoreCase(
                    categorie.getNom()) &&
                    c.getId() != categorie.getId()) {

                throw new DuplicateException(
                        "Cette catégorie existe déjà"
                );
            }
        }
    }
}
