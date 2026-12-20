package pt.ufp.mnsr.afluencia;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CalculadorAfluenciaTest {

    private final CalculadorAfluencia calculador = new CalculadorAfluencia();

    @Test
    void testDeveRetornarAfluenciaElevadaQuandoVisitantesSuperam500() {
        assertEquals(NivelAfluencia.ELEVADA, calculador.calcular(501));
    }
}