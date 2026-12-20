package pt.ufp.mnsr.roteiros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoteiroServiceTest {

    private static final int MINUTOS_POR_OBRA = 4;

    /** Repositório em memória com dados de teste (não acede a nenhuma BD). */
    private static ObraRepository repositorioCom(List<Obra> obras) {
        return () -> obras;
    }

    private static List<Obra> acervoDeTeste(int quantidade) {
        List<Obra> obras = new ArrayList<>();
        obras.add(new Obra("o1", "O Desterro", "António Soares dos Reis", CategoriaObra.ESCULTURA,
            MINUTOS_POR_OBRA, 100));
        obras.add(new Obra("o2", "Flor Agreste", "António Soares dos Reis", CategoriaObra.ESCULTURA,
            MINUTOS_POR_OBRA, 90));
        for (int indice = 3; indice <= quantidade; indice++) {
            obras.add(new Obra("o" + indice, "Obra de teste " + indice, "Autor " + indice,
                CategoriaObra.PINTURA, MINUTOS_POR_OBRA, 80 - indice));
        }
        return obras;
    }

    @Test
    @DisplayName("US-01 cenário 1: roteiro de 30 min tem entre 5 e 7 obras e não ultrapassa 30 min")
    void roteiroDe30MinutosCabeNoTempo() {
        RoteiroService servico = new RoteiroService(repositorioCom(acervoDeTeste(12)));

        Roteiro roteiro = servico.gerarPorDuracao(DuracaoRoteiro.CURTO_30MIN);

        assertTrue(roteiro.numeroDeObras() >= 5 && roteiro.numeroDeObras() <= 7,
            "Obras no roteiro: " + roteiro.numeroDeObras());
        assertTrue(roteiro.tempoTotalMin() <= 30, "Tempo total: " + roteiro.tempoTotalMin());
    }

    @Test
    @DisplayName("as obras mais emblemáticas aparecem primeiro")
    void obrasMaisPopularesPrimeiro() {
        List<Obra> acervo = new ArrayList<>(acervoDeTeste(8));
        Collections.reverse(acervo);
        RoteiroService servico = new RoteiroService(repositorioCom(acervo));

        Roteiro roteiro = servico.gerarPorDuracao(DuracaoRoteiro.CURTO_30MIN);

        assertEquals("O Desterro", roteiro.obras().get(0).titulo());
        assertEquals("Flor Agreste", roteiro.obras().get(1).titulo());
    }

    @Test
    @DisplayName("com poucas obras, o roteiro de 90 min inclui todas")
    void roteiroLongoComPoucasObrasIncluiTodas() {
        RoteiroService servico = new RoteiroService(repositorioCom(acervoDeTeste(3)));

        Roteiro roteiro = servico.gerarPorDuracao(DuracaoRoteiro.LONGO_90MIN);

        assertEquals(3, roteiro.numeroDeObras());
        assertEquals(3 * (MINUTOS_POR_OBRA + RoteiroService.TEMPO_DESLOCACAO_ENTRE_OBRAS_MIN),
            roteiro.tempoTotalMin());
    }

    @Test
    @DisplayName("sem obras em exibição, devolve roteiro vazio")
    void semObrasDevolveRoteiroVazio() {
        RoteiroService servico = new RoteiroService(repositorioCom(List.of()));

        Roteiro roteiro = servico.gerarPorDuracao(DuracaoRoteiro.MEDIO_60MIN);

        assertEquals(0, roteiro.numeroDeObras());
        assertEquals(0, roteiro.tempoTotalMin());
    }

    @Test
    @DisplayName("rejeita pedido sem duração")
    void rejeitaDuracaoEmFalta() {
        RoteiroService servico = new RoteiroService(repositorioCom(List.of()));

        assertThrows(NullPointerException.class, () -> servico.gerarPorDuracao(null));
    }
}
