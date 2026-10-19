Requesito 2.1

Identificação de defeitos de coesão:

Acesso e Persistência de Dados (Acesso à BD): Abertura de ligações JDBC e execução manual de queries SQL (SELECT e UPDATE).  
Lógica de Negócio e Gamificação: Validação do acesso, cálculo e atribuição de pontos de gamificação ao utilizador.   
Camada de Apresentação / Interface: Formatação e construção direta de marcação HTML (<div class='badge'>...</div>) enviada para o cliente.

Identificação de defeitos de acoplamento

Mudança de MySQL para PostgreSQL: Se o museu alterar a base de dados, a classe GestorMuseu deixará de funcionar ou precisará de ser alterada. A URL da ligação (jdbc:mysql://...) está cravada no código (hardcoded), e qualquer variação na sintaxe SQL ou nos drivers de conexão exigirá modificar e recompilar a classe de negócio.  
Mudança da interface móvel para React Native / Flutter: Se a aplicação passar a ser mobile (React Native/Flutter), a resposta formatada em HTML torna-se inútil ou incompatível, pois estas tecnologias requerem dados estruturados (ex.: JSON) e não fragmentos de HTML Web. Seria necessário reescrever o método para alterar a forma como os dados são devolvidos.


Proposta de refatorização em 3 Camadas

c) Camada de Dados: ObraRepositoryResponsável exclusivamente por interagir com a base de dados (operações de leitura e atualização de dados).   Javapublic class ObraRepository {
    
    public Obra buscarPorQrCode(String qrCodeData) {
        // Lógica de acesso à BD para procurar a obra pelo código QR
        // Retorna um objeto Obra ou null caso não exista
        return null; 
    }

    public void adicionarPontosUtilizador(String userIp, int pontosAAdicionar) {
        // Lógica de atualização de pontos do utilizador na BD
    }

}
(b) Camada de Negócio: GamificacaoServiceResponsável pela regra de negócio e pela lógica de gamificação (atribuição de pontos).   Javapublic class GamificacaoService {
    private final ObraRepository obraRepository;

    public GamificacaoService(ObraRepository obraRepository) {
        this.obraRepository = obraRepository;
    }

    public Obra processarVisitaEAtribuirPontos(String qrCodeData, String userIp) {
        Obra obra = obraRepository.buscarPorQrCode(qrCodeData);
        if (obra != null) {
            int pontosAdicionais = 10;
            obraRepository.adicionarPontosUtilizador(userIp, pontosAdicionais);
            return obra;
        }
        return null;
    }
}

(a) Camada de Apresentação / Controlo: VisitaController (Controller REST/PWA)Responsável por receber os pedidos HTTP/PWA, invocar o serviço e devolver dados num formato simples e neutro (ex.: JSON / DTO) sem acoplamento a HTML estático.   Javapublic class VisitaController {
    private final GamificacaoService gamificacaoService;

    public VisitaController(GamificacaoService gamificacaoService) {
        this.gamificacaoService = gamificacaoService;
    }

    // Exemplo de endpoint REST que devolve uma resposta estruturada (ex.: JSON)
    public RespostaVisitaDTO processarVisita(String qrCodeData, String userIp) {
        Obra obra = gamificacaoService.processarVisitaEAtribuirPontos(qrCodeData, userIp);
        
        if (obra != null) {
            return new RespostaVisitaDTO(true, "Parabéns! Desbloqueou a escultura " + obra.getNome(), 10);
        } else {
            return new RespostaVisitaDTO(false, "ERROR_INVALID_QR", 0);
        }
    }
}

Origem (lifeline)  |  Destino (lifeline) |  Mensagem / Invocação de método  | Tipo de chamada |
Visitante (Ator)   |  RoteiroUI(Frontend)| selecionarDuracao(60min)  | Invocação Síncrona / Ação do Utilizado |
RoteiroUI          | RoteiroController  |  POST /api/roteiros {duracao: 60}| Pedido Assíncrono / REST HTTP POST
RoteiroController  | RoteiroService   |    gerarRoteiroOptimizado(duracao=60) | Chamada de Método Síncrona (Camada de Negócio
RoteiroService     | ObraRepository  | findObrasPorDuracaoEPopularidade() | Consulta à BD / Invocação Síncrona   
ObraRepository     |RoteiroService   |List<Obra> obrasSelecionadas | Mensagem de Retorno / Retorno de Dados
RoteiroService     |RoteiroController |RoteiroDTO roteiroGerado | Mensagem de Retorno (Objeto DTO com o percurso)
RoteiroController  | RoteiroUI       | 200 OK (JSON com Roteiro) |Resposta HTTP (HTTP Response / JSON)
RoteiroUI          | Visitante (Ator) |Apresentar roteiro no ecrã |Exibição visual / Interface |


2.3




EXERCICIO 2.2 
