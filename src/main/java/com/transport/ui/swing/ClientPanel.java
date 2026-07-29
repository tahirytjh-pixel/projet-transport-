package com.transport.ui.swing;

import com.transport.model.Client;
import com.transport.service.ClientService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ClientPanel extends JPanel {

    private final ClientService clientService = new ClientService();
    private final DefaultTableModel modele;
    private final JTable table;
    private final JTextField champRecherche = new JTextField(15);

    public ClientPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = new DefaultTableModel(new Object[]{"ID", "Numero", "Nom", "Adresse", "Email", "Telephone", "Bloque"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(modele);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");
        JButton btnRechercher = new JButton("Rechercher");

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnActualiser.addActionListener(e -> { champRecherche.setText(""); actualiser(); });
        btnRechercher.addActionListener(e -> rechercher());

        barreOutils.add(btnAjouter);
        barreOutils.add(btnModifier);
        barreOutils.add(btnSupprimer);
        barreOutils.add(btnActualiser);
        barreOutils.add(new JLabel("   Nom :"));
        barreOutils.add(champRecherche);
        barreOutils.add(btnRechercher);

        add(barreOutils, BorderLayout.NORTH);
        actualiser();
    }

    private void actualiser() {
        try {
            remplirTable(clientService.listerTout());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void rechercher() {
        String nom = champRecherche.getText().trim();
        if (nom.isEmpty()) { actualiser(); return; }
        try {
            remplirTable(clientService.rechercherParNom(nom));
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void remplirTable(List<Client> clients) {
        modele.setRowCount(0);
        for (Client c : clients) {
            modele.addRow(new Object[]{
                    c.getIdClient(), c.getNumeroClient(), c.getNomClient(),
                    c.getAdresse(), c.getEmail(), c.getTelephone(), c.isBloque() ? "Oui" : "Non"
            });
        }
    }

    private void ajouter() {
        Map<String, String> v = FormDialog.afficher(this, "Nouveau client",
                new String[]{"Numero client", "Nom", "Adresse", "Email", "Telephone"}, null);
        if (v == null) return;
        try {
            clientService.creerClient(v.get("Numero client"), v.get("Nom"), v.get("Adresse"),
                    v.get("Email"), v.get("Telephone"));
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        } catch (IllegalArgumentException e) {
            FormDialog.erreur(this, e.getMessage());
        }
    }

    private void modifier() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne un client dans la liste."); return; }
        int idClient = (int) modele.getValueAt(ligne, 0);
        try {
            Client c = clientService.trouverParId(idClient);
            if (c == null) { FormDialog.erreur(this, "Client introuvable."); return; }

            Map<String, String> v = FormDialog.afficher(this, "Modifier client",
                    new String[]{"Numero client", "Nom", "Adresse", "Email", "Telephone"},
                    new String[]{c.getNumeroClient(), c.getNomClient(), c.getAdresse(), c.getEmail(), c.getTelephone()});
            if (v == null) return;

            c.setNumeroClient(v.get("Numero client"));
            c.setNomClient(v.get("Nom"));
            c.setAdresse(v.get("Adresse"));
            c.setEmail(v.get("Email"));
            c.setTelephone(v.get("Telephone"));
            clientService.modifierClient(c);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne un client dans la liste."); return; }
        int idClient = (int) modele.getValueAt(ligne, 0);
        if (!FormDialog.confirmer(this, "Supprimer ce client ?")) return;
        try {
            clientService.supprimerClient(idClient);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
