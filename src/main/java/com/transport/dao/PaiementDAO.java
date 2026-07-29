package com.transport.dao;

import com.transport.model.Paiement;
import com.transport.util.ConnexionBD;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PaiementDAO {

    public Paiement creer(Paiement p) throws SQLException {
        String sql = "INSERT INTO Paiement (numero_paiement, id_commande, date_paiement, montant, "
                   + "mode_paiement, reference_transaction, statut_paiement) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNumeroPaiement());
            ps.setInt(2, p.getIdCommande());
            ps.setDate(3, Date.valueOf(p.getDatePaiement()));
            ps.setBigDecimal(4, p.getMontant());
            ps.setString(5, p.getModePaiement());
            ps.setString(6, p.getReferenceTransaction());
            ps.setString(7, statutVersDb(p.getStatutPaiement()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setIdPaiement(rs.getInt(1));
            }
        }
        return p;
    }

    public List<Paiement> parCommande(int idCommande) throws SQLException {
        String sql = "SELECT * FROM Paiement WHERE id_commande=? ORDER BY date_paiement DESC";
        List<Paiement> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<Paiement> parClient(int idClient) throws SQLException {
        String sql = "SELECT p.* FROM Paiement p JOIN CommandeTransport c ON p.id_commande = c.id_commande "
                   + "WHERE c.id_client=? ORDER BY p.date_paiement DESC";
        List<Paiement> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    /** Somme deja payee pour une commande (paiements PAYE ou PARTIEL). */
    public BigDecimal totalPayePourCommande(int idCommande) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM Paiement WHERE id_commande=? AND statut_paiement <> 'impaye'";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    /** Clients ayant un impaye dont le paiement date de plus de {joursSeuil} jours (regle de blocage). */
    public List<Integer> clientsAvecImpayeAncien(int joursSeuil) throws SQLException {
        String sql = "SELECT DISTINCT c.id_client FROM Paiement p "
                   + "JOIN CommandeTransport c ON p.id_commande = c.id_commande "
                   + "WHERE p.statut_paiement = 'impaye' AND DATEDIFF(CURDATE(), p.date_paiement) > ?";
        List<Integer> ids = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, joursSeuil);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt(1));
            }
        }
        return ids;
    }

    /** Chiffre d'affaires (somme des paiements encaisses) group\u00e9 par mois pour une annee donnee. */
    public List<Object[]> chiffreAffairesParMois(int annee) throws SQLException {
        String sql = "SELECT MONTH(date_paiement) AS mois, COALESCE(SUM(montant), 0) AS total "
                   + "FROM Paiement WHERE YEAR(date_paiement) = ? AND statut_paiement <> 'impaye' "
                   + "GROUP BY MONTH(date_paiement) ORDER BY mois";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, annee);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(new Object[]{rs.getInt(1), rs.getBigDecimal(2)});
            }
        }
        return resultats;
    }

    public BigDecimal chiffreAffairesAnnee(int annee) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant), 0) FROM Paiement WHERE YEAR(date_paiement)=? AND statut_paiement <> 'impaye'";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, annee);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    /** Classement des clients les plus actifs par nombre de commandes. */
    public List<Object[]> classementClientsParCommandes() throws SQLException {
        String sql = "SELECT cl.nom_client, COUNT(c.id_commande) AS nb "
                   + "FROM Client cl LEFT JOIN CommandeTransport c ON c.id_client = cl.id_client "
                   + "GROUP BY cl.id_client, cl.nom_client ORDER BY nb DESC";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(new Object[]{rs.getString(1), rs.getInt(2)});
        }
        return resultats;
    }

    /** Classement des clients les plus actifs par chiffre d'affaires genere. */
    public List<Object[]> classementClientsParCA() throws SQLException {
        String sql = "SELECT cl.nom_client, COALESCE(SUM(p.montant), 0) AS ca "
                   + "FROM Client cl LEFT JOIN CommandeTransport c ON c.id_client = cl.id_client "
                   + "LEFT JOIN Paiement p ON p.id_commande = c.id_commande AND p.statut_paiement <> 'impaye' "
                   + "GROUP BY cl.id_client, cl.nom_client ORDER BY ca DESC";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(new Object[]{rs.getString(1), rs.getBigDecimal(2)});
        }
        return resultats;
    }

    private String statutVersDb(Paiement.Statut statut) {
        switch (statut) {
            case PAYE: return "paye";
            case PARTIEL: return "partiel";
            default: return "impaye";
        }
    }

    private Paiement.Statut statutDepuisDb(String statut) {
        if ("paye".equalsIgnoreCase(statut)) return Paiement.Statut.PAYE;
        if ("partiel".equalsIgnoreCase(statut)) return Paiement.Statut.PARTIEL;
        return Paiement.Statut.IMPAYE;
    }

    private Paiement mapper(ResultSet rs) throws SQLException {
        Paiement p = new Paiement();
        p.setIdPaiement(rs.getInt("id_paiement"));
        p.setNumeroPaiement(rs.getString("numero_paiement"));
        p.setIdCommande(rs.getInt("id_commande"));
        Date d = rs.getDate("date_paiement");
        if (d != null) p.setDatePaiement(d.toLocalDate());
        p.setMontant(rs.getBigDecimal("montant"));
        p.setModePaiement(rs.getString("mode_paiement"));
        p.setReferenceTransaction(rs.getString("reference_transaction"));
        p.setStatutPaiement(statutDepuisDb(rs.getString("statut_paiement")));
        return p;
    }
}
