package pt.ufp.mnsr.gamificacao;

public class ValidadorRecompensa {

    public boolean temVoucherDesconto(int qrCodesLidos) {
        return qrCodesLidos >= 3;
    }
}