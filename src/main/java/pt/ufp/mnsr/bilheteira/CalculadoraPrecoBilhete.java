package pt.ufp.mnsr.bilheteira;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula o preço final de um pedido de bilhetes, aplicando as regras de desconto do museu.
 * Não faz I/O nem acede à base de dados: é lógica de negócio pura (fácil de testar).
 */
public class CalculadoraPrecoBilhete {

    static final int LIMITE_GRUPO_ESCOLAR_COM_DESCONTO = 20;
    static final BigDecimal FATOR_DESCONTO_GRUPO = new BigDecimal("0.85");
    static final BigDecimal DESCONTO_CARTAO_SENIOR = new BigDecimal("1.00");
    static final BigDecimal FATOR_DESCONTO_RESIDENTE = new BigDecimal("0.50");
    private static final int CASAS_DECIMAIS_EURO = 2;

    public BigDecimal calcular(PedidoBilhete pedido) {
        BigDecimal preco = calcularPrecoBase(pedido);
        preco = aplicarDescontoGrupoEscolar(pedido, preco);
        preco = aplicarDescontoCartaoSenior(pedido, preco);
        preco = aplicarDescontoResidente(pedido, preco);
        return preco.setScale(CASAS_DECIMAIS_EURO, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularPrecoBase(PedidoBilhete pedido) {
        return pedido.tipo().getPrecoUnitario().multiply(BigDecimal.valueOf(pedido.quantidade()));
    }

    private BigDecimal aplicarDescontoGrupoEscolar(PedidoBilhete pedido, BigDecimal preco) {
        boolean grupoGrande = pedido.quantidade() > LIMITE_GRUPO_ESCOLAR_COM_DESCONTO;
        if (pedido.tipo() == TipoBilhete.GRUPO_ESCOLAR && grupoGrande) {
            return preco.multiply(FATOR_DESCONTO_GRUPO);
        }
        return preco;
    }

    private BigDecimal aplicarDescontoCartaoSenior(PedidoBilhete pedido, BigDecimal preco) {
        if (pedido.tipo() == TipoBilhete.SENIOR && pedido.temCartaoSenior()) {
            return preco.subtract(DESCONTO_CARTAO_SENIOR);
        }
        return preco;
    }

    private BigDecimal aplicarDescontoResidente(PedidoBilhete pedido, BigDecimal preco) {
        if (pedido.origem() == OrigemVisitante.RESIDENTE_PORTO) {
            return preco.multiply(FATOR_DESCONTO_RESIDENTE);
        }
        return preco;
    }
}
