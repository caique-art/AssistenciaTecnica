package front;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MensagensTest {

    @Test
    void mensagemDeRetornaTextoPadraoQuandoExcecaoNaoTemMensagem() {
        String msg = Mensagens.mensagemDe(new RuntimeException());
        assertNotNull(msg);
        assertTrue(msg.contains("RuntimeException"));
    }

    @Test
    void mensagemDeUsaMensagemDaCausaQuandoTopoNaoTemMensagem() {
        Exception causa = new IllegalStateException("Falha de conexão");
        RuntimeException topo = new RuntimeException((String) null, causa);
        assertEquals("Falha de conexão", Mensagens.mensagemDe(topo));
    }

    @Test
    void mensagemDeUsaMensagemDiretaQuandoPresente() {
        assertEquals("Erro direto", Mensagens.mensagemDe(new RuntimeException("Erro direto")));
    }
}
