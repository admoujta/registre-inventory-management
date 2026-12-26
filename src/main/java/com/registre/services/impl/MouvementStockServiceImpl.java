package com.registre.services.impl;

import com.registre.services.MouvementStockService;
import com.registre.services.ProduitService;
import com.registre.services.UtilisateurService;
import com.registre.dao.MouvementStockDAO;
import com.registre.dao.impl.MouvementStockDAOImpl;
import com.registre.models.MouvementStock;
import com.registre.models.Produit;
import com.registre.models.Utilisateur;
import com.registre.enums.TypeMouvement;
import com.registre.exceptions.*;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import com.registre.utils.SecurityUtils;
import com.registre.utils.SessionManager;

public class MouvementStockServiceImpl
        implements MouvementStockService {

    private final MouvementStockDAO mouvementDAO =
            new MouvementStockDAOImpl();

    private final ProduitService produitService =
            new ProduitServiceImpl();

    private final UtilisateurService utilisateurService =
            new UtilisateurServiceImpl();

    @Override
    public void ajouter(MouvementStock mouvement) {

        SecurityUtils.requireLogin();

        if (mouvement != null) {
            mouvement.setUtilisateur(
                    SessionManager.getUtilisateurConnecte()
            );
        }
        valider(mouvement);

        Produit produit = produitService.findById(
                mouvement.getProduit().getId()
        );

        Utilisateur utilisateur = utilisateurService.findById(
                mouvement.getUtilisateur().getId()
        );

        if (!utilisateur.isActif()) {
            throw new ValidationException(
                    "Ce compte est desactive"
            );
        }

        if (mouvement.getType() == TypeMouvement.SORTIE &&
                mouvement.getQuantite() > produit.getQuantite()) {

            throw new StockInsuffisantException(
                    "Stock disponible : " + produit.getQuantite()
            );
        }

        mouvement.setProduit(produit);
        mouvement.setUtilisateur(utilisateur);
        mouvement.setDate(LocalDateTime.now());

        try {
            mouvementDAO.ajouter(mouvement);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Erreur lors du mouvement de stock", e
            );
        }
    }

    @Override
    public MouvementStock findById(int id) {

        SecurityUtils.requireLogin();
        try {
            MouvementStock mouvement =
                    mouvementDAO.findById(id);

            if (mouvement == null) {
                throw new EntiteIntrouvableException(
                        "Mouvement introuvable"
                );
            }

            return mouvement;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public List<MouvementStock> findAll() {

        SecurityUtils.requireLogin();
        try {
            return mouvementDAO.findAll();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recuperation", e
            );
        }
    }

    @Override
    public List<MouvementStock> findByProduit(int produitId) {

        SecurityUtils.requireLogin();
        produitService.findById(produitId);

        try {
            return mouvementDAO.findByProduit(produitId);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche par produit", e
            );
        }
    }

    @Override
    public List<MouvementStock> findByUtilisateur(int utilisateurId) {

        SecurityUtils.requireLogin();
        utilisateurService.findById(utilisateurId);

        try {
            return mouvementDAO.findByUtilisateur(utilisateurId);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche par utilisateur", e
            );
        }
    }

    @Override
    public List<MouvementStock> findByType(TypeMouvement type) {

        SecurityUtils.requireLogin();
        if (type == null) {
            throw new ValidationException(
                    "Type de mouvement obligatoire"
            );
        }

        try {
            return mouvementDAO.findByType(type);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche par type", e
            );
        }
    }

    private void valider(MouvementStock mouvement) {

        if (mouvement == null) {
            throw new ValidationException(
                    "Mouvement obligatoire"
            );
        }

        if (mouvement.getType() == null) {
            throw new ValidationException(
                    "Type de mouvement obligatoire"
            );
        }

        if (mouvement.getQuantite() <= 0) {
            throw new ValidationException(
                    "La quantite doit etre positive"
            );
        }

        if (mouvement.getProduit() == null) {
            throw new ValidationException(
                    "Produit obligatoire"
            );
        }

        if (mouvement.getUtilisateur() == null) {
            throw new ValidationException(
                    "Utilisateur obligatoire"
            );
        }
    }
}