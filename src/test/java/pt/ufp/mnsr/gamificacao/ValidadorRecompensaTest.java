package pt.ufp.mnsr.gamificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorRecompensaTest {

    private final ValidadorRecompensa validador = new ValidadorRecompensa();

    // Primeiro teste escrito no ciclo TDD (fase RED do Exercício 2.2)
    @Test
    @DisplayName("3 QR Codes lidos atribuem o voucher 'Desconto 10%'")
    void tresQrCodesAtribuemVoucherDesconto10() {
        assertTrue(validador.temVoucherDesconto(3));
    }

    @Test
    @DisplayName("2 QR Codes ainda não dão voucher (valor-limite)")
    void doisQrCodesNaoDaoVoucher() {
        assertFalse(validador.temVoucherDesconto(2));
    }

    @Test
    @DisplayName("sem QR Codes lidos não há recompensas")
    void zeroQrCodesSemRecompensas() {
        assertEquals(List.of(), validador.recompensasDesbloqueadas(0));
    }

    @Test
    @DisplayName("o primeiro QR Code dá a medalha de primeira descoberta")
    void primeiroQrCodeDaMedalha() {
        assertEquals(List.of(Recompensa.MEDALHA_PRIMEIRA_DESCOBERTA), validador.recompensasDesbloqueadas(1));
    }

    @Test
    @DisplayName("completar os 8 QR Codes desbloqueia todas as recompensas")
    void oitoQrCodesDesbloqueiamTudo() {
        assertEquals(List.of(Recompensa.values()), validador.recompensasDesbloqueadas(8));
        assertEquals(2, validador.recompensasDesbloqueadas(7).size());
    }

    @Test
    @DisplayName("as recompensas têm descrição para mostrar no ecrã")
    void recompensasTemDescricao() {
        assertEquals("Voucher Desconto 10% na loja do museu", Recompensa.VOUCHER_DESCONTO_10.getDescricao());
    }

    @Test
    @DisplayName("rejeita número negativo de QR Codes")
    void rejeitaNegativo() {
        assertThrows(IllegalArgumentException.class, () -> validador.recompensasDesbloqueadas(-1));
    }
}
