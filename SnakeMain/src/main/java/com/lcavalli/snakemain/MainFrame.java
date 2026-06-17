/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lcavalli.snakemain;

/**
 *
 * @author l.cavalli_bluefactor
 */
import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Il mio favoloso Snake in Java!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Costruiamo e agganciamo il pannello di gioco sul pavimento del JFrame
        GamePanel pannelloGioco = new GamePanel();
        add(pannelloGioco);

        // Il metodo pack() adatta al millimetro la dimensione della finestra 
        // in base al pannello interno (garantendo i 600x600 pixel netti di gioco)
        pack(); 
        
        setResizable(false); // Blocchiamo il ridimensionamento della finestra
        setLocationRelativeTo(null); // Centriamo la finestra nello schermo dell'utente
    }
}