package pt.ufp.mnsr.bilheteira;

import java.math.BigDecimal;

/**
 * Camada de dados: regista as vendas de bilhetes.
 * A implementação JDBC (com PreparedStatement e credenciais lidas de variáveis de ambiente)
 * fica isolada aqui, fora da lógica de negócio.
 */
public interface RegistoVendaRepository {

    void registar(PedidoBilhete pedido, BigDecimal valorFinal);
}
