package com.registre.services.impl;

import com.registre.services.UtilisateurService;
import com.registre.dao.UtilisateurDAO;
import com.registre.dao.impl.UtilisateurDAOImpl;
import com.registre.models.Utilisateur;
import com.registre.exceptions.*;
import com.registre.utils.PasswordUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import com.registre.utils.SecurityUtils;

public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAOImpl();

    @Override
    public void ajouter(Utilisateur utilisateur, String password) {

        SecurityUtils.requireAdmin();
        valider(utilisateur);
        validerPassword(password);

        String salt = PasswordUtils.generateSalt();

        String hash = PasswordUtils.hashPassword(
                password, salt
        );

        utilisateur.setSel(salt);
        utilisateur.setMotDePasseHash(hash);
        utilisateur.setActif(true);

        try {
            utilisateurDAO.ajouter(utilisateur);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateException(
                        "Cet email est deja utilise"
                );
            }

            throw new RuntimeException(
                    "Erreur lors de l'ajout", e
            );
        }
    }

    @Override
    public Utilisateur findById(int id) {

        SecurityUtils.requireAdmin();
        try {
            Utilisateur utilisateur =
                    utilisateurDAO.findById(id);

            if (utilisateur == null) {
                throw new EntiteIntrouvableException(
                        "Utilisateur introuvable"
                );
            }

            return utilisateur;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public Utilisateur findByEmail(String email) {

        SecurityUtils.requireAdmin();
        try {
            Utilisateur utilisateur =
                    utilisateurDAO.findByEmail(email);

            if (utilisateur == null) {
                throw new EntiteIntrouvableException(
                        "Utilisateur introuvable"
                );
            }

            return utilisateur;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recherche", e
            );
        }
    }

    @Override
    public List<Utilisateur> findAll() {

        SecurityUtils.requireAdmin();
        try {
            return utilisateurDAO.findAll();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de recuperation", e
            );
        }
    }

    @Override
    public void modifier(Utilisateur utilisateur) {

        SecurityUtils.requireAdmin();
        valider(utilisateur);

        Utilisateur ancien = findById(utilisateur.getId());

        utilisateur.setSel(ancien.getSel());

        utilisateur.setMotDePasseHash(
                ancien.getMotDePasseHash()
        );

        utilisateur.setActif(ancien.isActif());

        enregistrerModification(utilisateur);
    }

    @Override
    public void supprimer(int id) {

        SecurityUtils.requireAdmin();
        findById(id);

        try {
            utilisateurDAO.supprimer(id);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {
                throw new ValidationException(
                        "Cet utilisateur possede un historique"
                );
            }

            throw new RuntimeException(
                    "Erreur de suppression", e
            );
        }
    }

    @Override
    public void activer(int id) {

        SecurityUtils.requireAdmin();
        Utilisateur utilisateur = findById(id);

        utilisateur.setActif(true);

        enregistrerModification(utilisateur);
    }

    @Override
    public void desactiver(int id) {
        SecurityUtils.requireAdmin();

        Utilisateur utilisateur = findById(id);

        utilisateur.setActif(false);

        enregistrerModification(utilisateur);
    }

    @Override
    public void changerMotDePasse(int id, String password) {

        SecurityUtils.requireAdmin();
        validerPassword(password);

        Utilisateur utilisateur = findById(id);

        String salt = PasswordUtils.generateSalt();

        String hash = PasswordUtils.hashPassword(
                password, salt
        );

        utilisateur.setSel(salt);
        utilisateur.setMotDePasseHash(hash);

        enregistrerModification(utilisateur);
    }

    private void enregistrerModification(
            Utilisateur utilisateur) {

        try {
            utilisateurDAO.modifier(utilisateur);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateException(
                        "Cet email est deja utilise"
                );
            }

            throw new RuntimeException(
                    "Erreur de modification", e
            );
        }
    }

    private void valider(Utilisateur utilisateur) {

        if (utilisateur == null) {
            throw new ValidationException(
                    "Utilisateur obligatoire"
            );
        }

        if (utilisateur.getNom() == null ||
                utilisateur.getNom().isBlank()) {

            throw new ValidationException(
                    "Le nom est obligatoire"
            );
        }

        utilisateur.setNom(utilisateur.getNom().trim());

        if (utilisateur.getNom().length() > 100) {
            throw new ValidationException(
                    "Nom trop long"
            );
        }

        String email = utilisateur.getEmail();

        if (email == null || email.isBlank()) {
            throw new ValidationException(
                    "Email obligatoire"
            );
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 150 ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ValidationException(
                    "Email invalide"
            );
        }

        utilisateur.setEmail(email);

        if (utilisateur.getRole() == null) {
            throw new ValidationException(
                    "Role obligatoire"
            );
        }
    }

    private void validerPassword(String password) {

        if (password == null || password.length() < 12) {

            throw new ValidationException(
                    "Le mot de passe doit contenir au moins 12 caracteres"
            );
        }
    }
}