package aex.aula3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Desenha UM caracter do mapa na tela.
 * 
 *
 * O porquê: alguns simbolos de parede (cantos, blocos) nao tem a mesma
 * largura dos outros na fonte, e o mapa saia torto. Aqui cada caracter
 * fica preso na sua celula, entao o alinhamento nunca depende da fonte.
 *
 * Caracteres de parede viran um retangulo com uma faixa escura em volta;
 * o resto e texto normal, centralizado na celula.
 * 
 * Nota importante: Essa classe a IA me ajudou, Então não entendo muito, Tinha falado a mesma coisa em um dos comentários da application.java
 */
public class CaracterDoMapa extends JComponent {

    public static final Color COR_TEXTO = Color.WHITE;
    public static final Color COR_PAREDE = new Color(0x4488FF);

    private char caracter;
    private final Font fonte;
    private final int larguraCelula;
    private final int alturaCelula;
    private boolean parede;

    public CaracterDoMapa(char caracter, Font fonte, int larguraCelula, int alturaCelula) {
        this.caracter = caracter;
        this.fonte = fonte;
        this.larguraCelula = larguraCelula;
        this.alturaCelula = alturaCelula;
        this.parede = false;

        // Sem isso a celula encolhe e o mapa sai achatado
        setPreferredSize(new Dimension(larguraCelula, alturaCelula));
        setMinimumSize(new Dimension(larguraCelula, alturaCelula));
    }

    /** Troca o caracter desta celula e pede para redesenhar. */
    public void setTexto(char caracter) {
        if (this.caracter != caracter) {
            this.caracter = caracter;
            repaint();
        }
    }

    public char getTexto() {
        return caracter;
    }

    /** Marca a celula como parede (desenhada como retangulo). */
    public void setParede(boolean parede) {
        if (this.parede != parede) {
            this.parede = parede;
            repaint();
        }
    }

    public boolean isParede() {
        return parede;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (parede) {
            pintarParede(g2);
        } else {
            pintarTexto(g2);
        }

        g2.dispose();
    }

    // Parede: um retangulo, opcionalmente com uma faixa escura em volta
    private void pintarParede(Graphics2D g2) {
        double espaco = Aula3Application.ESPACO_ENTRE_BLOCOS;

        int sobraX = (int) Math.round(larguraCelula * espaco);
        int sobraY = (int) Math.round(alturaCelula * espaco);

        g2.setColor(COR_PAREDE);
        g2.fillRect(sobraX, sobraY,
                Math.max(1, larguraCelula - sobraX * 2),
                Math.max(1, alturaCelula - sobraY * 2));
    }

    // Qualquer outro caracter: texto centralizado
    private void pintarTexto(Graphics2D g2) {
        g2.setFont(fonte);
        g2.setColor(COR_TEXTO);

        FontMetrics medidas = g2.getFontMetrics();

        int x = (larguraCelula - medidas.charWidth(caracter)) / 2;
        int y = (alturaCelula - medidas.getHeight()) / 2 + medidas.getAscent();

        g2.drawString(String.valueOf(caracter), x, y);
    }
}
