package com.transport.service;

import com.transport.dao.CommandeDAO;
import com.transport.dao.MarchandiseDAO;
import com.transport.model.CommandeTransport;
import com.transport.model.Marchandise;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Gere le cycle de vie d'une commande de transport :
 * En attente -> Confirmee -> En cours -> Livree, ou Annulee.
 */
public class CommandeService {

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final MarchandiseDAO marchandiseDAO = new MarchandiseDAO();
    private final ClientService clientService = new ClientService();

    /**
     * Cree une demande de transport. Statut initial = En attente (pas de camion assigne).
     * Verifie que le client n'est pas bloque et que poids_kg > 0 (deja garanti par la marchandise).
     */
    public CommandeTransport creerCommande(String numeroCommande, int idClient, int idMarchandise,
                                            String lieuDepart, String lieuDestination,
                                            LocalDate dateCommande, LocalDate dateLivraisonSouhaitee,
                                            BigDecimal prixTransport, String commentaire) throws SQLException {

        clientService.verifierNonBloque(idClient);

        Marchandise m = marchandiseDAO.trouverParId(idMarchandise);
        if (m == null) {
            throw new IllegalArgumentException("Marchandise introuvable : " + idMarchandise);
        }
        if (m.getPoidsKg() == null || m.getPoidsKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le poids de la marchandise doit etre > 0.");
        }

        if (commandeDAO.trouverParNumero(numeroCommande) != null) {
            throw new IllegalArgumentException("Une commande avec le numero " + numeroCommande + " existe deja.");
        }

        CommandeTransport c = new CommandeTransport(numeroCommande, idClient, idMarchandise, lieuDepart,
                lieuDestination, dateCommande, dateLivraisonSouhaitee, prixTransport, commentaire);
        return commandeDAO.creer(c);
    }

    /**
     * Annule une commande. Regle de gestion : annulation possible sans frais uniquement
     * si le transport n'est pas encore parti (pas d'affectation avec un depart reel enregistre).
     */
    public void annulerCommande(int idCommande, com.transport.dao.AffectationDAO affectationDAO) throws SQLException {
        CommandeTransport c = commandeDAO.trouverParId(idCommande);
        if (c == null) throw new IllegalArgumentException("Commande introuvable.");

        boolean dejaPartie = affectationDAO.parCommande(idCommande).stream()
                .anyMatch(a -> a.getDateDepartReelle() != null);

        if (dejaPartie) {
            throw new IllegalStateException("Impossible d'annuler : le transport est deja parti.");
        }

        commandeDAO.modifierStatut(idCommande, CommandeTransport.Statut.ANNULEE);
    }

    public void changerStatut(int idCommande, CommandeTransport.Statut statut) throws SQLException {
        commandeDAO.modifierStatut(idCommande, statut);
    }

    public CommandeTransport trouverParNumero(String numero) throws SQLException {
        return commandeDAO.trouverParNumero(numero);
    }

    public CommandeTransport trouverParId(int id) throws SQLException {
        return commandeDAO.trouverParId(id);
    }

    public List<CommandeTransport> historiqueClient(int idClient) throws SQLException {
        return commandeDAO.historiqueClient(idClient);
    }

    public List<CommandeTransport> transportsParCamion(int idCamion) throws SQLException {
        return commandeDAO.transportsParCamion(idCamion);
    }

    public List<CommandeTransport> parPeriode(LocalDate debut, LocalDate fin, boolean parDateLivraison) throws SQLException {
        return commandeDAO.parPeriode(debut, fin, parDateLivraison);
    }

    public List<CommandeTransport> livrees() throws SQLException {
        return commandeDAO.parStatut(CommandeTransport.Statut.LIVREE);
    }

    public List<CommandeTransport> enCours() throws SQLException {
        return commandeDAO.parStatut(CommandeTransport.Statut.EN_COURS);
    }

    public List<CommandeTransport> listerTout() throws SQLException {
        return commandeDAO.listerTout();
    }
}
