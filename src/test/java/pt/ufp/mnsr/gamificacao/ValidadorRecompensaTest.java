package pt.ufp.mnsr.gamificacao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorRecompensaTest {

    private final ValidadorRecompensa validador = new ValidadorRecompensa();

    @Test
    @DisplayName("3 QR Codes lidos atribuem o voucher 'Desconto 10%'")
    void tresQrCodesAtribuemVoucherDesconto10() {
        assertTrue(validador.temVoucherDesconto(3));
    }
}