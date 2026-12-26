package com.registre.dao;

import com.registre.models.Produit;
import java.util.List;
import java.sql.SQLException;

public interface ProduitDAO {

    void ajouter(Produit produit) throws SQLException;

    Produit findById(int id) throws SQLException;

    Produit findByReference(String reference) throws SQLException;

    List<Produit> findAll() throws SQLException;

    List<Produit> findByCategorie(int categorieId) throws SQLException;

    List<Produit> findByFournisseur(int fournisseurId) throws SQLException;

    List<Produit> findStockFaible() throws SQLException;

    void modifier(Produit produit) throws SQLException;

    void supprimer(int id) throws SQLException;
}