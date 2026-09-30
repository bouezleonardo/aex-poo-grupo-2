package aex.aula3;

// Imports do Spring Boot
import java.io.IOException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Aula3Application {
        // Quantidade de vidas
        static int vidas = 3;
        
        // Tamanho do mapa
        static int altura = 10;
        static int largura = 40;
        
        // Mapa do jogo
        static char[][] mapa = new char[altura][largura];
        
        // Tela do jogo
        static JogoTela tela = new JogoTela(altura, largura);
        
        // LIMPA O MAPA
        static void limparCenario(){
            for(int y = 0;y < altura;++y){
                for(int x = 0;x < largura;++x){
                    mapa[y][x] = '.';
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
            
            // Inicializa o cenario
            limparCenario();
            
            // Loop principal
            while(true) { 
                int y = pacman.getY();
                int x = pacman.getX();
                
                mapa[y][x] = 'c';
             
                // Renderizar cenario
                renderizarCenario();
                
                // Limpar cenario
                limparCenario();
                
                // A espera determina o FPS 
                try {
                    Thread.sleep(17);
                } catch (InterruptedException ex) {
                    System.err.println("[main]: "+ex);
                }
                
                // TAREFA PRA CASA: fazer o input do usuario
                
                if(x < largura-1) {
                   pacman.andarDireita();
                }
            }       
	}
}