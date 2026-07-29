package com.transport.service;

import com.transport.dao.*;
import com.transport.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Affecte un camion + un chauffeur a une commande, en verifiant :
 *  - qu'aucun des deux n'est deja affecte sur une periode qui chevauche,
 *  - que la capacite du camion (tonnes) reste superieure au poids total
 *    des marchandises deja affectees + la nouvelle.
 */
public class AffectationService {

    private final AffectationDAO affectationDAO = new AffectationDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final CamionDAO camionDAO = new CamionDAO();
    private final ChauffeurDAO chauffeurDAO = new ChauffeurDAO();
    private final MarchandiseDAO marchandiseDAO = new MarchandiseDAO();

    public Affectation affecter(int idCommande, int idCamion, int idChauffeur,
                                 LocalDateTime dateLivraisonPrevue) throws SQLException {

        CommandeTransport commande = commandeDAO.trouverParId(idCommande);
        if (commande == null) throw new IllegalArgumentException("Commande introuvable.");

        Camion camion = camionDAO.trouverParId(idCamion);
        if (camion == null) throw new IllegalArgumentException("Camion introuvable.");

        Chauffeur chauffeur = chauffeurDAO.trouverParId(idChauffeur);
        if (chauffeur == null) throw new IllegalArgumentException("Chauffeur introuvable.");

        Marchandise marchandise = marchandiseDAO.trouverParId(commande.getIdMarchandise());
        if (marchandise == null) throw new IllegalArgumentException("Marchandise de la commande introuvable.");

        LocalDate debutPeriode = commande.getDateCommande();
        LocalDate finPeriode = commande.getDateLivraisonSouhaiteeParClient() != null
                ? commande.getDateLivraisonSouhaiteeParClient() : debutPeriode;

        // Regle : un chauffeur ne peut etre affecte a deux missions simultanees
        if (chauffeurDAO.aMissionSurPeriode(idChauffeur, debutPeriode, finPeriode)) {
            throw new IllegalStateException("Le chauffeur est deja affecte a une mission sur cette periode.");
        }

        // Regle : un camion ne peut etre affecte a deux commandes sur des periodes qui se chevauchent
        if (camionDAO.aMissionSurPeriode(idCamion, debutPeriode, finPeriode)) {
            throw new IllegalStateException("Le camion est deja affecte sur cette periode.");
        }

        // Regle : capacite_tonnes > poids total des marchandises affectees
        BigDecimal poidsDejaAffecte = camionDAO.poidsTotalAffecte(idCamion);
        BigDecimal poidsTotalApres = poidsDejaAffecte.add(
                marchandise.getPoidsKg().divide(BigDecimal.valueOf(1000))); // poids_kg -> tonnes
        if (poidsTotalApres.compareTo(camion.getCapaciteTonnes()) > 0) {
            throw new IllegalStateException(String.format(
                    "Capacite depassee : le camion peut porter %s tonnes, %s seraient affectees.",
                    camion.getCapaciteTonnes(), poidsTotalApres));
        }

        Affectation a = new Affectation(idCommande, idCamion, idChauffeur, dateLivraisonPrevue);
        affectationDAO.creer(a);

        // Mise a jour des statuts
        commandeDAO.modifierStatut(idCommande, CommandeTransport.Statut.CONFIRMEE);
        camion.setStatutCamion(Camion.Statut.EN_MISSION);
        camionDAO.modifier(camion);
        chauffeur.setStatut(Chauffeur.Statut.EN_MISSION);
        chauffeurDAO.modifier(chauffeur);

        return a;
    }

    /** Enregistre le depart reel d'une mission et passe la commande en "En cours". */
    public void demarrerMission(int idAffectation, int idCommande) throws SQLException {
        affectationDAO.mettreAJourStatut(idAffectation, Affectation.StatutLivraison.EN_COURS,
                LocalDateTime.now(), null);
        commandeDAO.modifierStatut(idCommande, CommandeTransport.Statut.EN_COURS);
    }

    /**
     * Enregistre la livraison reelle. Regle : date_livraison_reelle > date_depart_reelle
     * (verifiee ici cote applicatif, en plus de la contrainte SQL).
     */
    public void terminerMission(int idAffectation, int idCommande, int idCamion, int idChauffeur,
                                 LocalDateTime dateDepartReelle, LocalDateTime dateLivraisonReelle) throws SQLException {

        if (dateDepartReelle != null && !dateLivraisonReelle.isAfter(dateDepartReelle)) {
            throw new IllegalArgumentException("La date de livraison reelle doit etre posterieure a la date de depart reelle.");
        }

        affectationDAO.mettreAJourStatut(idAffectation, Affectation.StatutLivraison.LIVREE,
                null, dateLivraisonReelle);
        commandeDAO.modifierStatut(idCommande, CommandeTransport.Statut.LIVREE);

        Camion camion = camionDAO.trouverParId(idCamion);
        camion.setStatutCamion(Camion.Statut.DISPONIBLE);
        camionDAO.modifier(camion);

        Chauffeur chauffeur = chauffeurDAO.trouverParId(idChauffeur);
        chauffeur.setStatut(Chauffeur.Statut.DISPONIBLE);
        chauffeurDAO.modifier(chauffeur);
    }
}
