package com.registre.services;

import com.registre.models.MouvementStock;
import com.registre.enums.TypeMouvement;

import java.util.List;

public interface MouvementStockService {

    void ajouter(MouvementStock mouvement);

    MouvementStock findById(int id);

    List<MouvementStock> findAll();

    List<MouvementStock> findByProduit(int produitId);

    List<MouvementStock> findByUtilisateur(int utilisateurId);

    List<MouvementStock> findByType(TypeMouvement type);
}