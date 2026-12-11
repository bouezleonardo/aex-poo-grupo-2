package aex.aula3;

import java.awt.Color;

/**
 * Agrupa as cores de cada tema em uma paleta. Janela e tabuleiro consultam a mesma
 * opção para desenhar paredes, contornos e destaques com cores coordenadas.
 */
enum Tema {
    CLASSICO("Clássico", 0x000000, 0x2255DD, 0x79A7FF, 0x11182A, 0xFFDC48),
    NEON("Néon violeta", 0x10091D, 0x62359E, 0xCE9CFF, 0x241634, 0xFFAEEC),
    OCEANO("Oceano", 0x041719, 0x14616B, 0x74DDD3, 0x102B31, 0x82F4C8);

    final String nome;
    final Color fundo, parede, contorno, painel, destaque;

    Tema(String nome, int fundo, int parede, int contorno, int painel, int destaque) {
        this.nome = nome;
        this.fundo = new Color(fundo);
        this.parede = new Color(parede);
        this.contorno = new Color(contorno);
        this.painel = new Color(painel);
        this.destaque = new Color(destaque);
    }

    @Override
    public String toString() {
        return nome;
    }
}
