package com.transport.dao;

import com.transport.model.Chauffeur;
import com.transport.util.ConnexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChauffeurDAO {

    public Chauffeur creer(Chauffeur ch) throws SQLException {
        String sql = "INSERT INTO Chauffeur (nom_chauffeur, prenom_chauffeur, telephone_chauffeur, "
                   + "permis_numero, date_embauche, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ch.getNomChauffeur());
            ps.setString(2, ch.getPrenomChauffeur());
            ps.setString(3, ch.getTelephoneChauffeur());
            ps.setString(4, ch.getPermisNumero());
            ps.setDate(5, Date.valueOf(ch.getDateEmbauche()));
            ps.setString(6, statutVersDb(ch.getStatut()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) ch.setIdChauffeur(rs.getInt(1));
            }
        }
        return ch;
    }

    public boolean modifier(Chauffeur ch) throws SQLException {
        String sql = "UPDATE Chauffeur SET nom_chauffeur=?, prenom_chauffeur=?, telephone_chauffeur=?, "
                   + "permis_numero=?, date_embauche=?, status=? WHERE id_chauffeur=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, ch.getNomChauffeur());
            ps.setString(2, ch.getPrenomChauffeur());
            ps.setString(3, ch.getTelephoneChauffeur());
            ps.setString(4, ch.getPermisNumero());
            ps.setDate(5, Date.valueOf(ch.getDateEmbauche()));
            ps.setString(6, statutVersDb(ch.getStatut()));
            ps.setInt(7, ch.getIdChauffeur());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int idChauffeur) throws SQLException {
        String sql = "DELETE FROM Chauffeur WHERE id_chauffeur=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idChauffeur);
            return ps.executeUpdate() > 0;
        }
    }

    public Chauffeur trouverParId(int idChauffeur) throws SQLException {
        String sql = "SELECT * FROM Chauffeur WHERE id_chauffeur=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idChauffeur);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public List<Chauffeur> listerDisponibles() throws SQLException {
        return listerParStatut("Disponible");
    }

    public List<Chauffeur> listerParStatut(String statut) throws SQLException {
        String sql = "SELECT * FROM Chauffeur WHERE status=?";
        List<Chauffeur> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<Chauffeur> listerTout() throws SQLException {
        String sql = "SELECT * FROM Chauffeur ORDER BY nom_chauffeur";
        List<Chauffeur> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    /**
     * Verifie si un chauffeur est deja affecte a une mission dont la periode
     * chevauche [debut, fin]. Utilise pour la regle de non-double-affectation.
     */
    public boolean aMissionSurPeriode(int idChauffeur, LocalDate debut, LocalDate fin) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Affectation a "
                   + "JOIN CommandeTransport c ON a.id_commande = c.id_commande "
                   + "WHERE a.id_chauffeur = ? "
                   + "AND a.statut_livraison IN ('Planifiee', 'En cours') "
                   + "AND c.date_commande <= ? AND COALESCE(a.date_livraison_prevue, c.date_livraison_souhaitee_par_client) >= ?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idChauffeur);
            ps.setDate(2, Date.valueOf(fin));
            ps.setDate(3, Date.valueOf(debut));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    private String statutVersDb(Chauffeur.Statut statut) {
        switch (statut) {
            case EN_MISSION: return "En Mission";
            case ABSENT: return "Absent";
            default: return "Disponible";
        }
    }

    private Chauffeur.Statut statutDepuisDb(String statut) {
        if ("En Mission".equalsIgnoreCase(statut)) return Chauffeur.Statut.EN_MISSION;
        if ("Absent".equalsIgnoreCase(statut)) return Chauffeur.Statut.ABSENT;
        return Chauffeur.Statut.DISPONIBLE;
    }

    private Chauffeur mapper(ResultSet rs) throws SQLException {
        Chauffeur ch = new Chauffeur();
        ch.setIdChauffeur(rs.getInt("id_chauffeur"));
        ch.setNomChauffeur(rs.getString("nom_chauffeur"));
        ch.setPrenomChauffeur(rs.getString("prenom_chauffeur"));
        ch.setTelephoneChauffeur(rs.getString("telephone_chauffeur"));
        ch.setPermisNumero(rs.getString("permis_numero"));
        Date d = rs.getDate("date_embauche");
        if (d != null) ch.setDateEmbauche(d.toLocalDate());
        ch.setStatut(statutDepuisDb(rs.getString("status")));
        return ch;
    }
}
