package aex.aula3;

// Imports do Java Swing
import javax.swing.*;
import java.awt.*;

public class JogoTela {
    // COMPONENTES
    private final JFrame janela = new JFrame("Pacman");
    
    private final JTextArea terminal = new JTextArea();
    
    // CONSTRUTOR
    public JogoTela(int altura, int largura) {
        // Preparacao da janela
        janela.setSize(500, 300);
        janela.setResizable(false);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        terminal.setEditable(false);
        
        terminal.setColumns(largura);
        terminal.setRows(altura);
        
        janela.add(terminal);
        janela.setVisible(true);
    }
    
    public void renderizarTela(String mapaStr) {        
        terminal.setText(mapaStr);
    }
}
