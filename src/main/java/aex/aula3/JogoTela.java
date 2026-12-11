package aex.aula3;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Liga o teclado, os menus e o placar às ações da partida. O temporizador do Swing
 * agenda cada pulso na mesma fila que recebe os cliques. Ao pausar, a janela guarda
 * o atraso restante, para que continuar retome o passo no momento certo.
 */
public class JogoTela {
    public static final double ESCALA_PADRAO = 2.0;
    public static final double LARGURA_EXTRA = 1.4;

    private enum Menu { JOGO, INICIO, PAUSA, CONFIG_INICIO, CONFIG_PAUSA, FIM }

    private final JFrame janela = new JFrame("Pacman");
    private final JPanel conteudo = new JPanel(new BorderLayout());
    private final JPanel cabecalho = new JPanel(new BorderLayout(10, 0));
    private final JLabel titulo = new JLabel();
    private final JLabel pontos = new JLabel(), vidas = new JLabel(), pastilhas = new JLabel();
    private final JLabel estado = new JLabel(), rotuloEstado = new JLabel("Poder");
    private final JButton botaoPausa = new JButton("Pausar  [P]");
    private final PainelDoMapa tabuleiro;
    private final int altura, largura;
    private final Font fonte = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    private final Timer passos;
    private Runnable reiniciar;
    private Runnable pularFase;
    private boolean temProximaFase;
    private char tecla = ' ';
    private Menu menu = Menu.INICIO;
    private final Path arquivoPreferencias = Path.of(System.getProperty("user.home"), ".pacman2", "visual.properties");
    private Tema tema;
    private boolean suave;
    private long prazoDoPasso;
    private int restanteMs;
    private JCheckBox opcaoTelaCheia;

    public JogoTela(int altura, int largura) {
        this(altura, largura, ESCALA_PADRAO);
    }

    public JogoTela(int altura, int largura, double escala) {
        this.altura = altura;
        this.largura = largura;
        PreferenciasVisuais preferencias = PreferenciasVisuais.carregar(arquivoPreferencias);
        tema = preferencias.tema();
        suave = preferencias.suave();
        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, (int) Math.round(18 * escala));
        FontMetrics medidas = conteudo.getFontMetrics(mono);
        int w = (int) Math.round(medidas.charWidth('m') * LARGURA_EXTRA);
        tabuleiro = new PainelDoMapa(altura, largura, mono, w, medidas.getHeight());
        tabuleiro.setSuave(suave);
        passos = new Timer(Aula3Application.duracaoPulsoMs(), null);
        passos.setRepeats(false);

        titulo.setFont(fonte.deriveFont(Font.BOLD, 18f));
        botaoPausa.addActionListener(e -> mostrarPausa());
        botaoPausa.setVisible(false);
        cabecalho.setBorder(new EmptyBorder(5, 12, 5, 8));
        cabecalho.add(titulo, BorderLayout.CENTER);
        JPanel espacoPausa = new JPanel(new BorderLayout());
        espacoPausa.setOpaque(false);
        espacoPausa.setPreferredSize(botaoPausa.getPreferredSize());
        espacoPausa.add(botaoPausa);
        cabecalho.add(espacoPausa, BorderLayout.EAST);
        cabecalho.add(criarPlacar(), BorderLayout.SOUTH);
        conteudo.add(cabecalho, BorderLayout.NORTH);
        conteudo.add(tabuleiro, BorderLayout.CENTER);

        registrarTeclas();
        aplicarTema();
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setContentPane(conteudo);
        janela.setUndecorated(preferencias.telaCheia());
        ajustarNaTela();
        if (preferencias.telaCheia()) janela.setExtendedState(JFrame.MAXIMIZED_BOTH);
        janela.setVisible(true);
    }

    void prepararPartida(Runnable avancar, Runnable reiniciar, Runnable pularFase) {
        this.pularFase = pularFase;
        this.reiniciar = reiniciar;
        passos.addActionListener(e -> {
            if (menu != Menu.JOGO) return;
            int pulso = Aula3Application.duracaoPulsoMs();
            long proximoPrazo = prazoDoPasso + pulso * 1_000_000L;
            avancar.run();
            if (menu == Menu.JOGO) {
                long falta = proximoPrazo - System.nanoTime();
                agendarPasso(falta > 0 ? (int) ((falta + 999_999) / 1_000_000) : pulso);
            }
        });
        mostrarInicio();
    }

    private void agendarPasso(int ms) {
        passos.setInitialDelay(ms);
        prazoDoPasso = System.nanoTime() + ms * 1_000_000L;
        passos.restart();
    }

    public void renderizarTela(String mapaStr, Pacman pacman, Fantasma[] fantasmas, boolean reposicionar) {
        String[] linhas = mapaStr.split("\n");
        for (int y = 0; y < altura; y++) {
            String linha = y < linhas.length ? linhas[y] : "";
            for (int x = 0; x < largura; x++) {
                char c = x < linha.length() ? linha.charAt(x) : ' ';
                CaracterDoMapa celula = tabuleiro.celula(x, y);
                celula.setTexto(c);
                celula.setParede(c == '#');
                if (c == '#') {
                    int bordas = 0;
                    if (livre(linhas, x, y - 1)) bordas |= 1;
                    if (livre(linhas, x, y + 1)) bordas |= 2;
                    if (livre(linhas, x - 1, y)) bordas |= 4;
                    if (livre(linhas, x + 1, y)) bordas |= 8;
                    celula.setBordas(bordas);
                }
            }
        }
        atualizarAtores(pacman, fantasmas, reposicionar);
    }

    void atualizarAtores(Pacman pacman, Fantasma[] fantasmas, boolean reposicionar) {
        tabuleiro.atualizarAtores(pacman, fantasmas, Aula3Application.duracaoPulsoMs(), reposicionar);
    }

    private boolean livre(String[] linhas, int x, int y) {
        return y >= 0 && y < linhas.length && x >= 0 && x < linhas[y].length()
                && linhas[y].charAt(x) != '#';
    }

    private void exibir(Menu destino, JPanel itens, JButton acaoPrincipal) {
        menu = destino;
        passos.stop();
        botaoPausa.setVisible(false);
        tabuleiro.setCongelado(true);
        JScrollPane rolagem = new JScrollPane(itens);
        rolagem.setBorder(null);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        JPanel cartao = new JPanel(new BorderLayout());
        cartao.add(rolagem);
        aplicarCores(cartao);
        tabuleiro.mostrarMenu(cartao);
        janela.getRootPane().setDefaultButton(acaoPrincipal);
        janela.validate();
        acaoPrincipal.requestFocusInWindow();
    }

    private void jogar(int atraso) {
        menu = Menu.JOGO;
        opcaoTelaCheia = null;
        tabuleiro.esconderMenu();
        tabuleiro.setCongelado(false);
        janela.getRootPane().setDefaultButton(null);
        botaoPausa.setVisible(true);
        tabuleiro.setFocusable(true);
        tabuleiro.requestFocusInWindow();
        agendarPasso(atraso);
    }

    private JPanel cartao(String texto) {
        JPanel itens = new JPanel();
        itens.setLayout(new BoxLayout(itens, BoxLayout.Y_AXIS));
        itens.putClientProperty("cartao", true);
        JLabel nome = rotulo(itens, texto, 24);
        nome.putClientProperty("destaque", true);
        itens.add(Box.createVerticalStrut(8));
        return itens;
    }

    private JLabel rotulo(JPanel itens, String texto, int tamanho) {
        JLabel label = new JLabel(texto);
        label.setFont(fonte.deriveFont(tamanho >= 20 ? Font.BOLD : Font.PLAIN, (float) tamanho));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        itens.add(label);
        return label;
    }

    private JButton botao(JPanel itens, String texto, Runnable acao, boolean principal) {
        itens.add(Box.createVerticalStrut(6));
        JButton b = new JButton(texto);
        b.setFont(fonte.deriveFont(Font.BOLD));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.getPreferredSize().height + 4));
        b.putClientProperty("principal", principal);
        b.addActionListener(e -> acao.run());
        b.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "escolher");
        b.getActionMap().put("escolher", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { b.doClick(0); }
        });
        itens.add(b);
        return b;
    }

    public void mostrarInicio() {
        JPanel itens = cartao("Pac-Man");
        rotulo(itens, "Complete os três labirintos.", 15);
        rotulo(itens, "Pegue a estrela para caçar os fantasmas.", 15);
        JButton inicio = botao(itens, "Começar", () -> jogar(Aula3Application.duracaoPulsoMs()), true);
        botao(itens, "Configurações", () -> mostrarConfiguracoes(Menu.CONFIG_INICIO), false);
        exibir(Menu.INICIO, itens, inicio);
    }

    private void mostrarPausa() {
        if (menu == Menu.JOGO) {
            restanteMs = (int) Math.max(0, (prazoDoPasso - System.nanoTime() + 999_999) / 1_000_000);
        }
        JPanel itens = cartao("Partida pausada");
        JButton continuar = botao(itens, "Continuar", () -> jogar(restanteMs), true);
        botao(itens, "Configurações", () -> mostrarConfiguracoes(Menu.CONFIG_PAUSA), false);
        JButton pular = botao(itens, "Pular fase", () -> {
            tecla = ' ';
            pularFase.run();
            jogar(Aula3Application.duracaoPulsoMs());
        }, false);
        pular.setEnabled(temProximaFase);
        botao(itens, "Reiniciar partida", this::novaPartida, false);
        exibir(Menu.PAUSA, itens, continuar);
    }

    private void novaPartida() {
        tecla = ' ';
        reiniciar.run();
        jogar(Aula3Application.duracaoPulsoMs());
    }

    private void mostrarConfiguracoes(Menu destino) {
        JPanel itens = cartao("Configurações");
        JLabel label = rotulo(itens, "Tema de cores", 15);
        JComboBox<Tema> cores = new JComboBox<>(Tema.values());
        cores.setSelectedItem(tema);
        cores.setFont(fonte);
        cores.setAlignmentX(Component.LEFT_ALIGNMENT);
        cores.setMaximumSize(new Dimension(Integer.MAX_VALUE, cores.getPreferredSize().height));
        label.setLabelFor(cores);
        itens.add(cores);
        cores.addActionListener(e -> {
            tema = (Tema) cores.getSelectedItem();
            aplicarTema();
            salvarPreferencias();
        });
        itens.add(Box.createVerticalStrut(7));
        JCheckBox movimento = opcao(itens, "Movimento suave", suave);
        movimento.addActionListener(e -> {
            suave = movimento.isSelected();
            tabuleiro.setSuave(suave);
            salvarPreferencias();
        });
        opcaoTelaCheia = opcao(itens, "Tela cheia (F11)", janela.isUndecorated());
        opcaoTelaCheia.addActionListener(e -> alternarTelaCheia());
        JButton voltar = botao(itens, "Voltar", this::voltarDasConfiguracoes, false);
        exibir(destino, itens, voltar);
        cores.requestFocusInWindow();
    }

    private JCheckBox opcao(JPanel itens, String texto, boolean valor) {
        JCheckBox b = new JCheckBox(texto, valor);
        b.setFont(fonte);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        itens.add(b);
        return b;
    }

    private void voltarDasConfiguracoes() {
        opcaoTelaCheia = null;
        if (menu == Menu.CONFIG_PAUSA) mostrarPausa();
        else mostrarInicio();
    }

    public void mostrarMenu(String texto, String pontos, String recorde) {
        JPanel itens = cartao(texto);
        rotulo(itens, "Pontos    " + pontos, 16);
        rotulo(itens, "Recorde   " + recorde, 16);
        JButton novo = botao(itens, "Jogar de novo  [S]", this::novaPartida, true);
        botao(itens, "Sair  [N]", this::sair, false);
        exibir(Menu.FIM, itens, novo);
    }

    private void aplicarTema() {
        tabuleiro.setTema(tema);
        cabecalho.setBackground(tema.painel);
        titulo.setForeground(tema.destaque);
        pontos.setForeground(tema.destaque);
        estado.setForeground(tema.destaque);
        aplicarCores(botaoPausa);
        for (Component c : tabuleiro.getComponentsInLayer(JLayeredPane.PALETTE_LAYER)) aplicarCores(c);
    }

    private void aplicarCores(Component c) {
        if (c instanceof JPanel p) {
            p.setBackground(tema.painel);
            if (Boolean.TRUE.equals(p.getClientProperty("cartao"))) {
                p.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(3, 0, 0, 0, tema.destaque),
                        new EmptyBorder(14, 20, 14, 20)));
            }
        } else if (c instanceof JLabel l) {
            l.setForeground(Boolean.TRUE.equals(l.getClientProperty("destaque")) ? tema.destaque : Color.WHITE);
        } else if (c instanceof AbstractButton b) {
            boolean principal = Boolean.TRUE.equals(b.getClientProperty("principal"));
            b.setBackground(principal ? tema.destaque : tema.painel);
            b.setForeground(principal ? tema.fundo : Color.WHITE);
            return;
        } else if (c instanceof JComboBox<?>) {
            c.setForeground(Color.WHITE);
            c.setBackground(tema.painel);
            return;
        }
        if (c instanceof Container p) for (Component filho : p.getComponents()) aplicarCores(filho);
    }

    private void registrarTeclas() {
        atalho("F11", this::alternarTelaCheia);
        atalho("released P", () -> {
            if (menu == Menu.PAUSA) jogar(restanteMs);
            else if (menu == Menu.JOGO) mostrarPausa();
        });
        atalho("released ESCAPE", () -> {
            switch (menu) {
                case JOGO -> mostrarPausa();
                case PAUSA -> jogar(restanteMs);
                case CONFIG_INICIO, CONFIG_PAUSA -> voltarDasConfiguracoes();
                case FIM -> sair();
                default -> { }
            }
        });
        atalho("R", () -> { if (menu == Menu.JOGO) novaPartida(); });
        atalho("N", () -> { if (menu == Menu.FIM) sair(); });
        atalho("S", () -> {
            if (menu == Menu.FIM) novaPartida();
            else if (menu == Menu.JOGO) tecla = 's';
        });
        movimento('w', "UP", "W");
        movimento('d', "RIGHT", "D");
        movimento('s', "DOWN");
        movimento('a', "LEFT", "A");
        for (String t : new String[]{"PLUS", "EQUALS", "shift EQUALS", "ADD"})
            atalho(t, () -> { if (menu == Menu.JOGO) Aula3Application.acelerarJogo(); });
        for (String t : new String[]{"MINUS", "SUBTRACT"})
            atalho(t, () -> { if (menu == Menu.JOGO) Aula3Application.desacelerarJogo(); });
    }

    private void movimento(char direcao, String... teclas) {
        for (String t : teclas) atalho(t, () -> { if (menu == Menu.JOGO) tecla = direcao; });
    }

    private void atalho(String nome, Runnable acao) {
        conteudo.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(nome), nome);
        conteudo.getActionMap().put(nome, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { acao.run(); }
        });
    }

    private void sair() {
        janela.dispatchEvent(new WindowEvent(janela, WindowEvent.WINDOW_CLOSING));
    }

    private void ajustarNaTela() {
        janela.pack();
        GraphicsConfiguration monitor = janela.getGraphicsConfiguration();
        Rectangle area = monitor.getBounds();
        Insets margem = Toolkit.getDefaultToolkit().getScreenInsets(monitor);
        int larguraUtil = area.width - margem.left - margem.right;
        int alturaUtil = area.height - margem.top - margem.bottom;
        int w = Math.min(janela.getWidth(), larguraUtil), h = Math.min(janela.getHeight(), alturaUtil);
        janela.setBounds(area.x + margem.left + (larguraUtil - w) / 2,
                         area.y + margem.top + (alturaUtil - h) / 2, w, h);
    }

    public void alternarTelaCheia() {
        boolean cheia = !janela.isUndecorated();
        Component foco = janela.getFocusOwner();
        janela.dispose();
        janela.setUndecorated(cheia);
        janela.setExtendedState(cheia ? JFrame.MAXIMIZED_BOTH : JFrame.NORMAL);
        if (!cheia) ajustarNaTela();
        janela.setVisible(true);
        if (opcaoTelaCheia != null) opcaoTelaCheia.setSelected(cheia);
        if (foco != null) foco.requestFocusInWindow();
        salvarPreferencias();
    }

    private void salvarPreferencias() {
        new PreferenciasVisuais(tema, suave, janela.isUndecorated()).salvar(arquivoPreferencias);
    }

    public void setTitulo(String texto) { janela.setTitle(texto); }
    private JComponent criarPlacar() {
        JPanel valores = new JPanel(new GridLayout(1, 4));
        valores.setOpaque(false);
        valores.add(indicador(new JLabel("Pontos"), pontos));
        valores.add(indicador(new JLabel("Vidas"), vidas));
        valores.add(indicador(new JLabel("Pastilhas"), pastilhas));
        valores.add(indicador(rotuloEstado, estado));
        int h = valores.getPreferredSize().height;
        valores.setPreferredSize(new Dimension(480, h));
        valores.setMaximumSize(new Dimension(480, h));
        valores.setMinimumSize(new Dimension(0, h));
        Box faixa = Box.createHorizontalBox();
        faixa.setBorder(new EmptyBorder(2, 0, 2, 0));
        faixa.add(Box.createHorizontalGlue());
        faixa.add(valores);
        faixa.add(Box.createHorizontalGlue());
        return faixa;
    }

    private JPanel indicador(JLabel nome, JLabel valor) {
        JPanel campo = new JPanel(new BorderLayout());
        campo.setOpaque(false);
        nome.setFont(fonte.deriveFont(Font.BOLD, 13f));
        nome.setForeground(new Color(0xD4DCE7));
        nome.setHorizontalAlignment(SwingConstants.CENTER);
        valor.setFont(fonte.deriveFont(Font.BOLD, 21f));
        valor.setText("—");
        valor.setForeground(Color.WHITE);
        valor.setHorizontalAlignment(SwingConstants.CENTER);
        nome.setLabelFor(valor);
        campo.add(nome, BorderLayout.NORTH);
        campo.add(valor, BorderLayout.CENTER);
        return campo;
    }

    void setPlacar(int total, int vidasRestantes, int comidasRestantes, int poder, boolean perdeuVida) {
        pontos.setText(String.valueOf(total));
        vidas.setText(String.valueOf(vidasRestantes));
        pastilhas.setText(String.valueOf(comidasRestantes));
        rotuloEstado.setText(perdeuVida ? "Colisão" : "Poder");
        int segundos = (poder * Aula3Application.duracaoPulsoMs() * PassoNaGrade.PULSOS_PACMAN + 999) / 1000;
        estado.setText(perdeuVida ? "−1 vida" : poder > 0 ? segundos + " s" : "—");
    }
    public void setFase(int fase, int total, String nome) {
        temProximaFase = fase < total;
        titulo.setText("Fase " + fase + "/" + total + "  ·  " + nome);
    }

    char consumirDirecao() {
        char direcao = tecla;
        tecla = ' ';
        return direcao;
    }
}
