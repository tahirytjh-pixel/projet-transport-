package com.transport;

import com.transport.ui.swing.MainFrame;

import javax.swing.*;

/**
 * Point d'entree pour l'interface graphique Swing.
 * Pour l'interface console, utiliser Main.java (com.transport.Main).
 */
public class MainSwing {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // on garde le look and feel par defaut si celui du systeme n'est pas disponible
            }
            new MainFrame().setVisible(true);
        });
    }
}
