package com.transport.service;

import com.transport.dao.CommandeDAO;
import com.transport.dao.PaiementDAO;
import com.transport.model.CommandeTransport;
import com.transport.model.Paiement;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Regle de gestion : un paiement peut etre enregistre avant ou apres la livraison.
 * Le statut du paiement (paye/partiel/impaye) est determine en comparant le montant
 * cumule paye au prix_transport de la commande.
 */
public class PaiementService {

    private final PaiementDAO paiementDAO = new PaiementDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();

    public Paiement enregistrerPaiement(String numeroPaiement, int idCommande, LocalDate datePaiement,
                                         BigDecimal montant, String modePaiement, String reference) throws SQLException {

        CommandeTransport commande = commandeDAO.trouverParId(idCommande);
        if (commande == null) throw new IllegalArgumentException("Commande introuvable.");

        BigDecimal dejaPaye = paiementDAO.totalPayePourCommande(idCommande);
        BigDecimal totalApres = dejaPaye.add(montant);

        Paiement.Statut statut;
        if (totalApres.compareTo(commande.getPrixTransport()) >= 0) {
            statut = Paiement.Statut.PAYE;
        } else if (totalApres.compareTo(BigDecimal.ZERO) > 0) {
            statut = Paiement.Statut.PARTIEL;
        } else {
            statut = Paiement.Statut.IMPAYE;
        }

        Paiement p = new Paiement(numeroPaiement, idCommande, datePaiement, montant, modePaiement, reference, statut);
        return paiementDAO.creer(p);
    }

    public List<Paiement> historiqueParCommande(int idCommande) throws SQLException {
        return paiementDAO.parCommande(idCommande);
    }

    public List<Paiement> historiqueParClient(int idClient) throws SQLException {
        return paiementDAO.parClient(idClient);
    }

    public List<Integer> clientsAvecImpayeAncien(int joursSeuil) throws SQLException {
        return paiementDAO.clientsAvecImpayeAncien(joursSeuil);
    }
}
