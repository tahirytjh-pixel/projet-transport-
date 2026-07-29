package com.transport.ui.swing;

import com.transport.dao.MarchandiseDAO;
import com.transport.model.Marchandise;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class MarchandisePanel extends JPanel {

    private final MarchandiseDAO marchandiseDAO = new MarchandiseDAO();
    private final DefaultTableModel modele;
    private final JTable table;

    public MarchandisePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modele = new DefaultTableModel(new Object[]{"ID", "Numero", "Designation", "Poids (kg)", "Volume (m3)", "Type", "Instructions"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(modele);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnActualiser.addActionListener(e -> actualiser());

        barreOutils.add(btnAjouter);
        barreOutils.add(btnModifier);
        barreOutils.add(btnSupprimer);
        barreOutils.add(btnActualiser);

        add(barreOutils, BorderLayout.NORTH);
        actualiser();
    }

    private void actualiser() {
        try {
            List<Marchandise> liste = marchandiseDAO.listerTout();
            modele.setRowCount(0);
            for (Marchandise m : liste) {
                modele.addRow(new Object[]{
                        m.getIdMarchandise(), m.getNumeroMarchandise(), m.getDesignation(),
                        m.getPoidsKg(), m.getVolumeM3(), m.getTypeMarchandise(), m.getInstructionsParticulieres()
                });
            }
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void ajouter() {
        String[] labels = {"Numero marchandise", "Designation", "Poids (kg)", "Volume (m3)",
                "Type (alimentaire/fragile/standard/dangereuse)", "Instructions particulieres"};
        Map<String, String> v = FormDialog.afficher(this, "Nouvelle marchandise", labels, null);
        if (v == null) return;
        try {
            BigDecimal poids = new BigDecimal(v.get("Poids (kg)"));
            if (poids.compareTo(BigDecimal.ZERO) <= 0) {
                FormDialog.erreur(this, "Regle de gestion : le poids doit etre > 0.");
                return;
            }
            Marchandise.Type type = Marchandise.Type.valueOf(
                    v.get("Type (alimentaire/fragile/standard/dangereuse)").trim().toUpperCase());
            Marchandise m = new Marchandise(v.get("Numero marchandise"), v.get("Designation"), poids,
                    new BigDecimal(v.get("Volume (m3)")), type, v.get("Instructions particulieres"));
            marchandiseDAO.creer(m);
            actualiser();
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "Poids et volume doivent etre des nombres.");
        } catch (IllegalArgumentException e) {
            FormDialog.erreur(this, "Type invalide. Valeurs possibles : alimentaire, fragile, standard, dangereuse.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void modifier() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne une marchandise."); return; }
        int id = (int) modele.getValueAt(ligne, 0);
        try {
            Marchandise m = marchandiseDAO.trouverParId(id);
            if (m == null) return;

            String[] labels = {"Numero marchandise", "Designation", "Poids (kg)", "Volume (m3)",
                    "Type (alimentaire/fragile/standard/dangereuse)", "Instructions particulieres"};
            String[] valeurs = {m.getNumeroMarchandise(), m.getDesignation(), m.getPoidsKg().toString(),
                    m.getVolumeM3().toString(), m.getTypeMarchandise().name().toLowerCase(), m.getInstructionsParticulieres()};

            Map<String, String> v = FormDialog.afficher(this, "Modifier marchandise", labels, valeurs);
            if (v == null) return;

            BigDecimal poids = new BigDecimal(v.get("Poids (kg)"));
            if (poids.compareTo(BigDecimal.ZERO) <= 0) {
                FormDialog.erreur(this, "Regle de gestion : le poids doit etre > 0.");
                return;
            }
            m.setNumeroMarchandise(v.get("Numero marchandise"));
            m.setDesignation(v.get("Designation"));
            m.setPoidsKg(poids);
            m.setVolumeM3(new BigDecimal(v.get("Volume (m3)")));
            m.setTypeMarchandise(Marchandise.Type.valueOf(
                    v.get("Type (alimentaire/fragile/standard/dangereuse)").trim().toUpperCase()));
            m.setInstructionsParticulieres(v.get("Instructions particulieres"));
            marchandiseDAO.modifier(m);
            actualiser();
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "Poids et volume doivent etre des nombres.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { FormDialog.erreur(this, "Selectionne une marchandise."); return; }
        int id = (int) modele.getValueAt(ligne, 0);
        if (!FormDialog.confirmer(this, "Supprimer cette marchandise ?")) return;
        try {
            marchandiseDAO.supprimer(id);
            actualiser();
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }
}
