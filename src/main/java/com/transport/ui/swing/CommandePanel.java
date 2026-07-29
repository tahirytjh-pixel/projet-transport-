package com.transport.ui.swing;

import com.transport.dao.AffectationDAO;
import com.transport.model.CommandeTransport;
import com.transport.service.CommandeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class CommandePanel extends JPanel {

    private final CommandeService commandeService = new CommandeService();
    private final AffectationDAO affectationDAO = new AffectationDAO();
    private final DefaultTableModel modele;
    private final JTable table;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public CommandePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = new DefaultTableModel(new Object[]{"ID", "Numero", "IdClient", "IdMarch.", "Depart", "Destination",
                "Date cmd", "Date livr. souh.", "Prix", "Statut"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(modele);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Creer commande");
        JButton btnAnnuler = new JButton("Annuler commande");
        JButton btnStatut = new JButton("Changer statut");
        JButton btnActualiser = new JButton("Tout afficher");
        JButton btnHistoriqueClient = new JButton("Historique client");
        JButton btnParCamion = new JButton("Par camion");
        JButton btnParPeriode = new JButton("Par periode");

        btnAjouter.addActionListener(e -> creer());
        btnAnnuler.addActionListener(e -> annuler());
        btnStatut.addActionListener(e -> changerStatut());
        btnActualiser.addActionListener(e -> actualiser());
        btnHistoriqueClient.addActionListener(e -> historiqueClient());
        btnParCamion.addActionListener(e -> parCamion());
        btnParPeriode.addActionListener(e -> parPeriode());

        for (JButton b : new JButton[]{btnAjouter, btnAnnuler, btnStatut, btnActualiser,
                btnHistoriqueClient, btnParCamion, btnParPeriode}) {
            barreOutils.add(b);
        }

        add(barreOutils, BorderLayout.NORTH);
        actualiser();
    }

    private void actualiser() {
        try {
            remplirTable(commandeService.listerTout());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void remplirTable(List<CommandeTransport> commandes) {
        modele.setRowCount(0);
        for (CommandeTransport c : commandes) {
            modele.addRow(new Object[]{
                    c.getIdCommande(), c.getNumeroCommande(), c.getIdClient(), c.getIdMarchandise(),
                    c.getLieuDepart(), c.getLieuDestination(), c.getDateCommande(),
                    c.getDateLivraisonSouhaiteeParClient(), c.getPrixTransport(), c.getStatutCommande()
            });
        }
    }

    private void creer() {
        String[] labels = {"Numero commande", "ID client", "ID marchandise", "Lieu depart", "Lieu destination",
                "Date commande (yyyy-MM-dd)", "Date livraison souhaitee (yyyy-MM-dd)", "Prix transport", "Commentaire"};
        Map<String, String> v = FormDialog.afficher(this, "Nouvelle commande de transport", labels, null);
        if (v == null) return;
        try {
            LocalDate dc = LocalDate.parse(v.get("Date commande (yyyy-MM-dd)"), FMT);
            LocalDate dl = LocalDate.parse(v.get("Date livraison souhaitee (yyyy-MM-dd)"), FMT);
            if (dc.isAfter(dl)) {
                FormDialog.erreur(this, "Regle de gestion : la date de livraison souhaitee doit etre >= date de commande.");
                return;
            }
            commandeService.creerCommande(v.get("Numero commande"), Integer.parseInt(v.get("ID client")),
                    Integer.parseInt(v.get("ID marchandise")), v.get("Lieu depart"), v.get("Lieu destination"),
                    dc, dl, new BigDecimal(v.get("Prix transport")), v.get("Commentaire"));
            actualiser();
        } catch (java.time.format.DateTimeParseException e) {
            FormDialog.erreur(this, "Format de date invalide, utilise yyyy-MM-dd.");
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID client/marchandise et prix doivent etre des nombres.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            FormDialog.erreur(this, "Regle de gestion : " + e.getMessage());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void annuler() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne une commande."); return; }
        int id = (int) modele.getValueAt(ligne, 0);
        if (!FormDialog.confirmer(this, "Annuler cette commande ?")) return;
        try {
            commandeService.annulerCommande(id, affectationDAO);
            actualiser();
        } catch (IllegalArgumentException | IllegalStateException e) {
            FormDialog.erreur(this, "Regle de gestion : " + e.getMessage());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void changerStatut() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne une commande."); return; }
        int id = (int) modele.getValueAt(ligne, 0);

        String[] options = {"En attente", "Confirmee", "En cours", "Livree", "Annulee"};
        String choix = (String) JOptionPane.showInputDialog(this, "Nouveau statut :", "Changer statut",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choix == null) return;

        CommandeTransport.Statut statut;
        switch (choix) {
            case "Confirmee": statut = CommandeTransport.Statut.CONFIRMEE; break;
            case "En cours": statut = CommandeTransport.Statut.EN_COURS; break;
            case "Livree": statut = CommandeTransport.Statut.LIVREE; break;
            case "Annulee": statut = CommandeTransport.Statut.ANNULEE; break;
            default: statut = CommandeTransport.Statut.EN_ATTENTE;
        }
        try {
            commandeService.changerStatut(id, statut);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void historiqueClient() {
        String idStr = JOptionPane.showInputDialog(this, "ID client :");
        if (idStr == null || idStr.isBlank()) return;
        try {
            remplirTable(commandeService.historiqueClient(Integer.parseInt(idStr.trim())));
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID invalide.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void parCamion() {
        String idStr = JOptionPane.showInputDialog(this, "ID camion :");
        if (idStr == null || idStr.isBlank()) return;
        try {
            remplirTable(commandeService.transportsParCamion(Integer.parseInt(idStr.trim())));
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID invalide.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void parPeriode() {
        Map<String, String> v = FormDialog.afficher(this, "Transports par periode",
                new String[]{"Date debut (yyyy-MM-dd)", "Date fin (yyyy-MM-dd)"}, null);
        if (v == null) return;
        try {
            LocalDate debut = LocalDate.parse(v.get("Date debut (yyyy-MM-dd)"), FMT);
            LocalDate fin = LocalDate.parse(v.get("Date fin (yyyy-MM-dd)"), FMT);
            remplirTable(commandeService.parPeriode(debut, fin, false));
        } catch (java.time.format.DateTimeParseException e) {
            FormDialog.erreur(this, "Format de date invalide, utilise yyyy-MM-dd.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
