package com.registre.models;

import java.math.BigDecimal;

public class Produit {

    private int id;
    private String reference;
    private String nom;
    private BigDecimal prix;
    private int quantite;
    private int seuilAlerte;
    private Categorie categorie;
    private Fournisseur fournisseur;

    public Produit() {
    }

    public Produit(String reference, String nom,
                   BigDecimal prix, int seuilAlerte,
                   Categorie categorie, Fournisseur fournisseur) {

        this.reference = reference;
        this.nom = nom;
        this.prix = prix;
        this.quantite = 0;
        this.seuilAlerte = seuilAlerte;
        this.categorie = categorie;
        this.fournisseur = fournisseur;
    }

    public Produit(int id, String reference, String nom,
                   BigDecimal prix, int quantite, int seuilAlerte,
                   Categorie categorie, Fournisseur fournisseur) {

        this.id = id;
        this.reference = reference;
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
        this.seuilAlerte = seuilAlerte;
        this.categorie = categorie;
        this.fournisseur = fournisseur;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

}