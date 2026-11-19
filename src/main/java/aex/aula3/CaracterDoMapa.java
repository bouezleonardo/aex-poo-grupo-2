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
    public static final Color COR_PAREDE = new Color(0x2255DD);
    public static final Color COR_FUNDO = Color.BLACK;

    // Cores dos personagens
    public static final Color COR_PACMAN = new Color(0xFFCC00);
    public static final Color COR_VERMELHO = new Color(0xFF2222);
    public static final Color COR_AZUL = new Color(0x33AAFF);
    public static final Color COR_ROSA = new Color(0xFF99CC);
    public static final Color COR_ASSUSTADO = new Color(0x4444FF);
    public static final Color COR_PASTILHA = new Color(0xFFDDAA);
    public static final Color COR_ESPECIAL = new Color(0xFFFF88);

    private char caracter;
    // Guarda a direcao de quem anda nesta celula ('c' usa a do pacman,
    // 'v'/'a'/'r' a do fantasma da vez). Serve para girar o sprite.
    private char direcao = ' ';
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
        setTexto(caracter, ' ');
    }

    /** Troca o caracter e a direcao (para girar o sprite). */
    public void setTexto(char caracter, char direcao) {
        if (this.caracter != caracter || this.direcao != direcao) {
            this.caracter = caracter;
            this.direcao = direcao;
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

        // Fundo sempre preto
        g2.setColor(COR_FUNDO);
        g2.fillRect(0, 0, larguraCelula, alturaCelula);

        if (parede) {
            pintarParede(g2);
            return;
        }

        switch (caracter) {
            case 'c':
                pintarSprite(g2, Sprites.pacman(direcao == ' ' ? 'd' : direcao));
                if (ultimoSpriteNulo) pintarPacman(g2);
                return;
            case 'v':
                pintarSprite(g2, Sprites.fantasma('v', direcao));
                if (ultimoSpriteNulo) pintarFantasma(g2, COR_VERMELHO);
                return;
            case 'a':
                pintarSprite(g2, Sprites.fantasma('a', direcao));
                if (ultimoSpriteNulo) pintarFantasma(g2, COR_AZUL);
                return;
            case 'r':
                pintarSprite(g2, Sprites.fantasma('r', direcao));
                if (ultimoSpriteNulo) pintarFantasma(g2, COR_ROSA);
                return;
            case 'x':
                pintarSprite(g2, Sprites.fantasma('x', direcao));
                if (ultimoSpriteNulo) pintarFantasma(g2, COR_ASSUSTADO);
                return;
            case '.':
                pintarPastilha(g2, false);
                return;
            case 'o':
                pintarPastilha(g2, true);
                return;
            case '-':
                pintarPorta(g2);
                return;
            default:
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

    // Sprite (imagem): desenha cobrindo a celula inteira.
    // Se a imagem for null, marca para o desenho vetor entrar no lugar.
    private boolean ultimoSpriteNulo = false;

    private void pintarSprite(Graphics2D g2, java.awt.image.BufferedImage sprite) {
        if (sprite == null) {
            ultimoSpriteNulo = true;
            return;
        }

        ultimoSpriteNulo = false;
        g2.drawImage(sprite, 0, 0, larguraCelula, alturaCelula, null);
    }

    // PACMAN: um circulo amarelo com a boca aberta
    private void pintarPacman(Graphics2D g2) {
        int margem = Math.max(1, larguraCelula / 8);

        g2.setColor(COR_PACMAN);
        g2.fillOval(margem, margem, larguraCelula - margem * 2, alturaCelula - margem * 2);

        // Boca: um triangulo preto apontando para a direita
        g2.setColor(COR_FUNDO);

        int meioY = alturaCelula / 2;
        int pontaX = larguraCelula - margem;
        int meioX = larguraCelula / 2;

        g2.fillPolygon(
            new int[]{meioX, pontaX, meioX},
            new int[]{meioY - alturaCelula / 4, meioY, meioY + alturaCelula / 4},
            3);
    }

    // FANTASMA: corpo arredondado em cima, ondulado embaixo, com dois olhos
    private void pintarFantasma(Graphics2D g2, Color cor) {
        int margem = Math.max(1, larguraCelula / 8);
        int larg = larguraCelula - margem * 2;
        int alt = alturaCelula - margem * 2;

        g2.setColor(cor);

        // Cabeca: metade de cima arredondada
        g2.fillArc(margem, margem, larg, alt, 0, 180);
        g2.fillRect(margem, margem + alt / 2, larg, alt / 2 + (alturaCelula - margem * 2 - alt));

        // Saia ondulada: 3 pontas embaixo
        int baseY = alturaCelula - margem;
        int onda = larg / 3;

        for (int i = 0; i < 3; ++i) {
            int x0 = margem + i * onda;
            g2.fillPolygon(
                new int[]{x0, x0 + onda / 2, x0 + onda},
                new int[]{baseY, baseY - alturaCelula / 6, baseY},
                3);
        }

        // Olhos: dois brancos com a pupila azul
        g2.setColor(Color.WHITE);

        int olhoLarg = Math.max(2, larg / 5);
        int olhoAlt = Math.max(2, alt / 4);
        int olhoY = margem + alt / 4;

        int olhoEsqX = margem + larg / 4 - olhoLarg / 2;
        int olhoDirX = margem + larg * 3 / 4 - olhoLarg / 2;

        g2.fillOval(olhoEsqX, olhoY, olhoLarg, olhoAlt);
        g2.fillOval(olhoDirX, olhoY, olhoLarg, olhoAlt);

        g2.setColor(new Color(0x2244AA));
        g2.fillOval(olhoEsqX + olhoLarg / 3, olhoY + olhoAlt / 3, olhoLarg / 3, olhoAlt / 3);
        g2.fillOval(olhoDirX + olhoLarg / 3, olhoY + olhoAlt / 3, olhoLarg / 3, olhoAlt / 3);
    }

    // PASTILHA: bolinha pequena; ESPECIAL: bolinha grande que pisca.
    // Os tamanhos sao fracao da MENOR dimensao da celula, para a bolinha
    // nunca ficar microscopica nem estourar a celula.
    private void pintarPastilha(Graphics2D g2, boolean especial) {
        // Pisca: metade do tempo some (o jogo liga e desliga para piscar)
        if (especial && Aula3Application.piscarEspecial()) {
            return;
        }

        g2.setColor(especial ? COR_ESPECIAL : COR_PASTILHA);

        int menor = Math.min(larguraCelula, alturaCelula);
        int diametro;

        if (especial) {
            diametro = Math.max(8, menor * 2 / 3);
        } else {
            diametro = Math.max(4, menor / 2);
        }

        int x = (larguraCelula - diametro) / 2;
        int y = (alturaCelula - diametro) / 2;

        g2.fillOval(x, y, diametro, diametro);
    }

    // PORTA DA CASA: uma linha branca fina no meio da celula
    private void pintarPorta(Graphics2D g2) {
        g2.setColor(Color.WHITE);

        int y = alturaCelula / 2;
        g2.fillRect(0, y - 1, larguraCelula, 2);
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
