package com.transport.ui.swing;

import com.transport.dao.FactureDAO;
import com.transport.model.Facture;
import com.transport.model.Paiement;
import com.transport.service.FactureService;
import com.transport.service.PaiementService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class PaiementFacturePanel extends JPanel {

    private final PaiementService paiementService = new PaiementService();
    private final FactureService factureService = new FactureService();
    private final FactureDAO factureDAO = new FactureDAO();

    private final DefaultTableModel modelePaiements;
    private final DefaultTableModel modeleFactures;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public PaiementFacturePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelePaiements = new DefaultTableModel(new Object[]{"ID", "Numero", "IdCommande", "Date", "Montant", "Mode", "Reference", "Statut"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        modeleFactures = new DefaultTableModel(new Object[]{"ID", "Numero", "IdCommande", "Date edition", "Montant total", "Fichier"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable tablePaiements = new JTable(modelePaiements);
        JTable tableFactures = new JTable(modeleFactures);

        JPanel panelHaut = new JPanel(new BorderLayout());
        panelHaut.add(new JLabel(" Paiements"), BorderLayout.NORTH);
        panelHaut.add(new JScrollPane(tablePaiements), BorderLayout.CENTER);

        JPanel panelBas = new JPanel(new BorderLayout());
        panelBas.add(new JLabel(" Factures"), BorderLayout.NORTH);
        panelBas.add(new JScrollPane(tableFactures), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelHaut, panelBas);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPaiement = new JButton("Enregistrer paiement");
        JButton btnFacture = new JButton("Editer facture");
        JButton btnHistoCommande = new JButton("Historique par commande");
        JButton btnHistoClient = new JButton("Historique par client");

        btnPaiement.addActionListener(e -> enregistrerPaiement());
        btnFacture.addActionListener(e -> editerFacture());
        btnHistoCommande.addActionListener(e -> historiqueParCommande());
        btnHistoClient.addActionListener(e -> historiqueParClient());

        barreOutils.add(btnPaiement);
        barreOutils.add(btnFacture);
        barreOutils.add(btnHistoCommande);
        barreOutils.add(btnHistoClient);

        add(barreOutils, BorderLayout.NORTH);
    }

    private void enregistrerPaiement() {
        Map<String, String> v = FormDialog.afficher(this, "Enregistrer un paiement",
                new String[]{"Numero paiement", "ID commande", "Date paiement (yyyy-MM-dd)", "Montant", "Mode de paiement", "Reference transaction"}, null);
        if (v == null) return;
        try {
            LocalDate date = LocalDate.parse(v.get("Date paiement (yyyy-MM-dd)"), FMT);
            Paiement p = paiementService.enregistrerPaiement(v.get("Numero paiement"), Integer.parseInt(v.get("ID commande")),
                    date, new BigDecimal(v.get("Montant")), v.get("Mode de paiement"), v.get("Reference transaction"));
            FormDialog.info(this, "Paiement enregistre. Statut : " + p.getStatutPaiement());
            remplirPaiements(paiementService.historiqueParCommande(p.getIdCommande()));
        } catch (java.time.format.DateTimeParseException e) {
            FormDialog.erreur(this, "Format de date invalide, utilise yyyy-MM-dd.");
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID commande et montant doivent etre des nombres.");
        } catch (IllegalArgumentException e) {
            FormDialog.erreur(this, e.getMessage());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void editerFacture() {
        Map<String, String> v = FormDialog.afficher(this, "Editer une facture",
                new String[]{"Numero facture", "ID commande"}, null);
        if (v == null) return;
        try {
            int idCommande = Integer.parseInt(v.get("ID commande"));
            Facture f = factureService.editerFacture(v.get("Numero facture"), idCommande);
            FormDialog.info(this, "Facture editee : " + f.getFichierPdf());
            remplirFactures(factureDAO.parCommande(idCommande));
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID commande doit etre un nombre.");
        } catch (IllegalArgumentException e) {
            FormDialog.erreur(this, e.getMessage());
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        } catch (IOException e) {
            FormDialog.erreur(this, "Erreur lors de l'ecriture du fichier facture : " + e.getMessage());
        }
    }

    private void historiqueParCommande() {
        String idStr = JOptionPane.showInputDialog(this, "ID commande :");
        if (idStr == null || idStr.isBlank()) return;
        try {
            int id = Integer.parseInt(idStr.trim());
            remplirPaiements(paiementService.historiqueParCommande(id));
            remplirFactures(factureDAO.parCommande(id));
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID invalide.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void historiqueParClient() {
        String idStr = JOptionPane.showInputDialog(this, "ID client :");
        if (idStr == null || idStr.isBlank()) return;
        try {
            remplirPaiements(paiementService.historiqueParClient(Integer.parseInt(idStr.trim())));
            modeleFactures.setRowCount(0);
        } catch (NumberFormatException e) {
            FormDialog.erreur(this, "ID invalide.");
        } catch (SQLException e) {
            FormDialog.erreur(this, "Erreur base de donnees : " + e.getMessage());
        }
    }

    private void remplirPaiements(java.util.List<Paiement> paiements) {
        modelePaiements.setRowCount(0);
        for (Paiement p : paiements) {
            modelePaiements.addRow(new Object[]{
                    p.getIdPaiement(), p.getNumeroPaiement(), p.getIdCommande(), p.getDatePaiement(),
                    p.getMontant(), p.getModePaiement(), p.getReferenceTransaction(), p.getStatutPaiement()
            });
        }
    }

    private void remplirFactures(java.util.List<Facture> factures) {
        modeleFactures.setRowCount(0);
        for (Facture f : factures) {
            modeleFactures.addRow(new Object[]{
                    f.getIdFacture(), f.getNumeroFacture(), f.getIdCommande(), f.getDateEdition(),
                    f.getMontantTotal(), f.getFichierPdf()
            });
        }
    }
}
