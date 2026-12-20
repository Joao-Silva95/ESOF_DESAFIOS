package pt.ufp.mnsr.bilheteira;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Partições de equivalência (PE) e análise de valores-limite (AVL) — Ficha 6, Exercício 2.1.
 */
class CalculadoraTarifaIdadeTest {

    private final CalculadoraTarifaIdade calculadora = new CalculadoraTarifaIdade();

    @ParameterizedTest(name = "idade {0} -> {1} EUR ({2})")
    @CsvSource({
        "0,   0.00, PE2 Infantil - limite inferior",
        "11,  0.00, PE2 Infantil - limite superior",
        "12,  4.00, PE3 Jovem - limite inferior",
        "25,  4.00, PE3 Jovem - limite superior",
        "26,  8.00, PE4 Adulto - limite inferior",
        "64,  8.00, PE4 Adulto - limite superior",
        "65,  6.00, PE5 Sénior - limite inferior",
        "120, 6.00, PE5 Sénior - limite superior"
    })
    @DisplayName("valores-limite de cada partição válida")
    void valoresLimiteValidos(int idade, BigDecimal tarifaEsperada, String particao) {
        assertEquals(tarifaEsperada, calculadora.tarifaPara(idade), particao);
    }

    @ParameterizedTest(name = "idade {0} é inválida")
    @ValueSource(ints = {-100, -1, 121, 150})
    @DisplayName("PE1/PE6: idades inválidas lançam IllegalArgumentException")
    void idadesInvalidas(int idade) {
        assertThrows(IllegalArgumentException.class, () -> calculadora.tarifaPara(idade));
    }
}
