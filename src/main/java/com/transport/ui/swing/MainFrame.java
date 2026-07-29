package com.transport.ui.swing;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Gestion de transport de marchandises - Projet 7");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Clients", new ClientPanel());
        onglets.addTab("Camions", new CamionPanel());
        onglets.addTab("Chauffeurs", new ChauffeurPanel());
        onglets.addTab("Marchandises", new MarchandisePanel());
        onglets.addTab("Commandes", new CommandePanel());
        onglets.addTab("Affectations", new AffectationPanel());
        onglets.addTab("Paiements & Factures", new PaiementFacturePanel());
        onglets.addTab("Statistiques", new StatistiquePanel());

        setContentPane(onglets);
    }
}
