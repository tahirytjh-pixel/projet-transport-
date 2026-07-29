package com.transport.ui.swing;

import com.transport.dao.AffectationDAO;
import com.transport.model.Affectation;
import com.transport.service.AffectationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class AffectationPanel extends JPanel {

    private final AffectationService affectationService = new AffectationService();
    private final AffectationDAO affectationDAO = new AffectationDAO();
    private final DefaultTableModel modele;
    private final JTable table;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AffectationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = new DefaultTableModel(new Object[]{"ID", "IdCommande", "IdCamion", "IdChauffeur",
                "Depart reel", "Livr. prevue", "Livr. reelle", "Statut"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(modele);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAffecter = new JButton("Affecter camion+chauffeur");
        JButton btnDemarrer = new JButton("Demarrer mission");
        JButton btnTerminer = new JButton("Terminer mission");
        JButton btnActualiser = new JButton("Actualiser");

        btnAffecter.addActionListener(e -> affecter());
        btnDemarrer.addActionListener(e -> demarrer());
        btnTerminer.addActionListener(e -> terminer());
        btnActualiser.addActionListener(e -> actualiser());

        barreOutils.add(btnAffecter);
        barreOutils.add(btnDemarrer);
        barreOutils.add(btnTerminer);
        barreOutils.add(btnActualiser);

        add(barreOutils, BorderLayout.NORTH);

        JLabel note = new JLabel("Regles verifiees automatiquement : non-double-affectation camion/chauffeur, capacite du camion.");
        note.setForeground(Color.DARK_GRAY);
        add(note, BorderLayout.SOUTH);

        actualiser();
    }

    private void actualiser() {
        try {
            modele.setRowCount(0);
            for (Affectation a : affectationDAO.listerTout()) {
                modele.addRow(new Object[]{
                        a.getIdAffectation(), a.getIdCommande(), a.getIdCamion(), a.getIdChauffeur(),
                        a.getDateDepartReelle(), a.getDateLivraisonPrevue(), a.getDateLivraisonReelle(),
                        a.getStatutLivraison()
                });
            }
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void affecter() {
        Map<String, String> v = FormDialog.afficher(this, "Nouvelle affectation",
                new String[]{"ID commande", "ID camion", "ID chauffeur", "Date livraison prevue (yyyy-MM-dd HH:mm)"}, null);
        if (v == null) return;
        try {
            LocalDateTime dlp = LocalDateTime.parse(v.get("Date livraison prevue (yyyy-MM-dd HH:mm)"), FMT);
            affectationService.affecter(Integer.parseInt(v.get("ID commande")), Integer.parseInt(v.get("ID camion")),
                    Integer.parseInt(v.get("ID chauffeur")), dlp);
            actualiser();
        } catch (java.time.format.DateTimeParseException e) {
            FormDialog.erreur(this, "Format de date invalide, utilise yyyy-MM-dd HH:mm.");
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "Les ID doivent etre des nombres.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            FormDialog.erreur(this, "Regle de gestion : " + e.getMessage());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void demarrer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne une affectation."); return; }
        int idAffectation = (int) modele.getValueAt(ligne, 0);
        int idCommande = (int) modele.getValueAt(ligne, 1);
        try {
            affectationService.demarrerMission(idAffectation, idCommande);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void terminer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne une affectation."); return; }
        int idAffectation = (int) modele.getValueAt(ligne, 0);
        int idCommande = (int) modele.getValueAt(ligne, 1);
        int idCamion = (int) modele.getValueAt(ligne, 2);
        int idChauffeur = (int) modele.getValueAt(ligne, 3);

        String dateStr = JOptionPane.showInputDialog(this, "Date livraison reelle (yyyy-MM-dd HH:mm) :");
        if (dateStr == null || dateStr.isBlank()) return;
        try {
            LocalDateTime dlr = LocalDateTime.parse(dateStr.trim(), FMT);
            Affectation existante = affectationDAO.trouverParId(idAffectation);
            affectationService.terminerMission(idAffectation, idCommande, idCamion, idChauffeur,
                    existante != null ? existante.getDateDepartReelle() : null, dlr);
            actualiser();
        } catch (java.time.format.DateTimeParseException e) {
            FormDialog.erreur(this, "Format de date invalide, utilise yyyy-MM-dd HH:mm.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            FormDialog.erreur(this, "Regle de gestion : " + e.getMessage());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
