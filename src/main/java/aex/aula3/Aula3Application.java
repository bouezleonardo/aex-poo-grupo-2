package aex.aula3;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import javax.swing.Timer;

@SpringBootApplication
public class Aula3Application {

    static int vidas = 3;
    static int altura = 26;
    static int largura = 28;
    static int qnt_fantasmas = 2;

    static char[][] mapa = new char[altura][largura];
    static boolean[][] comido = new boolean[altura][largura];

    static JogoTela tela = new JogoTela(altura, largura);

    static final int pacmanSpawnX = 13;
    static final int pacmanSpawnY = altura / 2 + 7;

    static final int azulSpawnX = 13;
    static final int azulSpawnY = 12;
    static final int vermelhoSpawnX = 13;
    static final int vermelhoSpawnY = 9;

    static int pontos = 0;
    static int recorde = 0;
    static int pastilhas = 0;

    static final int PASSOS_DE_ESPERA = 3;
    
    static boolean animacaoFantasma = false;

    static int passosAssustados = 0;
    static final int PASSOS_ASSUSTADO = 20;
    

    // ANIMACAO DO PAC-MAN
    static char direcaoPacman = 'a';
    static boolean bocaPacmanAberta = true;
    static Timer animacaoPacman;

    static int passosDeEspera = 0;

    static final char PAREDE = '#';
    static final char PASTILHA = '.';
    static final char PASTILHA_ESPECIAL = 'o';

    static final char DESENHO_PASTILHA = (char) 183;
    static final char DESENHO_PASTILHA_ESPECIAL = 'O';

    static final boolean PAREDES_DESENHADAS = false;
    static final double ESPACO_ENTRE_BLOCOS = 0.0;

    static final char CANTO_SUP_ESQ = '╭';
    static final char CANTO_SUP_DIR = '╮';
    static final char CANTO_INF_ESQ = '╰';
    static final char CANTO_INF_DIR = '╯';
    static final char HORIZONTAL = '─';
    static final char VERTICAL = '│';
    static final char CRUZAMENTO = '┼';
    static final char T_DIREITA = '├';
    static final char T_ESQUERDA = '┤';
    static final char T_BAIXO = '┬';
    static final char T_CIMA = '┴';

    static final char[][] mapaPadrao = {
        "############################".toCharArray(),
        "#............##............#".toCharArray(),
        "#.####.#####.##.#####.####.#".toCharArray(),
        "#o####.#####.##.#####.####o#".toCharArray(),
        "#..........................#".toCharArray(),
        "#.####.##.########.##.####.#".toCharArray(),
        "#......##....##....##......#".toCharArray(),
        "######.##### ## #####.######".toCharArray(),
        "#### #.##### ## #####.# ####".toCharArray(),
        "#### #.##          ##.# ####".toCharArray(),
        "#### #.## ###--### ##.# ####".toCharArray(),
        "######.## #      # ##.######".toCharArray(),
        "....      #      #      ....".toCharArray(),
        "######.## #      # ##.######".toCharArray(),
        "#### #.## ######## ##.# ####".toCharArray(),
        "#### #.##          ##.# ####".toCharArray(),
        "#### #.## ######## ##.# ####".toCharArray(),
        "######.## ######## ##.######".toCharArray(),
        "#............##............#".toCharArray(),
        "#.####.#####.##.#####.####.#".toCharArray(),
        "#o..##................##..o#".toCharArray(),
        "###.##.##.########.##.##.###".toCharArray(),
        "#......##....##....##......#".toCharArray(),
        "#.##########.##.##########.#".toCharArray(),
        "#..........................#".toCharArray(),
        "############################".toCharArray()
    };

    // ANIMACAO DO PAC-MAN
    static void iniciarAnimacaoPacman() {

        if (animacaoPacman == null) {

            animacaoPacman = new Timer(140, evento -> {

                bocaPacmanAberta = !bocaPacmanAberta;

                tela.atualizarAgora();
            });
        }

        animacaoPacman.start();
    }

    static void pararAnimacaoPacman() {

        if (animacaoPacman != null) {
            animacaoPacman.stop();
        }

        bocaPacmanAberta = false;
        tela.atualizarAgora();
    }

    static void limparCenario() {

        for (int y = 0; y < altura; ++y) {
            for (int x = 0; x < largura; ++x) {

                if (comido[y][x]) {
                    mapa[y][x] = ' ';
                } else {
                    mapa[y][x] = mapaPadrao[y][x];
                }
            }
        }
    }

    static void restaurarCenario() {

        pastilhas = 0;

        for (int y = 0; y < altura; ++y) {
            for (int x = 0; x < largura; ++x) {

                comido[y][x] = false;
                mapa[y][x] = mapaPadrao[y][x];

                if (mapa[y][x] == PASTILHA
                        || mapa[y][x] == PASTILHA_ESPECIAL) {
                    pastilhas++;
                }
            }
        }
    }

    static boolean ehParede(int x, int y) {

        if (y < 0 || y >= altura || x < 0 || x >= largura) {
            return false;
        }

        return mapa[y][x] == PAREDE;
    }

    static char desenhoDaParede(int x, int y) {

        if (!PAREDES_DESENHADAS) {
            return PAREDE;
        }

        boolean cima = ehParede(x, y - 1);
        boolean baixo = ehParede(x, y + 1);
        boolean esquerda = ehParede(x - 1, y);
        boolean direita = ehParede(x + 1, y);

        int ligacoes = 0;

        if (cima) ligacoes++;
        if (baixo) ligacoes++;
        if (esquerda) ligacoes++;
        if (direita) ligacoes++;

        if (ligacoes == 0) return PAREDE;

        if (esquerda && direita && !cima && !baixo) return HORIZONTAL;
        if (cima && baixo && !esquerda && !direita) return VERTICAL;

        if (cima && baixo && esquerda && direita) return CRUZAMENTO;

        if (esquerda && baixo && !cima && !direita) return CANTO_SUP_ESQ;
        if (direita && baixo && !cima && !esquerda) return CANTO_SUP_DIR;
        if (esquerda && cima && !baixo && !direita) return CANTO_INF_ESQ;
        if (direita && cima && !baixo && !esquerda) return CANTO_INF_DIR;

        if (cima && baixo && direita) return T_DIREITA;
        if (cima && baixo && esquerda) return T_ESQUERDA;
        if (esquerda && direita && baixo) return T_BAIXO;
        if (esquerda && direita && cima) return T_CIMA;

        if (esquerda || direita) return HORIZONTAL;

        return VERTICAL;
    }

    static void renderizarCenario() {

        String mapaStr = "";

        for (int y = 0; y < altura; ++y) {

            for (int x = 0; x < largura; ++x) {

                if (mapa[y][x] == PAREDE) {
                    mapaStr += desenhoDaParede(x, y);

                } else if (mapa[y][x] == PASTILHA) {
                    mapaStr += DESENHO_PASTILHA;

                } else if (mapa[y][x] == PASTILHA_ESPECIAL) {
                    mapaStr += DESENHO_PASTILHA_ESPECIAL;

                } else {
                    mapaStr += mapa[y][x];
                }
            }

            mapaStr += "\n";
        }

        mapaStr += "PONTOS " + pontos + "    VIDAS ";

        for (int i = 0; i < vidas; ++i) {
            mapaStr += "C ";
        }

        mapaStr += "   RESTAM " + pastilhas + "\n";

        if (passosDeEspera > 0) {

            mapaStr += "Um fantasma te pegou! Vidas restantes: "
                    + vidas + "\n";

        } else if (passosAssustados > 0) {

            mapaStr += "Pode comer os fantasmas! ("
                    + passosAssustados + " passos)\n";

        } else if (tela.isPausado()) {

            mapaStr += "PAUSADO — aperte P para continuar\n";

        } else {

            mapaStr += "↑↓←→ ou WASD andar    P pausa    R reinicia\n";
        }

        tela.renderizarTela(mapaStr);

        tela.setTitulo(
                "Pacman — " + pontos + " pontos   recorde " + recorde
        );
    }

    static boolean pacmanPodeAndar(int x, int y) {

        if (y < 0 || y >= altura) return false;
        if (x < 0 || x >= largura) return false;

        return mapaPadrao[y][x] != PAREDE;
    }

    static void moverPacman(Pacman pacman) {

        char direcao = pacman.getDirecao();

        if (direcao == 'w'
                && pacmanPodeAndar(pacman.getX(), pacman.getY() - 1)) {

            pacman.andarCima();

        } else if (direcao == 's'
                && pacmanPodeAndar(pacman.getX(), pacman.getY() + 1)) {

            pacman.andarBaixo();

        } else if (direcao == 'a'
                && pacmanPodeAndar(pacman.getX() - 1, pacman.getY())) {

            pacman.andarEsquerda();

        } else if (direcao == 'd'
                && pacmanPodeAndar(pacman.getX() + 1, pacman.getY())) {

            pacman.andarDireita();
        }
    }

    static void comerPastilha(Pacman pacman) {

        int x = pacman.getX();
        int y = pacman.getY();

        if (mapa[y][x] == PASTILHA) {

            mapa[y][x] = ' ';
            comido[y][x] = true;
            pontos += 10;
            pastilhas--;

        } else if (mapa[y][x] == PASTILHA_ESPECIAL) {

            mapa[y][x] = ' ';
            comido[y][x] = true;
            pontos += 50;
            pastilhas--;

            passosAssustados = PASSOS_ASSUSTADO;
        }
    }

    static int fantasmaNaCelula(Pacman pacman, Fantasma[] fantasmas) {

        for (int i = 0; i < qnt_fantasmas; ++i) {

            if (fantasmas[i].getX() == pacman.getX()
                    && fantasmas[i].getY() == pacman.getY()) {
                return i;
            }
        }

        return -1;
    }

    static void reiniciarPosicoes(
            Pacman pacman,
            Fantasma[] fantasmas) {

        posicionar(pacman, pacmanSpawnX, pacmanSpawnY);

        pacman.setDirecao('a');

        fantasmas[0].posicionar(azulSpawnX, azulSpawnY);
        fantasmas[1].posicionar(vermelhoSpawnX, vermelhoSpawnY);
    }

    static void posicionar(Pacman pacman, int x, int y) {

        while (pacman.getX() < x) pacman.andarDireita();
        while (pacman.getX() > x) pacman.andarEsquerda();

        while (pacman.getY() < y) pacman.andarBaixo();
        while (pacman.getY() > y) pacman.andarCima();
    }

    static void reiniciarPartida(
            Pacman pacman,
            Fantasma[] fantasmas) {

        if (pontos > recorde) {
            recorde = pontos;
        }

        vidas = 3;
        pontos = 0;
        passosAssustados = 0;
        passosDeEspera = 0;

        for (int i = 0; i < qnt_fantasmas; ++i) {
            fantasmas[i].pararDeAssustar();
        }

        restaurarCenario();
        reiniciarPosicoes(pacman, fantasmas);
        comerPastilha(pacman);
    }

    static void fimDeJogo(
            Pacman pacman,
            Fantasma[] fantasmas) {

        if (pontos > recorde) {
            recorde = pontos;
        }

        menuFinal("FIM DE JOGO", pacman, fantasmas);
    }

    static void vitoria(
            Pacman pacman,
            Fantasma[] fantasmas) {

        if (pontos > recorde) {
            recorde = pontos;
        }

        menuFinal("VOCE VENCEU!", pacman, fantasmas);
    }

    static void menuFinal(
            String titulo,
            Pacman pacman,
            Fantasma[] fantasmas) {

        pararAnimacaoPacman();

        limparCenario();
        reiniciarPosicoes(pacman, fantasmas);
        comerPastilha(pacman);

        for (int i = 0; i < qnt_fantasmas; ++i) {

            mapa[fantasmas[i].getY()][fantasmas[i].getX()]
                    = fantasmas[i].getCor();
        }

        direcaoPacman = pacman.getDirecao();
        bocaPacmanAberta = false;

        mapa[pacman.getY()][pacman.getX()] = 'c';

        renderizarCenario();

        tela.mostrarMenu(
                titulo,
                String.valueOf(pontos),
                String.valueOf(recorde)
        );

        while (true) {

            if (tela.consumirPedidoDeJogarDeNovo()) {

                tela.esconderMenu();

                reiniciarPartida(pacman, fantasmas);

                iniciarAnimacaoPacman();

                return;
            }

            if (tela.consumirPedidoDeSair()) {

                tela.esconderMenu();

                System.exit(0);
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException ex) {
                System.err.println("[menu]: " + ex);
            }
        }
    }

    public static void main(String[] args) {

        Pacman pacman = new Pacman(
                pacmanSpawnX,
                pacmanSpawnY
        );

        Fantasma fantasmas[] = new Fantasma[qnt_fantasmas];

        fantasmas[0] = new FantasmaAzul(
                azulSpawnX,
                azulSpawnY
        );

        fantasmas[1] = new FantasmaVermelho(
                vermelhoSpawnX,
                vermelhoSpawnY
        );

        restaurarCenario();
        comerPastilha(pacman);

        iniciarAnimacaoPacman();

        boolean jogando = true;

        while (jogando) {

            int y = pacman.getY();
            int x = pacman.getX();

            for (int i = 0; i < qnt_fantasmas; ++i) {

                int x_fantasma = fantasmas[i].getX();
                int y_fantasma = fantasmas[i].getY();

                if (passosAssustados > 0) {
                    mapa[y_fantasma][x_fantasma] = 'x';
                } else {
                    mapa[y_fantasma][x_fantasma]
                            = fantasmas[i].getCor();
                }
            }

            direcaoPacman = pacman.getDirecao();

            mapa[y][x] = 'c';

            renderizarCenario();

            limparCenario();

            if (tela.consumirPedidoDeReinicio()) {

                reiniciarPartida(pacman, fantasmas);

                continue;
            }

            try {
                Thread.sleep(300);
            } catch (InterruptedException ex) {
                System.err.println("[main]: " + ex);
            }

            if (tela.isPausado()) {
                continue;
            }

            if (passosDeEspera > 0) {
                esperarSeMorreu(pacman, fantasmas);
                continue;
            }

            char tecla = tela.getTecla();

            if (tecla == 'w') {
                pacman.setDirecao('w');
            } else if (tecla == 's') {
                pacman.setDirecao('s');
            } else if (tecla == 'a') {
                pacman.setDirecao('a');
            } else if (tecla == 'd') {
                pacman.setDirecao('d');
            }

            tela.limparTecla();

            moverPacman(pacman);
            comerPastilha(pacman);

            for (int i = 0; i < qnt_fantasmas; ++i) {
                fantasmas[i].andar(
                        mapaPadrao,
                        pacman.getX(),
                        pacman.getY()
                );
            }

            if (passosAssustados > 0) {

                passosAssustados--;

                if (passosAssustados == 0) {

                    for (int i = 0; i < qnt_fantasmas; ++i) {
                        fantasmas[i].pararDeAssustar();
                    }
                }
            }

            int pego = fantasmaNaCelula(pacman, fantasmas);

            if (pego >= 0) {

                if (passosAssustados > 0) {

                    pontos += 200;

                    if (pego == 0) {
                        fantasmas[0].posicionar(
                                azulSpawnX,
                                azulSpawnY
                        );
                    } else {
                        fantasmas[1].posicionar(
                                vermelhoSpawnX,
                                vermelhoSpawnY
                        );
                    }

                } else {

                    vidas--;

                    if (vidas <= 0) {
                        fimDeJogo(pacman, fantasmas);
                        continue;

                    } else {
                        reiniciarPosicoes(pacman, fantasmas);
                        passosDeEspera = PASSOS_DE_ESPERA;
                    }
                }
            }

            if (pastilhas <= 0) {
                vitoria(pacman, fantasmas);
            }
        }
    }

    static void esperarSeMorreu(
            Pacman pacman,
            Fantasma[] fantasmas) {

        if (passosDeEspera > 0) {
            passosDeEspera--;
        }
    }
}