package com.transport.dao;

import com.transport.model.Marchandise;
import com.transport.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MarchandiseDAO {

    public Marchandise creer(Marchandise m) throws SQLException {
        String sql = "INSERT INTO Marchandise (numero_marchandise, designation, poids_kg, volume_m3, "
                   + "type_marchandise, instructions_particulieres) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNumeroMarchandise());
            ps.setString(2, m.getDesignation());
            ps.setBigDecimal(3, m.getPoidsKg());
            ps.setBigDecimal(4, m.getVolumeM3());
            ps.setString(5, m.getTypeMarchandise().name().toLowerCase());
            ps.setString(6, m.getInstructionsParticulieres());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setIdMarchandise(rs.getInt(1));
            }
        }
        return m;
    }

    public boolean modifier(Marchandise m) throws SQLException {
        String sql = "UPDATE Marchandise SET numero_marchandise=?, designation=?, poids_kg=?, volume_m3=?, "
                   + "type_marchandise=?, instructions_particulieres=? WHERE id_marchandise=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, m.getNumeroMarchandise());
            ps.setString(2, m.getDesignation());
            ps.setBigDecimal(3, m.getPoidsKg());
            ps.setBigDecimal(4, m.getVolumeM3());
            ps.setString(5, m.getTypeMarchandise().name().toLowerCase());
            ps.setString(6, m.getInstructionsParticulieres());
            ps.setInt(7, m.getIdMarchandise());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int idMarchandise) throws SQLException {
        String sql = "DELETE FROM Marchandise WHERE id_marchandise=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idMarchandise);
            return ps.executeUpdate() > 0;
        }
    }

    public Marchandise trouverParId(int idMarchandise) throws SQLException {
        String sql = "SELECT * FROM Marchandise WHERE id_marchandise=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idMarchandise);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public List<Marchandise> listerTout() throws SQLException {
        String sql = "SELECT * FROM Marchandise ORDER BY designation";
        List<Marchandise> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    private Marchandise mapper(ResultSet rs) throws SQLException {
        Marchandise m = new Marchandise();
        m.setIdMarchandise(rs.getInt("id_marchandise"));
        m.setNumeroMarchandise(rs.getString("numero_marchandise"));
        m.setDesignation(rs.getString("designation"));
        m.setPoidsKg(rs.getBigDecimal("poids_kg"));
        m.setVolumeM3(rs.getBigDecimal("volume_m3"));
        m.setTypeMarchandise(Marchandise.Type.valueOf(rs.getString("type_marchandise").toUpperCase()));
        m.setInstructionsParticulieres(rs.getString("instructions_particulieres"));
        return m;
    }
}
