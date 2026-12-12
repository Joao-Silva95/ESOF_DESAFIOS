# Ficha 4 — Modelação UML, Arquitetura em Camadas e ADR (Marco M2)

**Projeto:** App MNSR Digital | **Equipa:** XX

---

## Exercício 2.1 — Coesão e acoplamento no `GestorMuseu`

### a) Defeitos de coesão
A classe `GestorMuseu` tem **baixa coesão** porque acumula **3 responsabilidades distintas** num só método:

1. **Acesso a dados:** abre a ligação JDBC e executa SQL (`SELECT` e `UPDATE`) diretamente.
2. **Lógica de negócio / gamificação:** valida o QR Code e calcula e atribui pontos.
3. **Apresentação:** constrói HTML (`<div class='badge'>...`) para o ecrã.

Uma classe coesa deveria ter **uma única razão para mudar**. Esta tem três: mudar a BD, mudar as regras do jogo ou mudar o ecrã.

Há ainda dois problemas graves: o SQL é construído por concatenação de strings (**SQL injection**, ver ficha 9) e o utilizador é identificado pelo **IP** (dado pessoal, contra o RNF-04 / RGPD).

### b) Defeitos de acoplamento
A classe tem **alto acoplamento** porque depende diretamente de detalhes concretos:
- **MySQL → PostgreSQL:** o URL `jdbc:mysql://...` está *hardcoded* e o SQL está embutido na lógica. Mudar de BD obriga a alterar e recompilar a classe de negócio.
- **PWA → React Native/Flutter:** o método devolve HTML, que estas tecnologias não usam (precisam de JSON). Seria preciso reescrever o método.
- **Testes:** é impossível testar a regra dos pontos sem uma base de dados real a correr.

### c) Refatorização em 3 camadas

```java
// (c) Camada de Dados — só fala com a BD
public class ObraRepository {
    public Optional<Obra> buscarPorQrCode(String qrCodeHash) {
        // PreparedStatement: "SELECT * FROM obras WHERE qr_code_hash = ?"
        return Optional.empty();
    }
    public void adicionarPontos(String visitanteId, int pontos) {
        // PreparedStatement: "UPDATE progresso SET pontos = pontos + ? WHERE visitante_id = ?"
    }
}

// (b) Camada de Negócio — só regras do jogo
public class GamificacaoService {
    private static final int PONTOS_POR_OBRA = 10;
    private final ObraRepository obraRepository;

    public GamificacaoService(ObraRepository obraRepository) {   // injeção por construtor
        this.obraRepository = obraRepository;
    }

    public Optional<Obra> validarQr(String qrCodeHash, String visitanteId) {
        Optional<Obra> obra = obraRepository.buscarPorQrCode(qrCodeHash);
        obra.ifPresent(o -> obraRepository.adicionarPontos(visitanteId, PONTOS_POR_OBRA));
        return obra;
    }
}

// (a) Camada de Apresentação — recebe o pedido e devolve JSON
public class VisitaController {
    private final GamificacaoService gamificacaoService;

    public VisitaController(GamificacaoService gamificacaoService) {
        this.gamificacaoService = gamificacaoService;
    }

    public RespostaVisitaDTO validar(String qrCodeHash, String visitanteId) {
        return gamificacaoService.validarQr(qrCodeHash, visitanteId)
            .map(o -> new RespostaVisitaDTO(true, "Desbloqueou " + o.getTitulo(), 10))
            .orElse(new RespostaVisitaDTO(false, "QR_INVALIDO", 0));
    }
}
```

**O que melhorou:**
- Cada classe tem uma só responsabilidade.
- O serviço não sabe que existe MySQL e o controller não sabe que existe SQL.
- O `GamificacaoService` pode ser testado com um `ObraRepository` falso (mock, ficha 6).
- O visitante é identificado por um `visitanteId` anónimo em vez do IP.

## Exercício 2.2 — Diagrama de Sequência da US-01 (mensagens)

| Origem | Destino | Mensagem | Tipo de chamada |
| --- | --- | --- | --- |
| Visitante (Ator) | RoteiroUI (Frontend) | `selecionarDuracao(60)` | Invocação síncrona (ação do utilizador) |
| RoteiroUI | RoteiroController | `POST /api/roteiros {duracao: 60}` | Pedido REST HTTP POST (assíncrono no browser) |
| RoteiroController | RoteiroService | `gerarRoteiroOtimizado(duracao=60)` | Chamada de método síncrona |
| RoteiroService | ObraRepository | `findObrasPorDuracaoEPopularidade(60)` | Consulta à BD (síncrona) |
| ObraRepository | RoteiroService | `List<Obra> obrasSelecionadas` | Mensagem de retorno |
| RoteiroService | RoteiroController | `RoteiroDTO roteiroGerado` | Mensagem de retorno |
| RoteiroController | RoteiroUI | `200 OK` (JSON do roteiro) | Resposta HTTP |
| RoteiroUI | Visitante | Mostra o roteiro no ecrã | Apresentação visual |

O diagrama completo, em Mermaid, está em [`docs/ARQUITETURA.md`](../ARQUITETURA.md#32-us-01--gerar-roteiro-por-tempo-disponível).

## Exercício 2.3 — Estrutura de um ADR (formato Michael Nygard)

### Para que serve um ADR
Um ADR regista **porque** a equipa tomou uma decisão técnica, e não só **o quê**. Daqui a 6 meses, quem entrar no projeto percebe o raciocínio e não repete discussões já feitas nem reverte decisões sem conhecer o contexto.

### Secções e função de cada uma

| Secção | Função | No nosso ADR-001 |
| --- | --- | --- |
| **Título + número** | Identificar a decisão de forma única e sequencial | "ADR-001: Adoção de Arquitetura em Camadas com API RESTful e Caching Offline" |
| **Status** | Ciclo de vida: *Proposto → Aceite → Obsoleto/Substituído por ADR-00X* | Aceite |
| **Data e decisores** | Rastreabilidade: quando e por quem | 2026-10-20, Equipa XX |
| **Contexto** | O problema e as forças em jogo (restrições, requisitos) | Paredes de pedra sem rede; resposta < 1,5 s; 85.000 visitantes/ano |
| **Opções consideradas** | Alternativas avaliadas e porque foram descartadas | Monólito / 3 camadas só online / 3 camadas + offline |
| **Decisão** | A escolha feita, de forma clara e afirmativa | 3 camadas + REST + cache Offline-First |
| **Consequências** | Efeitos **positivos e negativos** que a equipa aceita | + funciona sem rede, testável · − sincronização complexa |

### Boas práticas que seguimos
- **Um ADR = uma decisão.** A escolha da linguagem ficou num ADR separado ([ADR-002](../adr/ADR-002-stack-java-spring-boot.md)).
- **Os ADR não se apagam.** Se a decisão mudar, cria-se um ADR novo e o antigo passa a "Substituído por ADR-00X".
- **Assumir as consequências negativas.** Um ADR só com vantagens não é credível.

## Checklist do Marco M2

| Item | Critério | Estado |
| --- | --- | --- |
| M2.1 | `docs/ARQUITETURA.md` criado e renderizável no GitHub | ✅ |
| M2.2 | Diagrama de Classes com Obra, Roteiro, Visitante, DesafioGamificado | ✅ |
| M2.3 | Diagrama de Sequência inter-camadas (US-01 e US-03) | ✅ |
| M2.4 | ADR-001 no formato normalizado, com opções consideradas | ✅ |
| M2.5 | Interações com IA registadas no `docs/AI_LOG.md` | ✅ |
