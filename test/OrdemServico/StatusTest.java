package OrdemServico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StatusTest {

    @Test
    void doNomeRetornaConstanteCorrespondenteParaTodosOsValores() {
        for (Status status : Status.values()) {
            assertEquals(status, Status.doNome(status.name()));
        }
    }

    @Test
    void doNomeLancaExcecaoComMensagemDescritivaParaValoresInvalidos() {
        IllegalArgumentException exDescricao = assertThrows(IllegalArgumentException.class,
                () -> Status.doNome("Aberta"));
        assertTrue(exDescricao.getMessage().contains("Aberta"));

        IllegalArgumentException exNulo = assertThrows(IllegalArgumentException.class,
                () -> Status.doNome(null));
        assertTrue(exNulo.getMessage().contains("null"));
    }
}
