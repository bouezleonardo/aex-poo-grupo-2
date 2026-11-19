package aex.aula3;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class JogoTela implements KeyListener {

    private final JFrame janela = new JFrame("Pacman");
    private final JPanel grade = new JPanel();
    private final JLabel rodape = new JLabel(" ");

    private final int altura;
    private final int largura;
    private final Font fonte;

    // Tamanho da celula de um caracter
    // Fonte base do jogo, antes da escala
    private static final int TAMANHO_BASE = 18;

        // Quantas vezes maior fica cada celula. 1.0 = tamanho de antes.
        // 2.0 deixa cada celula em dobro: o mapa fica bem mais largo.
        public static final double ESCALA_PADRAO = 2.0;

        // Estica o mapa para os lados: multiplica SO a largura da celula.
        // 1.0 = quadrado; 1.4 = celula 40% mais larga (mapa esticado).
        public static final double LARGURA_EXTRA = 1.4;

    // Paredes de verdade, como no mapa: '#'.
    private static final char PAREDE = '#';

    private final int celulaLargura;
    private final int celulaAltura;

    private char tecla = ' ';
    private boolean pausado = false;
    private boolean pediuReinicio = false;
    
    // Se o jogador escolheu jogar de novo ou sair no menu de fim de jogo
    private boolean pediuJogarDeNovo = false;
    private boolean pediuSair = false;
    private boolean pediuComecar = false;
    
    // Painel do menu (fim de jogo / vitoria)
    private JPanel painelMenu;

    public JogoTela(int altura, int largura) {
        this(altura, largura, ESCALA_PADRAO);
    }

    // ESCALA: o tamanho de cada celula do mapa, em pixels.
    // Aumentar aqui deixa o mapa maior sem mudar o jogo (o mapa continua
    // com 26x28 celulas; o que cresce e o desenho de cada uma).
    public JogoTela(int altura, int largura, double escala) {
        this.altura = altura;
        this.largura = largura;
        this.fonte = fonteDoMapa(escala);

        FontMetrics medidas = new Canvas().getFontMetrics(fonte);
        this.celulaLargura = (int) Math.round(medidas.charWidth('m') * LARGURA_EXTRA);
        this.celulaAltura = medidas.getHeight();

        janela.setResizable(true);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Campo do mapa: uma celula fixa por caracter.
        // GridLayout 1x1 com posicionamento manual NAO serve: ele estica.
        // Por isso o layout e nulo e cada celula recebe seu lugar no dime.
        grade.setLayout(null);
        grade.setBackground(Color.BLACK);
        grade.setPreferredSize(new java.awt.Dimension(largura * celulaLargura, altura * celulaAltura));

        for (int y = 0; y < altura; ++y) {
            for (int x = 0; x < largura; ++x) {
                CaracterDoMapa celula = new CaracterDoMapa(' ', fonte, celulaLargura, celulaAltura);

                celula.setBounds(x * celulaLargura, y * celulaAltura, celulaLargura, celulaAltura);
                grade.add(celula);
            }
        }

        // Rodape com o placar
        rodape.setFont(fonte);
        rodape.setForeground(Color.WHITE);
        rodape.setBackground(Color.BLACK);
        rodape.setOpaque(true);

        JLabel titulo = new JLabel(" ");
        titulo.setFont(fonte);
        titulo.setForeground(Color.WHITE);
        titulo.setBackground(Color.BLACK);
        titulo.setOpaque(true);

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new java.awt.BorderLayout());
        conteudo.add(titulo, java.awt.BorderLayout.NORTH);
        // O grade fica dentro de um painel que centraliza: na tela cheia
        // o mapa vai para o meio em vez de grudar no canto.
        JPanel centro = new JPanel(new java.awt.GridBagLayout());
        centro.setBackground(Color.BLACK);
        centro.add(grade);
        conteudo.add(centro, java.awt.BorderLayout.CENTER);
        conteudo.add(rodape, java.awt.BorderLayout.SOUTH);

        // Ativa o teclado
        conteudo.addKeyListener(this);
        conteudo.setFocusable(true);

        // F11 alterna tela cheia; ESC sai (so fora do menu)
        conteudo.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F11, 0), "telaCheia");
        conteudo.getActionMap().put("telaCheia", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                alternarTelaCheia();
            }
        });

        janela.add(conteudo);

        // Janela centralizada, com limite para nao sair da tela.
        // Se o mapa for maior que o monitor, encolhe a escala sozinho.
        ajustarNaTela();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);

        // O Swing as vezes entrega os componentes com tamanho zero depois do
        // pack. Redimensionar na mao garante que o mapa nao saia achatado.
        organizar();

        // Fixa o tamanho da area do mapa (o pack as vezes entrega zero)
        grade.setSize(largura * celulaLargura, altura * celulaAltura);

        // Coloca o foco no conteudo
        conteudo.requestFocus();
    }

    // FONTE PARA O MAPA.
    // Tem que ter largura fixa PARA TODOS os simbolos usados, inclusive os
    // de parede (─ │ ╭ ...). Muitas fontes do Windows desenham esses
    // simbolos com o dobro da largura e o mapa sai torto: as linhas de
    // parede ficam mais largas que as de dentro.
    // Por isso aqui a fonte e MEDIDA, e nao apenas "escolhida por nome".
    private static final String[] SIMBOLOS_DO_MAPA = {
        "─", "│", "╭", "╮", "╰", "╯", "├", "┤", "┬", "┴", "┼",
        ".", "o", "c", "x", "V", "A", "#", " ", "-", "█"
    };

    private static Font fonteDoMapa(double escala) {
        String[] preferidas = {
            "Consolas", "Courier New", "Lucida Console", "DejaVu Sans Mono", "Monospaced"
        };

        int tamanho = (int) Math.round(TAMANHO_BASE * escala);

        for (int i = 0; i < preferidas.length; ++i) {
            Font candidata = new Font(preferidas[i], Font.PLAIN, tamanho);

            if (larguraFixa(candidata)) {
                return candidata;
            }
        }

        // Nenhuma serviu: volta para a fonte padrao
        return new Font("Monospaced", Font.PLAIN, tamanho);
    }

    // VERIFICA SE TODOS OS SIMBOLOS TEM A MESMA LARGURA
    private static boolean larguraFixa(Font fonte) {
        FontMetrics medidas = new Canvas().getFontMetrics(fonte);
        int largura = medidas.charWidth('a');

        for (int i = 0; i < SIMBOLOS_DO_MAPA.length; ++i) {
            if (medidas.charWidth(SIMBOLOS_DO_MAPA[i].charAt(0)) != largura) {
                return false;
            }
        }

        return true;
    }

    // Recebe o mapa como texto e o distribui na grade.
    // As linhas que sobram no fim vao para o rodape.
    // O JogoTela tambem recebe as direcoes de quem anda, para girar o sprite:
    // os mapas vao em ordem (direcao do pacman, e depois a de cada fantasma).
    private char direcaoPacman = 'd';
    private char[] direcaoFantasmas = new char[0];

    /** Guarda as direcoes atuais (para girar pacman e fantasmas). */
    public void setDirecoes(char direcaoPacman, char[] direcaoFantasmas) {
        this.direcaoPacman = direcaoPacman;
        this.direcaoFantasmas = direcaoFantasmas;
    }

    public void renderizarTela(String mapaStr) {
        String[] linhas = mapaStr.split("\n");

        int indice = 0;
        int qualFantasma = 0;

        for (int y = 0; y < altura; ++y) {
            String linha = y < linhas.length ? linhas[y] : "";

            for (int x = 0; x < largura; ++x) {
                char caracter = x < linha.length() ? linha.charAt(x) : ' ';

                CaracterDoMapa celula = (CaracterDoMapa) grade.getComponent(indice);

                // Passa a direcao junto para o sprite girar
                if (caracter == 'c') {
                    celula.setTexto(caracter, direcaoPacman);
                } else if (caracter == 'v' || caracter == 'a' || caracter == 'r' || caracter == 'x') {
                    char dir = qualFantasma < direcaoFantasmas.length
                            ? direcaoFantasmas[qualFantasma] : ' ';
                    qualFantasma++;
                    celula.setTexto(caracter, dir);
                } else {
                    celula.setTexto(caracter);
                }
                celula.setParede(caracter == PAREDE);

                indice++;
            }
        }

        // O rodape agora e o placar da partida, nao parte do mapa.
        // Se o mapa trouxer linhas a mais (versoes antigas), ignora.
        ativarFoco();
    }

    // ---------------------------------------------------------------
    // MENU DE FIM DE JOGO
    // ---------------------------------------------------------------

    /**
     * Mostra o menu de fim de jogo por cima do mapa.
     * Enquanto ele estiver na tela, as setas nao movem o pacman.
     */
    public void mostrarMenu(String titulo, String pontos, String recorde) {
        painelMenu = new JPanel();
        painelMenu.setLayout(new BoxLayout(painelMenu, BoxLayout.Y_AXIS));
        // Fundo preto solido: translucido nao funciona em JPanel opaco
        // e o menu sumia no meio do mapa
        painelMenu.setBackground(new Color(0x0B0B1A));
        painelMenu.setOpaque(true);
        painelMenu.setFocusable(true);
        painelMenu.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(0xFACC15), 2));

        painelMenu.add(Box.createVerticalGlue());
        painelMenu.add(linhaDoMenu(titulo, 26, true));
        painelMenu.add(Box.createVerticalStrut(18));
        painelMenu.add(linhaDoMenu("PONTOS   " + pontos, 18, false));
        painelMenu.add(Box.createVerticalStrut(6));
        painelMenu.add(linhaDoMenu("RECORDE  " + recorde, 18, false));
        painelMenu.add(Box.createVerticalStrut(24));
        painelMenu.add(linhaDoMenu("S  jogar de novo", 16, false));
        painelMenu.add(Box.createVerticalStrut(6));
        painelMenu.add(linhaDoMenu("N  sair", 16, false));
        painelMenu.add(Box.createVerticalGlue());

        // Centralizado no mapa, sem cobrir tudo: da para ver o jogo atras
        int larg = (int) Math.round(largura * celulaLargura * 0.78);
        int alt = (int) Math.round(altura * celulaAltura * 0.34);
        int x = (largura * celulaLargura - larg) / 2;
        int y = (altura * celulaAltura - alt) / 2;
        painelMenu.setBounds(x, y, larg, alt);

        painelMenu.addKeyListener(this);
        painelMenu.setVisible(true);
        
        grade.add(painelMenu);
        grade.setComponentZOrder(painelMenu, 0);
        grade.repaint();
        painelMenu.requestFocusInWindow();
    }

    private JLabel linhaDoMenu(String texto, int tamanho, boolean destaque) {
        JLabel linha = new JLabel(texto);
        linha.setFont(new Font(fonte.getName(), Font.BOLD, tamanho));
        linha.setForeground(destaque ? new Color(0xFACC15) : Color.WHITE);
        linha.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        linha.setHorizontalAlignment(JLabel.CENTER);
        return linha;
    }

    /** Tira o menu da tela. */
    public void esconderMenu() {
        if (painelMenu != null) {
            grade.remove(painelMenu);
            painelMenu = null;
            grade.repaint();
            ativarFoco();
        }
    }

    public boolean isMenuAberto() {
        return painelMenu != null;
    }

    /** Tela de inicio: igual ao menu, mas com ENTER para comecar. */
    public void mostrarInicio() {
        painelMenu = new JPanel();
        painelMenu.setLayout(new BoxLayout(painelMenu, BoxLayout.Y_AXIS));
        painelMenu.setBackground(new Color(0x0B0B1A));
        painelMenu.setOpaque(true);
        painelMenu.setFocusable(true);
        painelMenu.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(0xFACC15), 2));

        painelMenu.add(Box.createVerticalGlue());
        painelMenu.add(linhaDoMenu("PACMAN", 30, true));
        painelMenu.add(Box.createVerticalStrut(12));
        painelMenu.add(linhaDoMenu("coma todas as bolinhas", 15, false));
        painelMenu.add(Box.createVerticalStrut(6));
        painelMenu.add(linhaDoMenu("cuidado com os fantasmas", 15, false));
        painelMenu.add(Box.createVerticalStrut(24));
        painelMenu.add(linhaDoMenu("ENTER para comecar", 17, false));
        painelMenu.add(Box.createVerticalGlue());

        int larg = (int) Math.round(largura * celulaLargura * 0.78);
        int alt = (int) Math.round(altura * celulaAltura * 0.34);
        int x = (largura * celulaLargura - larg) / 2;
        int y = (altura * celulaAltura - alt) / 2;
        painelMenu.setBounds(x, y, larg, alt);

        painelMenu.addKeyListener(this);
        painelMenu.setVisible(true);

        grade.add(painelMenu);
        grade.setComponentZOrder(painelMenu, 0);
        grade.repaint();
        painelMenu.requestFocusInWindow();
    }

    public boolean consumirPedidoDeComecar() {
        boolean pedido = pediuComecar;
        pediuComecar = false;
        return pedido;
    }

    public boolean consumirPedidoDeJogarDeNovo() {
        boolean pedido = pediuJogarDeNovo;
        pediuJogarDeNovo = false;
        return pedido;
    }

    public boolean consumirPedidoDeSair() {
        boolean pedido = pediuSair;
        pediuSair = false;
        return pedido;
    }

    // Da a cada celula exatamente o tamanho de um caracter
    private void organizar() {
        for (int i = 0; i < grade.getComponentCount(); ++i) {
            int x = i % largura;
            int y = i / largura;

            grade.getComponent(i).setBounds(
                    x * celulaLargura, y * celulaAltura, celulaLargura, celulaAltura);
        }
    }

    // Ajusta a janela ao mapa, sem sair da tela.
    // Se o mapa esticado for maior que o monitor, a escala encolhe sozinha.
    private void ajustarNaTela() {
        java.awt.Dimension telaTotal = java.awt.Toolkit.getDefaultToolkit().getScreenSize();

        int larguraMapa = largura * celulaLargura;
        int alturaMapa = altura * celulaAltura + 120;

        double escalaX = (double) (telaTotal.width - 80) / larguraMapa;
        double escalaY = (double) (telaTotal.height - 120) / alturaMapa;

        double encolher = Math.min(1.0, Math.min(escalaX, escalaY));

        if (encolher < 1.0) {
            janela.pack();
            int novaLargura = (int) (janela.getWidth() * encolher);
            int novaAltura = (int) (janela.getHeight() * encolher);
            janela.setSize(novaLargura, novaAltura);
        } else {
            janela.pack();
        }
    }

    /** Alterna entre janela e tela cheia (F11). */
    public void alternarTelaCheia() {
        java.awt.GraphicsDevice tela = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getDefaultScreenDevice();

        if (janela.getExtendedState() == JFrame.MAXIMIZED_BOTH) {
            janela.dispose();
            janela.setUndecorated(false);
            janela.setExtendedState(JFrame.NORMAL);
            janela.pack();
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        } else {
            janela.dispose();
            janela.setUndecorated(true);
            janela.setExtendedState(JFrame.MAXIMIZED_BOTH);
            janela.setVisible(true);
        }

        ativarFoco();
    }

    // Redesenha tudo na hora, sem esperar o Swing juntar as mudancas
    public void atualizarAgora() {
        janela.validate();
        grade.paintImmediately(0, 0, grade.getWidth(), grade.getHeight());
        rodape.repaint();
    }

    public void setTitulo(String texto) {
        janela.setTitle(texto);
    }

    /** Escreve o placar no rodape da janela (PONTOS/VIDAS/RESTAM). */
    public void setPlacar(String texto) {
        rodape.setText(texto);
    }

    public char getTecla() {
        return tecla;
    }

    public void limparTecla() {
        tecla = ' ';
    }

    // PAUSA E REINICIO
    public boolean isPausado() {
        return pausado;
    }

    public boolean consumirPedidoDeReinicio() {
        boolean pedido = pediuReinicio;
        pediuReinicio = false;
        return pedido;
    }

    private void ativarFoco() {
        if (!grade.isFocusOwner()) {
            grade.getParent().requestFocusInWindow();
        }
    }

   
    public void keyPressed(KeyEvent e) {

        // Menu (inicio ou fim de jogo) aberto: so as teclas dele valem
        if (painelMenu != null) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                pediuComecar = true;
                pediuJogarDeNovo = true;
            } else if (e.getKeyCode() == KeyEvent.VK_S) {
                pediuJogarDeNovo = true;
            } else if (e.getKeyCode() == KeyEvent.VK_N
                    || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                pediuSair = true;
            }
            return;
        }

        // PAUSA E REINICIO
        if (e.getKeyCode() == KeyEvent.VK_P) {
            pausado = !pausado;
            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_R) {
            pediuReinicio = true;
            return;
        }

        // F11 tambem funciona durante o jogo (o atalho do painel so vale
        // quando o foco esta no conteudo)
        if (e.getKeyCode() == KeyEvent.VK_F11) {
            alternarTelaCheia();
            return;
        }

        // Velocidade do jogo: + acelera, - desacelera
        if (e.getKeyCode() == KeyEvent.VK_PLUS || e.getKeyCode() == KeyEvent.VK_EQUALS
                || e.getKeyCode() == KeyEvent.VK_ADD) {
            Aula3Application.acelerarJogo();
            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_MINUS || e.getKeyCode() == KeyEvent.VK_SUBTRACT) {
            Aula3Application.desacelerarJogo();
            return;
        }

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
