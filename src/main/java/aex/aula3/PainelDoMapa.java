package aex.aula3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

/**
 * Organiza as células, os personagens e o menu em camadas. O relógio de animação
 * atualiza o desenho entre os pulsos da partida. Ao pausar, o painel congela
 * seu tempo visual para que os personagens esperem junto com o jogador.
 */
final class PainelDoMapa extends JLayeredPane {
    private final JPanel grade;
    private final int linhas;
    private final int colunas;
    private final int larguraCelula;
    private final int alturaCelula;
    private JPanel menu;
    private MovimentoVisual[] atores = {};
    private boolean suave = true;
    private boolean congelado;
    private long inicioPausa, tempoPausado, ultimoDesenho;
    private final javax.swing.Timer animacao = new javax.swing.Timer(16, e -> redesenharAtores());

    private long agora() {
        return (congelado ? inicioPausa : System.nanoTime()) - tempoPausado;
    }

    void setCongelado(boolean parar) {
        if (congelado == parar) return;
        long instante = System.nanoTime();
        if (parar) {
            inicioPausa = instante;
            animacao.stop();
        } else {
            tempoPausado += instante - inicioPausa;
            if (isShowing()) animacao.start();
        }
        congelado = parar;
        grade.repaint();
    }

    void setSuave(boolean suave) {
        this.suave = suave;
        if (!suave) for (MovimentoVisual ator : atores) ator.concluir();
        grade.repaint();
    }

    void setTema(Tema tema) {
        setBackground(tema.fundo);
        grade.setBackground(tema.fundo);
        for (java.awt.Component celula : grade.getComponents()) ((CaracterDoMapa) celula).setTema(tema);
        repaint();
    }

    void atualizarAtores(Pacman pacman, Fantasma[] fantasmas, int pulsoMs, boolean reposicionar) {
        if (reposicionar || atores.length != fantasmas.length + 1) {
            atores = new MovimentoVisual[fantasmas.length + 1];
            for (int i = 0; i < atores.length; i++) atores[i] = new MovimentoVisual();
        }
        long instante = agora();
        long duracao = suave ? pulsoMs * 1_000_000L : 0;
        int pulsosRestantes = Aula3Application.passosAssustados * PassoNaGrade.PULSOS_PACMAN
                - Aula3Application.pulsoDoPasso;
        int msRestantes = pulsosRestantes * pulsoMs;
        char assustado = msRestantes > 0 && msRestantes <= 2000 && (2000 - msRestantes) / 250 % 2 == 0
                ? 'b' : 'x';
        for (int i = 0; i < fantasmas.length; i++) {
            Fantasma f = fantasmas[i];
            if (f.foiComido()) atores[i].visivel = false;
            else atualizarAtor(atores[i], f.passo, f.getX(), f.getY(),
                    f.isAssustado() ? assustado : f.getCor(), f.getDirecao(), instante, duracao);
        }
        atualizarAtor(atores[fantasmas.length], pacman.passo, pacman.getX(), pacman.getY(),
                'c', pacman.getDirecao(), instante, duracao);
        grade.repaint();
    }

    private void atualizarAtor(MovimentoVisual ator, PassoNaGrade passo, int x, int y, char tipo,
                               char direcao, long instante, long duracao) {
        double posX = passo.x(x), posY = passo.y(y);
        ator.atualizar(suave ? posX : Math.round(posX), suave ? posY : Math.round(posY),
                       tipo, direcao, colunas, instante, duracao);
    }

    private void redesenharAtores() {
        long instante = agora();
        int w = grade.getWidth() / colunas, h = grade.getHeight() / linhas;
        for (MovimentoVisual ator : atores) {
            if (!ator.visivel) continue;
            int x = (int) Math.round(ator.x(instante) * w);
            int y = (int) Math.round(ator.y(instante) * h);
            int anteriorX = (int) Math.round(ator.x(ultimoDesenho) * w);
            int anteriorY = (int) Math.round(ator.y(ultimoDesenho) * h);
            if (x == anteriorX && y == anteriorY && ator.tipo != 'c') continue;
            if (Math.min(x, anteriorX) < 0 || Math.max(x, anteriorX) + w > grade.getWidth()) {
                grade.repaint(0, y, grade.getWidth(), h);
            } else {
                grade.repaint(Math.min(x, anteriorX), Math.min(y, anteriorY),
                              w + Math.abs(x - anteriorX), h + Math.abs(y - anteriorY));
            }
        }
        ultimoDesenho = instante;
    }

    private void pintarAtores(Graphics grafico) {
        long instante = agora();
        int w = grade.getWidth() / colunas, h = grade.getHeight() / linhas;
        if (w == 0 || h == 0) return;
        Graphics2D g = (Graphics2D) grafico.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (MovimentoVisual ator : atores) {
            if (!ator.visivel) continue;
            int x = (int) Math.round(ator.x(instante) * w);
            int y = (int) Math.round(ator.y(instante) * h);
            g.translate(x, y);
            Sprites.desenharPersonagem(g, ator.tipo, ator.direcao, w, h, instante);
            g.translate(-x, -y);
            if (x < 0 || x + w > grade.getWidth()) {
                int outroX = x < 0 ? x + grade.getWidth() : x - grade.getWidth();
                g.translate(outroX, y);
                Sprites.desenharPersonagem(g, ator.tipo, ator.direcao, w, h, instante);
                g.translate(-outroX, -y);
            }
        }
        g.dispose();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!congelado) animacao.start();
    }

    @Override
    public void removeNotify() {
        animacao.stop();
        super.removeNotify();
    }

    PainelDoMapa(int linhas, int colunas, Font fonte, int larguraCelula, int alturaCelula) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.larguraCelula = larguraCelula;
        this.alturaCelula = alturaCelula;
        setPreferredSize(new Dimension(colunas * larguraCelula, linhas * alturaCelula));
        setOpaque(true);
        setBackground(Color.BLACK);

        grade = new JPanel(new GridLayout(linhas, colunas)) {
            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                pintarAtores(g);
            }
        };
        grade.setBackground(Color.BLACK);
        for (int i = 0; i < linhas * colunas; i++) {
            grade.add(new CaracterDoMapa(' ', fonte, larguraCelula, alturaCelula));
        }
        add(grade, DEFAULT_LAYER);
    }

    CaracterDoMapa celula(int x, int y) {
        return (CaracterDoMapa) grade.getComponent(y * colunas + x);
    }

    @Override
    public void doLayout() {
        double escala = Math.min((double) getWidth() / (colunas * larguraCelula),
                                 (double) getHeight() / (linhas * alturaCelula));
        int largura = colunas * (int) Math.floor(larguraCelula * escala);
        int altura = linhas * (int) Math.floor(alturaCelula * escala);
        grade.setBounds((getWidth() - largura) / 2, (getHeight() - altura) / 2, largura, altura);
        if (menu != null) posicionarMenu();
    }

    private void posicionarMenu() {
        Rectangle mapa = grade.getBounds();
        Dimension texto = menu.getPreferredSize();
        int largura = Math.min(mapa.width, Math.max(texto.width, 320));
        int altura = Math.min(mapa.height, texto.height);
        menu.setBounds(mapa.x + (mapa.width - largura) / 2, mapa.y + (mapa.height - altura) / 2,
                       largura, altura);
    }

    void mostrarMenu(JPanel painel) {
        if (menu != null) remove(menu);
        menu = painel;
        add(menu, PALETTE_LAYER);
        posicionarMenu();
        revalidate();
        repaint();
        menu.requestFocusInWindow();
    }

    void esconderMenu() {
        if (menu != null) {
            remove(menu);
            menu = null;
            revalidate();
            repaint();
        }
    }

    boolean isMenuAberto() {
        return menu != null;
    }
}
