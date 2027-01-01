package com.registre.services;

import com.registre.BaseMySqlTest;
import com.registre.dao.impl.UtilisateurDAOImpl;
import com.registre.enums.Role;
import com.registre.exceptions.*;
import com.registre.models.*;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class AccesTest extends BaseMySqlTest {
    @Test
    void installationPuisAuthentification() {
        assertThrows(AutorisationException.class, this::gestionnaire);
        assertThrows(AutorisationException.class, produits::findAll);
        assertThrows(AuthentificationException.class, () -> auth.login("", ""));
        assertThrows(ValidationException.class, () -> comptes.initialiserAdmin("Test", ADMIN, " ".repeat(12)));
        Utilisateur premier = admin();
        assertTrue(auth.isAdmin());
        assertNull(premier.getMotDePasseHash());
        assertNull(premier.getSel());
        auth.logout();
        assertFalse(auth.isConnecte());
        assertThrows(ValidationException.class, () -> comptes.initialiserAdmin("Autre", GESTION, motDePasse));
        assertThrows(AuthentificationException.class, () -> auth.login(ADMIN, motDePasse + "x"));
        assertFalse(auth.isConnecte());
        assertEquals(premier.getId(), auth.login("  ADMIN@example.test  ", motDePasse).getId());
    }

    @Test
    void dernierAdminProtege() {
        Utilisateur u = admin();
        assertThrows(ValidationException.class, () -> comptes.desactiver(u.getId()));
        assertThrows(ValidationException.class, () -> comptes.supprimer(u.getId()));
        u.setRole(Role.GESTIONNAIRE);
        assertThrows(ValidationException.class, () -> comptes.modifier(u));
        assertTrue(auth.isAdmin());
        Utilisateur autre = gestionnaire();
        autre.setRole(Role.ADMIN);
        comptes.modifier(autre);
        comptes.desactiver(autre.getId());
        assertThrows(ValidationException.class, () -> comptes.supprimer(u.getId()));
        comptes.activer(autre.getId());
        comptes.modifier(u);
        assertThrows(AutorisationException.class, comptes::findAll);
        assertFalse(auth.isConnecte());
    }

    @Test
    void cycleDuCompte() {
        admin();
        Utilisateur u = gestionnaire();
        assertThrows(DuplicateException.class, this::gestionnaire);
        assertNotEquals(comptes.findByEmail(ADMIN).getSel(), comptes.findByEmail(GESTION).getSel());
        comptes.desactiver(u.getId());
        assertThrows(AuthentificationException.class, () -> auth.login(GESTION, motDePasse));
        auth.login(ADMIN, motDePasse);
        comptes.activer(u.getId());
        comptes.changerMotDePasse(u.getId(), motDePasse + "2");
        assertThrows(AuthentificationException.class, () -> auth.login(GESTION, motDePasse));
        auth.login(GESTION, motDePasse + "2");
        assertTrue(auth.isGestionnaire());
        auth.login(ADMIN, motDePasse);
        comptes.supprimer(u.getId());
        assertThrows(EntiteIntrouvableException.class, () -> comptes.findById(u.getId()));
    }

    @Test
    void droitsGestionnaireEtCrudFournisseur() throws SQLException {
        admin();
        Produit p = produit();
        Utilisateur u = gestionnaire();
        auth.login(GESTION, motDePasse);
        assertEquals(1, produits.findAll().size());
        assertEquals(p.getId(), produits.findByReference(p.getReference()).getId());
        assertThrows(AutorisationException.class, () -> produits.ajouter(p));
        assertThrows(AutorisationException.class, () -> produits.modifier(p));
        assertThrows(AutorisationException.class, () -> produits.supprimer(p.getId()));
        assertThrows(AutorisationException.class, categories::findAll);
        assertThrows(AutorisationException.class, () -> categories.modifier(p.getCategorie()));
        assertThrows(AutorisationException.class, comptes::findAll);
        assertThrows(AutorisationException.class, () -> comptes.activer(u.getId()));
        Fournisseur f = new Fournisseur("Magasin", "", "", "");
        fournisseurs.ajouter(f);
        f.setNom("Papier");
        fournisseurs.modifier(f);
        assertEquals("Papier", fournisseurs.findById(f.getId()).getNom());
        fournisseurs.supprimer(f.getId());
        assertEquals(1, fournisseurs.findAll().size());
        // Simuler la désactivation par un administrateur dans une autre session.
        u.setActif(false);
        new UtilisateurDAOImpl().modifier(u);
        assertThrows(AutorisationException.class, fournisseurs::findAll);
        assertFalse(auth.isConnecte());
    }
}
