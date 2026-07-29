package com.transport.service;

import com.transport.dao.AffectationDAO;
import com.transport.dao.CommandeDAO;
import com.transport.dao.PaiementDAO;
import com.transport.model.CommandeTransport;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StatistiqueService {

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final PaiementDAO paiementDAO = new PaiementDAO();
    private final AffectationDAO affectationDAO = new AffectationDAO();

    public List<CommandeTransport> transportsEntreDeuxDates(LocalDate debut, LocalDate fin) throws SQLException {
        return commandeDAO.parPeriode(debut, fin, false);
    }

    public List<CommandeTransport> marchandisesLivrees() throws SQLException {
        return commandeDAO.parStatut(CommandeTransport.Statut.LIVREE);
    }

    public List<CommandeTransport> transportsEnCours() throws SQLException {
        return commandeDAO.parStatut(CommandeTransport.Statut.EN_COURS);
    }

    public BigDecimal chiffreAffairesAnnuel(int annee) throws SQLException {
        return paiementDAO.chiffreAffairesAnnee(annee);
    }

    public List<Object[]> chiffreAffairesMensuel(int annee) throws SQLException {
        return paiementDAO.chiffreAffairesParMois(annee);
    }

    public List<Object[]> classementClientsParNombreCommandes() throws SQLException {
        return paiementDAO.classementClientsParCommandes();
    }

    public List<Object[]> classementClientsParCA() throws SQLException {
        return paiementDAO.classementClientsParCA();
    }

    public List<Object[]> classementCamionsParUtilisation() throws SQLException {
        return affectationDAO.classementCamionsParUtilisation();
    }
}
