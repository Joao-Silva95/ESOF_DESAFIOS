package pt.ufp.mnsr.gamificacao;

import java.util.Arrays;
import java.util.List;

/**
 * Determina as recompensas desbloqueadas a partir do número de QR Codes lidos na caça ao tesouro.
 * Desenvolvido em TDD (Ficha 6, Exercício 2.2).
 */
public class ValidadorRecompensa {

    public List<Recompensa> recompensasDesbloqueadas(int qrCodesLidos) {
        if (qrCodesLidos < 0) {
            throw new IllegalArgumentException("O número de QR Codes lidos não pode ser negativo: " + qrCodesLidos);
        }
        return Arrays.stream(Recompensa.values())
                .filter(recompensa -> qrCodesLidos >= recompensa.getQrCodesNecessarios())
                .toList();
    }

    public boolean temVoucherDesconto(int qrCodesLidos) {
        return recompensasDesbloqueadas(qrCodesLidos).contains(Recompensa.VOUCHER_DESCONTO_10);
    }
}
