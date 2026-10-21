package aex.aula3;

import java.awt.Font;
import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class JogoTela implements KeyListener {

    private final JFrame janela = new JFrame("Pacman");
    private final JTextArea terminal = new JTextArea();

    private char tecla = ' ';

    public JogoTela(int altura, int largura) {

        janela.setSize(500, 1000);
        janela.setResizable(false);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        terminal.setEditable(false);

        terminal.setColumns(largura);
        terminal.setRows(altura);
        
        terminal.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        // Ativa o teclado
        terminal.addKeyListener(this);
        terminal.setFocusable(true);

        janela.add(terminal);
        janela.setVisible(true);

        // Coloca o foco no terminal
        terminal.requestFocus();
    }

    public void renderizarTela(String mapaStr) {
        terminal.setText(mapaStr);
        terminal.requestFocus();
    }

    public char getTecla() {
        return tecla;
    }

    public void limparTecla() {
        tecla = ' ';
    }

   
    public void keyPressed(KeyEvent e) {

        if (e.getKeyCode() == KeyEvent.VK_UP ||
            e.getKeyCode() == KeyEvent.VK_W) {

            tecla = 'w';
        }

        if (e.getKeyCode() == KeyEvent.VK_DOWN ||
            e.getKeyCode() == KeyEvent.VK_S) {

            tecla = 's';
        }

        if (e.getKeyCode() == KeyEvent.VK_LEFT ||
            e.getKeyCode() == KeyEvent.VK_A) {

            tecla = 'a';
        }

        if (e.getKeyCode() == KeyEvent.VK_RIGHT ||
            e.getKeyCode() == KeyEvent.VK_D) {

            tecla = 'd';
        }
    }

    
    public void keyTyped(KeyEvent e) {
    }

    
    public void keyReleased(KeyEvent e) {
    }
}