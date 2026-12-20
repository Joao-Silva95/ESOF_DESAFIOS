package pt.ufp.mnsr.roteiros;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ObraTest {

    @Test
    @DisplayName("rejeita obra com tempo de contemplação zero ou negativo")
    void rejeitaTempoDeContemplacaoInvalido() {
        assertThrows(IllegalArgumentException.class,
            () -> new Obra("o1", "O Desterro", "António Soares dos Reis", CategoriaObra.ESCULTURA, 0, 100));
    }
}
