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
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    // Costanti per configurare la griglia geometrica
    private static final int CELL_SIZE = 30;  // Dimensione in pixel di ogni casella
    private static final int GRID_SIZE = 20;  // Numero di caselle (20x20)
    private static final int BOARD_SIZE = CELL_SIZE * GRID_SIZE; // 600x600 pixel totali

    // Variabili di gioco
    private final List<Point> snake = new ArrayList<>(); // Lista di tuple che formano il corpo
    private Point apple;                                 // Posizione attuale della mela
    private Direction direction = Direction.RIGHT;       // Direzione iniziale
    private boolean gameOver = false;
    private boolean running = false;
    private int score = 0;

    private final Timer timer; // Genera un "tic" ad intervalli regolari per muovere il gioco
    private final Random random = new Random();

    public GamePanel() {
        // Configurazione geometrica del pannello
        setPreferredSize(new Dimension(BOARD_SIZE, BOARD_SIZE));
        setBackground(new Color(20, 20, 20)); // Sfondo scuro

        // Mettiamo il pannello in ascolto dei tasti della tastiera
        setFocusable(true);
        addKeyListener(new GestoreTastiera());

        // Il timer scatta ogni 150 millisecondi (regola la velocità dello Snake)
        timer = new Timer(150, this);

        // Prepariamo il tabellone per la prima partita
        iniziaGioco();
    }

    private void iniziaGioco() {
        snake.clear();
        // Generiamo il serpente iniziale lungo 3 blocchi al centro dello schermo
        snake.add(new Point(GRID_SIZE / 2, GRID_SIZE / 2));     // Testa
        snake.add(new Point(GRID_SIZE / 2 - 1, GRID_SIZE / 2)); // Corpo
        snake.add(new Point(GRID_SIZE / 2 - 2, GRID_SIZE / 2)); // Coda

        direction = Direction.RIGHT;
        score = 0;
        gameOver = false;
        running = true;

        generaMela();
        timer.start(); // Accende il ciclo vitale del gioco
    }

    private void generaMela() {
        // Posiziona la mela in una casella casuale della scacchiera
        int x = random.nextInt(GRID_SIZE);
        int y = random.nextInt(GRID_SIZE);
        apple = new Point(x, y);

        // Sicurezza: se la mela compare sopra il corpo del serpente, rigenerala altrove
        if (snake.contains(apple)) {
            generaMela();
        }
    }

    /**
     * Questo metodo viene invocato dal Timer ogni 150ms.
     * Rappresenta il ciclo principale che aggiorna la logica e ridisegna la grafica.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !gameOver) {
            muoviSerpente();
            controllaCollisioni();
        }
        // Chiede a Java di ridisegnare il pannello aggiornato
        repaint();
    }

    private void muoviSerpente() {
        // 1. Individuiamo la testa attuale
        Point testaAttuale = snake.get(0);
        Point nuovaTesta = testaAttuale;

        // 2. Calcoliamo dove si troverà la nuova testa in base alla direzione impostata
        switch (direction) {
            case UP    -> nuovaTesta = new Point(testaAttuale.x(), testaAttuale.y() - 1);
            case DOWN  -> nuovaTesta = new Point(testaAttuale.x(), testaAttuale.y() + 1);
            case LEFT  -> nuovaTesta = new Point(testaAttuale.x() - 1, testaAttuale.y());
            case RIGHT -> nuovaTesta = new Point(testaAttuale.x() + 1, testaAttuale.y());
        }

        // 3. Spingiamo la nuova testa in cima alla lista (indice 0)
        snake.add(0, nuovaTesta);

        // 4. Gestione della crescita o dello spostamento
        if (nuovaTesta.equals(apple)) {
            // Se la nuova testa è sopra la mela, non rimuoviamo la coda: il serpente si allunga!
            score += 10;
            generaMela();
        } else {
            // Se non c'è cibo, eliminiamo l'ultimo elemento della coda per dare l'effetto di movimento
            snake.remove(snake.size() - 1);
        }
    }

    private void controllaCollisioni() {
        Point testa = snake.get(0);

        // Scontro con le quattro pareti esterne della griglia
        if (testa.x() < 0 || testa.x() >= GRID_SIZE || testa.y() < 0 || testa.y() >= GRID_SIZE) {
            fineGioco();
        }

        // Scontro con sé stesso: verifichiamo se il corpo (dall'indice 1 in poi) contiene la testa
        for (int i = 1; i < snake.size(); i++) {
            if (testa.equals(snake.get(i))) {
                fineGioco();
                break;
            }
        }
    }

    private void fineGioco() {
        gameOver = true;
        running = false;
        timer.stop(); // Spegne l'orologio di gioco
    }

    /**
     * Il metodo "pittore": trasforma i dati numerici delle nostre liste in pixel colorati.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Attiva l'anti-aliasing per smussare i bordi di scritte e cerchi
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Disegniamo la mela (Rossa e rotonda)
        g2d.setColor(new Color(230, 50, 50));
        g2d.fillOval(apple.x() * CELL_SIZE + 2, apple.y() * CELL_SIZE + 2, CELL_SIZE - 4, CELL_SIZE - 4);

        // 2. Disegniamo il serpente (Verde sfumato tra testa e corpo)
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            if (i == 0) {
                g2d.setColor(new Color(40, 200, 40)); // Testa verde chiaro
            } else {
                g2d.setColor(new Color(30, 150, 30)); // Corpo verde scuro
            }
            g2d.fillRect(p.x() * CELL_SIZE + 1, p.y() * CELL_SIZE + 1, CELL_SIZE - 2, CELL_SIZE - 2);
        }

        // 3. Disegniamo l'interfaccia utente (Punteggio e messaggi di testo)
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Punteggio: " + score, 15, 25);

        if (gameOver) {
            // Se la partita è finita, applichiamo un velo scuro semitrasparente sullo schermo
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 0, BOARD_SIZE, BOARD_SIZE);

            // Scritta GAME OVER centrata
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 40));
            String msgGameOver = "GAME OVER";
            int widthGO = g2d.getFontMetrics().stringWidth(msgGameOver);
            g2d.drawString(msgGameOver, (BOARD_SIZE - widthGO) / 2, BOARD_SIZE / 2 - 20);

            // Scritta di istruzioni per riavviare
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 18));
            String msgRiavvio = "Premi SPAZIO per rigiocare";
            int widthR = g2d.getFontMetrics().stringWidth(msgRiavvio);
            g2d.drawString(msgRiavvio, (BOARD_SIZE - widthR) / 2, BOARD_SIZE / 2 + 30);
        }
    }

    /**
     * Classe interna dedicata alla cattura degli input da tastiera.
     */
    private class GestoreTastiera extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();

            // Gestione dei cambi di rotta (Impediamo inversioni a u repentine a 180° che si autodistruggerebbero)
            if (key == KeyEvent.VK_UP && direction != Direction.DOWN) {
                direction = Direction.UP;
            }
            if (key == KeyEvent.VK_DOWN && direction != Direction.UP) {
                direction = Direction.DOWN;
            }
            if (key == KeyEvent.VK_LEFT && direction != Direction.RIGHT) {
                direction = Direction.LEFT;
            }
            if (key == KeyEvent.VK_RIGHT && direction != Direction.LEFT) {
                direction = Direction.RIGHT;
            }

            // Se il gioco è in Game Over e l'utente preme la Barra Spaziatrice, si riparte!
            if (key == KeyEvent.VK_SPACE && gameOver) {
                iniziaGioco();
            }
        }
    }
}
