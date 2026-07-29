package com.transport.service;

import com.transport.dao.ClientDAO;
import com.transport.dao.PaiementDAO;
import com.transport.model.Client;

import java.sql.SQLException;
import java.util.List;

/**
 * Regle de gestion : un client avec un impaye de plus de 30 jours est bloque
 * pour toute nouvelle commande.
 */
public class ClientService {

    private static final int SEUIL_JOURS_IMPAYE = 30;

    private final ClientDAO clientDAO = new ClientDAO();
    private final PaiementDAO paiementDAO = new PaiementDAO();

    public Client creerClient(String numero, String nom, String adresse, String email, String tel) throws SQLException {
        if (clientDAO.trouverParNumero(numero) != null) {
            throw new IllegalArgumentException("Un client avec le numero " + numero + " existe deja.");
        }
        Client c = new Client(numero, nom, adresse, email, tel);
        return clientDAO.creer(c);
    }

    public boolean modifierClient(Client client) throws SQLException {
        return clientDAO.modifier(client);
    }

    public boolean supprimerClient(int idClient) throws SQLException {
        return clientDAO.supprimer(idClient);
    }

    public Client trouverParId(int idClient) throws SQLException {
        return clientDAO.trouverParId(idClient);
    }

    public List<Client> rechercherParNom(String nom) throws SQLException {
        return clientDAO.rechercherParNom(nom);
    }

    public List<Client> listerTout() throws SQLException {
        return clientDAO.listerTout();
    }

    /** Verifie dynamiquement si le client doit etre bloque, selon la regle des 30 jours d'impaye. */
    public boolean estBloquePourImpaye(int idClient) throws SQLException {
        List<Integer> clientsBloques = paiementDAO.clientsAvecImpayeAncien(SEUIL_JOURS_IMPAYE);
        return clientsBloques.contains(idClient);
    }

    /** A appeler avant toute creation de commande : leve une exception si le client est bloque. */
    public void verifierNonBloque(int idClient) throws SQLException {
        if (estBloquePourImpaye(idClient)) {
            throw new IllegalStateException(
                "Client bloque : impaye de plus de " + SEUIL_JOURS_IMPAYE + " jours. Nouvelle commande refusee.");
        }
    }
}
