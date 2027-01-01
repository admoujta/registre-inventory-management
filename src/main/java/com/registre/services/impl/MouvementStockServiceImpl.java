package com.registre.services.impl;

import com.registre.services.MouvementStockService;
import com.registre.services.ProduitService;
import com.registre.dao.MouvementStockDAO;
import com.registre.dao.impl.MouvementStockDAOImpl;
import com.registre.models.MouvementStock;
import com.registre.models.Produit;
import com.registre.enums.TypeMouvement;
import com.registre.exceptions.*;

import java.sql.SQLException;
import java.time.LocalDate;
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

        if (mouvement.getType() == TypeMouvement.SORTIE &&
                mouvement.getQuantite() > produit.getQuantite()) {

            throw new StockInsuffisantException(
                    "Stock disponible : " + produit.getQuantite()
            );
        }

        if (mouvement.getType() == TypeMouvement.ENTREE &&
                mouvement.getQuantite() > Integer.MAX_VALUE - produit.getQuantite()) {
            throw new ValidationException("La quantité dépasse la capacité du stock.");
        }

        mouvement.setProduit(produit);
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
                    "Erreur de récupération", e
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
        if (utilisateurId <= 0) throw new ValidationException("Utilisateur invalide");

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

    @Override
    public List<MouvementStock> rechercher(Integer produitId, LocalDate debut, LocalDate fin, TypeMouvement type) {
        SecurityUtils.requireLogin();
        if (debut != null && fin != null && fin.isBefore(debut)) {
            throw new ValidationException("La date de fin doit suivre la date de début.");
        }
        try {
            return mouvementDAO.rechercher(produitId, debut, fin, type);
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de charger l’historique.", e);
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
                    "La quantité doit être positive"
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
