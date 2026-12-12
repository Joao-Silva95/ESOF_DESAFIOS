package pt.ufp.mnsr.bilheteira;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculadoraPrecoBilheteTest {

    private final CalculadoraPrecoBilhete calculadora = new CalculadoraPrecoBilhete();

    /**
     * Teste de caracterização: os valores esperados foram obtidos executando o método
     * legado {@code Proc.p()} ANTES da refatorização (ver docs/fichas/ficha5.md).
     * Garante que a refatorização não alterou o comportamento observável.
     * Única diferença intencional: o resultado é arredondado ao cêntimo (62.475 -> 62.48).
     */
    @ParameterizedTest(name = "{0} x{1}, origem={2}, cartão={3} -> {4} EUR")
    @CsvSource({
        "GRUPO_ESCOLAR,   10, OUTRA,           false, 35.00",
        "GRUPO_ESCOLAR,   20, OUTRA,           false, 70.00",
        "GRUPO_ESCOLAR,   21, OUTRA,           false, 62.48",
        "GRUPO_ESCOLAR,   30, RESIDENTE_PORTO, false, 44.63",
        "SENIOR,           1, OUTRA,           false, 5.00",
        "SENIOR,           1, OUTRA,           true,  4.00",
        "SENIOR,           4, OUTRA,           true,  19.00",
        "SENIOR,           2, RESIDENTE_PORTO, true,  4.50",
        "JOVEM_ESTUDANTE,  4, OUTRA,           false, 10.00",
        "JOVEM_ESTUDANTE,  4, RESIDENTE_PORTO, false, 5.00"
    })
    @DisplayName("mantém os preços do código legado")
    void mantemOsPrecosDoCodigoLegado(TipoBilhete tipo, int quantidade, OrigemVisitante origem,
                                      boolean cartaoSenior, BigDecimal esperado) {
        PedidoBilhete pedido = new PedidoBilhete(tipo, quantidade, origem, cartaoSenior);

        assertEquals(esperado, calculadora.calcular(pedido));
    }

    @Test
    @DisplayName("limite: 20 alunos ainda não têm desconto de grupo, 21 já têm")
    void descontoDeGrupoSoAcimaDe20Alunos() {
        BigDecimal vinteAlunos = calculadora.calcular(pedido(TipoBilhete.GRUPO_ESCOLAR, 20));
        BigDecimal vinteEUmAlunos = calculadora.calcular(pedido(TipoBilhete.GRUPO_ESCOLAR, 21));

        assertEquals(new BigDecimal("70.00"), vinteAlunos);
        assertEquals(new BigDecimal("62.48"), vinteEUmAlunos);
    }

    @Test
    @DisplayName("o cartão sénior não dá desconto noutros tipos de bilhete")
    void cartaoSeniorSoSeAplicaABilheteSenior() {
        PedidoBilhete jovemComCartao = new PedidoBilhete(TipoBilhete.JOVEM_ESTUDANTE, 1, OrigemVisitante.OUTRA, true);

        assertEquals(new BigDecimal("2.50"), calculadora.calcular(jovemComCartao));
    }

    @Test
    @DisplayName("rejeita quantidade zero ou negativa (no legado devolvia 0 e gravava na BD)")
    void rejeitaQuantidadeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> pedido(TipoBilhete.SENIOR, 0));
        assertThrows(IllegalArgumentException.class, () -> pedido(TipoBilhete.SENIOR, -3));
    }

    @Test
    @DisplayName("rejeita pedido sem tipo de bilhete (no legado, t=9 devolvia 0)")
    void rejeitaTipoEmFalta() {
        assertThrows(NullPointerException.class,
            () -> new PedidoBilhete(null, 5, OrigemVisitante.OUTRA, false));
    }

    private static PedidoBilhete pedido(TipoBilhete tipo, int quantidade) {
        return new PedidoBilhete(tipo, quantidade, OrigemVisitante.OUTRA, false);
    }
}
