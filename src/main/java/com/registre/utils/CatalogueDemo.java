package com.registre.utils;

import com.registre.models.Categorie;
import com.registre.models.Fournisseur;
import com.registre.models.Produit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Les objets sont liés avant insertion, sans supposer de valeurs pour les clés MySQL.
final class CatalogueDemo {
    record Article(Produit produit, int stockCible) {}

    final List<Categorie> categories = new ArrayList<>();
    final List<Fournisseur> fournisseurs = new ArrayList<>();
    final List<Article> articles = new ArrayList<>();

    private Categorie categorie(String nom, String description) {
        Categorie c = new Categorie(nom, description);
        categories.add(c);
        return c;
    }

    private Fournisseur fournisseur(String nom, String telephone, String contact, String adresse) {
        Fournisseur f = new Fournisseur(nom, telephone, contact + "@example.test", adresse);
        fournisseurs.add(f);
        return f;
    }

    // Le stock cible sert à calculer les mouvements. Le constructeur du produit démarre à zéro.
    private void article(Categorie categorie, Fournisseur fournisseur, String reference,
                         String nom, String prix, int seuil, int stockCible) {
        Produit p = new Produit(reference, nom, new BigDecimal(prix), seuil, categorie, fournisseur);
        articles.add(new Article(p, stockCible));
    }

    CatalogueDemo() {
        Fournisseur atlas = fournisseur("Atlas Micro Services", "05 22 00 01 01", "atlas", "14 rue des Orangers, Casablanca");
        Fournisseur rif = fournisseur("Rif Connectique", "05 39 00 01 02", "rif", "8 avenue du Détroit, Tanger");
        Fournisseur argan = fournisseur("Argan Bureautique", "05 28 00 01 03", "argan", "21 rue des Palmiers, Agadir");
        Fournisseur zellige = fournisseur("Zellige Mobilier Pro", "05 35 00 01 04", "zellige", "Lot 17, zone artisanale, Fès");
        Fournisseur oasis = fournisseur("Oasis Papier Distribution", "05 24 00 01 05", "oasis", "6 avenue des Remparts, Marrakech");
        Fournisseur medina = fournisseur("Médina Impression", "05 37 00 01 06", "medina", "11 rue des Jardins, Rabat");
        Fournisseur cedre = fournisseur("Cèdre Stockage Numérique", "05 35 00 01 07", "cedre", "32 boulevard des Cèdres, Meknès");
        Fournisseur nord = fournisseur("Énergie du Nord Pro", "05 39 00 01 08", "nord", "Lot 5, parc industriel, Tétouan");
        Fournisseur ocean = fournisseur("Océan Multimédia", "05 37 00 01 09", "ocean", "9 rue du Port, Kénitra");
        Fournisseur oriental = fournisseur("Oriental Accessoires", "05 36 00 01 10", "oriental", "18 avenue des Oliviers, Oujda");

        Categorie info = categorie("Informatique", "Ordinateurs, écrans et postes de travail");
        article(info, atlas, "INF-001", "PC portable 15,6 pouces i5 16 Go", "6490.00", 3, 7);
        article(info, atlas, "INF-002", "PC de bureau Ryzen 5 512 Go", "4790.00", 2, 5);
        article(info, atlas, "INF-003", "Mini PC 16 Go SSD 256 Go", "3250.00", 2, 1);
        article(info, ocean, "INF-004", "Moniteur IPS 24 pouces Full HD", "1390.00", 4, 11);
        article(info, ocean, "INF-005", "Moniteur 27 pouces QHD", "2599.00", 2, 6);
        article(info, atlas, "INF-006", "Station d’accueil USB-C double écran", "890.00", 3, 8);

        Categorie periph = categorie("Périphériques", "Saisie, audio et visioconférence");
        article(periph, oriental, "PER-001", "Clavier USB AZERTY", "119.00", 8, 27);
        article(periph, oriental, "PER-002", "Souris optique sans fil", "89.90", 10, 0);
        article(periph, ocean, "PER-003", "Casque USB avec microphone", "249.00", 5, 18);
        article(periph, ocean, "PER-004", "Webcam Full HD avec cache", "349.00", 4, 12);
        article(periph, oriental, "PER-005", "Tapis de souris ergonomique", "49.50", 8, 26);
        article(periph, oriental, "PER-006", "Pavé numérique USB", "99.00", 3, 11);

        Categorie reseau = categorie("Réseau", "Routage, commutation et câblage");
        article(reseau, rif, "RES-001", "Routeur Wi-Fi 6 AX1800", "699.00", 4, 9);
        article(reseau, rif, "RES-002", "Switch Gigabit 8 ports", "299.00", 5, 3);
        article(reseau, rif, "RES-003", "Cordon RJ45 Cat 6 de 2 m", "29.50", 15, 62);
        article(reseau, rif, "RES-004", "Point d’accès Wi-Fi double bande", "850.00", 3, 8);
        article(reseau, oriental, "RES-005", "Adaptateur USB-C vers Ethernet", "159.00", 5, 23);
        article(reseau, rif, "RES-006", "Bobine câble réseau Cat 6 de 305 m", "1290.00", 2, 4);

        Categorie stockage = categorie("Stockage", "Sauvegarde et supports amovibles");
        article(stockage, cedre, "STO-001", "SSD NVMe 1 To", "749.00", 4, 10);
        article(stockage, cedre, "STO-002", "SSD SATA 480 Go", "399.00", 5, 13);
        article(stockage, cedre, "STO-003", "Clé USB 3.0 64 Go", "69.00", 10, 10);
        article(stockage, cedre, "STO-004", "Disque externe 2 To", "849.00", 3, 7);
        article(stockage, cedre, "STO-005", "Carte microSD 128 Go", "139.00", 5, 21);
        article(stockage, oriental, "STO-006", "Boîtier USB pour disque 2,5 pouces", "129.00", 4, 14);

        Categorie impression = categorie("Impression", "Imprimantes, toners et encres");
        article(impression, medina, "IMP-001", "Imprimante laser monochrome", "1790.00", 2, 5);
        article(impression, argan, "IMP-002", "Multifonction couleur Wi-Fi", "2290.00", 2, 4);
        article(impression, medina, "IMP-003", "Toner noir 1 600 pages", "459.00", 5, 0);
        article(impression, medina, "IMP-004", "Flacon encre cyan 70 ml", "95.00", 6, 24);
        article(impression, medina, "IMP-005", "Flacon encre magenta 70 ml", "95.00", 6, 19);
        article(impression, medina, "IMP-006", "Flacon encre jaune 70 ml", "95.00", 6, 22);

        Categorie papier = categorie("Papeterie", "Papier, écriture et classement");
        article(papier, oasis, "PAP-001", "Ramette A4 80 g 500 feuilles", "54.90", 20, 12);
        article(papier, oasis, "PAP-002", "Ramette A3 80 g 500 feuilles", "109.00", 5, 18);
        article(papier, oasis, "PAP-003", "Boîte de 50 stylos bleus", "79.50", 5, 14);
        article(papier, argan, "PAP-004", "Classeur à levier A4", "34.00", 8, 37);
        article(papier, argan, "PAP-005", "Lot de 100 pochettes perforées", "45.00", 6, 20);
        article(papier, oasis, "PAP-006", "Bloc-notes A5 100 pages", "18.50", 12, 48);
        article(papier, argan, "PAP-007", "Lot de 4 marqueurs effaçables", "32.00", 8, 32);

        Categorie mobilier = categorie("Mobilier", "Aménagement de bureau");
        article(mobilier, zellige, "MOB-001", "Fauteuil de bureau réglable", "1190.00", 3, 7);
        article(mobilier, zellige, "MOB-002", "Bureau droit 140 × 70 cm", "1490.00", 2, 5);
        article(mobilier, zellige, "MOB-003", "Caisson mobile 3 tiroirs", "690.00", 2, 6);
        article(mobilier, zellige, "MOB-004", "Armoire métallique à clés", "1890.00", 2, 0);
        article(mobilier, argan, "MOB-005", "Tableau blanc 120 × 90 cm", "549.00", 3, 9);
        article(mobilier, zellige, "MOB-006", "Chaise visiteur empilable", "349.00", 5, 18);

        Categorie energie = categorie("Alimentation électrique", "Chargeurs, protections et alimentation de secours");
        article(energie, nord, "ENE-001", "Onduleur 1 000 VA", "1199.00", 3, 2);
        article(energie, nord, "ENE-002", "Multiprise parafoudre 6 prises", "179.00", 6, 21);
        article(energie, nord, "ENE-003", "Rallonge électrique 5 m", "99.00", 5, 17);
        article(energie, oriental, "ENE-004", "Chargeur USB-C 65 W", "329.00", 4, 15);
        article(energie, nord, "ENE-005", "Batterie de secours 20 000 mAh", "389.00", 4, 13);
        article(energie, nord, "ENE-006", "Lot de 4 piles AA rechargeables", "129.50", 6, 24);
        article(energie, nord, "ENE-007", "Cordon secteur IEC C13 1,8 m", "39.00", 8, 29);
    }
}
