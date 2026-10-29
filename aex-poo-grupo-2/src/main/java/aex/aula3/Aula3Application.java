package aex.aula3;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication

public class Aula3Application {
        // As vidas que o bro tem
        static int vidas = 3;
        
        // Tamanho do mapa
        static int altura = 26;
        static int largura = 28;
        
        // Quantidade de fantasmas
        static int qnt_fantasmas = 2;
        
        static char[][] mapa = new char[altura][largura];
        
        // Pastilhas que JA foram comidas. Sem isso, o mapa era recriado a
        // cada quadro e a pastilha voltava: dava para ficar parado ganhando
        // pontos para sempre, Muito paia
        
        static boolean[][] comido = new boolean[altura][largura];
             
        // Tela do jogo
        static JogoTela tela = new JogoTela(altura, largura);
        
        // Posicao de spawn do pacomano
        static final int pacmanSpawnX = 13;
        static final int pacmanSpawnY = altura/2+7;
        
        // Area que os fantasmas spawna
        static final int azulSpawnX = 13;
        static final int azulSpawnY = 12;
        static final int vermelhoSpawnX = 13;
        static final int vermelhoSpawnY = 9;
        
        // Pontuação
        static int pontos = 0;
        static int recorde = 0;
        
        // Pastilhas que faltam comer
        static int pastilhas = 0;
        
        // Quantos quadros o jogo fica parado depois de perder uma vida
        static final int PASSOS_DE_ESPERA = 3;
        
        // Quantos passos os fantasmas continuam assustados
        static int passosAssustados = 0;
        static final int PASSOS_ASSUSTADO = 20;
        
        // O que cada coisa significa no mapa
        static final char PAREDE = '#';
        static final char PASTILHA = '.';
        static final char PASTILHA_ESPECIAL = 'o';
        
        // Como a pastilha aparece na janela
        static final char DESENHO_PASTILHA = (char) 183; // '·' pelo codigo, sem depender da codificacao
        static final char DESENHO_PASTILHA_ESPECIAL = 'O';
        
        // Desenho das paredes. (Essa parte ai foi a Ia que fez, mas deu muito errado então eu criei uma forma de desligar, e tentar fazer algo com isso depois
        // false = Paredes padrões com #
        // true  = Paredes mais bonitinhas
        static final boolean PAREDES_DESENHADAS = false;
        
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
        
        
        static final char[][] mapaPadrao = { // Qui coisa mais linda de mapa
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
        
        // LIMPA O MAPA DO QUADRO
        // Recomeca a partir do desenho original e apaga de novo o que já foi comido
        static void limparCenario(){            
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    if (comido[y][x]) {
                        mapa[y][x] = ' ';
                    } else {
                        mapa[y][x] = mapaPadrao[y][x];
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
                    mapa[y][x] = mapaPadrao[y][x];
                    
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
        static void renderizarCenario(){
            // Texto do mapa
            String mapaStr = new String();
            
            // Gerar o texto do mapa para printar
            // na janela
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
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
            
            // Placar abaixo do mapa
            mapaStr += "PONTOS " + pontos + "    VIDAS ";
            for(int i = 0;i < vidas;++i){
                mapaStr += "C ";
            }
            mapaStr += "   RESTAM " + pastilhas + "\n";
            
            if (passosDeEspera > 0) {
                mapaStr += "Um fantasma te pegou! Vidas restantes: " + vidas + "\n";
            } else if (passosAssustados > 0) {
                mapaStr += "Pode comer os fantasmas! (" + passosAssustados + " passos)\n";
            } else if (tela.isPausado()) {
                mapaStr += "PAUSADO — aperte P para continuar\n";
            } else {
                mapaStr += "\u2191\u2193\u2190\u2192 ou WASD andar    P pausa    R reinicia\n";
            }
            
            // Printa o mapa na tela
            tela.renderizarTela(mapaStr);
            
            // Titulo da janela com o placar
            tela.setTitulo("Pacman — " + pontos + " pontos   recorde " + recorde);
        }
        
        // VERIFICA SE O PACMAN PODE ANDAR NA CELULA
        // (dentro do mapa e sem parede)
        static boolean pacmanPodeAndar(int x, int y){
            if (y < 0 || y >= altura) {
                return false;
            }
            if (x < 0 || x >= largura) {
                return false;
            }
            return mapaPadrao[y][x] != PAREDE;
        }
        
        // MOVE O PACMAN, ANDANDO SOZINHO NA DIRECAO ATUAL
        static void moverPacman(Pacman pacman){
            char direcao = pacman.getDirecao();
            
            if (direcao == 'w' && pacmanPodeAndar(pacman.getX(), pacman.getY() - 1)) {
                pacman.andarCima();
            } else if (direcao == 's' && pacmanPodeAndar(pacman.getX(), pacman.getY() + 1)) {
                pacman.andarBaixo();
            } else if (direcao == 'a' && pacmanPodeAndar(pacman.getX() - 1, pacman.getY())) {
                pacman.andarEsquerda();
            } else if (direcao == 'd' && pacmanPodeAndar(pacman.getX() + 1, pacman.getY())) {
                pacman.andarDireita();
            }
        }
        
        static void comerPastilha(Pacman pacman){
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
                
                // Pastilha grande assusta os fantasmas
                passosAssustados = PASSOS_ASSUSTADO;
            }
        }
        
        // VERIFICA SE ALGUM FANTASMA ALCANCOU O PACMAN
        static int fantasmaNaCelula(Pacman pacman, Fantasma[] fantasmas){
            for(int i = 0;i < qnt_fantasmas;++i){
                if (fantasmas[i].getX() == pacman.getX() &&
                    fantasmas[i].getY() == pacman.getY()) {
                    return i;
                }
            }
            return -1;
        }
        
        // RECOLOCA PACMAN E FANTASMAS NAS POSICOES INICIAIS
        static void reiniciarPosicoes(Pacman pacman, Fantasma[] fantasmas){
            posicionar(pacman, pacmanSpawnX, pacmanSpawnY);
            pacman.setDirecao('a');
            
            fantasmas[0].posicionar(azulSpawnX, azulSpawnY);
            fantasmas[1].posicionar(vermelhoSpawnX, vermelhoSpawnY);
        }
        
        // COMO PACMAN NAO TEM UM "SET POSICAO",
        // ANDA-SE COM PASSOS ATE CHEGAR ONDE SE QUER
        static void posicionar(Pacman pacman, int x, int y) {
            while (pacman.getX() < x) pacman.andarDireita();
            while (pacman.getX() > x) pacman.andarEsquerda();
            while (pacman.getY() < y) pacman.andarBaixo();
            while (pacman.getY() > y) pacman.andarCima();
        }
        
        // RECOMEÇA A PARTIDA DO ZERO
        static void reiniciarPartida(Pacman pacman, Fantasma[] fantasmas){
            if (pontos > recorde) {
                recorde = pontos;
            }
            
            vidas = 3;
            pontos = 0;
            passosAssustados = 0;
            passosDeEspera = 0;
            
            for(int i = 0;i < qnt_fantasmas;++i){
                fantasmas[i].pararDeAssustar();
            }
            
            restaurarCenario();
            reiniciarPosicoes(pacman, fantasmas);
            comerPastilha(pacman);
        }
           
        // TELA DE FIM DE JOGO, NA PROPRIA JANELA
        // Desenha o mapa de fundo e o menu por cima, e espera S ou N.
        static void fimDeJogo(Pacman pacman, Fantasma[] fantasmas){
            if (pontos > recorde) {
                recorde = pontos;
            }
            
            menuFinal("FIM DE JOGO", pacman, fantasmas);
        }
        
        // TELA DE VITORIA, NA PROPRIA JANELA
        static void vitoria(Pacman pacman, Fantasma[] fantasmas){
            if (pontos > recorde) {
                recorde = pontos;
            }
            
            menuFinal("VOCE VENCEU!", pacman, fantasmas);
        }
        
        // MOSTRA O MENU E ESPERA A ESCOLHA DO JOGADOR
        static void menuFinal(String titulo, Pacman pacman, Fantasma[] fantasmas){
            // Fundo: o ultimo quadro do jogo
            limparCenario();
            reiniciarPosicoes(pacman, fantasmas);
            comerPastilha(pacman);
            
            for(int i = 0;i < qnt_fantasmas;++i){
                mapa[fantasmas[i].getY()][fantasmas[i].getX()] = fantasmas[i].getCor();
            }
            mapa[pacman.getY()][pacman.getX()] = 'c';
            
            renderizarCenario();
            
            // Menu por cima
            tela.mostrarMenu(titulo, String.valueOf(pontos), String.valueOf(recorde));
            
            // Espera o S ou o N
            while (true) {
                if (tela.consumirPedidoDeJogarDeNovo()) {
                    tela.esconderMenu();
                    reiniciarPartida(pacman, fantasmas);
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
            // Inicializa o personagem
            Pacman pacman = new Pacman(pacmanSpawnX, pacmanSpawnY);
            
            // Inicializa o fantasma
            Fantasma fantasmas[] = new Fantasma[qnt_fantasmas];
            
            fantasmas[0] = new FantasmaAzul(azulSpawnX, azulSpawnY);
            fantasmas[1] = new FantasmaVermelho(vermelhoSpawnX, vermelhoSpawnY);
            
            // Inicializa o cenario
            restaurarCenario();
            comerPastilha(pacman);
            
            // Loop principal
            
            boolean jogando = true;
            
            while(jogando) { 
                int y = pacman.getY();
                int x = pacman.getX();
                
                // Fantasma assustado vira minusculo no mapa
                for(int i = 0;i < qnt_fantasmas;++i){
                    int x_fantasma = fantasmas[i].getX();
                    int y_fantasma = fantasmas[i].getY();
                    
                    if (passosAssustados > 0) {
                        mapa[y_fantasma][x_fantasma] = 'x';
                    } else {
                        mapa[y_fantasma][x_fantasma] = fantasmas[i].getCor();
                    }
                }
           
                // Incluir pacman no mapa
                mapa[y][x] = 'c';
                
                // Renderizar cenario
                renderizarCenario();
                
                // Limpar cenario
                limparCenario();
                
                // Reinicio pedido pelo jogador
                if (tela.consumirPedidoDeReinicio()) {
                    reiniciarPartida(pacman, fantasmas);
                    continue;
                }
                
                // A espera determina o FPS 
                try {
                    Thread.sleep(300);
                } catch (InterruptedException ex) {
                    System.err.println("[main]: "+ex);
                }         
                
                // Pausado ou esperando a vida seguinte: ninguem anda
                if (tela.isPausado()) {
                    continue;
                }
                
                if (passosDeEspera > 0) {
                    esperarSeMorreu(pacman, fantasmas);
                    continue;
                }

                // Input do usuario
                char tecla = tela.getTecla();
                
                if(tecla == 'w') {
                    pacman.setDirecao('w');                       
                } else if (tecla == 's') {  
                    pacman.setDirecao('s');
                } else if (tecla == 'a') {      
                    pacman.setDirecao('a');                      
                } else if (tecla == 'd') {
                    pacman.setDirecao('d'); 
                }       
                
                tela.limparTecla();
                
                // Movimento do pacman e pastilha comida
                moverPacman(pacman);
                comerPastilha(pacman);
                
                // Movimento dos fantasmas
                for(int i = 0;i < qnt_fantasmas;++i){
                    fantasmas[i].andar(mapaPadrao, pacman.getX(), pacman.getY());
                }
                
                if (passosAssustados > 0) {
                    passosAssustados--;
                    
                    if (passosAssustados == 0) {
                        for(int i = 0;i < qnt_fantasmas;++i){
                            fantasmas[i].pararDeAssustar();
                        }
                    }
                }
                
                // Colisao
                int pego = fantasmaNaCelula(pacman, fantasmas);
                
                if (pego >= 0) {
                    if (passosAssustados > 0) {
                        // Fantasma assustado pode ser comido: ganha pontos e volta para casa
                        pontos += 200;
                        if (pego == 0) {
                            fantasmas[0].posicionar(azulSpawnX, azulSpawnY);
                        } else {
                            fantasmas[1].posicionar(vermelhoSpawnX, vermelhoSpawnY);
                        }
                    } else {
                        // O pacman perde uma vida
                        vidas--;
                        
                        if (vidas <= 0) {
                            fimDeJogo(pacman, fantasmas);
                            continue;
                        } else {
                            reiniciarPosicoes(pacman, fantasmas);
                            
                            // Um tempo para o jogador ver que perdeu a vida
                            passosDeEspera = PASSOS_DE_ESPERA;
                        }
                    }
                }
                
                // Vitoria: acabaram as pastilhas
                if (pastilhas <= 0) {
                    vitoria(pacman, fantasmas);
                }
                
        }
    }
    
    // Quantos passos o jogador espera depois de perder uma vida
    static int passosDeEspera = 0;
    
    static void esperarSeMorreu(Pacman pacman, Fantasma[] fantasmas) {
        if (passosDeEspera > 0) {
            passosDeEspera--;
        }
    }
}
               
