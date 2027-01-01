package com.registre.services.impl;

import com.registre.services.FournisseurService;
import com.registre.dao.FournisseurDAO;
import com.registre.dao.impl.FournisseurDAOImpl;
import com.registre.models.Fournisseur;
import com.registre.exceptions.*;

import java.sql.SQLException;
import java.util.List;
import com.registre.utils.SecurityUtils;

public class FournisseurServiceImpl implements FournisseurService {

    private final FournisseurDAO fournisseurDAO =
            new FournisseurDAOImpl();

    @Override
    public void ajouter(Fournisseur fournisseur) {

        SecurityUtils.requireLogin();
        valider(fournisseur);

        try {
            fournisseurDAO.ajouter(fournisseur);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'ajout du fournisseur", e
            );
        }
    }

    @Override
    public Fournisseur findById(int id) {

        SecurityUtils.requireLogin();
        try {
            Fournisseur fournisseur =
                    fournisseurDAO.findById(id);

            if (fournisseur == null) {
                throw new EntiteIntrouvableException(
                        "Fournisseur introuvable"
                );
            }

            return fournisseur;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public List<Fournisseur> findAll() {

        SecurityUtils.requireLogin();
        try {
            return fournisseurDAO.findAll();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de récupération", e
            );
        }
    }

    @Override
    public void modifier(Fournisseur fournisseur) {

        SecurityUtils.requireLogin();
        valider(fournisseur);

        findById(fournisseur.getId());

        try {
            fournisseurDAO.modifier(fournisseur);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de modification", e
            );
        }
    }

    @Override
    public void supprimer(int id) {

        SecurityUtils.requireLogin();
        findById(id);

        try {
            fournisseurDAO.supprimer(id);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {
                throw new ValidationException(
                        "Ce fournisseur est associé à des produits"
                );
            }

            throw new RuntimeException(
                    "Erreur de suppression", e
            );
        }
    }

    private void valider(Fournisseur fournisseur) {

        if (fournisseur == null) {
            throw new ValidationException(
                    "Fournisseur obligatoire"
            );
        }

        if (fournisseur.getNom() == null ||
                fournisseur.getNom().isBlank()) {

            throw new ValidationException(
                    "Le nom est obligatoire"
            );
        }

        fournisseur.setNom(fournisseur.getNom().trim());

        if (fournisseur.getNom().length() > 100) {
            throw new ValidationException(
                    "Le nom est trop long"
            );
        }

        String email = fournisseur.getEmail();

        if (email != null && !email.isBlank()) {

            if (email.length() > 150 ||
                    !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                throw new ValidationException(
                        "Adresse e-mail invalide"
                );
            }
        }

        String telephone = fournisseur.getTelephone();

        if (telephone != null && !telephone.isBlank()) {

            if (telephone.length() > 20 ||
                    !telephone.matches("\\+?[0-9\\s().-]+") ||
                    !telephone.matches(".*[0-9].*")) {

                throw new ValidationException(
                        "Numéro de téléphone invalide"
                );
            }
        }

        String adresse = fournisseur.getAdresse();

        if (adresse != null && adresse.length() > 255) {
            throw new ValidationException(
                    "Adresse trop longue"
            );
        }
    }
}
