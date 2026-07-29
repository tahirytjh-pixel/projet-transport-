package com.transport.ui.swing;

import com.transport.dao.CamionDAO;
import com.transport.model.Camion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class CamionPanel extends JPanel {

    private final CamionDAO camionDAO = new CamionDAO();
    private final DefaultTableModel modele;
    private final JTable table;
    private final JCheckBox seulementDisponibles = new JCheckBox("Disponibles uniquement");

    public CamionPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = new DefaultTableModel(new Object[]{"ID", "Numero", "Immatriculation", "Type", "Capacite (t)", "Volume (m3)", "Statut"}, 0) {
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
            List<Camion> camions = seulementDisponibles.isSelected()
                    ? camionDAO.listerDisponibles() : camionDAO.listerTout();
            modele.setRowCount(0);
            for (Camion c : camions) {
                modele.addRow(new Object[]{
                        c.getIdCamion(), c.getNumeroCamion(), c.getImmatriculation(), c.getTypeCamion(),
                        c.getCapaciteTonnes(), c.getVolumeM3(), c.getStatutCamion()
                });
            }
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void ajouter() {
        Map<String, String> v = FormDialog.afficher(this, "Nouveau camion",
                new String[]{"Numero camion", "Immatriculation", "Type", "Capacite (tonnes)", "Volume (m3)"}, null);
        if (v == null) return;
        try {
            Camion c = new Camion(v.get("Numero camion"), v.get("Immatriculation"), v.get("Type"),
                    new BigDecimal(v.get("Capacite (tonnes)")), new BigDecimal(v.get("Volume (m3)")));
            camionDAO.creer(c);
            actualiser();
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "Capacite et volume doivent etre des nombres.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void modifierStatut() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne un camion."); return; }
        int idCamion = (int) modele.getValueAt(ligne, 0);

        String[] options = {"disponible", "en mission", "en reparation"};
        String choix = (String) JOptionPane.showInputDialog(this, "Nouveau statut :", "Modifier statut",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choix == null) return;

        try {
            Camion c = camionDAO.trouverParId(idCamion);
            if (c == null) return;
            if (choix.equals("disponible")) c.setStatutCamion(Camion.Statut.DISPONIBLE);
            else if (choix.equals("en mission")) c.setStatutCamion(Camion.Statut.EN_MISSION);
            else c.setStatutCamion(Camion.Statut.EN_REPARATION);
            camionDAO.modifier(c);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne un camion."); return; }
        int idCamion = (int) modele.getValueAt(ligne, 0);
        if (!FormDialog.confirmer(this, "Supprimer ce camion ?")) return;
        try {
            camionDAO.supprimer(idCamion);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
