package aex.aula3;

import java.awt.Point;

/**
 * Reúne o estado e os movimentos que as quatro cores compartilham, como atravessar
 * um corredor, fugir sob efeito da estrela e voltar à posição inicial. O jogo pode
 * percorrer um único vetor de fantasmas: cada subclasse escolhe sua rota em andar.
 */
public class Fantasma {
    final PassoNaGrade passo = new PassoNaGrade();
    // LOCALIZACAO NA TELA:
    protected int x = 0;
    protected int y = 0;
    private final int inicioX;
    private final int inicioY;
    
    protected char cor = ' ';
    
    // Direcao em que ele veio, para nao voltar pelo mesmo corredor
    protected char ultimaDirecao = ' ';
    
    // Assustado anda para longe do pacman e pode ser comido
    protected boolean assustado = false;
    private boolean comido;
    
    // Parede do mapa
    protected static final char PAREDE = '#';
    
    public Fantasma(int x, int y, char cor) {
        this.inicioX = x;
        this.inicioY = y;
        this.x = x;
        this.y = y;
        this.cor = cor;
    }
    
    public void andar(char[][] mapa, int pacmanX, int pacmanY){}

    public void andar(char[][] mapa, Pacman pacman) {
        andar(mapa, pacman.getX(), pacman.getY());
    }

    void avancarNoCorredor(char[][] mapa, Pacman pacman) {
        if (passo.chegou()) {
            int origemX = x, origemY = y;
            andar(mapa, pacman);
            passo.iniciar(origemX, origemY, x, y, mapa[0].length);
        }
        passo.avancar(PassoNaGrade.RITMO_FANTASMA);
    }

    public void voltarAoInicio() {
        posicionar(inicioX, inicioY);
        ultimaDirecao = ' ';
    }

    protected void moverPara(Point destino, char direcao) {
        posicionar(destino.x, destino.y);
        ultimaDirecao = direcao;
    }

    protected void andarPelasDistancias(char[][] mapa, int[][] distancias, boolean afastar) {
        int melhorDistancia = afastar ? -1 : Integer.MAX_VALUE;
        Point melhor = null;
        char melhorDirecao = ' ';
        for (char direcao : Labirinto.DIRECOES) {
            Point vizinho = Labirinto.destino(mapa, x, y, direcao);
            if (vizinho == null) continue;
            int distancia = distancias[vizinho.y][vizinho.x];
            if (distancia >= 0 && (afastar ? distancia > melhorDistancia : distancia < melhorDistancia)) {
                melhorDistancia = distancia;
                melhor = vizinho;
                melhorDirecao = direcao;
            }
        }
        if (melhor != null) moverPara(melhor, melhorDirecao);
    }

    protected void fugir(char[][] mapa, int pacmanX, int pacmanY) {
        andarPelasDistancias(mapa, Labirinto.distanciasAte(mapa, pacmanX, pacmanY), true);
    }
    
    // Direcao atual do movimento ('w', 's', 'a', 'd').
    // A base nao sabe; cada fantasma devolve a sua.
    public char getDirecao() {
        return ultimaDirecao;
    }
    
    // COLOCA O FANTASMA DIRETO NA POSICAO PEDIDA
    public void posicionar(int x, int y) {
        passo.concluir();
        this.x = x;
        this.y = y;
    }
    
    // ANDAR PARA CIMA:
    public void andarCima() {
        y-=1;
    }
    
    // ANDAR PARA BAIXO:
    public void andarBaixo() {
        y+=1;
    }
    
    // ANDAR PARA ESQUERDA:
    public void andarEsquerda() {
        x-=1;
    }
    
    // ANDAR PARA DIREITA:
    public void andarDireita() {
        x+=1;
    }
    
    // Verifica se a celula existe e nao e parede
    protected boolean podeAndar(char[][] mapa, int cx, int cy) {
        if (cy < 0 || cy >= mapa.length) {
            return false;
        }
        if (cx < 0 || cx >= mapa[0].length) {
            return false;
        }
        return mapa[cy][cx] != PAREDE;
    }
    
    public void assustar() {
        if (!comido) assustado = true;
    }
    
    public void pararDeAssustar() {
        assustado = false;
        comido = false;
    }
    
    public void serComido() {
        voltarAoInicio();
        assustado = false;
        comido = true;
    }

    public boolean foiComido() {
        return comido;
    }

    public boolean isAssustado() {
        return assustado;
    }
    
    public int getY(){
        return y;
    }
    
    public int getX(){
        return x;
    }
    
    public char getCor(){
        return cor;
    }
}
