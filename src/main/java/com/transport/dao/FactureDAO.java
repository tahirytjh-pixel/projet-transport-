package com.transport.dao;

import com.transport.model.Facture;
import com.transport.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {

    public Facture creer(Facture f) throws SQLException {
        String sql = "INSERT INTO Facture (numero_facture, id_commande, date_edition, montant_total, fichier_pdf) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNumeroFacture());
            ps.setInt(2, f.getIdCommande());
            ps.setDate(3, Date.valueOf(f.getDateEdition()));
            ps.setBigDecimal(4, f.getMontantTotal());
            ps.setString(5, f.getFichierPdf());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) f.setIdFacture(rs.getInt(1));
            }
        }
        return f;
    }

    public List<Facture> parCommande(int idCommande) throws SQLException {
        String sql = "SELECT * FROM Facture WHERE id_commande=? ORDER BY date_edition DESC";
        List<Facture> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<Facture> listerTout() throws SQLException {
        String sql = "SELECT * FROM Facture ORDER BY date_edition DESC";
        List<Facture> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    private Facture mapper(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setIdFacture(rs.getInt("id_facture"));
        f.setNumeroFacture(rs.getString("numero_facture"));
        f.setIdCommande(rs.getInt("id_commande"));
        Date d = rs.getDate("date_edition");
        if (d != null) f.setDateEdition(d.toLocalDate());
        f.setMontantTotal(rs.getBigDecimal("montant_total"));
        f.setFichierPdf(rs.getString("fichier_pdf"));
        return f;
    }
}
