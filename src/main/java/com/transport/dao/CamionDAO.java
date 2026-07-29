package com.transport.dao;

import com.transport.model.Camion;
import com.transport.util.ConnexionBD;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CamionDAO {

    public Camion creer(Camion camion) throws SQLException {
        String sql = "INSERT INTO Camion (numero_camion, immatriculation, type_camion, capacite_tonnes, "
                   + "volume_m3, statut_camion) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, camion.getNumeroCamion());
            ps.setString(2, camion.getImmatriculation());
            ps.setString(3, camion.getTypeCamion());
            ps.setBigDecimal(4, camion.getCapaciteTonnes());
            ps.setBigDecimal(5, camion.getVolumeM3());
            ps.setString(6, statutVersDb(camion.getStatutCamion()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) camion.setIdCamion(rs.getInt(1));
            }
        }
        return camion;
    }

    public boolean modifier(Camion camion) throws SQLException {
        String sql = "UPDATE Camion SET numero_camion=?, immatriculation=?, type_camion=?, "
                   + "capacite_tonnes=?, volume_m3=?, statut_camion=? WHERE id_camion=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, camion.getNumeroCamion());
            ps.setString(2, camion.getImmatriculation());
            ps.setString(3, camion.getTypeCamion());
            ps.setBigDecimal(4, camion.getCapaciteTonnes());
            ps.setBigDecimal(5, camion.getVolumeM3());
            ps.setString(6, statutVersDb(camion.getStatutCamion()));
            ps.setInt(7, camion.getIdCamion());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int idCamion) throws SQLException {
        String sql = "DELETE FROM Camion WHERE id_camion=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCamion);
            return ps.executeUpdate() > 0;
        }
    }

    public Camion trouverParId(int idCamion) throws SQLException {
        String sql = "SELECT * FROM Camion WHERE id_camion=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCamion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public List<Camion> listerDisponibles() throws SQLException {
        String sql = "SELECT * FROM Camion WHERE statut_camion='disponible'";
        List<Camion> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    public List<Camion> listerTout() throws SQLException {
        String sql = "SELECT * FROM Camion ORDER BY numero_camion";
        List<Camion> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    /** Somme des poids des marchandises deja affectees a ce camion sur des missions non terminees. */
    public BigDecimal poidsTotalAffecte(int idCamion) throws SQLException {
        String sql = "SELECT COALESCE(SUM(m.poids_kg), 0) FROM Affectation a "
                   + "JOIN CommandeTransport c ON a.id_commande = c.id_commande "
                   + "JOIN Marchandise m ON c.id_marchandise = m.id_marchandise "
                   + "WHERE a.id_camion = ? AND a.statut_livraison IN ('Planifiee', 'En cours')";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCamion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public boolean aMissionSurPeriode(int idCamion, LocalDate debut, LocalDate fin) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Affectation a "
                   + "JOIN CommandeTransport c ON a.id_commande = c.id_commande "
                   + "WHERE a.id_camion = ? "
                   + "AND a.statut_livraison IN ('Planifiee', 'En cours') "
                   + "AND c.date_commande <= ? AND COALESCE(a.date_livraison_prevue, c.date_livraison_souhaitee_par_client) >= ?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCamion);
            ps.setDate(2, Date.valueOf(fin));
            ps.setDate(3, Date.valueOf(debut));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    private String statutVersDb(Camion.Statut statut) {
        switch (statut) {
            case EN_MISSION: return "en mission";
            case EN_REPARATION: return "en reparation";
            default: return "disponible";
        }
    }

    private Camion.Statut statutDepuisDb(String statut) {
        if ("en mission".equalsIgnoreCase(statut)) return Camion.Statut.EN_MISSION;
        if ("en reparation".equalsIgnoreCase(statut)) return Camion.Statut.EN_REPARATION;
        return Camion.Statut.DISPONIBLE;
    }

    private Camion mapper(ResultSet rs) throws SQLException {
        Camion c = new Camion();
        c.setIdCamion(rs.getInt("id_camion"));
        c.setNumeroCamion(rs.getString("numero_camion"));
        c.setImmatriculation(rs.getString("immatriculation"));
        c.setTypeCamion(rs.getString("type_camion"));
        c.setCapaciteTonnes(rs.getBigDecimal("capacite_tonnes"));
        c.setVolumeM3(rs.getBigDecimal("volume_m3"));
        c.setStatutCamion(statutDepuisDb(rs.getString("statut_camion")));
        return c;
    }
}
