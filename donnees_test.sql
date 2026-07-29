-- Jeu de donnees de test pour verifier rapidement le fonctionnement de l'application
USE transport_marchandises;

INSERT INTO Client (numero_client, nom_client, adresse, email, telephone) VALUES
('CLI001', 'Societe Rakoto SARL', 'Lot II M 12 Antananarivo', 'contact@rakoto.mg', '0341234567'),
('CLI002', 'Etablissement Randria', 'Rue Rainibetsimisaraka Fianarantsoa', 'contact@randria.mg', '0331234567');

INSERT INTO Chauffeur (nom_chauffeur, prenom_chauffeur, telephone_chauffeur, permis_numero, date_embauche, status) VALUES
('Rabe', 'Jean', '0321112233', 'PERM-0001', '2022-01-10', 'Disponible'),
('Rasoa', 'Marie', '0321112244', 'PERM-0002', '2023-03-15', 'Disponible');

INSERT INTO Camion (numero_camion, immatriculation, type_camion, capacite_tonnes, volume_m3, statut_camion) VALUES
('CAM001', '1234-TAA', 'Semi-remorque', 20.00, 60.00, 'disponible'),
('CAM002', '5678-TBB', 'Porteur', 8.00, 25.00, 'disponible');

INSERT INTO Marchandise (numero_marchandise, designation, poids_kg, volume_m3, type_marchandise, instructions_particulieres) VALUES
('MAR001', 'Sacs de riz', 5000.00, 15.00, 'alimentaire', 'A garder au sec'),
('MAR002', 'Materiel electronique', 800.00, 5.00, 'fragile', 'Manipuler avec precaution');

INSERT INTO CommandeTransport (numero_commande, id_client, id_marchandise, lieu_depart, lieu_destination,
    date_commande, date_livraison_souhaitee_par_client, prix_transport, statut_commande, commentaire) VALUES
('CMD001', 1, 1, 'Antananarivo', 'Fianarantsoa', '2026-07-10', '2026-07-12', 500000.00, 'En attente', 'Livraison urgente'),
('CMD002', 2, 2, 'Fianarantsoa', 'Toamasina', '2026-07-11', '2026-07-14', 300000.00, 'En attente', NULL);
