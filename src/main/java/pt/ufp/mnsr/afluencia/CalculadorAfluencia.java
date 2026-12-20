package pt.ufp.mnsr.afluencia;

/**
 * Calcula o nível de afluência do Palácio dos Carrancas a partir do número de visitantes presentes.
 * Desenvolvido em TDD (Ficha 6, Passo 4.2).
 */
public class CalculadorAfluencia {

    static final int CAPACIDADE_MAXIMA_SALAS = 500;
    static final int LIMIAR_AFLUENCIA_MEDIA = CAPACIDADE_MAXIMA_SALAS / 2;

    public NivelAfluencia calcular(int visitantesPresentes) {
        if (visitantesPresentes < 0) {
            throw new IllegalArgumentException(
                "O número de visitantes não pode ser negativo: " + visitantesPresentes);
        }
        if (visitantesPresentes > CAPACIDADE_MAXIMA_SALAS) {
            return NivelAfluencia.ELEVADA;
        }
        if (visitantesPresentes > LIMIAR_AFLUENCIA_MEDIA) {
            return NivelAfluencia.MEDIA;
        }
        return NivelAfluencia.BAIXA;
    }
}
