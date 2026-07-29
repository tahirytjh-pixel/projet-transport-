package com.transport.dao;

import com.transport.model.Client;
import com.transport.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public Client creer(Client client) throws SQLException {
        String sql = "INSERT INTO Client (numero_client, nom_client, adresse, email, telephone, bloque) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getNumeroClient());
            ps.setString(2, client.getNomClient());
            ps.setString(3, client.getAdresse());
            ps.setString(4, client.getEmail());
            ps.setString(5, client.getTelephone());
            ps.setBoolean(6, client.isBloque());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) client.setIdClient(rs.getInt(1));
            }
        }
        return client;
    }

    public boolean modifier(Client client) throws SQLException {
        String sql = "UPDATE Client SET numero_client=?, nom_client=?, adresse=?, email=?, telephone=?, bloque=? "
                   + "WHERE id_client=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, client.getNumeroClient());
            ps.setString(2, client.getNomClient());
            ps.setString(3, client.getAdresse());
            ps.setString(4, client.getEmail());
            ps.setString(5, client.getTelephone());
            ps.setBoolean(6, client.isBloque());
            ps.setInt(7, client.getIdClient());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int idClient) throws SQLException {
        String sql = "DELETE FROM Client WHERE id_client=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            return ps.executeUpdate() > 0;
        }
    }

    public Client trouverParId(int idClient) throws SQLException {
        String sql = "SELECT * FROM Client WHERE id_client=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public Client trouverParNumero(String numeroClient) throws SQLException {
        String sql = "SELECT * FROM Client WHERE numero_client=?";
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, numeroClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapper(rs);
            }
        }
        return null;
    }

    public List<Client> rechercherParNom(String nom) throws SQLException {
        String sql = "SELECT * FROM Client WHERE nom_client LIKE ?";
        List<Client> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + nom + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultats.add(mapper(rs));
            }
        }
        return resultats;
    }

    public List<Client> listerTout() throws SQLException {
        String sql = "SELECT * FROM Client ORDER BY nom_client";
        List<Client> resultats = new ArrayList<>();
        try (Connection cnx = ConnexionBD.getConnection();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) resultats.add(mapper(rs));
        }
        return resultats;
    }

    private Client mapper(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setNumeroClient(rs.getString("numero_client"));
        c.setNomClient(rs.getString("nom_client"));
        c.setAdresse(rs.getString("adresse"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        c.setBloque(rs.getBoolean("bloque"));
        return c;
    }
}
