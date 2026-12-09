package com.sirela;

import com.sirela.view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Look and feel sistem gagal dimuat: " + e.getMessage());
            }
            new MainFrame().setVisible(true);
        });
    }
}
