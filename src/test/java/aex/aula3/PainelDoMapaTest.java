package aex.aula3;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Confere se o tabuleiro continua visível ao abrir o menu e ao redimensionar
 * o painel. Verificar os cantos ajuda a detectar células encobertas ou fora da área.
 */
class PainelDoMapaTest {
    @Test
    void mapaContinuaVisivelComMenuEAoRedimensionar() throws Exception {
        EventQueue.invokeAndWait(() -> {
            PainelDoMapa mapa = new PainelDoMapa(26, 28, new Font("Monospaced", Font.PLAIN, 36), 28, 44);
            CaracterDoMapa[] cantos = {mapa.celula(0, 0), mapa.celula(27, 0),
                                       mapa.celula(0, 25), mapa.celula(27, 25)};
            for (CaracterDoMapa canto : cantos) canto.setParede(true);
            mapa.celula(1, 1).setTexto('.');

            JPanel menu = new JPanel();
            menu.setBackground(Color.MAGENTA);
            mapa.mostrarMenu(menu);
            conferirDesenho(mapa, cantos, 700, 400);
            assertTrue(cantos[0].getParent().getBounds().contains(menu.getBounds()));

            mapa.esconderMenu();
            conferirDesenho(mapa, cantos, 420, 800);
            conferirDesenho(mapa, cantos, 1400, 1100);
        });
    }

    private void conferirDesenho(PainelDoMapa mapa, CaracterDoMapa[] cantos, int largura, int altura) {
        mapa.setSize(largura, altura);
        mapa.doLayout();
        cantos[0].getParent().doLayout();
        BufferedImage quadro = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = quadro.createGraphics();
        mapa.printAll(g);
        g.dispose();

        Rectangle area = new Rectangle(largura, altura);
        for (CaracterDoMapa canto : cantos) {
            Rectangle limites = SwingUtilities.convertRectangle(canto.getParent(), canto.getBounds(), mapa);
            assertTrue(limites.width > 0 && limites.height > 0 && area.contains(limites));
            assertEquals(CaracterDoMapa.COR_PAREDE.getRGB(),
                         quadro.getRGB(limites.x + limites.width / 2, limites.y + limites.height / 2));
        }
        CaracterDoMapa comida = mapa.celula(1, 1);
        Point centro = SwingUtilities.convertPoint(comida, comida.getWidth() / 2, comida.getHeight() / 2, mapa);
        assertNotEquals(Color.BLACK.getRGB(), quadro.getRGB(centro.x, centro.y));
        assertEquals(mapa.isMenuAberto() ? Color.MAGENTA.getRGB() : Color.BLACK.getRGB(),
                     quadro.getRGB(largura / 2, altura / 2));
    }
}
