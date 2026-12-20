package pt.ufp.mnsr.assistente;

/**
 * Lançada quando o motor RAG remoto não está acessível (sem rede, timeout, erro 5xx).
 */
public class ClienteRagIndisponivelException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClienteRagIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
