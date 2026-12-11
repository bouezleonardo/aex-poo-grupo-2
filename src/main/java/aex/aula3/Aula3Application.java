package aex.aula3;

import java.awt.EventQueue;
import java.awt.Point;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Coordena a partida. A cada tick, ele le a direção pedida, move os personagens
 * e resolve coletas e colisões antes de atualizar o placar. Ao mudar de fase, restaura
 * o labirinto e as posições iniciais, preservando o progresso da partida.
 */
@SpringBootApplication

public class Aula3Application {
        // Vidas restantes nesta partida.
        static int vidas = 3;
        
        // Tamanho do mapa
        static int altura = 26;
        static int largura = 28;
        
        static char[][] mapa = new char[altura][largura];
        
        // Pastilhas que JA foram comidas. Sem isso, o mapa era recriado a
        // cada quadro e a pastilha voltava: dava para ficar parado ganhando
        // pontos para sempre (farmar ponto, que aura)
        
        static boolean[][] comido = new boolean[altura][largura];
             
        // Tela do jogo
        static JogoTela tela;
        
        // Casa inicial do Pac-Man e local onde aparece a cereja.
        static final int pacmanSpawnX = 13;
        static final int pacmanSpawnY = altura/2+7;
        
        // Cada cor volta à sua própria casa depois que o jogador perde uma vida.
        static final int azulSpawnX = 13;
        static final int azulSpawnY = 12;
        static final int vermelhoSpawnX = 13;
        static final int vermelhoSpawnY = 9;
        static final int rosaSpawnX = 11;
        static final int rosaSpawnY = 12;
        static final int laranjaSpawnX = 16;
        static final int laranjaSpawnY = 12;

        static Fantasma[] criarFantasmas() {
            return new Fantasma[] {
                new FantasmaAzul(azulSpawnX, azulSpawnY),
                new FantasmaVermelho(vermelhoSpawnX, vermelhoSpawnY),
                new FantasmaRosa(rosaSpawnX, rosaSpawnY),
                new FantasmaLaranja(laranjaSpawnX, laranjaSpawnY)
            };
        }
        
        // Pontuação
        static int pontos = 0;
        static int recorde = 0;
        
        // Pastilhas que faltam comer
        static int pastilhas = 0;
        static int totalPastilhas, tempoCerejaMs;
        static boolean cerejaApareceu;
        static int valorFantasma = 200;
        
        // Quantos quadros o jogo fica parado depois de perder uma vida
        static final int PASSOS_DE_ESPERA = 3;
        
        // Quantos passos os fantasmas continuam assustados
        static int passosAssustados = 0;
        static final int PASSOS_ASSUSTADO = 36;
        
        // A textura do poder alterna de tamanho a cada tres quadros.
        static int quadroAtual = 0;
        static boolean piscarEspecial(){
            return (quadroAtual / 3) % 2 == 0;
        }
        
        // VELOCIDADE DO JOGO: quantos milissegundos cada quadro dura.
        // Muda com + e - durante a partida. Valor menor = mais rapido.
        // Comecou em 300, agora e 200 para o jogo nao ficar arrastado.
        static int esperaEntreQuadros = 200;
        static final int ESPERA_MINIMA = 100;
        static final int ESPERA_MAXIMA = 500;
        static final int PASSO_DE_VELOCIDADE = 25;
        
        // + ACELERA, - DESACELERA O JOGO
        static void acelerarJogo(){
            if (esperaEntreQuadros > ESPERA_MINIMA) {
                esperaEntreQuadros -= PASSO_DE_VELOCIDADE;
            }
        }
        
        static void desacelerarJogo(){
            if (esperaEntreQuadros < ESPERA_MAXIMA) {
                esperaEntreQuadros += PASSO_DE_VELOCIDADE;
            }
        }
        
        static int pulsoDoPasso;

        static int duracaoPulsoMs() {
            return Math.round((float) esperaEntreQuadros / PassoNaGrade.PULSOS_PACMAN);
        }

        // O que cada coisa significa no mapa
        static final char PAREDE = '#';
        static final char PASTILHA = '.';
        static final char PASTILHA_ESPECIAL = 'o';
        
        // Como a pastilha aparece na janela
        static final char DESENHO_PASTILHA = (char) 183; // '·' pelo codigo, sem depender da codificacao
        static final char DESENHO_PASTILHA_ESPECIAL = 'O';
       
        static final boolean PAREDES_DESENHADAS = false; // Nunca deixe true. por favor :pray:
        
        // Espaco entre os blocos da parede, quando PAREDES_DESENHADAS = true.
        // 0 desenha o bloco cheio; ate 0.35 deixa uma faixa entre as paredes.
        static final double ESPACO_ENTRE_BLOCOS = 0.0;
        
        // Cantos e emendas das paredes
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
        
        
        static final Fase[] FASES = Fase.values();
        static int indiceFase = 0;

        static char[][] mapaDaFase() {
            return FASES[indiceFase].mapa;
        }
        
        // LIMPA O MAPA DO QUADRO
        // Recomeca a partir do desenho original e apaga de novo o que já foi comido
        static void limparCenario(){            
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    if (comido[y][x]) {
                        mapa[y][x] = ' ';
                    } else {
                        mapa[y][x] = mapaDaFase()[y][x];
                    }
                }
            }
        }
        
        // ZERA TUDO E COLOCA TODAS AS PASTILHAS DE VOLTA
        static void restaurarCenario(){
            pastilhas = 0;
            
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    comido[y][x] = false;
                    mapa[y][x] = mapaDaFase()[y][x];
                    
                    if (mapa[y][x] == PASTILHA || mapa[y][x] == PASTILHA_ESPECIAL) {
                        pastilhas++;
                    }
                }
            }
        }
        
        static boolean ehParede(int x, int y){
            if (y < 0 || y >= altura || x < 0 || x >= largura) {
                return false;
            }
            return mapa[y][x] == PAREDE;
        }

        static char desenhoDaParede(int x, int y){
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
            
            // Parede sozinha: usa o bloco cheio
            if (ligacoes == 0) {
                return PAREDE;
            }
            
            // Reta horizontal ou vertical
            if (esquerda && direita && !cima && !baixo) return HORIZONTAL;
            if (cima && baixo && !esquerda && !direita) return VERTICAL;
            
            // Cruzamento
            if (cima && baixo && esquerda && direita) return CRUZAMENTO;
            
            // Cantos
            if (esquerda && baixo && !cima && !direita) return CANTO_SUP_ESQ;
            if (direita && baixo && !cima && !esquerda) return CANTO_SUP_DIR;
            if (esquerda && cima && !baixo && !direita) return CANTO_INF_ESQ;
            if (direita && cima && !baixo && !esquerda) return CANTO_INF_DIR;
            
            // Emendas em T
            if (cima && baixo && direita) return T_DIREITA;
            if (cima && baixo && esquerda) return T_ESQUERDA;
            if (esquerda && direita && baixo) return T_BAIXO;
            if (esquerda && direita && cima) return T_CIMA;
            
            // Ficou apenas uma ligacao: usa a reta correspondente
            if (esquerda || direita) return HORIZONTAL;
            return VERTICAL;
        }
        
        // RENDERIZA O CENARIO
        static void renderizarCenario(Pacman pacman, Fantasma[] fantasmas){
            StringBuilder mapaStr = new StringBuilder();
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    char simbolo = mapa[y][x];
                    if (simbolo == PAREDE) {
                        simbolo = desenhoDaParede(x, y);
                    } else if (simbolo == PASTILHA_ESPECIAL && piscarEspecial()) {
                        simbolo = 'O'; // Segundo quadro da textura do poder.
                    }
                    if (tempoCerejaMs > 0 && x == pacmanSpawnX && y == pacmanSpawnY) simbolo = 'C';
                    mapaStr.append(simbolo);
                }
                mapaStr.append('\n');
            }
            
            tela.renderizarTela(mapaStr.toString(), pacman, fantasmas, reposicionarNoDesenho);
            reposicionarNoDesenho = false;
            
            tela.setFase(indiceFase + 1, FASES.length, FASES[indiceFase].nome);
            tela.setPlacar(pontos, vidas, pastilhas, passosAssustados, passosDeEspera > 0);
            tela.setTitulo("Pacman - " + pontos + " pontos   recorde " + recorde);
        }
        
        // MOVE O PACMAN, ANDANDO SOZINHO NA DIRECAO ATUAL
        // No tunel, entrar por um lado sai pelo outro.
        static void moverPacman(Pacman pacman){
            Point destino = pacman.proximoDestino(mapaDaFase());
            if (destino != null) {
                int x = pacman.getX(), y = pacman.getY();
                pacman.setPosicao(destino.x, destino.y);
                pacman.passo.iniciar(x, y, destino.x, destino.y, largura);
            }
        }
        
        static void comerPastilha(Pacman pacman, Fantasma[] fantasmas){
            int x = pacman.getX();
            int y = pacman.getY();
            
            if (tempoCerejaMs > 0 && x == pacmanSpawnX && y == pacmanSpawnY) {
                pontos += 500;
                tempoCerejaMs = 0;
            }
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
                
                // Pastilha grande assusta os fantasmas
                valorFantasma = 200;
                passosAssustados = PASSOS_ASSUSTADO;
                for (Fantasma fantasma : fantasmas) fantasma.assustar();
            }
        }
        
        // A colisão usa as posições dentro do corredor, inclusive nas extremidades do túnel.
        static Fantasma moverFantasmas(Pacman pacman, Fantasma[] fantasmas) {
            double px = pacman.passo.x(pacman.getX()), py = pacman.passo.y(pacman.getY());
            Fantasma contato = null;
            for (Fantasma fantasma : fantasmas) {
                if (fantasma.foiComido()) continue;
                fantasma.avancarNoCorredor(mapaDaFase(), pacman);
                double dx = Math.abs(fantasma.passo.x(fantasma.getX()) - px);
                dx = Math.min(dx, Math.abs(largura - dx));
                double dy = fantasma.passo.y(fantasma.getY()) - py;
                if (dx * dx + dy * dy <= 0.55 * 0.55) {
                    if (fantasma.isAssustado()) {
                        // A estrela seguinte reinicia a sequência de 200, 400, 800 e 1600 pontos.
                        pontos += valorFantasma;
                        valorFantasma = Math.min(1600, valorFantasma * 2);
                        fantasma.serComido();
                    } else {
                        contato = fantasma;
                    }
                }
            }
            return contato;
        }

        static void atualizarPoder(Fantasma[] fantasmas) {
            if (passosAssustados > 0 && --passosAssustados == 0) {
                for (Fantasma fantasma : fantasmas) fantasma.pararDeAssustar();
            }
        }
        
        // RECOLOCA PACMAN E FANTASMAS NAS POSICOES INICIAIS
        static boolean reposicionarNoDesenho;

        static void reiniciarPosicoes(Pacman pacman, Fantasma[] fantasmas){
            pulsoDoPasso = 0;
            reposicionarNoDesenho = true;
            pacman.setPosicao(pacmanSpawnX, pacmanSpawnY);
            pacman.setDirecao('a');
            
            for (Fantasma fantasma : fantasmas) fantasma.voltarAoInicio();
        }
        
        // RECOMEÇA A PARTIDA DO ZERO
        static void reiniciarPartida(Pacman pacman, Fantasma[] fantasmas){
            if (pontos > recorde) {
                recorde = pontos;
            }
            
            vidas = 3;
            pontos = 0;
            indiceFase = 0;
            iniciarFase(pacman, fantasmas);
        }

        static boolean avancarFase(Pacman pacman, Fantasma[] fantasmas) {
            if (indiceFase + 1 >= FASES.length) return false;
            indiceFase++;
            iniciarFase(pacman, fantasmas);
            return true;
        }

        static void iniciarFase(Pacman pacman, Fantasma[] fantasmas) {
            passosAssustados = 0;
            passosDeEspera = 0;
            
            for (Fantasma fantasma : fantasmas) fantasma.pararDeAssustar();
            
            restaurarCenario();
            totalPastilhas = pastilhas;
            tempoCerejaMs = 0;
            cerejaApareceu = false;
            reiniciarPosicoes(pacman, fantasmas);
            comerPastilha(pacman, fantasmas);
        }
           
        private static void encerrarPartida(String mensagem, Pacman pacman, Fantasma[] fantasmas) {
            recorde = Math.max(recorde, pontos);
            reposicionarNoDesenho = true;
            renderizarCenario(pacman, fantasmas);
            tela.mostrarMenu(mensagem, String.valueOf(pontos), String.valueOf(recorde));
        }

        // O relógio da partida e as ações de menu rodam na mesma fila de eventos do Swing.
        static void avancarQuadro(Pacman pacman, Fantasma[] fantasmas) {
            tempoCerejaMs = Math.max(0, tempoCerejaMs - duracaoPulsoMs());
            boolean inicioDoPasso = pulsoDoPasso == 0;
            pulsoDoPasso = (pulsoDoPasso + 1) % PassoNaGrade.PULSOS_PACMAN;
            boolean fimDoPasso = pulsoDoPasso == 0;
            if (inicioDoPasso) quadroAtual++;
            if (passosDeEspera > 0) {
                if (fimDoPasso) esperarSeMorreu(pacman, fantasmas);
                if (inicioDoPasso || fimDoPasso) renderizarCenario(pacman, fantasmas);
                return;
            }

            if (inicioDoPasso) {
                pacman.pedirDirecao(tela.consumirDirecao());
                moverPacman(pacman);
                comerPastilha(pacman, fantasmas);
            }
            // A marca continua ativa depois da coleta ou do tempo esgotado: uma cereja por fase.
            if (!cerejaApareceu && pastilhas <= totalPastilhas / 2) {
                cerejaApareceu = true;
                tempoCerejaMs = 8000;
            }
            pacman.passo.avancar(PassoNaGrade.RITMO_PACMAN);
            int pontosAntesDosFantasmas = pontos;
            Fantasma contato = moverFantasmas(pacman, fantasmas);
            if (contato != null) {
                if (--vidas <= 0) {
                    encerrarPartida("Fim de jogo", pacman, fantasmas);
                    return;
                }
                reiniciarPosicoes(pacman, fantasmas);
                passosDeEspera = PASSOS_DE_ESPERA;
            }
            if (fimDoPasso) {
                atualizarPoder(fantasmas);
                if (pastilhas == 0 && !avancarFase(pacman, fantasmas)) {
                    encerrarPartida("Você venceu!", pacman, fantasmas);
                    return;
                }
            }
            if (inicioDoPasso || fimDoPasso || contato != null || pontos != pontosAntesDosFantasmas) {
                renderizarCenario(pacman, fantasmas);
            } else {
                tela.atualizarAtores(pacman, fantasmas, false);
            }
        }

        public static void main(String[] args) {
            EventQueue.invokeLater(() -> {
                Pacman pacman = new Pacman(pacmanSpawnX, pacmanSpawnY);
                Fantasma[] fantasmas = criarFantasmas();
                tela = new JogoTela(altura, largura);
                Runnable reiniciar = () -> {
                    reiniciarPartida(pacman, fantasmas);
                    renderizarCenario(pacman, fantasmas);
                };
                reiniciar.run();
                tela.prepararPartida(() -> avancarQuadro(pacman, fantasmas), reiniciar, () -> {
                    if (avancarFase(pacman, fantasmas)) renderizarCenario(pacman, fantasmas);
                });
            });
        }

    // Quantos passos o jogador espera depois de perder uma vida
    static int passosDeEspera = 0;
    
    static void esperarSeMorreu(Pacman pacman, Fantasma[] fantasmas) {
        if (passosDeEspera > 0) {
            passosDeEspera--;
        }
    }
}
