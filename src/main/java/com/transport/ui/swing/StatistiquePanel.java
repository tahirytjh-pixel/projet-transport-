package com.transport.ui.swing;

import com.transport.model.CommandeTransport;
import com.transport.service.StatistiqueService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StatistiquePanel extends JPanel {

    private final StatistiqueService statistiqueService = new StatistiqueService();
    private final JTextArea zoneResultat = new JTextArea();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public StatistiquePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        zoneResultat.setEditable(false);
        zoneResultat.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(zoneResultat), BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnPeriode = new JButton("Transports entre deux dates");
        JButton btnLivrees = new JButton("Marchandises livrees");
        JButton btnEnCours = new JButton("Transports en cours");
        JButton btnCA = new JButton("CA par annee");
        JButton btnCAMensuel = new JButton("CA par mois");
        JButton btnClassementNb = new JButton("Classement clients (nb commandes)");
        JButton btnClassementCA = new JButton("Classement clients (CA)");
        JButton btnClassementCamions = new JButton("Classement camions");

        btnPeriode.addActionListener(e -> transportsEntreDeuxDates());
        btnLivrees.addActionListener(e -> marchandisesLivrees());
        btnEnCours.addActionListener(e -> transportsEnCours());
        btnCA.addActionListener(e -> chiffreAffairesAnnuel());
        btnCAMensuel.addActionListener(e -> chiffreAffairesMensuel());
        btnClassementNb.addActionListener(e -> classementClientsNb());
        btnClassementCA.addActionListener(e -> classementClientsCA());
        btnClassementCamions.addActionListener(e -> classementCamions());

        ligne1.add(btnPeriode);
        ligne1.add(btnLivrees);
        ligne1.add(btnEnCours);
        ligne1.add(btnCA);
        ligne2.add(btnCAMensuel);
        ligne2.add(btnClassementNb);
        ligne2.add(btnClassementCA);
        ligne2.add(btnClassementCamions);

        barreOutils.add(ligne1);
        barreOutils.add(ligne2);
        add(barreOutils, BorderLayout.NORTH);
    }

    private void afficherCommandes(List<CommandeTransport> commandes) {
        StringBuilder sb = new StringBuilder();
        if (commandes.isEmpty()) sb.append("Aucun resultat.\n");
        for (CommandeTransport c : commandes) sb.append(c).append("\n");
        zoneResultat.setText(sb.toString());
    }

    private void transportsEntreDeuxDates() {
        String debutStr = JOptionPane.showInputDialog(this, "Date debut (yyyy-MM-dd) :");
        if (debutStr == null || debutStr.isBlank()) return;
        String finStr = JOptionPane.showInputDialog(this, "Date fin (yyyy-MM-dd) :");
        if (finStr == null || finStr.isBlank()) return;
        try {
            LocalDate debut = LocalDate.parse(debutStr.trim(), FMT);
            LocalDate fin = LocalDate.parse(finStr.trim(), FMT);
            afficherCommandes(statistiqueService.transportsEntreDeuxDates(debut, fin));
        } catch (Exception e) {
            FormDialog.erreur(this, "Erreur : " + e.getMessage());
        }
    }

    private void marchandisesLivrees() {
        try {
            afficherCommandes(statistiqueService.marchandisesLivrees());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void transportsEnCours() {
        try {
            afficherCommandes(statistiqueService.transportsEnCours());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void chiffreAffairesAnnuel() {
        String anneeStr = JOptionPane.showInputDialog(this, "Annee :");
        if (anneeStr == null || anneeStr.isBlank()) return;
        try {
            int annee = Integer.parseInt(anneeStr.trim());
            zoneResultat.setText("Chiffre d'affaires " + annee + " : " + statistiqueService.chiffreAffairesAnnuel(annee));
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "Annee invalide.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void chiffreAffairesMensuel() {
        String anneeStr = JOptionPane.showInputDialog(this, "Annee :");
        if (anneeStr == null || anneeStr.isBlank()) return;
        try {
            int annee = Integer.parseInt(anneeStr.trim());
            StringBuilder sb = new StringBuilder("CA mensuel " + annee + " :\n");
            for (Object[] ligne : statistiqueService.chiffreAffairesMensuel(annee)) {
                sb.append("Mois ").append(ligne[0]).append(" : ").append(ligne[1]).append("\n");
            }
            zoneResultat.setText(sb.toString());
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "Annee invalide.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void classementClientsNb() {
        try {
            StringBuilder sb = new StringBuilder("Classement clients par nombre de commandes :\n");
            for (Object[] ligne : statistiqueService.classementClientsParNombreCommandes()) {
                sb.append(ligne[0]).append(" : ").append(ligne[1]).append(" commande(s)\n");
            }
            zoneResultat.setText(sb.toString());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void classementClientsCA() {
        try {
            StringBuilder sb = new StringBuilder("Classement clients par chiffre d'affaires :\n");
            for (Object[] ligne : statistiqueService.classementClientsParCA()) {
                sb.append(ligne[0]).append(" : ").append(ligne[1]).append("\n");
            }
            zoneResultat.setText(sb.toString());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void classementCamions() {
        try {
            StringBuilder sb = new StringBuilder("Classement camions par utilisation :\n");
            for (Object[] ligne : statistiqueService.classementCamionsParUtilisation()) {
                sb.append(ligne[0]).append(" : ").append(ligne[1]).append(" affectation(s)\n");
            }
            zoneResultat.setText(sb.toString());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
