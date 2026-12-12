package pt.ufp.mnsr.roteiros;

import java.util.List;

/**
 * Roteiro gerado para um visitante: lista ordenada de obras e tempo total estimado.
 *
 * @param duracao       duração escolhida pelo visitante
 * @param obras         obras a visitar, por ordem
 * @param tempoTotalMin tempo total estimado (contemplação + deslocações), em minutos
 */
public record Roteiro(DuracaoRoteiro duracao, List<Obra> obras, int tempoTotalMin) {

    public Roteiro {
        obras = List.copyOf(obras);
    }

    public int numeroDeObras() {
        return obras.size();
    }
}
