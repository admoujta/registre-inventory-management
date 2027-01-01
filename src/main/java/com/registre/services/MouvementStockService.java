package com.registre.services;

import com.registre.models.MouvementStock;
import com.registre.enums.TypeMouvement;

import java.util.List;
import java.time.LocalDate;

public interface MouvementStockService {

    void ajouter(MouvementStock mouvement);

    MouvementStock findById(int id);

    List<MouvementStock> rechercher(Integer produitId, LocalDate debut, LocalDate fin, TypeMouvement type);

    List<MouvementStock> findAll();

    List<MouvementStock> findByProduit(int produitId);

    List<MouvementStock> findByUtilisateur(int utilisateurId);

    List<MouvementStock> findByType(TypeMouvement type);
}