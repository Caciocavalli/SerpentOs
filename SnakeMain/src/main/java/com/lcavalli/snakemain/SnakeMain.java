/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.lcavalli.snakemain;

/**
 *
 * @author l.cavalli_bluefactor
 */
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto di ingresso principale per l'avvio del gioco.
 * Il nome della classe è stato allineato a quello del file: SnakeMain.java
 */
public class SnakeMain {
    public static void main(String[] args) {
        
        // Configurazione dell'aspetto grafico nativo del sistema operativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // In caso di errore, Java utilizzerà lo stile standard di default
        }

        // Avvio sicuro dell'interfaccia grafica sul canale dedicato (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            MainFrame finestra = new MainFrame();
            finestra.setVisible(true);
        });
    }
}