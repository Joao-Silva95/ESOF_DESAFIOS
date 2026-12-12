package pt.ufp.mnsr.roteiros;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Camada de negócio: gera roteiros que cabem no tempo disponível do visitante (US-01).
 * Escolhe as obras mais populares primeiro, sem ultrapassar a duração pedida.
 */
public class RoteiroService {

    static final int TEMPO_DESLOCACAO_ENTRE_OBRAS_MIN = 1;

    private final ObraRepository obraRepository;

    public RoteiroService(ObraRepository obraRepository) {
        this.obraRepository = Objects.requireNonNull(obraRepository);
    }

    public Roteiro gerarPorDuracao(DuracaoRoteiro duracao) {
        Objects.requireNonNull(duracao, "A duração do roteiro é obrigatória");
        List<Obra> selecionadas = new ArrayList<>();
        int tempoAcumulado = 0;
        for (Obra obra : obrasPorPopularidade()) {
            int tempoComObra = tempoAcumulado + tempoNecessario(obra);
            if (tempoComObra <= duracao.getMinutos()) {
                selecionadas.add(obra);
                tempoAcumulado = tempoComObra;
            }
        }
        return new Roteiro(duracao, selecionadas, tempoAcumulado);
    }

    private List<Obra> obrasPorPopularidade() {
        return obraRepository.listarObrasEmExibicao().stream()
                .sorted(Comparator.comparingInt(Obra::popularidade).reversed())
                .toList();
    }

    private int tempoNecessario(Obra obra) {
        return obra.tempoContemplacaoMin() + TEMPO_DESLOCACAO_ENTRE_OBRAS_MIN;
    }
}
