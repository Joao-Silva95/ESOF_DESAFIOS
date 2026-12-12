package pt.ufp.mnsr.bilheteira;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BilheteiraServiceTest {

    /** Repositório falso (test double): guarda o que recebeu em vez de escrever numa BD real. */
    private static class RegistoVendaFalso implements RegistoVendaRepository {
        private PedidoBilhete pedidoRegistado;
        private BigDecimal valorRegistado;
        private int chamadas;

        @Override
        public void registar(PedidoBilhete pedido, BigDecimal valorFinal) {
            pedidoRegistado = pedido;
            valorRegistado = valorFinal;
            chamadas++;
        }
    }

    @Test
    @DisplayName("calcula o preço e regista a venda uma única vez com o valor final")
    void vendaCalculaERegista() {
        RegistoVendaFalso registo = new RegistoVendaFalso();
        BilheteiraService bilheteira = new BilheteiraService(new CalculadoraPrecoBilhete(), registo);
        PedidoBilhete pedido = new PedidoBilhete(TipoBilhete.SENIOR, 2, OrigemVisitante.OUTRA, false);

        BigDecimal valor = bilheteira.venderBilhetes(pedido);

        assertEquals(new BigDecimal("10.00"), valor);
        assertEquals(1, registo.chamadas);
        assertSame(pedido, registo.pedidoRegistado);
        assertEquals(valor, registo.valorRegistado);
    }
}
