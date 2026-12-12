# Arquitetura da App MNSR Digital — REST + Offline
 Diagrama de Classes UML (Modelo de Domínio)

mermaid
classDiagram
    class Obra {
        +String id
        +String titulo
        +String autor
        +int ano
        +String salaId
        +String qrCodeHash
        +int pontosGamificacao
        +getDetalhes() String
    }

    class Roteiro {
        +String id
        +String nome
        +int duracaoEstimada
        +String perfilVisitante
        +addObra(Obra obra) void
        +removerObra(String obraId) void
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
        +validarQRCode(String qrCodeHash) boolean
        +atribuirMedalha(String visitanteId, String medalha) void
        +gerarDescontoLoja(String visitanteId) String
    }

    %% Relações e Cardinalidades
    Roteiro "1" *-- "1..*" Obra : contem


Diagrama de Sequência UML — Validação de QR Code e Gamificação (US-01/US-02)

mermaid
sequenceDiagram
    autonumber
    actor Visitante as Visitante (Ator)
    participant UI as VisitaUI (PWA Frontend)
    participant Ctrl as VisitaController (REST API)
    participant Svc as GamificacaoService
    participant Repo as ObraRepository
    database BD as Base de Dados (MySQL)

    Visitante->>UI: Ler QR Code da obra (qrCodeHash)
    activate UI
    
    UI->>Ctrl: POST /api/visita/validar {qrCodeHash, userIp}
    activate Ctrl
    
    Ctrl->>Svc: processarVisita(qrCodeHash, userIp)
    activate Svc
    
    Svc->>Repo: buscarPorQrCode(qrCodeHash)
    activate Repo
    Repo->>BD: SELECT * FROM obras WHERE qrcode = qrCodeHash
    activate BD
    BD-->>Repo: Registo da Obra (ou null)
    deactivate BD
    Repo-->>Svc: Obra obraEncontrada
    deactivate Repo

    alt Obra Encontrada
        Svc->>Repo: adicionarPontosUtilizador(userIp, 10)
        activate Repo
        Repo->>BD: UPDATE utilizadores SET pontos = pontos + 10 WHERE ip = userIp
        activate BD
        BD-->>Repo: Confirmação de Update
        deactivate BD
        Repo-->>Svc: Sucesso
        deactivate Repo

        Svc-->>Ctrl: ResultadoGamificacao (sucesso=true, pontos=10, obra)
        Ctrl-->>UI: 200 OK (JSON com Detalhes da Obra e Recompensa)
        UI-->>Visitante: Apresenta mensagem de sucesso e medalha na interface
    else Obra Inválida / Não Encontrada
        Svc-->>Ctrl: ResultadoGamificacao (sucesso=false, erro="ERROR_INVALID_QR")
        deactivate Svc
        Ctrl-->>UI: 400 Bad Request (JSON de Erro)
        deactivate Ctrl
        UI-->>Visitante: Apresenta mensagem de erro "QR Code Inválido"
        deactivate UI
    end
    Visitante "1" --> "0..1" Roteiro : percorre
    Visitante "1" ..> "0..*" DesafioGamificado : interage
    DesafioGamificado ..> Obra : valida
