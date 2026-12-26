package com.registre.dao;

import com.registre.models.MouvementStock;
import com.registre.enums.TypeMouvement;

import java.util.List;
import java.sql.SQLException;

public interface MouvementStockDAO {

    void ajouter(MouvementStock mouvement) throws SQLException;

    MouvementStock findById(int id) throws SQLException;

    List<MouvementStock> findAll() throws SQLException;

    List<MouvementStock> findByProduit(int produitId) throws SQLException;

    List<MouvementStock> findByUtilisateur(int utilisateurId) throws SQLException;

    List<MouvementStock> findByType(TypeMouvement type) throws SQLException;
}