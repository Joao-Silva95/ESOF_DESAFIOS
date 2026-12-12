package pt.ufp.mnsr.roteiros;

import java.util.Objects;

/**
 * Obra em exibição no Palácio dos Carrancas.
 *
 * @param id                   identificador único
 * @param titulo               título da obra
 * @param autor                autor da obra
 * @param categoria            categoria (escultura, pintura, ...)
 * @param tempoContemplacaoMin tempo médio, em minutos, que um visitante passa junto da obra
 * @param popularidade         índice de popularidade (maior = mais emblemática)
 */
public record Obra(String id, String titulo, String autor, CategoriaObra categoria,
                   int tempoContemplacaoMin, int popularidade) {

    public Obra {
        Objects.requireNonNull(id, "O id da obra é obrigatório");
        Objects.requireNonNull(titulo, "O título da obra é obrigatório");
        Objects.requireNonNull(categoria, "A categoria da obra é obrigatória");
        if (tempoContemplacaoMin <= 0) {
            throw new IllegalArgumentException(
                "O tempo de contemplação tem de ser positivo: " + tempoContemplacaoMin);
        }
    }
}
