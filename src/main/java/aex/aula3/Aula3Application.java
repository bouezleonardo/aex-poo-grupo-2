package aex.aula3;

// Imports do Spring Boot
import java.io.IOException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Scanner;

@SpringBootApplication
public class Aula3Application {
        // Quantidade de vidas
        static int vidas = 3;
        
        // Tamanho do mapa
        static int altura = 10;
        static int largura = 40;
        
        // Quantidade de fantasmas
        static int qnt_fantasmas = 2;
        
        // Mapa do jogo
        static char[][] mapa = new char[altura][largura];
        
        // Tela do jogo
        static JogoTela tela = new JogoTela(altura, largura);
        
        // LIMPA O MAPA
        static void limparCenario(){
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    mapa[y][x] = '.';
                    mapa[4][35] = '|';
                    
                }
            }
        }
        
        // RENDERIZA O CENARIO
        static void renderizarCenario(){
            // Texto do mapa
            String mapaStr = new String();
            
            // Gerar o texto do mapa para printar
            // na janela
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    mapaStr += mapa[y][x];
                }
                mapaStr += "\n";
            }
            // Printa o mapa na tela
            tela.renderizarTela(mapaStr);
        }
           
	public static void main(String[] args) {
            // Inicializa o personagem
            Pacman pacman = new Pacman(largura/2, altura/2);
            
            // Inicializa o fantasma
            Fantasma fantasmas[] = new Fantasma[qnt_fantasmas];
            
            fantasmas[0] = new FantasmaAzul(largura/2, altura/2);
            fantasmas[1] = new FantasmaVermelho(largura/2-1, altura/2-1);
            
            // Inicializa o cenario
            limparCenario();
            
            // Loop principal
            Scanner scanner = new Scanner(System.in);
            
            char direcao = 'a';
            
            while(true) { 
                int y = pacman.getY();
                int x = pacman.getX();
                
                // Incluir pacman no mapa
                mapa[y][x] = 'c';
                
                // Incluir fantasmas no mapa
                for(int i = 0;i < qnt_fantasmas;++i){
                    int x_fantasma = fantasmas[i].getX();
                    int y_fantasma = fantasmas[i].getY();
                    mapa[y_fantasma][x_fantasma] = fantasmas[i].getCor();    
                }
           
                // Renderizar cenario
                renderizarCenario();
                
                // Limpar cenario
                limparCenario();
                
                // A espera determina o FPS 
                try {
                    Thread.sleep(300);
                } catch (InterruptedException ex) {
                    System.err.println("[main]: "+ex);
                }         

                // Input do usuario
                char tecla = tela.getTecla();
                if (tecla == 'w') {
                    direcao = 'w';
                    if (y > 0 ){
                            y -= 1;
                    }
                }
                if (tecla == 's') {
                   direcao = 's';
                   if (y < altura - 1){
                        y += 1;
                   }
                }

                if (tecla == 'a') {
                        direcao = 'a';
                        if (x > 0 ){
                                x -= 1;
                        }

                }

                if (tecla == 'd') {
                        direcao = 'd';
                        if ( x < largura - 1){
                                x += 1;
                        }
                }
                if (mapa[y][x] != '|'){ 
                        if (direcao == 'w' && pacman.getY() > 0) {
                          pacman.andarCima();
                        }

                         if (direcao == 's'&& pacman.getY() < altura - 1 ) {
                          pacman.andarBaixo();
                        }

                          if (direcao == 'a'&& pacman.getX() > 0) {
                          pacman.andarEsquerda();
                        }

                        if (direcao == 'd'&& pacman.getX() < largura - 1 ) {
                          pacman.andarDireita();
                        }
                }
                tela.limparTecla();
                
                // Movimento dos fantasmas
                for(int i = 0;i < qnt_fantasmas;++i){
                    fantasmas[i].andar(mapa);
                }
        }
    }
}
               
