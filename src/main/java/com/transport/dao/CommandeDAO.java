package com.transport.dao;

import com.transport.model.CommandeTransport;
import com.transport.util.ConnexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    public CommandeTransport creer(CommandeTransport c) throws SQLException {
        String sql = "INSERT INTO CommandeTransport (numero_commande, id_client, id_marchandise, "
                   + "lieu_depart, lieu_destination, date_commande, date_livraison_souhaitee_par_client, "
                   + "prix_transport, statut_commande, commentaire) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNumeroCommande());
            ps.setInt(2, c.getIdClient());
            ps.setInt(3, c.getIdMarchandise());
            ps.setString(4, c.getLieuDepart());
            ps.setString(5, c.getLieuDestination());
            ps.setDate(6, Date.valueOf(c.getDateCommande()));
            ps.setDate(7, c.getDateLivraisonSouhaiteeParClient() != null
                    ? Date.valueOf(c.getDateLivraisonSouhaiteeParClient()) : null);
            ps.setBigDecimal(8, c.getPrixTransport());
            ps.setString(9, statutVersDb(c.getStatutCommande()));
            ps.setString(10, c.getCommentaire());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setIdCommande(rs.getInt(1));
            }
        }
        return c;
    }

    public boolean modifierStatut(int idCommande, CommandeTransport.Statut statut) throws SQLException {
        String sql = "UPDATE CommandeTransport SET statut_commande=? WHERE id_commande=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, statutVersDb(statut));
            ps.setInt(2, idCommande);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean modifier(CommandeTransport c) throws SQLException {
        String sql = "UPDATE CommandeTransport SET lieu_depart=?, lieu_destination=?, "
                   + "date_livraison_souhaitee_par_client=?, prix_transport=?, statut_commande=?, commentaire=? "
                   + "WHERE id_commande=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, c.getLieuDepart());
            ps.setString(2, c.getLieuDestination());
            ps.setDate(3, c.getDateLivraisonSouhaiteeParClient() != null
                    ? Date.valueOf(c.getDateLivraisonSouhaiteeParClient()) : null);
            ps.setBigDecimal(4, c.getPrixTransport());
            ps.setString(5, statutVersDb(c.getStatutCommande()));
            ps.setString(6, c.getCommentaire());
            ps.setInt(7, c.getIdCommande());
            return ps.executeUpdate() > 0;
        }
    }

    public CommandeTransport trouverParId(int idCommande) throws SQLException {
        String sql = "SELECT * FROM CommandeTransport WHERE id_commande=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public CommandeTransport trouverParNumero(String numero) throws SQLException {
        String sql = "SELECT * FROM CommandeTransport WHERE numero_commande=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public List<CommandeTransport> historiqueClient(int idClient) throws SQLException {
        String sql = "SELECT * FROM CommandeTransport WHERE id_client=? ORDER BY date_commande DESC";
        List<CommandeTransport> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<CommandeTransport> transportsParCamion(int idCamion) throws SQLException {
        String sql = "SELECT c.* FROM CommandeTransport c "
                   + "JOIN Affectation a ON a.id_commande = c.id_commande "
                   + "WHERE a.id_camion=? ORDER BY c.date_commande DESC";
        List<CommandeTransport> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCamion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<CommandeTransport> parPeriode(LocalDate debut, LocalDate fin, boolean parDateLivraison) throws SQLException {
        String colonne = parDateLivraison ? "date_livraison_souhaitee_par_client" : "date_commande";
        String sql = "SELECT * FROM CommandeTransport WHERE " + colonne + " BETWEEN ? AND ? ORDER BY " + colonne;
        List<CommandeTransport> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<CommandeTransport> parStatut(CommandeTransport.Statut statut) throws SQLException {
        String sql = "SELECT * FROM CommandeTransport WHERE statut_commande=? ORDER BY date_commande DESC";
        List<CommandeTransport> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, statutVersDb(statut));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<CommandeTransport> listerTout() throws SQLException {
        String sql = "SELECT * FROM CommandeTransport ORDER BY date_commande DESC";
        List<CommandeTransport> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    public static String statutVersDb(CommandeTransport.Statut statut) {
        switch (statut) {
            case CONFIRMEE: return "Confirmee";
            case EN_COURS: return "En cours";
            case LIVREE: return "Livree";
            case ANNULEE: return "Annulee";
            default: return "En attente";
        }
    }

    private static CommandeTransport.Statut statutDepuisDb(String statut) {
        if ("Confirmee".equalsIgnoreCase(statut)) return CommandeTransport.Statut.CONFIRMEE;
        if ("En cours".equalsIgnoreCase(statut)) return CommandeTransport.Statut.EN_COURS;
        if ("Livree".equalsIgnoreCase(statut)) return CommandeTransport.Statut.LIVREE;
        if ("Annulee".equalsIgnoreCase(statut)) return CommandeTransport.Statut.ANNULEE;
        return CommandeTransport.Statut.EN_ATTENTE;
    }

    private CommandeTransport mapper(ResultSet rs) throws SQLException {
        CommandeTransport c = new CommandeTransport();
        c.setIdCommande(rs.getInt("id_commande"));
        c.setNumeroCommande(rs.getString("numero_commande"));
        c.setIdClient(rs.getInt("id_client"));
        c.setIdMarchandise(rs.getInt("id_marchandise"));
        c.setLieuDepart(rs.getString("lieu_depart"));
        c.setLieuDestination(rs.getString("lieu_destination"));
        Date dc = rs.getDate("date_commande");
        if (dc != null) c.setDateCommande(dc.toLocalDate());
        Date dl = rs.getDate("date_livraison_souhaitee_par_client");
        if (dl != null) c.setDateLivraisonSouhaiteeParClient(dl.toLocalDate());
        c.setPrixTransport(rs.getBigDecimal("prix_transport"));
        c.setStatutCommande(statutDepuisDb(rs.getString("statut_commande")));
        c.setCommentaire(rs.getString("commentaire"));
        return c;
    }
}
