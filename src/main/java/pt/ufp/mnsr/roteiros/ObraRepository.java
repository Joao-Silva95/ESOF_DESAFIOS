package pt.ufp.mnsr.roteiros;

import java.util.List;

/**
 * Camada de dados: acesso às obras do acervo em exibição.
 */
public interface ObraRepository {

    List<Obra> listarObrasEmExibicao();
}
