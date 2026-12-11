package aex.aula3;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Confere os valores da primeira partida, a leitura das preferências salvas
 * e a recuperação quando o arquivo contém um tema desconhecido.
 */
class PreferenciasVisuaisTest {
    @TempDir Path pasta;

    @Test
    void primeiraPartidaUsaClassicoEMudancasPersistem() {
        Path arquivo = pasta.resolve("pacman/visual.properties");
        assertEquals(PreferenciasVisuais.PADRAO, PreferenciasVisuais.carregar(arquivo));
        PreferenciasVisuais neon = new PreferenciasVisuais(Tema.NEON, false, true);
        neon.salvar(arquivo);
        assertEquals(neon, PreferenciasVisuais.carregar(arquivo));
        PreferenciasVisuais oceano = new PreferenciasVisuais(Tema.OCEANO, true, false);
        oceano.salvar(arquivo);
        assertEquals(oceano, PreferenciasVisuais.carregar(arquivo));
    }

    @Test
    void temaDesconhecidoPermiteAbrirOJogo() throws Exception {
        Path arquivo = pasta.resolve("visual.properties");
        Files.writeString(arquivo, "tema=DESCONHECIDO");
        assertEquals(PreferenciasVisuais.PADRAO, PreferenciasVisuais.carregar(arquivo));
    }
}
