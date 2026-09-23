package aex.aula3;

// Imports do Spring Boot
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Aula3Application {
        static int vidas = 3;
        
        static int altura = 10;
        static int largura = 10;
        
        static char[][] mapa = new char[altura][largura];
        
        static void limpar_cenario(){
            for(int i = 0;i < altura;++i){
                for(int j = 0;j < largura;++j){
                    mapa[i][j] = '.';
                }
            }
        }
        
        static void renderizar_cenario(){
            for(int i = 0;i < altura;++i){
                for(int j = 0;j < largura;++j){
                    System.out.print(mapa[i][j]);
                }
                System.out.println();
            }
        }
           
	public static void main(String[] args) {
            Pacman pacman = new Pacman(largura/2, altura/2);
            
            limpar_cenario();
            while(true) {
                try {
                    // 60 FPS
                    Thread.sleep(17);
                } catch (InterruptedException ex) {
                    System.getLogger(Aula3Application.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
                
                System.out.println("###########################");
                
                int y = pacman.getY();
                int x = pacman.getX();
                
                mapa[y][x] = 'c';
                
                if(x < largura-1) {
                   pacman.andarDireita();
                }
             
                // RENDERIZAR CENARIO
                renderizar_cenario();
                
                // LIMPAR CENARIO
                limpar_cenario();
            }
                       
            /*// Chamadas da Tela e da Aplicacao Spring
            System.setProperty("java.awt.headless", "false");
            SpringApplication.run(Aula3Application.class, args);

            // Cria e invoca a Tela
            java.awt.EventQueue.invokeLater(() -> {

                JogoTela tela = new JogoTela();
                tela.exibirJanela();

            }); // FIM DO INVOCADOR*/
                
	} // FIM DA MAIN

} // FIM DA CLASSE