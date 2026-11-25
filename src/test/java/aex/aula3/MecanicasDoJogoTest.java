package aex.aula3;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MecanicasDoJogoTest {
    private Fantasma[] fantasmas;

    @BeforeEach
    void prepararPartida() {
        Aula3Application.indiceFase = 0;
        fantasmas = Aula3Application.criarFantasmas();
        Aula3Application.restaurarCenario();
        Aula3Application.pontos = 0;
        Aula3Application.passosAssustados = 0;
        Aula3Application.pulsoDoPasso = 0;

    }

    @Test
    void curvaAntecipadaAguardaAPrimeiraAbertura() {
        Pacman pacman = new Pacman(3, 1);
        pacman.setDirecao('d');
        pacman.pedirDirecao('s');
        for (int x = 4; x <= 6; x++) {
            Aula3Application.moverPacman(pacman);
            assertEquals(x, pacman.getX());
            assertEquals(1, pacman.getY());
            assertEquals('d', pacman.getDirecao());
            pacman.pedirDirecao(' ');
        }
        Aula3Application.moverPacman(pacman);
        assertEquals(6, pacman.getX());
        assertEquals(2, pacman.getY());
        assertEquals('s', pacman.getDirecao());
    }

    @Test
    void comandoMaisRecenteSubstituiACurvaPendente() {
        Pacman pacman = new Pacman(5, 1);
        pacman.setDirecao('d');
        pacman.pedirDirecao('s');
        Aula3Application.moverPacman(pacman);
        pacman.pedirDirecao('a');
        Aula3Application.moverPacman(pacman);
        assertEquals(5, pacman.getX());
        assertEquals(1, pacman.getY());
        assertEquals('a', pacman.getDirecao());
    }

    @Test
    void tunelLevaDeUmaPontaAOutraEPermiteComerNasDuas() {
        Pacman pacman = new Pacman(1, 12);
        for (int esperado : new int[]{0, 27}) {
            Aula3Application.moverPacman(pacman);
            assertEquals(esperado, pacman.getX());
            Aula3Application.comerPastilha(pacman, fantasmas);
        }
        pacman.setDirecao('d');
        Aula3Application.moverPacman(pacman);
        assertEquals(0, pacman.getX());
        Aula3Application.comerPastilha(pacman, fantasmas);
        assertEquals(20, Aula3Application.pontos);
        assertNull(Labirinto.destino(new char[][]{"..#".toCharArray()}, 0, 0, 'a'));
        assertNull(Labirinto.destino(new char[][]{"#..".toCharArray()}, 2, 0, 'd'));
        assertNull(Labirinto.destino(new char[][]{"...".toCharArray()}, 1, 0, 'w'));
    }

    @Test
    void quatroFantasmasPodemAndarAteABordaEAtravessarNoProximoPasso() {
        char[][] corredor = {" ".repeat(24).toCharArray()};
        Pacman pacman = new Pacman(8, 0);
        assertEquals(4, Arrays.stream(fantasmas).map(Fantasma::getCor).distinct().count());
        for (Fantasma fantasma : fantasmas) {
            int inicioX = fantasma.getX();
            int inicioY = fantasma.getY();
            fantasma.posicionar(22, 0);
            for (int esperado : new int[]{23, 0, 1}) {
                fantasma.andar(corredor, pacman);
                assertEquals(esperado, fantasma.getX(), "fantasma " + fantasma.getCor());
                assertEquals('d', fantasma.getDirecao());
            }
            fantasma.voltarAoInicio();
            assertEquals(inicioX, fantasma.getX());
            assertEquals(inicioY, fantasma.getY());
        }
    }

    @Test
    void entrarNaCasaDoPacmanSoContaQuandoOsCorposSeAproximam() {
        Pacman pacman = new Pacman(1, 12);
        Fantasma azul = new FantasmaAzul(0, 12);
        Fantasma[] umFantasma = {azul};
        for (int i = 0; i < 2; i++) {
            assertNull(Aula3Application.moverFantasmas(pacman, umFantasma));
            assertEquals(pacman.getX(), azul.getX());
        }
        assertSame(azul, Aula3Application.moverFantasmas(pacman, umFantasma));
    }

    @Test
    void trocaDePontasNoMesmoQuadroContaComoColisao() {
        Pacman pacman = new Pacman(0, 12);
        Fantasma azul = new FantasmaAzul(27, 12);
        Aula3Application.moverPacman(pacman);
        Fantasma contato = null;
        for (int i = 0; i < 4 && contato == null; i++) {
            pacman.passo.avancar(PassoNaGrade.RITMO_PACMAN);
            contato = Aula3Application.moverFantasmas(pacman, new Fantasma[]{azul});
        }
        assertSame(azul, contato);
        assertEquals(27, pacman.getX());
        assertEquals(0, azul.getX());
    }

    @Test
    void rosaPreveADirecaoDoPacmanEAoEncontrarParedeParaDeProjetar() {
        char[][] corredor = {"#...........#".toCharArray()};
        Pacman pacman = new Pacman(6, 0);
        Fantasma rosa = new FantasmaRosa(7, 0);
        pacman.setDirecao('d');
        rosa.andar(corredor, pacman);
        assertEquals(8, rosa.getX());
        pacman.setDirecao('a');
        rosa.andar(corredor, pacman);
        assertEquals(7, rosa.getX());
        rosa.posicionar(10, 0);
        pacman.setPosicao(11, 0);
        pacman.setDirecao('d');
        rosa.andar(corredor, pacman);
        assertEquals(11, rosa.getX());
    }

    @Test
    void laranjaPersegueDeLongeERecuaDePerto() {
        char[][] corredor = {"#................#".toCharArray()};
        Fantasma laranja = new FantasmaLaranja(7, 0);
        laranja.andar(corredor, 15, 0);
        assertEquals(8, laranja.getX());
        laranja.andar(corredor, 15, 0);
        assertEquals(7, laranja.getX());
    }

    @Test
    void rosaELaranjaConseguemSairDaCasaNoMapaDaPartida() {
        Pacman pacman = new Pacman(Aula3Application.pacmanSpawnX, Aula3Application.pacmanSpawnY);
        Fantasma[] naCasa = {
            new FantasmaRosa(Aula3Application.rosaSpawnX, Aula3Application.rosaSpawnY),
            new FantasmaLaranja(Aula3Application.laranjaSpawnX, Aula3Application.laranjaSpawnY)
        };
        for (Fantasma fantasma : naCasa) {
            boolean passouPelaPorta = false;
            for (int i = 0; i < 20 && fantasma.getY() > 9; i++) {
                fantasma.andar(Aula3Application.mapaDaFase(), pacman);
                char celula = Aula3Application.mapaDaFase()[fantasma.getY()][fantasma.getX()];
                assertNotEquals('#', celula);
                if (celula == '-') passouPelaPorta = true;
            }
            assertTrue(passouPelaPorta);
            assertEquals(9, fantasma.getY());
        }
    }

    @Test
    void poderAssustaOsQuatroPeloTempoCompletoEPontuaUmaVez() {
        Pacman pacman = new Pacman(1, 3);
        int restantes = Aula3Application.pastilhas;
        Aula3Application.comerPastilha(pacman, fantasmas);
        Aula3Application.limparCenario();
        Aula3Application.comerPastilha(pacman, fantasmas);
        assertEquals(50, Aula3Application.pontos);
        assertEquals(restantes - 1, Aula3Application.pastilhas);
        char[][] corredor = {"#.......#".toCharArray()};
        for (Fantasma fantasma : fantasmas) {
            fantasma.posicionar(5, 0);
            fantasma.andar(corredor, new Pacman(4, 0));
            assertEquals(6, fantasma.getX(), "fantasma assustado " + fantasma.getCor());
        }
        for (int i = 0; i < Aula3Application.PASSOS_ASSUSTADO; i++) {
            assertTrue(Arrays.stream(fantasmas).allMatch(Fantasma::isAssustado));
            Aula3Application.atualizarPoder(fantasmas);
        }
        assertTrue(Arrays.stream(fantasmas).noneMatch(Fantasma::isAssustado));
    }

    @Test
    void tresLabirintosPodemSerConcluidosEConservamVidasEPontos() {
        Pacman pacman = new Pacman(0, 0);
        Aula3Application.reiniciarPartida(pacman, fantasmas);
        Aula3Application.vidas = 2;
        assertEquals(3, Aula3Application.FASES.length);
        for (int fase = 0; fase < 3; fase++) {
            assertEquals(fase, Aula3Application.indiceFase);
            assertFalse(Aula3Application.avancarFase(pacman, fantasmas));
            char[][] mapa = Aula3Application.mapaDaFase();
            int[][] distancias = Labirinto.distanciasAte(mapa, pacman.getX(), pacman.getY());
            int poderes = 0;
            int tuneis = 0;
            for (int y = 0; y < mapa.length; y++) {
                assertEquals(Aula3Application.largura, mapa[y].length);
                if (Labirinto.temTunel(mapa[y])) tuneis++;
                for (int x = 0; x < mapa[y].length; x++) {
                    if (mapa[y][x] != '.' && mapa[y][x] != 'o') continue;
                    assertTrue(distancias[y][x] >= 0, "Pastilha isolada em " + x + "," + y);
                    if (mapa[y][x] == 'o') poderes++;
                    pacman.setPosicao(x, y);
                    Aula3Application.comerPastilha(pacman, fantasmas);
                }
            }
            assertEquals(4, poderes);
            assertTrue(tuneis > 0);
            assertEquals(0, Aula3Application.pastilhas);
            int pontos = Aula3Application.pontos;
            assertEquals(fase < 2, Aula3Application.avancarFase(pacman, fantasmas));
            assertEquals(2, Aula3Application.vidas);
            assertEquals(pontos, Aula3Application.pontos);
            if (fase < 2) {
                assertEquals(0, Aula3Application.passosAssustados);
                assertTrue(Arrays.stream(fantasmas).noneMatch(Fantasma::isAssustado));
                assertEquals(Aula3Application.pacmanSpawnX, pacman.getX());
            }
        }
        Aula3Application.reiniciarPartida(pacman, fantasmas);
        assertEquals(0, Aula3Application.indiceFase);
        assertEquals(3, Aula3Application.vidas);
    }

    @Test
    void fantasmasAndamEmTodosOsPulsosMesmoNoFimDaFase() {
        Aula3Application.pontos = 9000;
        Aula3Application.pastilhas = 1;
        Fantasma azul = new FantasmaAzul(0, 12);
        Pacman pacman = new Pacman(1, 1);
        for (int pulso = 1; pulso <= 28; pulso++) {
            Aula3Application.moverFantasmas(pacman, new Fantasma[]{azul});
            assertEquals(pulso / 5.0, azul.passo.x(azul.getX()), 1e-9);
        }
    }

    @Test
    void pacmanAlcancaFantasmaQueFogeDepoisDaEstrela() {
        Pacman pacman = new Pacman(1, 3);
        Fantasma vermelho = new FantasmaVermelho(5, 4);
        Fantasma[] alvo = {vermelho};
        Aula3Application.comerPastilha(pacman, alvo);
        char[][] mapa = Aula3Application.mapaDaFase();
        while (Aula3Application.passosAssustados > 0 && !vermelho.foiComido()) {
            int[][] distancias = Labirinto.distanciasAte(mapa, vermelho.getX(), vermelho.getY());
            for (char direcao : Labirinto.DIRECOES) {
                var vizinho = Labirinto.destino(mapa, pacman.getX(), pacman.getY(), direcao);
                if (vizinho != null && distancias[vizinho.y][vizinho.x] < distancias[pacman.getY()][pacman.getX()]) {
                    pacman.setDirecao(direcao);
                    break;
                }
            }
            Aula3Application.moverPacman(pacman);
            for (int pulso = 0; pulso < 4; pulso++) {
                pacman.passo.avancar(PassoNaGrade.RITMO_PACMAN);
                assertNull(Aula3Application.moverFantasmas(pacman, alvo));
            }
            Aula3Application.atualizarPoder(alvo);
        }
        assertTrue(vermelho.foiComido());
        assertEquals(250, Aula3Application.pontos);
        pacman.setPosicao(vermelho.getX(), vermelho.getY());
        while (Aula3Application.passosAssustados > 0) {
            assertNull(Aula3Application.moverFantasmas(pacman, alvo));
            Aula3Application.atualizarPoder(alvo);
        }
        assertFalse(vermelho.foiComido());
        assertEquals(250, Aula3Application.pontos);
    }

    @Test
    void assustarFantasmaMantemORitmoNoCorredorENaCurva() {
        char[][] mapa = {"#####".toCharArray(), "#..##".toCharArray(), "##..#".toCharArray()};
        Fantasma azul = new FantasmaAzul(1, 1);
        Pacman pacman = new Pacman(3, 2);
        for (int i = 0; i < 3; i++) azul.avancarNoCorredor(mapa, pacman);
        double antes = azul.passo.x(azul.getX());
        azul.assustar();
        azul.avancarNoCorredor(mapa, pacman);
        assertEquals(antes + 1.0 / 5, azul.passo.x(azul.getX()), 1e-9);
        azul.pararDeAssustar();
        while (!azul.passo.chegou()) azul.avancarNoCorredor(mapa, pacman);
        azul.avancarNoCorredor(mapa, pacman);
        assertEquals(2, azul.passo.x(azul.getX()));
        assertEquals(1 + 1.0 / 5, azul.passo.y(azul.getY()), 1e-9);
    }

    @Test
    void quatroFantasmasContinuamAndandoComSaidaLivre() {
        char[][] mapa = {"#####".toCharArray(), "#...#".toCharArray(), "###.#".toCharArray()};
        Pacman pacman = new Pacman(1, 1);
        for (Fantasma f : fantasmas) {
            f.posicionar(1, 1);
            for (int i = 0; i < 100; i++) {
                double x = f.passo.x(f.getX()), y = f.passo.y(f.getY());
                f.avancarNoCorredor(mapa, pacman);
                double distancia = Math.abs(x - f.passo.x(f.getX())) + Math.abs(y - f.passo.y(f.getY()));
                assertEquals(1.0 / 5, distancia, 1e-9, "fantasma " + f.getCor());
            }
        }
    }

    @Test
    void quatroFantasmasOcupamAMesmaAreaDoCorredorNosDoisSentidos() {
        for (Fantasma fantasma : fantasmas) {
            for (char direcao : new char[]{'a', 'd'}) {
                BufferedImage quadro = new BufferedImage(36, 48, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = quadro.createGraphics();
                Sprites.desenharPersonagem(g, fantasma.getCor(), direcao, 36, 48, 0);
                g.dispose();
                Rectangle corpo = new Rectangle();
                for (int y = 0; y < quadro.getHeight(); y++) {
                    for (int x = 0; x < quadro.getWidth(); x++) {
                        if ((quadro.getRGB(x, y) >>> 24) == 0) continue;
                        if (corpo.isEmpty()) corpo.setBounds(x, y, 1, 1);
                        else corpo.add(new Rectangle(x, y, 1, 1));
                    }
                }
                assertEquals(new Rectangle(4, 10, 28, 28), corpo, "fantasma " + fantasma.getCor());
            }
        }
    }

    @Test
    void texturasCarregamEAEstrelaPulsaAcimaDoTamanhoDaComida() {
        assertNotNull(Sprites.PASTILHA);
        assertNotNull(Sprites.PODER);
        assertNotNull(Sprites.fantasma('l', 'd'));
        int comida = pixelsVisiveis('.');
        int poderMenor = pixelsVisiveis('O');
        assertTrue(comida > 0 && comida < poderMenor);
        assertTrue(poderMenor < pixelsVisiveis('o'));
    }

    private int pixelsVisiveis(char simbolo) {
        CaracterDoMapa celula = new CaracterDoMapa(simbolo, new Font("Monospaced", Font.PLAIN, 18), 32, 32);
        celula.setSize(32, 32);
        BufferedImage imagem = new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB);
        Graphics2D desenho = imagem.createGraphics();
        celula.paint(desenho);
        desenho.dispose();
        int[] pixels = imagem.getRGB(0, 0, 32, 32, null, 0, 32);
        return (int) Arrays.stream(pixels).filter(pixel -> (pixel & 0xffffff) != 0).count();
    }
}
