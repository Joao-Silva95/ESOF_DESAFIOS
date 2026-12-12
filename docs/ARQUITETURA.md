# Arquitetura — App MNSR Digital

> Fonte única de verdade arquitetural do projeto (Marco M2).
> Decisões justificadas em [`docs/adr/`](adr/).

## 1. Visão geral — arquitetura em 3 camadas (REST + Offline-First)

```mermaid
flowchart TB
    subgraph APRESENTACAO["Camada de Apresentação — PWA (telemóvel)"]
        UI["Ecrãs: Roteiros · Caça ao Tesouro · Chat IA"]
        CACHE[("Cache local<br/>IndexedDB")]
        UI <--> CACHE
    end

    subgraph NEGOCIO["Camada de Negócio — Backend Java"]
        CTRL["Controllers REST<br/>RoteiroController · VisitaController · AssistenteController"]
        SVC["Services<br/>RoteiroService · GamificacaoService · AssistenteService"]
        CTRL --> SVC
    end

    subgraph DADOS["Camada de Acesso a Dados"]
        REPO["Repositories<br/>ObraRepository · ProgressoRepository"]
        BD[("Base de dados<br/>MySQL")]
        RAG["Serviço RAG externo<br/>(documentos do acervo)"]
        REPO --> BD
    end

    UI -- "HTTPS / JSON" --> CTRL
    SVC --> REPO
    SVC -- "ClienteRag (interface)" --> RAG
```

| Camada | Responsabilidade | Não pode |
| --- | --- | --- |
| **Apresentação** | Mostrar dados, captar interações (escolher duração, ler QR, escrever pergunta), guardar cache offline | Conter regras de negócio ou aceder à BD |
| **Negócio** | Regras de roteiros, gamificação e assistente; validações | Gerar HTML ou escrever SQL |
| **Dados** | Ler/gravar na BD; falar com serviços externos | Decidir regras de negócio |

Cada camada só conhece a camada imediatamente abaixo (**baixo acoplamento**) e cada classe tem uma só responsabilidade (**alta coesão**, SoC).

## 2. Diagrama de Classes UML (modelo de domínio)

```mermaid
classDiagram
    direction LR

    class Obra {
        +String id
        +String titulo
        +String autor
        +int ano
        +String salaId
        +String qrCodeHash
        +int pontosGamificacao
        +boolean adequadaCriancas
        +int tempoContemplacaoMin
        +getDetalhes() String
    }

    class Roteiro {
        +String id
        +String nome
        +int duracaoEstimada
        +PerfilVisitante perfil
        +addObra(Obra obra) void
        +removerObra(String obraId) void
        +calcularDuracao() int
    }

    class PerfilVisitante {
        <<enumeration>>
        GERAL
        FAMILIA_CRIANCAS
        ESTUDANTE
        SENIOR
    }

    class Visitante {
        +String id
        +int progressoRoteiro
        +int pontosAcumulados
        +List~String~ conquistasDesbloqueadas
        +registarVisita(String qrCodeHash) void
        +selecionarRoteiro(String roteiroId) void
    }

    class DesafioGamificado {
        +String id
        +int totalSelos
        +validarQRCode(String qrCodeHash) boolean
        +atribuirMedalha(String visitanteId, String medalha) void
        +gerarDescontoLoja(String visitanteId) String
    }

    class Pista {
        +int ordem
        +String texto
        +String obraAlvoId
    }

    Roteiro "1" *-- "1..*" Obra : contém
    Roteiro --> PerfilVisitante : adaptado a
    Visitante "1" --> "0..1" Roteiro : percorre
    Visitante "1" ..> "0..*" DesafioGamificado : participa
    DesafioGamificado "1" *-- "1..*" Pista : composto por
    Pista --> Obra : aponta para
    DesafioGamificado ..> Obra : valida
```

**Notas de modelação:**
- **Composição** (`*--`) entre `Roteiro` e `Obra`: o roteiro é um agregado ordenado de obras (1..*).
- **Composição** entre `DesafioGamificado` e `Pista`: as pistas não existem fora do desafio.
- **Dependência** (`..>`): `Visitante` usa o desafio, mas não o possui.
- O `Visitante` é um **perfil anónimo** gerado no dispositivo. Não guarda nome, e-mail nem IP (RNF-04 / RGPD).

## 3. Diagramas de Sequência UML

### 3.1 US-03 — Validação de QR Code na Caça ao Tesouro

```mermaid
sequenceDiagram
    autonumber
    actor V as Visitante
    participant UI as VisitaUI (PWA)
    participant C as Cache local
    participant Ctrl as VisitaController
    participant Svc as GamificacaoService
    participant Repo as ObraRepository
    participant BD as MySQL

    V->>UI: Lê QR Code da obra
    activate UI

    alt Com ligação à rede
        UI->>Ctrl: POST /api/visita/validar {qrCodeHash, visitanteId}
        activate Ctrl
        Ctrl->>Svc: validarQr(qrCodeHash, visitanteId)
        activate Svc
        Svc->>Repo: buscarPorQrCode(qrCodeHash)
        activate Repo
        Repo->>BD: SELECT ... WHERE qr_code_hash = ?
        BD-->>Repo: registo da obra (ou vazio)
        Repo-->>Svc: Optional<Obra>
        deactivate Repo

        alt QR corresponde à pista atual
            Svc->>Repo: adicionarPontos(visitanteId, obra.pontos)
            Svc-->>Ctrl: Resultado(sucesso, selo, próximaPista)
            Ctrl-->>UI: 200 OK {selo, proximaPista}
            UI-->>V: "Pista desbloqueada!" + selo
        else QR errado ou inexistente
            Svc-->>Ctrl: Resultado(falha)
            deactivate Svc
            Ctrl-->>UI: 400 {erro: "QR_INVALIDO"}
            deactivate Ctrl
            UI-->>V: "Esta não é a obra certa, tenta outra vez"
        end
    else Sem ligação (sala de pedra)
        UI->>C: validarLocalmente(qrCodeHash)
        C-->>UI: pista seguinte (cache)
        UI->>C: guardar progresso pendente de sincronização
        UI-->>V: "Pista desbloqueada!" + indicador Modo Offline
    end
    deactivate UI
```

### 3.2 US-01 — Gerar roteiro por tempo disponível

```mermaid
sequenceDiagram
    autonumber
    actor V as Visitante
    participant UI as RoteiroUI (PWA)
    participant Ctrl as RoteiroController
    participant Svc as RoteiroService
    participant Repo as ObraRepository

    V->>UI: selecionarDuracao(60)
    UI->>Ctrl: POST /api/roteiros {duracao: 60, perfil: "GERAL"}
    Ctrl->>Svc: gerarRoteiroOtimizado(60, GERAL)
    Svc->>Repo: findObrasPorPopularidade()
    Repo-->>Svc: List<Obra>
    Svc->>Svc: selecionar obras até perfazer ≤ 60 min
    Svc-->>Ctrl: RoteiroDTO
    Ctrl-->>UI: 200 OK (JSON do roteiro)
    UI->>UI: guardar roteiro em cache (uso offline)
    UI-->>V: mostra lista de obras e tempo total
```

## 4. Decisões de arquitetura (ADR)

| ADR | Decisão | Estado |
| --- | --- | --- |
| [ADR-001](adr/ADR-001-arquitetura-camadas-rest.md) | Arquitetura em 3 camadas com API REST e cache Offline-First | Aceite |
| [ADR-002](adr/ADR-002-stack-java-spring-boot.md) | Backend em Java 17 + Spring Boot + Maven | Aceite |
