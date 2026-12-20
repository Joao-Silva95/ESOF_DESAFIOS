package pt.ufp.mnsr.assistente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Teste de integração do serviço com o motor RAG simulado (Ficha 6, Passo 4.3).
 * Nenhum teste faz chamadas HTTP reais: o ClienteRag é um mock do Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ServicoAssistenteIATest {

    @Mock
    private ClienteRag clienteRagMock;

    @InjectMocks
    private ServicoAssistenteIA servico;

    @Test
    @DisplayName("formata a resposta do RAG sobre 'O Desterro' sem chamar a rede")
    void formataRespostaDoRag() {
        when(clienteRagMock.consultar("O Desterro"))
            .thenReturn("Escultura em mármore de António Soares dos Reis (1872).");

        String resposta = servico.responder("  O Desterro  ");

        assertEquals("Guia MNSR: Escultura em mármore de António Soares dos Reis (1872).", resposta);
        verify(clienteRagMock, times(1)).consultar("O Desterro");
    }

    @Test
    @DisplayName("US-05 cenário 3: sem informação no acervo, não inventa resposta")
    void semInformacaoNaoInventa() {
        when(clienteRagMock.consultar(anyString())).thenReturn("   ");

        assertEquals(ServicoAssistenteIA.SEM_INFORMACAO, servico.responder("Qual o peso da escultura?"));
    }

    @Test
    @DisplayName("resposta nula do RAG é tratada como 'sem informação'")
    void respostaNula() {
        when(clienteRagMock.consultar(anyString())).thenReturn(null);

        assertEquals(ServicoAssistenteIA.SEM_INFORMACAO, servico.responder("Quem pintou Casas Brancas de Capri?"));
    }

    @Test
    @DisplayName("sem rede nas salas de pedra: mostra mensagem de indisponibilidade")
    void servicoIndisponivel() {
        when(clienteRagMock.consultar(anyString()))
            .thenThrow(new ClienteRagIndisponivelException("timeout", new IOException("sem rede")));

        assertEquals(ServicoAssistenteIA.SERVICO_INDISPONIVEL, servico.responder("O Desterro"));
    }

    @Test
    @DisplayName("pergunta vazia não chega a consultar o motor RAG")
    void perguntaVaziaNaoConsultaRag() {
        assertEquals(ServicoAssistenteIA.PERGUNTA_VAZIA, servico.responder("   "));
        assertEquals(ServicoAssistenteIA.PERGUNTA_VAZIA, servico.responder(null));
        verifyNoInteractions(clienteRagMock);
    }
}
