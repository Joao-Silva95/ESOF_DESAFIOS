package pt.ufp.mnsr.bilheteira;

import java.math.BigDecimal;

/**
 * Tarifa individual de entrada em função da idade (Ficha 6, Exercício 2.1).
 */
public class CalculadoraTarifaIdade {

    static final int IDADE_MINIMA_VALIDA = 0;
    static final int IDADE_MAXIMA_VALIDA = 120;
    static final int IDADE_MAXIMA_INFANTIL = 11;
    static final int IDADE_MAXIMA_JOVEM = 25;
    static final int IDADE_MAXIMA_ADULTO = 64;

    static final BigDecimal TARIFA_INFANTIL = new BigDecimal("0.00");
    static final BigDecimal TARIFA_JOVEM = new BigDecimal("4.00");
    static final BigDecimal TARIFA_INTEIRA = new BigDecimal("8.00");
    static final BigDecimal TARIFA_SENIOR = new BigDecimal("6.00");

    public BigDecimal tarifaPara(int idade) {
        if (idade < IDADE_MINIMA_VALIDA || idade > IDADE_MAXIMA_VALIDA) {
            throw new IllegalArgumentException("Idade inválida: " + idade);
        }
        if (idade <= IDADE_MAXIMA_INFANTIL) {
            return TARIFA_INFANTIL;
        }
        if (idade <= IDADE_MAXIMA_JOVEM) {
            return TARIFA_JOVEM;
        }
        if (idade <= IDADE_MAXIMA_ADULTO) {
            return TARIFA_INTEIRA;
        }
        return TARIFA_SENIOR;
    }
}
