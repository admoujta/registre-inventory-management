package com.registre.services;

import com.registre.models.Produit;
import java.util.List;

public interface ProduitService {

    void ajouter(Produit produit);

    Produit findById(int id);

    Produit findByReference(String reference);

    List<Produit> findAll();

    List<Produit> findByCategorie(int categorieId);

    List<Produit> findByFournisseur(int fournisseurId);

    List<Produit> findStockFaible();

    void modifier(Produit produit);

    void supprimer(int id);
}