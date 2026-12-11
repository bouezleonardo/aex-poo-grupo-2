package aex.aula3;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * Agrupa tema, movimento suave e tela cheia em um único valor. Salva as escolhas
 * em um arquivo de propriedades e fornece valores padrão para abrir o jogo
 * na primeira partida.
 */
record PreferenciasVisuais(Tema tema, boolean suave, boolean telaCheia) {
    static final PreferenciasVisuais PADRAO = new PreferenciasVisuais(Tema.CLASSICO, true, false);

    static PreferenciasVisuais carregar(Path arquivo) {
        Properties valores = new Properties();
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            valores.load(entrada);
            return new PreferenciasVisuais(Tema.valueOf(valores.getProperty("tema", PADRAO.tema.name())),
                    !"false".equals(valores.getProperty("movimentoSuave")),
                    "true".equals(valores.getProperty("telaCheia")));
        } catch (NoSuchFileException e) {
            return PADRAO;
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Não foi possível ler as configurações: " + e.getMessage());
            return PADRAO;
        }
    }

    void salvar(Path arquivo) {
        Properties valores = new Properties();
        valores.setProperty("tema", tema.name());
        valores.setProperty("movimentoSuave", String.valueOf(suave));
        valores.setProperty("telaCheia", String.valueOf(telaCheia));
        try {
            Path pasta = Files.createDirectories(arquivo.toAbsolutePath().getParent());
            Path temporario = Files.createTempFile(pasta, "config-", ".tmp");
            try {
                try (OutputStream saida = Files.newOutputStream(temporario)) {
                    valores.store(saida, "Pac-Man");
                }
                try {
                    Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporario);
            }
        } catch (IOException e) {
            System.err.println("Não foi possível salvar as configurações: " + e.getMessage());
        }
    }
}
