package aex.aula3;

public class Fantasma {
    // LOCALIZACAO NA TELA:
    protected int x = 0;
    protected int y = 0;
    
    protected char cor = ' ';
    
    // Direcao em que ele veio, para nao voltar pelo mesmo corredor
    protected char ultimaDirecao = ' ';
    
    // Assustado anda para longe do pacman e pode ser comido
    protected boolean assustado = false;
    
    // Parede do mapa
    protected static final char PAREDE = '#';
    
    public Fantasma(int x, int y, char cor) {
        this.x = x;
        this.y = y;
        this.cor = cor;
    }
    
    public void andar(char[][] mapa, int pacmanX, int pacmanY){}
    
    // Direcao atual do movimento ('w', 's', 'a', 'd').
    // A base nao sabe; cada fantasma devolve a sua.
    public char getDirecao() {
        return ultimaDirecao;
    }
    
    // COLOCA O FANTASMA DIRETO NA POSICAO PEDIDA
    public void posicionar(int x, int y) {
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
        assustado = true;
    }
    
    public void pararDeAssustar() {
        assustado = false;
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
