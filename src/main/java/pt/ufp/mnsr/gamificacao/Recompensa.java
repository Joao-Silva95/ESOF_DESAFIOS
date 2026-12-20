package pt.ufp.mnsr.gamificacao;

/**
 * Recompensas virtuais da caça ao tesouro por QR Code (EPIC-02).
 */
public enum Recompensa {
    MEDALHA_PRIMEIRA_DESCOBERTA(1, "Medalha Primeira Descoberta"),
    VOUCHER_DESCONTO_10(3, "Voucher Desconto 10% na loja do museu"),
    MEDALHA_EXPLORADOR_MNSR(8, "Medalha Explorador do MNSR");

    private final int qrCodesNecessarios;
    private final String descricao;

    Recompensa(int qrCodesNecessarios, String descricao) {
        this.qrCodesNecessarios = qrCodesNecessarios;
        this.descricao = descricao;
    }

    public int getQrCodesNecessarios() {
        return qrCodesNecessarios;
    }

    public String getDescricao() {
        return descricao;
    }
}
