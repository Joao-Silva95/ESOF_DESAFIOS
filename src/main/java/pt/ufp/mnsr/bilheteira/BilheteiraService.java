package pt.ufp.mnsr.bilheteira;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Camada de negócio: vende bilhetes, calculando o preço e registando a venda.
 * Recebe as dependências pelo construtor para poderem ser substituídas por mocks nos testes.
 */
public class BilheteiraService {

    private final CalculadoraPrecoBilhete calculadora;
    private final RegistoVendaRepository registoVendas;

    public BilheteiraService(CalculadoraPrecoBilhete calculadora, RegistoVendaRepository registoVendas) {
        this.calculadora = Objects.requireNonNull(calculadora);
        this.registoVendas = Objects.requireNonNull(registoVendas);
    }

    public BigDecimal venderBilhetes(PedidoBilhete pedido) {
        BigDecimal valorFinal = calculadora.calcular(pedido);
        registoVendas.registar(pedido, valorFinal);
        return valorFinal;
    }
}
