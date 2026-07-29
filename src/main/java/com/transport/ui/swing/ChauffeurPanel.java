package com.transport.ui.swing;

import com.transport.dao.ChauffeurDAO;
import com.transport.model.Chauffeur;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ChauffeurPanel extends JPanel {

    private final ChauffeurDAO chauffeurDAO = new ChauffeurDAO();
    private final DefaultTableModel modele;
    private final JTable table;
    private final JCheckBox seulementDisponibles = new JCheckBox("Disponibles uniquement");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ChauffeurPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = new DefaultTableModel(new Object[]{"ID", "Nom", "Prenom", "Telephone", "Permis", "Embauche", "Statut"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(modele);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier statut");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifierStatut());
        btnSupprimer.addActionListener(e -> supprimer());
        btnActualiser.addActionListener(e -> actualiser());
        seulementDisponibles.addActionListener(e -> actualiser());

        barreOutils.add(btnAjouter);
        barreOutils.add(btnModifier);
        barreOutils.add(btnSupprimer);
        barreOutils.add(btnActualiser);
        barreOutils.add(seulementDisponibles);

        add(barreOutils, BorderLayout.NORTH);
        actualiser();
    }

    private void actualiser() {
        try {
            List<Chauffeur> chauffeurs = seulementDisponibles.isSelected()
                    ? chauffeurDAO.listerDisponibles() : chauffeurDAO.listerTout();
            modele.setRowCount(0);
            for (Chauffeur c : chauffeurs) {
                modele.addRow(new Object[]{
                        c.getIdChauffeur(), c.getNomChauffeur(), c.getPrenomChauffeur(), c.getTelephoneChauffeur(),
                        c.getPermisNumero(), c.getDateEmbauche(), c.getStatut()
                });
            }
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void ajouter() {
        Map<String, String> v = FormDialog.afficher(this, "Nouveau chauffeur",
                new String[]{"Nom", "Prenom", "Telephone", "Numero permis", "Date embauche (yyyy-MM-dd)"}, null);
        if (v == null) return;
        try {
            LocalDate date = LocalDate.parse(v.get("Date embauche (yyyy-MM-dd)"), FMT);
            Chauffeur ch = new Chauffeur(v.get("Nom"), v.get("Prenom"), v.get("Telephone"),
                    v.get("Numero permis"), date);
            chauffeurDAO.creer(ch);
            actualiser();
        } catch (java.time.format.DateTimeParseException e) {
            FormDialog.erreur(this, "Format de date invalide, utilise yyyy-MM-dd.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void modifierStatut() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne un chauffeur."); return; }
        int id = (int) modele.getValueAt(ligne, 0);

        String[] options = {"Disponible", "En Mission", "Absent"};
        String choix = (String) JOptionPane.showInputDialog(this, "Nouveau statut :", "Modifier statut",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choix == null) return;

        try {
            Chauffeur ch = chauffeurDAO.trouverParId(id);
            if (ch == null) return;
            if (choix.equals("Disponible")) ch.setStatut(Chauffeur.Statut.DISPONIBLE);
            else if (choix.equals("En Mission")) ch.setStatut(Chauffeur.Statut.EN_MISSION);
            else ch.setStatut(Chauffeur.Statut.ABSENT);
            chauffeurDAO.modifier(ch);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne un chauffeur."); return; }
        int id = (int) modele.getValueAt(ligne, 0);
        if (!FormDialog.confirmer(this, "Supprimer ce chauffeur ?")) return;
        try {
            chauffeurDAO.supprimer(id);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
