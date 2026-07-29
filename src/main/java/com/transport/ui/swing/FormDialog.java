package com.transport.ui.swing;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Boite de dialogue generique pour saisir plusieurs champs texte.
 * Evite de dupliquer du code de mise en page pour chaque formulaire (Client, Camion, etc.)
 */
public final class FormDialog {

    private FormDialog() {}

    /**
     * Affiche un formulaire modal avec les labels donnes.
     * @param valeursInitiales peut etre null (champs vides) ou contenir des valeurs par defaut (meme taille que labels)
     * @return une map label -> valeur saisie, ou null si l'utilisateur a annule
     */
    public static Map<String, String> afficher(Component parent, String titre, String[] labels, String[] valeursInitiales) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        JTextField[] champs = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i] + " :"));
            champs[i] = new JTextField(valeursInitiales != null && valeursInitiales[i] != null ? valeursInitiales[i] : "");
            panel.add(champs[i]);
        }

        int resultat = JOptionPane.showConfirmDialog(parent, panel, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultat != JOptionPane.OK_OPTION) return null;

        Map<String, String> valeurs = new LinkedHashMap<>();
        for (int i = 0; i < labels.length; i++) {
            valeurs.put(labels[i], champs[i].getText().trim());
        }
        return valeurs;
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmer(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
