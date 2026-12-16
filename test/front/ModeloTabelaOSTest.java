package front;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import OrdemServico.OrdemServico;
import OrdemServico.Status;
import login.Clientes;

class ModeloTabelaOSTest {

    @Test
    void exibeTracoParaServicoEDefeitoNulosEStatusInicialNaoAberta() {
        Clientes cliente = new Clientes("Maria", "52998224725", "11999990000", "maria@exemplo.com");
        OrdemServico os = new OrdemServico("Notebook", "Dell", "XPS", cliente);
        assertEquals(Status.NAO_ABERTA, os.getStatus());

        ModeloTabelaOS modelo = new ModeloTabelaOS();
        modelo.setOrdens(List.of(os));

        assertEquals("—", modelo.getValueAt(0, 4));
        assertEquals("—", modelo.getValueAt(0, 5));
        assertEquals(Status.class, modelo.getColumnClass(6));
    }
}
