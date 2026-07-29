package com.transport.dao;

import com.transport.model.Affectation;
import com.transport.util.ConnexionBD;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AffectationDAO {

    public Affectation creer(Affectation a) throws SQLException {
        String sql = "INSERT INTO Affectation (id_commande, id_camion, id_chauffeur, date_depart_reelle, "
                   + "date_livraison_prevue, date_livraison_reelle, statut_livraison) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getIdCommande());
            ps.setInt(2, a.getIdCamion());
            ps.setInt(3, a.getIdChauffeur());
            ps.setTimestamp(4, a.getDateDepartReelle() != null ? Timestamp.valueOf(a.getDateDepartReelle()) : null);
            ps.setTimestamp(5, a.getDateLivraisonPrevue() != null ? Timestamp.valueOf(a.getDateLivraisonPrevue()) : null);
            ps.setTimestamp(6, a.getDateLivraisonReelle() != null ? Timestamp.valueOf(a.getDateLivraisonReelle()) : null);
            ps.setString(7, statutVersDb(a.getStatutLivraison()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) a.setIdAffectation(rs.getInt(1));
            }
        }
        return a;
    }

    public boolean mettreAJourStatut(int idAffectation, Affectation.StatutLivraison statut,
                                      LocalDateTime departReel, LocalDateTime livraisonReelle) throws SQLException {
        String sql = "UPDATE Affectation SET statut_livraison=?, date_depart_reelle=COALESCE(?, date_depart_reelle), "
                   + "date_livraison_reelle=COALESCE(?, date_livraison_reelle) WHERE id_affectation=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, statutVersDb(statut));
            ps.setTimestamp(2, departReel != null ? Timestamp.valueOf(departReel) : null);
            ps.setTimestamp(3, livraisonReelle != null ? Timestamp.valueOf(livraisonReelle) : null);
            ps.setInt(4, idAffectation);
            return ps.executeUpdate() > 0;
        }
    }

    public Affectation trouverParId(int idAffectation) throws SQLException {
        String sql = "SELECT * FROM Affectation WHERE id_affectation=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idAffectation);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public List<Affectation> parCommande(int idCommande) throws SQLException {
        String sql = "SELECT * FROM Affectation WHERE id_commande=? ORDER BY id_affectation DESC";
        List<Affectation> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    /** Classement des camions par nombre d'affectations (camion le plus utilise en premier). */
    public List<Object[]> classementCamionsParUtilisation() throws SQLException {
        String sql = "SELECT c.numero_camion, COUNT(a.id_affectation) AS nb "
                   + "FROM Camion c LEFT JOIN Affectation a ON a.id_camion = c.id_camion "
                   + "GROUP BY c.id_camion, c.numero_camion ORDER BY nb DESC";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                resultats.add(new Object[]{rs.getString(1), rs.getInt(2)});
            }
        }
        return resultats;
    }

    public List<Affectation> listerTout() throws SQLException {
        String sql = "SELECT * FROM Affectation ORDER BY id_affectation DESC";
        List<Affectation> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    private String statutVersDb(Affectation.StatutLivraison statut) {
        switch (statut) {
            case EN_COURS: return "En cours";
            case LIVREE: return "Livree";
            case RETARDEE: return "Retardee";
            default: return "Planifiee";
        }
    }

    private Affectation.StatutLivraison statutDepuisDb(String statut) {
        if ("En cours".equalsIgnoreCase(statut)) return Affectation.StatutLivraison.EN_COURS;
        if ("Livree".equalsIgnoreCase(statut)) return Affectation.StatutLivraison.LIVREE;
        if ("Retardee".equalsIgnoreCase(statut)) return Affectation.StatutLivraison.RETARDEE;
        return Affectation.StatutLivraison.PLANIFIEE;
    }

    private Affectation mapper(ResultSet rs) throws SQLException {
        Affectation a = new Affectation();
        a.setIdAffectation(rs.getInt("id_affectation"));
        a.setIdCommande(rs.getInt("id_commande"));
        a.setIdCamion(rs.getInt("id_camion"));
        a.setIdChauffeur(rs.getInt("id_chauffeur"));
        Timestamp td = rs.getTimestamp("date_depart_reelle");
        if (td != null) a.setDateDepartReelle(td.toLocalDateTime());
        Timestamp tp = rs.getTimestamp("date_livraison_prevue");
        if (tp != null) a.setDateLivraisonPrevue(tp.toLocalDateTime());
        Timestamp tr = rs.getTimestamp("date_livraison_reelle");
        if (tr != null) a.setDateLivraisonReelle(tr.toLocalDateTime());
        a.setStatutLivraison(statutDepuisDb(rs.getString("statut_livraison")));
        return a;
    }
}
