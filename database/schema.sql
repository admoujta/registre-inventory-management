CREATE DATABASE IF NOT EXISTS registre_db;

USE registre_db;

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fournisseurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    telephone VARCHAR(20),
    email VARCHAR(150),
    adresse VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    sel VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'GESTIONNAIRE') NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prix DECIMAL(10,2) NOT NULL CHECK (prix > 0),
    quantite INT NOT NULL DEFAULT 0 CHECK (quantite >= 0),
    seuil_alerte INT NOT NULL DEFAULT 0 CHECK (seuil_alerte >= 0),

    categorie_id INT NOT NULL,
    fournisseur_id INT NOT NULL,

    FOREIGN KEY (categorie_id) REFERENCES categories(id),
    FOREIGN KEY (fournisseur_id) REFERENCES fournisseurs(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mouvements_stock (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type ENUM('ENTREE', 'SORTIE') NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    produit_id INT NOT NULL,
    utilisateur_id INT NOT NULL,

    FOREIGN KEY (produit_id) REFERENCES produits(id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
) ENGINE=InnoDB;
