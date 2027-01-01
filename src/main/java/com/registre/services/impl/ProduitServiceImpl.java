package com.registre.services.impl;

import com.registre.services.ProduitService;
import com.registre.services.CategorieService;
import com.registre.services.FournisseurService;
import com.registre.dao.ProduitDAO;
import com.registre.dao.impl.ProduitDAOImpl;
import com.registre.models.Produit;
import com.registre.exceptions.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import com.registre.utils.SecurityUtils;

public class ProduitServiceImpl implements ProduitService {

    private final ProduitDAO produitDAO =
            new ProduitDAOImpl();

    private final CategorieService categorieService =
            new CategorieServiceImpl();

    private final FournisseurService fournisseurService =
            new FournisseurServiceImpl();

    @Override
    public void ajouter(Produit produit) {

        SecurityUtils.requireAdmin();
        valider(produit);

        produit.setQuantite(0);

        try {
            produitDAO.ajouter(produit);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateException(
                        "Cette référence existe déjà"
                );
            }

            throw new RuntimeException(
                    "Erreur lors de l'ajout du produit", e
            );
        }
    }

    @Override
    public Produit findById(int id) {

        SecurityUtils.requireLogin();
        try {
            Produit produit = produitDAO.findById(id);

            if (produit == null) {
                throw new EntiteIntrouvableException(
                        "Produit introuvable"
                );
            }

            return produit;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public Produit findByReference(String reference) {

        SecurityUtils.requireLogin();
        try {
            Produit produit =
                    produitDAO.findByReference(reference);

            if (produit == null) {
                throw new EntiteIntrouvableException(
                        "Référence introuvable"
                );
            }

            return produit;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public List<Produit> findAll() {

        SecurityUtils.requireLogin();
        try {
            return produitDAO.findAll();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de récupération", e
            );
        }
    }

    @Override
    public List<Produit> findByCategorie(int categorieId) {

        SecurityUtils.requireLogin();
        if (categorieId <= 0) throw new ValidationException("Catégorie invalide");

        try {
            return produitDAO.findByCategorie(categorieId);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche par catégorie", e
            );
        }
    }

    @Override
    public List<Produit> findByFournisseur(int fournisseurId) {

        SecurityUtils.requireLogin();
        fournisseurService.findById(fournisseurId);

        try {
            return produitDAO.findByFournisseur(fournisseurId);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche par fournisseur", e
            );
        }
    }

    @Override
    public List<Produit> findStockFaible() {

        SecurityUtils.requireLogin();
        try {
            return produitDAO.findStockFaible();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de récupération des alertes", e
            );
        }
    }

    @Override
    public void modifier(Produit produit) {

        SecurityUtils.requireAdmin();
        valider(produit);

        Produit ancien = findById(produit.getId());

        produit.setQuantite(ancien.getQuantite());

        try {
            produitDAO.modifier(produit);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateException(
                        "Cette référence existe déjà"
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
            produitDAO.supprimer(id);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {
                throw new ValidationException(
                        "Ce produit possède un historique de stock"
                );
            }

            throw new RuntimeException(
                    "Erreur de suppression", e
            );
        }
    }

    private void valider(Produit produit) {

        if (produit == null) {
            throw new ValidationException(
                    "Produit obligatoire"
            );
        }

        if (produit.getReference() == null ||
                produit.getReference().isBlank()) {

            throw new ValidationException(
                    "Référence obligatoire"
            );
        }

        produit.setReference(
                produit.getReference().trim()
        );

        if (produit.getReference().length() > 50) {
            throw new ValidationException(
                    "Référence trop longue"
            );
        }

        if (produit.getNom() == null ||
                produit.getNom().isBlank()) {

            throw new ValidationException(
                    "Nom obligatoire"
            );
        }

        produit.setNom(produit.getNom().trim());

        if (produit.getNom().length() > 100) {
            throw new ValidationException(
                    "Nom trop long"
            );
        }

        if (produit.getPrix() == null ||
                produit.getPrix().compareTo(BigDecimal.ZERO) <= 0) {

            throw new ValidationException(
                    "Le prix doit être positif"
            );
        }

        if (produit.getPrix().stripTrailingZeros().scale() > 2 ||
                produit.getPrix().compareTo(
                        new BigDecimal("99999999.99")) > 0) {

            throw new ValidationException(
                    "Prix invalide"
            );
        }

        if (produit.getSeuilAlerte() < 0) {
            throw new ValidationException(
                    "Seuil d'alerte invalide"
            );
        }

        if (produit.getCategorie() == null) {
            throw new ValidationException(
                    "Catégorie obligatoire"
            );
        }

        if (produit.getFournisseur() == null) {
            throw new ValidationException(
                    "Fournisseur obligatoire"
            );
        }

        produit.setCategorie(
                categorieService.findById(
                        produit.getCategorie().getId()
                )
        );

        produit.setFournisseur(
                fournisseurService.findById(
                        produit.getFournisseur().getId()
                )
        );
    }
}
