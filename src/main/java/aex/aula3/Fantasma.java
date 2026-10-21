/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

/**
 *
 * @author leobo
 */
public class Fantasma {
    // LOCALIZACAO NA TELA:
    protected int x = 0;
    protected int y = 0;
    
    protected char cor = ' ';
    
    public Fantasma(int x, int y, char cor) {
        this.x = x;
        this.y = y;
        this.cor = cor;
    }
    
    public void andar(char[][] mapa, int pacmanX, int pacmanY){}
    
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
