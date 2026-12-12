package pt.ufp.mnsr.bilheteira;

import java.util.Objects;

/**
 * Dados de um pedido de compra de bilhetes.
 * Substitui os quatro parâmetros crípticos {@code (int t, int n, String c, boolean s)}.
 *
 * @param tipo            tipo de bilhete
 * @param quantidade      número de bilhetes (tem de ser maior que zero)
 * @param origem          origem do visitante
 * @param temCartaoSenior se o visitante sénior apresenta cartão de desconto
 */
public record PedidoBilhete(TipoBilhete tipo, int quantidade, OrigemVisitante origem, boolean temCartaoSenior) {

    public PedidoBilhete {
        Objects.requireNonNull(tipo, "O tipo de bilhete é obrigatório");
        Objects.requireNonNull(origem, "A origem do visitante é obrigatória");
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de bilhetes tem de ser maior que zero: " + quantidade);
        }
    }
}
