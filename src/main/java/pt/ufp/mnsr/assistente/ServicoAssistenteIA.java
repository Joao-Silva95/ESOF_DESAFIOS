package pt.ufp.mnsr.assistente;

import java.util.Objects;

/**
 * Guia conversacional do museu (US-05): valida a pergunta, consulta o motor RAG e formata a resposta.
 */
public class ServicoAssistenteIA {

    static final String PREFIXO_RESPOSTA = "Guia MNSR: ";
    static final String SEM_INFORMACAO = "Guia MNSR: Não tenho essa informação nos documentos do museu.";
    static final String PERGUNTA_VAZIA = "Guia MNSR: Escreva uma pergunta sobre as obras do museu.";
    static final String SERVICO_INDISPONIVEL =
        "Guia MNSR: O guia está indisponível de momento. Tente novamente quando tiver rede.";

    private final ClienteRag clienteRag;

    public ServicoAssistenteIA(ClienteRag clienteRag) {
        this.clienteRag = Objects.requireNonNull(clienteRag);
    }

    public String responder(String pergunta) {
        if (pergunta == null || pergunta.isBlank()) {
            return PERGUNTA_VAZIA;
        }
        try {
            return formatar(clienteRag.consultar(pergunta.trim()));
        } catch (ClienteRagIndisponivelException indisponivel) {
            return SERVICO_INDISPONIVEL;
        }
    }

    private String formatar(String resposta) {
        if (resposta == null || resposta.isBlank()) {
            return SEM_INFORMACAO;
        }
        return PREFIXO_RESPOSTA + resposta.trim();
    }
}
