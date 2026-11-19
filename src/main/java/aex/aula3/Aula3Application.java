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
        static int qnt_fantasmas = 3;
        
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
        static final int rosaSpawnX = 11;
        static final int rosaSpawnY = 12;
        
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
        
        // PISCA-PISCA da pastilha especial: troca a cada quadro.
        // Metade do tempo ela some, metade aparece.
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
        
        // DIFICULDADE PROGRESSIVA
        // Os fantasmas andam 1 vez a cada N quadros. Comer pastilhas deixa
        // eles mais rapidos: comecam devagar e aceleram ate andar a cada quadro.
        // Contar para tras comeca em 2 (lento) e vai ate 1 (rapido).
        static int contadorDeVelocidade = 0;
        static int quadrosPorMovimento = 2;
        static final int PASTILHAS_PARA_ACELERAR = 60;
        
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
        
        // Direcao atual do pacman e dos fantasmas (para girar os sprites).
        // Atualizada em todo quadro: moverPacman guarda a do pacman,
        // e o laco dos fantasmas guarda a de cada um.
        static char direcaoPacmanAtual = 'd';
        static char[] direcaoFantasmasAtual = new char[3];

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
                        // Manda o '.' original: quem desenha a bolinha
                        // e o CaracterDoMapa (pintarPastilha). Se mandar
                        // outro simbolo aqui, ele cai no desenho de texto.
                        mapaStr += PASTILHA;
                    } else if (mapa[y][x] == PASTILHA_ESPECIAL) {
                        mapaStr += PASTILHA_ESPECIAL;
                    } else {
                        mapaStr += mapa[y][x];
                    }
                }
                mapaStr += "\n";
            }
            
            // Printa o mapa na tela (so o mapa: o placar vai no rodape)
            // Direcoes antes do desenho: pacman e cada fantasma, na mesma
            // ordem em que aparecem no vetor (para o sprite girar certo)
            char[] direcaoFantasmas = new char[qnt_fantasmas];
            for (int i = 0; i < qnt_fantasmas && i < direcaoFantasmasAtual.length; ++i) {
                direcaoFantasmas[i] = direcaoFantasmasAtual[i];
            }
            for (int i = 0; i < qnt_fantasmas; ++i) {
                if (direcaoFantasmas[i] == 0) {
                    direcaoFantasmas[i] = ' ';
                }
            }
            tela.setDirecoes(direcaoPacmanAtual, direcaoFantasmas);
            tela.renderizarTela(mapaStr);
            
            // Placar: rodape da janela + titulo
            String placar = "PONTOS " + pontos + "    VIDAS " + vidas + "    RESTAM " + pastilhas;
            
            if (passosDeEspera > 0) {
                placar += "    Um fantasma te pegou!";
            } else if (passosAssustados > 0) {
                placar += "    Pode comer! (" + passosAssustados + ")";
            } else if (tela.isPausado()) {
                placar += "    PAUSADO";
            }
            
            tela.setPlacar(placar);
            tela.setTitulo("Pacman - " + pontos + " pontos   recorde " + recorde);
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
        
        // LINHA DO TUNEL: a unica linha que sai do mapa (lado esquerdo e direito).
        // Ela e descoberta sozinha a partir do desenho: e a linha que tem
        // pastilha a esquerda da coluna 0 (fora dela, nao teria como atravessar).
        static final int LINHA_DO_TUNEL = 12;
        
        // MOVE O PACMAN, ANDANDO SOZINHO NA DIRECAO ATUAL
        // No tunel, entrar por um lado sai pelo outro.
        static void moverPacman(Pacman pacman){
            char direcao = pacman.getDirecao();
            
            if (direcao == 'w' && pacmanPodeAndar(pacman.getX(), pacman.getY() - 1)) {
                pacman.andarCima();
            } else if (direcao == 's' && pacmanPodeAndar(pacman.getX(), pacman.getY() + 1)) {
                pacman.andarBaixo();
            } else if (direcao == 'a') {
                if (pacman.getY() == LINHA_DO_TUNEL && pacman.getX() == 0) {
                    pacman.setPosicao(largura - 1, LINHA_DO_TUNEL);
                } else if (pacmanPodeAndar(pacman.getX() - 1, pacman.getY())) {
                    pacman.andarEsquerda();
                }
            } else if (direcao == 'd') {
                if (pacman.getY() == LINHA_DO_TUNEL && pacman.getX() == largura - 1) {
                    pacman.setPosicao(0, LINHA_DO_TUNEL);
                } else if (pacmanPodeAndar(pacman.getX() + 1, pacman.getY())) {
                    pacman.andarDireita();
                }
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
        
        // ACELERA OS FANTASMAS A CADA PASTILHAS_PARA_ACELERAR COMIDAS
        static void acelerarSePreciso(){
            int comidas = 224 - pastilhas;
            int nivel = comidas / PASTILHAS_PARA_ACELERAR;
            
            if (nivel >= 2) {
                 quadrosPorMovimento = 1;
             } else if (nivel >= 1) {
                 quadrosPorMovimento = 1;
             } else {
                 quadrosPorMovimento = 2;
            }
        }
        
        // TUNEL: sair por uma ponta volta pela outra
        static void atravessarTunel(Fantasma fantasma){
            if (fantasma.getY() != LINHA_DO_TUNEL) {
                return;
            }
            
            if (fantasma.getX() == 0) {
                fantasma.posicionar(largura - 1, LINHA_DO_TUNEL);
            } else if (fantasma.getX() == largura - 1) {
                fantasma.posicionar(0, LINHA_DO_TUNEL);
            }
        }
        
        // RECOLOCA PACMAN E FANTASMAS NAS POSICOES INICIAIS
        static void reiniciarPosicoes(Pacman pacman, Fantasma[] fantasmas){
            posicionar(pacman, pacmanSpawnX, pacmanSpawnY);
            pacman.setDirecao('a');
            
            fantasmas[0].posicionar(azulSpawnX, azulSpawnY);
            fantasmas[1].posicionar(vermelhoSpawnX, vermelhoSpawnY);
            fantasmas[2].posicionar(rosaSpawnX, rosaSpawnY);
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
             contadorDeVelocidade = 0;
             quadrosPorMovimento = 2;
            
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
        
        // TELA DE INICIO: mostra o mapa atras e espera o ENTER.
        // Igual ao menu de fim de jogo, mas com as regras do comeco.
        static void telaDeInicio(){
            limparCenario();
            
            // Ultimo quadro ja pronto para o jogo comecar
            mapa[pacmanSpawnY][pacmanSpawnX] = 'c';
            mapa[azulSpawnY][azulSpawnX] = 'a';
            mapa[vermelhoSpawnY][vermelhoSpawnX] = 'v';
            mapa[rosaSpawnY][rosaSpawnX] = 'r';
            
            renderizarCenario();
            
            tela.mostrarInicio();
            
            while (true) {
                if (tela.consumirPedidoDeComecar()) {
                    tela.esconderMenu();
                    return;
                }
                
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ex) {
                    System.err.println("[inicio]: " + ex);
                }
            }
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
            fantasmas[2] = new FantasmaRosa(rosaSpawnX, rosaSpawnY);
            
            // Inicializa o cenario
            restaurarCenario();
            comerPastilha(pacman);
            
            // Menu de inicio: mostra o mapa e espera o ENTER
            telaDeInicio();
            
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
                quadroAtual++;
                renderizarCenario();
                
                // Limpar cenario
                limparCenario();
                
                // Reinicio pedido pelo jogador
                if (tela.consumirPedidoDeReinicio()) {
                    reiniciarPartida(pacman, fantasmas);
                    continue;
                }
                
                // A espera determina o FPS (muda com + e -)
                try {
                    Thread.sleep(esperaEntreQuadros);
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
                direcaoPacmanAtual = pacman.getDirecao();
                comerPastilha(pacman);
                
                // Movimento dos fantasmas: so anda quando o contador chega.
                // Quanto mais pastilhas o pacman comeu, mais rapido eles vao.
                acelerarSePreciso();
                
                contadorDeVelocidade++;
                
                if (contadorDeVelocidade >= quadrosPorMovimento) {
                    contadorDeVelocidade = 0;
                    
                    for(int i = 0;i < qnt_fantasmas;++i){
                        fantasmas[i].andar(mapaPadrao, pacman.getX(), pacman.getY());
                        atravessarTunel(fantasmas[i]);
                        direcaoFantasmasAtual[i] = fantasmas[i].getDirecao();
                    }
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
                        } else if (pego == 1) {
                            fantasmas[1].posicionar(vermelhoSpawnX, vermelhoSpawnY);
                        } else {
                            fantasmas[2].posicionar(rosaSpawnX, rosaSpawnY);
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
               
