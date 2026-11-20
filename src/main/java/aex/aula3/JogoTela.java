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

    private static final int TAMANHO_BASE = 18;
    public static final double ESCALA_PADRAO = 1.5;

    private static final char PAREDE = '#';

    private final int celulaLargura;
    private final int celulaAltura;

    private char tecla = ' ';
    private boolean pausado = false;
    private boolean pediuReinicio = false;

    private boolean pediuJogarDeNovo = false;
    private boolean pediuSair = false;

    private JPanel painelMenu;

    public JogoTela(int altura, int largura) {
        this(altura, largura, ESCALA_PADRAO);
    }

    public JogoTela(int altura, int largura, double escala) {

        this.altura = altura;
        this.largura = largura;

        this.fonte = fonteDoMapa(escala);

        FontMetrics medidas = new Canvas().getFontMetrics(fonte);

        this.celulaLargura = medidas.charWidth('m');
        this.celulaAltura = medidas.getHeight();

        janela.setResizable(true);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        grade.setLayout(null);
        grade.setBackground(Color.BLACK);

        grade.setPreferredSize(
                new java.awt.Dimension(
                        largura * celulaLargura,
                        altura * celulaAltura
                )
        );

        for (int y = 0; y < altura; ++y) {
            for (int x = 0; x < largura; ++x) {

                CaracterDoMapa celula = new CaracterDoMapa(
                        ' ',
                        fonte,
                        celulaLargura,
                        celulaAltura
                );

                celula.setBounds(
                        x * celulaLargura,
                        y * celulaAltura,
                        celulaLargura,
                        celulaAltura
                );

                grade.add(celula);
            }
        }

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
        conteudo.add(grade, java.awt.BorderLayout.CENTER);
        conteudo.add(rodape, java.awt.BorderLayout.SOUTH);

        conteudo.addKeyListener(this);
        conteudo.setFocusable(true);

        janela.add(conteudo);

        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);

        organizar();

        grade.setSize(
                largura * celulaLargura,
                altura * celulaAltura
        );

        conteudo.requestFocus();
    }

    // FONTE PARA O MAPA

    private static final String[] SIMBOLOS_DO_MAPA = {
        "─", "│", "╭", "╮", "╰", "╯", "├", "┤", "┬", "┴", "┼",
        ".", "o", "c", "x", "V", "A", "#", " ", "-", "█"
    };

    private static Font fonteDoMapa(double escala) {

        String[] preferidas = {
            "Consolas",
            "Courier New",
            "Lucida Console",
            "DejaVu Sans Mono",
            "Monospaced"
        };

        int tamanho = (int) Math.round(TAMANHO_BASE * escala);

        for (int i = 0; i < preferidas.length; ++i) {

            Font candidata = new Font(
                    preferidas[i],
                    Font.PLAIN,
                    tamanho
            );

            if (larguraFixa(candidata)) {
                return candidata;
            }
        }

        return new Font("Monospaced", Font.PLAIN, tamanho);
    }

    // VERIFICA SE TODOS OS SIMBOLOS TEM A MESMA LARGURA

    private static boolean larguraFixa(Font fonte) {

        FontMetrics medidas = new Canvas().getFontMetrics(fonte);

        int largura = medidas.charWidth('a');

        for (int i = 0; i < SIMBOLOS_DO_MAPA.length; ++i) {

            if (medidas.charWidth(
                    SIMBOLOS_DO_MAPA[i].charAt(0)
            ) != largura) {

                return false;
            }
        }

        return true;
    }

    // RECEBE O MAPA E DISTRIBUI NA GRADE

    public void renderizarTela(String mapaStr) {

        String[] linhas = mapaStr.split("\n");

        int indice = 0;

        for (int y = 0; y < altura; ++y) {

            String linha = y < linhas.length ? linhas[y] : "";

            for (int x = 0; x < largura; ++x) {

                char caracter = x < linha.length()
                        ? linha.charAt(x)
                        : ' ';

                CaracterDoMapa celula =
                        (CaracterDoMapa) grade.getComponent(indice);

                celula.setTexto(caracter);
                celula.setParede(caracter == PAREDE);

                indice++;
            }
        }

        String textoRodape = " ";

        for (int i = altura; i < linhas.length; ++i) {
            textoRodape = linhas[i];
            break;
        }

        rodape.setText(textoRodape);

        ativarFoco();
    }

    // MENU DE FIM DE JOGO

    public void mostrarMenu(
            String titulo,
            String pontos,
            String recorde) {

        javax.swing.SwingUtilities.invokeLater(() -> {

            if (painelMenu != null) {
                return;
            }

            painelMenu = new JPanel();

            painelMenu.setLayout(
                    new BoxLayout(
                            painelMenu,
                            BoxLayout.Y_AXIS
                    )
            );

            painelMenu.setBackground(new Color(0x0B0B1A));
            painelMenu.setOpaque(true);
            painelMenu.setFocusable(true);

            painelMenu.setBorder(
                    javax.swing.BorderFactory.createLineBorder(
                            new Color(0xFACC15),
                            2
                    )
            );

            painelMenu.add(Box.createVerticalGlue());

            painelMenu.add(
                    linhaDoMenu(titulo, 26, true)
            );

            painelMenu.add(Box.createVerticalStrut(18));

            painelMenu.add(
                    linhaDoMenu("PONTOS   " + pontos, 18, false)
            );

            painelMenu.add(Box.createVerticalStrut(6));

            painelMenu.add(
                    linhaDoMenu("RECORDE  " + recorde, 18, false)
            );

            painelMenu.add(Box.createVerticalStrut(24));

            painelMenu.add(
                    linhaDoMenu("S  jogar de novo", 16, false)
            );

            painelMenu.add(Box.createVerticalStrut(6));

            painelMenu.add(
                    linhaDoMenu("N  sair", 16, false)
            );

            painelMenu.add(Box.createVerticalGlue());

            int larg = (int) Math.round(
                    largura * celulaLargura * 0.78
            );

            int alt = (int) Math.round(
                    altura * celulaAltura * 0.34
            );

            int x = (largura * celulaLargura - larg) / 2;

            int y = (altura * celulaAltura - alt) / 2;

            painelMenu.setBounds(x, y, larg, alt);

            painelMenu.addKeyListener(this);

            grade.add(painelMenu);

            grade.setComponentZOrder(painelMenu, 0);

            painelMenu.setVisible(true);

            grade.revalidate();
            grade.repaint();

            javax.swing.SwingUtilities.invokeLater(() -> {

                if (painelMenu != null) {
                    painelMenu.requestFocusInWindow();
                }
            });
        });
    }

    private JLabel linhaDoMenu(
            String texto,
            int tamanho,
            boolean destaque) {

        JLabel linha = new JLabel(texto);

        linha.setFont(
                new Font(
                        fonte.getName(),
                        Font.BOLD,
                        tamanho
                )
        );

        linha.setForeground(
                destaque
                        ? new Color(0xFACC15)
                        : Color.WHITE
        );

        linha.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        linha.setHorizontalAlignment(JLabel.CENTER);

        return linha;
    }

    // ESCONDE O MENU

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

    // ORGANIZA AS CELULAS

    private void organizar() {

        for (int i = 0; i < grade.getComponentCount(); ++i) {

            int x = i % largura;
            int y = i / largura;

            grade.getComponent(i).setBounds(
                    x * celulaLargura,
                    y * celulaAltura,
                    celulaLargura,
                    celulaAltura
            );
        }
    }

    // ATUALIZA A TELA

    public void atualizarAgora() {

        janela.validate();

        grade.paintImmediately(
                0,
                0,
                grade.getWidth(),
                grade.getHeight()
        );

        rodape.repaint();
    }

    public void setTitulo(String texto) {
        janela.setTitle(texto);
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

    // TECLADO

    public void keyPressed(KeyEvent e) {

        if (painelMenu != null) {

            if (e.getKeyCode() == KeyEvent.VK_S) {
                pediuJogarDeNovo = true;

            } else if (
                    e.getKeyCode() == KeyEvent.VK_N
                    || e.getKeyCode() == KeyEvent.VK_ESCAPE
            ) {

                pediuSair = true;
            }

            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_P) {

            pausado = !pausado;

            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_R) {

            pediuReinicio = true;

            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_UP
                || e.getKeyCode() == KeyEvent.VK_W) {

            tecla = 'w';
        }

        if (e.getKeyCode() == KeyEvent.VK_DOWN
                || e.getKeyCode() == KeyEvent.VK_S) {

            tecla = 's';
        }

        if (e.getKeyCode() == KeyEvent.VK_LEFT
                || e.getKeyCode() == KeyEvent.VK_A) {

            tecla = 'a';
        }

        if (e.getKeyCode() == KeyEvent.VK_RIGHT
                || e.getKeyCode() == KeyEvent.VK_D) {

            tecla = 'd';
        }
    }

    public void keyTyped(KeyEvent e) {
    }

    public void keyReleased(KeyEvent e) {
    }
}