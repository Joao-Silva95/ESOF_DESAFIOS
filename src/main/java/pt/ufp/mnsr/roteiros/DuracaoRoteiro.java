package pt.ufp.mnsr.roteiros;

/**
 * Durações de visita disponíveis na app (US-01).
 */
public enum DuracaoRoteiro {
    CURTO_30MIN(30),
    MEDIO_60MIN(60),
    LONGO_90MIN(90);

    private final int minutos;

    DuracaoRoteiro(int minutos) {
        this.minutos = minutos;
    }

    public int getMinutos() {
        return minutos;
    }
}
