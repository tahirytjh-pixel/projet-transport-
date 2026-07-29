package com.transport.service;

import com.transport.dao.ClientDAO;
import com.transport.dao.CommandeDAO;
import com.transport.dao.FactureDAO;
import com.transport.model.Client;
import com.transport.model.CommandeTransport;
import com.transport.model.Facture;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Edition de facture. NOTE : la generation d'un vrai PDF necessiterait une librairie
 * externe (Apache PDFBox / iText), non incluse ici pour rester dependance-zero.
 * On genere donc un fichier texte formate (facture_<numero>.txt) qui joue le role de
 * "fichier_pdf" enregistre en base ; tu peux brancher PDFBox plus tard sans changer
 * la structure du service (juste la methode ecrireFichier()).
 */
public class FactureService {

    private final FactureDAO factureDAO = new FactureDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ClientDAO clientDAO = new ClientDAO();

    private static final String DOSSIER_FACTURES = "factures";

    public Facture editerFacture(String numeroFacture, int idCommande) throws SQLException, IOException {
        CommandeTransport commande = commandeDAO.trouverParId(idCommande);
        if (commande == null) throw new IllegalArgumentException("Commande introuvable.");

        Client client = clientDAO.trouverParId(commande.getIdClient());

        String nomFichier = DOSSIER_FACTURES + "/facture_" + numeroFacture + ".txt";
        ecrireFichier(nomFichier, commande, client);

        Facture facture = new Facture(numeroFacture, idCommande, LocalDate.now(),
                commande.getPrixTransport(), nomFichier);
        return factureDAO.creer(facture);
    }

    private void ecrireFichier(String chemin, CommandeTransport commande, Client client) throws IOException {
        java.io.File dossier = new java.io.File(DOSSIER_FACTURES);
        if (!dossier.exists()) dossier.mkdirs();

        try (FileWriter writer = new FileWriter(chemin)) {
            writer.write("=================================================\n");
            writer.write("               FACTURE DE TRANSPORT\n");
            writer.write("=================================================\n");
            writer.write("Commande n. : " + commande.getNumeroCommande() + "\n");
            writer.write("Client      : " + (client != null ? client.getNomClient() : "N/A") + "\n");
            writer.write("Depart      : " + commande.getLieuDepart() + "\n");
            writer.write("Destination : " + commande.getLieuDestination() + "\n");
            writer.write("Date        : " + commande.getDateCommande() + "\n");
            writer.write("-------------------------------------------------\n");
            writer.write("Montant total : " + commande.getPrixTransport() + "\n");
            writer.write("=================================================\n");
        }
    }
}
