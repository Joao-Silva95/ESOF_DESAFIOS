package pt.ufp.mnsr.assistente;

/**
 * Porta de saída para o motor de IA/RAG externo (documentos do acervo do MNSR).
 * A implementação real faz um pedido HTTP; nos testes é substituída por um mock.
 */
public interface ClienteRag {

    /**
     * @param pergunta pergunta do visitante
     * @return resposta baseada no acervo, ou {@code null}/vazio se não houver informação
     * @throws ClienteRagIndisponivelException se o serviço remoto não responder
     */
    String consultar(String pergunta);
}
