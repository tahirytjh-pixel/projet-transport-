-- =========================================================
-- PROJET 7 : GESTION DE TRANSPORT DE MARCHANDISES
-- Script de création de la base de données (MySQL 8+)
-- =========================================================

CREATE DATABASE IF NOT EXISTS transport_marchandises
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE transport_marchandises;

-- ---------------------------------------------------------
-- Table : Client
-- ---------------------------------------------------------
CREATE TABLE Client (
    id_client        INT AUTO_INCREMENT PRIMARY KEY,
    numero_client    VARCHAR(20)  NOT NULL UNIQUE,
    nom_client       VARCHAR(150) NOT NULL,
    adresse          VARCHAR(255),
    email            VARCHAR(150),
    telephone        VARCHAR(30),
    -- Règle de gestion : un client avec impayé > 30 jours est bloqué pour nouvelles commandes.
    -- Ce blocage est calculé dynamiquement (vue/traitement applicatif), pas stocké ici,
    -- mais on garde un flag optionnel si tu préfères le matérialiser :
    bloque           BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : Chauffeur
-- ---------------------------------------------------------
CREATE TABLE Chauffeur (
    id_chauffeur         INT AUTO_INCREMENT PRIMARY KEY,
    nom_chauffeur        VARCHAR(100) NOT NULL,
    prenom_chauffeur     VARCHAR(100) NOT NULL,
    telephone_chauffeur  VARCHAR(30),
    permis_numero        VARCHAR(50) NOT NULL,
    date_embauche        DATE NOT NULL,
    status               ENUM('Disponible', 'En Mission', 'Absent') NOT NULL DEFAULT 'Disponible'
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : Camion
-- ---------------------------------------------------------
CREATE TABLE Camion (
    id_camion       INT AUTO_INCREMENT PRIMARY KEY,
    numero_camion   VARCHAR(20)  NOT NULL UNIQUE,
    immatriculation VARCHAR(20)  NOT NULL UNIQUE,
    type_camion     VARCHAR(50)  NOT NULL,
    capacite_tonnes DECIMAL(8,2) NOT NULL CHECK (capacite_tonnes > 0),
    volume_m3       DECIMAL(8,2) NOT NULL CHECK (volume_m3 > 0),
    statut_camion   ENUM('disponible', 'en mission', 'en reparation') NOT NULL DEFAULT 'disponible'
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : Marchandise
-- ---------------------------------------------------------
CREATE TABLE Marchandise (
    id_marchandise          INT AUTO_INCREMENT PRIMARY KEY,
    numero_marchandise      VARCHAR(20) NOT NULL UNIQUE,
    designation             VARCHAR(200) NOT NULL,
    poids_kg                DECIMAL(10,2) NOT NULL CHECK (poids_kg > 0),
    volume_m3               DECIMAL(10,2) NOT NULL CHECK (volume_m3 > 0),
    type_marchandise        ENUM('alimentaire', 'fragile', 'standard', 'dangereuse') NOT NULL,
    instructions_particulieres TEXT
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : CommandeTransport
-- ---------------------------------------------------------
CREATE TABLE CommandeTransport (
    id_commande                        INT AUTO_INCREMENT PRIMARY KEY,
    numero_commande                    VARCHAR(20) NOT NULL UNIQUE,
    id_client                          INT NOT NULL,
    id_marchandise                     INT NOT NULL,
    lieu_depart                        VARCHAR(255) NOT NULL,
    lieu_destination                   VARCHAR(255) NOT NULL,
    date_commande                      DATE NOT NULL,
    date_livraison_souhaitee_par_client DATE,
    prix_transport                     DECIMAL(10,2) NOT NULL CHECK (prix_transport >= 0),
    statut_commande                    ENUM('En attente', 'Confirmee', 'En cours', 'Livree', 'Annulee')
                                        NOT NULL DEFAULT 'En attente',
    commentaire                        TEXT,

    CONSTRAINT fk_commande_client
        FOREIGN KEY (id_client) REFERENCES Client(id_client),
    CONSTRAINT fk_commande_marchandise
        FOREIGN KEY (id_marchandise) REFERENCES Marchandise(id_marchandise)
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : Affectation
-- ---------------------------------------------------------
CREATE TABLE Affectation (
    id_affectation        INT AUTO_INCREMENT PRIMARY KEY,
    id_commande           INT NOT NULL,
    id_camion             INT NOT NULL,
    id_chauffeur          INT NOT NULL,
    date_depart_reelle    DATETIME,
    date_livraison_prevue DATETIME,
    date_livraison_reelle DATETIME,
    statut_livraison      ENUM('Planifiee', 'En cours', 'Livree', 'Retardee') NOT NULL DEFAULT 'Planifiee',

    CONSTRAINT fk_affectation_commande
        FOREIGN KEY (id_commande) REFERENCES CommandeTransport(id_commande),
    CONSTRAINT fk_affectation_camion
        FOREIGN KEY (id_camion) REFERENCES Camion(id_camion),
    CONSTRAINT fk_affectation_chauffeur
        FOREIGN KEY (id_chauffeur) REFERENCES Chauffeur(id_chauffeur),

    -- Règle de gestion : date_depart_reelle >= date_commande (verifiee via l'application,
    -- car date_commande est sur une autre table). Ici on verifie au moins la coherence interne :
    CONSTRAINT chk_dates_livraison
        CHECK (date_livraison_reelle IS NULL
               OR date_depart_reelle IS NULL
               OR date_livraison_reelle > date_depart_reelle)
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : Paiement
-- ---------------------------------------------------------
CREATE TABLE Paiement (
    id_paiement          INT AUTO_INCREMENT PRIMARY KEY,
    numero_paiement      VARCHAR(20) NOT NULL UNIQUE,
    id_commande          INT NOT NULL,
    date_paiement        DATE NOT NULL,
    montant              DECIMAL(10,2) NOT NULL CHECK (montant > 0),
    mode_paiement        VARCHAR(50) NOT NULL,
    reference_transaction VARCHAR(100),
    statut_paiement      ENUM('paye', 'partiel', 'impaye') NOT NULL DEFAULT 'impaye',

    CONSTRAINT fk_paiement_commande
        FOREIGN KEY (id_commande) REFERENCES CommandeTransport(id_commande)
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Table : Facture
-- ---------------------------------------------------------
CREATE TABLE Facture (
    id_facture      INT AUTO_INCREMENT PRIMARY KEY,
    numero_facture  VARCHAR(20) NOT NULL UNIQUE,
    id_commande     INT NOT NULL,
    date_edition    DATE NOT NULL,
    montant_total   DECIMAL(10,2) NOT NULL CHECK (montant_total >= 0),
    fichier_pdf     VARCHAR(255),

    CONSTRAINT fk_facture_commande
        FOREIGN KEY (id_commande) REFERENCES CommandeTransport(id_commande)
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Index utiles pour les recherches frequentes du cahier des charges
-- ---------------------------------------------------------
CREATE INDEX idx_commande_client ON CommandeTransport(id_client);
CREATE INDEX idx_commande_dates ON CommandeTransport(date_commande, date_livraison_souhaitee_par_client);
CREATE INDEX idx_affectation_camion ON Affectation(id_camion);
CREATE INDEX idx_affectation_chauffeur ON Affectation(id_chauffeur);
CREATE INDEX idx_paiement_commande ON Paiement(id_commande);

-- =========================================================
-- NOTE : les regles suivantes ne peuvent pas etre exprimees
-- par de simples contraintes SQL et devront etre verifiees
-- cote application Java (couche DAO/Service) :
--   - un chauffeur ne peut pas etre affecte a 2 missions simultanees
--   - un camion ne peut pas etre affecte a 2 commandes sur des
--     periodes qui se chevauchent
--   - capacite_tonnes du camion > poids total des marchandises affectees
--   - date_depart_reelle >= date_commande (tables differentes)
--   - blocage client si impaye > 30 jours
-- =========================================================
