package pt.ufp.mnsr.bilheteira;

import java.math.BigDecimal;

/**
 * Tipos de bilhete vendidos no Museu Nacional Soares dos Reis.
 * Substitui os códigos mágicos 1, 2 e 3 do método legado {@code Proc.p()}.
 */
public enum TipoBilhete {
    GRUPO_ESCOLAR(new BigDecimal("3.50")),
    SENIOR(new BigDecimal("5.00")),
    JOVEM_ESTUDANTE(new BigDecimal("2.50"));

    private final BigDecimal precoUnitario;

    TipoBilhete(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }
}
