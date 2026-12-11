package aex.aula3;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Usa instantes de tempo controlados para conferir a interpolação dos personagens,
 * a travessia pelas duas bordas do túnel e o reposicionamento imediato.
 */
class MovimentoVisualTest {
    @Test
    void interpolaCadaFracaoDoPassoDoFantasmaInclusiveNoTunel() {
        MovimentoVisual ator = new MovimentoVisual();
        ator.atualizar(27, 12, 'a', 'd', 28, 0, 50);
        for (int i = 0; i < 5; i++) {
            double destino = -1 + (i + 1) / 5.0;
            ator.atualizar(destino, 12, 'a', 'd', 28, i * 50, 50);
            assertEquals(-1 + (i + 0.5) / 5, ator.x(i * 50 + 25), 1e-9);
        }
        ator.atualizar(1.0 / 5, 12, 'a', 'd', 28, 250, 50);
        assertEquals(0.5 / 5, ator.x(275), 1e-9);
    }

    @Test
    void desenhaEntreAsCasasMesmoQuandoRecebeDeNovoOMesmoDestino() {
        MovimentoVisual ator = new MovimentoVisual();
        ator.atualizar(1, 2, 'c', 'd', 28, 0, 200);
        ator.atualizar(2, 2, 'c', 'd', 28, 1000, 200);
        ator.atualizar(2, 2, 'c', 'd', 28, 1050, 200);
        assertEquals(1.5, ator.x(1100));
        assertEquals(2, ator.y(1100));
        assertEquals(2, ator.x(1200));
    }

    @Test
    void atravessaAsBordasDoTunelNosDoisSentidos() {
        MovimentoVisual ator = new MovimentoVisual();
        ator.atualizar(0, 12, 'a', 'a', 28, 0, 200);
        ator.atualizar(27, 12, 'a', 'a', 28, 1000, 200);
        assertEquals(27.5, ator.x(1100));
        ator.atualizar(0, 12, 'a', 'd', 28, 1200, 200);
        assertEquals(-0.5, ator.x(1300));
    }

    @Test
    void reposicionaSemCruzarParedesEPermiteDesligarSuavizacao() {
        MovimentoVisual ator = new MovimentoVisual();
        ator.atualizar(5, 8, 'r', 'd', 28, 0, 200);
        ator.atualizar(13, 12, 'r', 'a', 28, 1000, 200);
        assertEquals(13, ator.x(1000));
        assertEquals(12, ator.y(1000));
        ator.atualizar(12, 12, 'r', 'a', 28, 1100, 200);
        ator.concluir();
        assertEquals(12, ator.x(1110));
        ator.visivel = false;
        ator.atualizar(11, 12, 'r', 'a', 28, 1200, 200);
        assertEquals(11, ator.x(1200));
    }
}
