package com.registre;

import com.registre.enums.Role;
import com.registre.models.*;
import com.registre.services.impl.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.UUID;

@ExtendWith(MySqlIsole.class)
public abstract class BaseMySqlTest {
    protected final AuthServiceImpl auth = new AuthServiceImpl();
    protected final UtilisateurServiceImpl comptes = new UtilisateurServiceImpl();
    protected final ProduitServiceImpl produits = new ProduitServiceImpl();
    protected final CategorieServiceImpl categories = new CategorieServiceImpl();
    protected final FournisseurServiceImpl fournisseurs = new FournisseurServiceImpl();
    protected final MouvementStockServiceImpl mouvements = new MouvementStockServiceImpl();
    protected final String motDePasse = UUID.randomUUID().toString();
    protected static final String ADMIN = "admin@example.test";
    protected static final String GESTION = "gestion@example.test";

    @AfterEach
    final void deconnecter() {
        auth.logout();
    }

    protected Utilisateur admin() {
        comptes.initialiserAdmin("Admin test", ADMIN, motDePasse);
        return auth.login(ADMIN, motDePasse);
    }

    protected Utilisateur gestionnaire() {
        Utilisateur u = new Utilisateur();
        u.setNom("Gestion test");
        u.setRole(Role.GESTIONNAIRE);
        u.setEmail(GESTION);
        comptes.ajouter(u, motDePasse);
        return u;
    }

    protected Produit produit() {
        Categorie categorie = new Categorie("Papeterie", "Bureau");
        Fournisseur fournisseur = new Fournisseur("Atlas", "0600000000", "", "");
        categories.ajouter(categorie);
        fournisseurs.ajouter(fournisseur);
        Produit p = new Produit("ST-01", "Stylo", new BigDecimal("12.50"), 3, categorie, fournisseur);
        produits.ajouter(p);
        return p;
    }
}
