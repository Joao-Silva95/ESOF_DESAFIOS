# Registo de Proveniência e Uso de IA Generativa (AI Log)

**Projeto:** App MNSR Digital | **Equipa:** XX

> Todas as interações com assistentes de IA durante os trabalhos da UC são registadas aqui, por ordem cronológica. Regras em [`CARTA_IA.md`](CARTA_IA.md).
> As entradas de 2026-09-22 a 2026-11-04 foram convertidas do registo anterior (texto livre) para o formato oficial; as datas vêm do histórico de commits.

| Data | ID Tarefa | Ferramenta GenAI | Prompt Submetido | Resumo do Output Gerado | Ação Humana de Validação / Alterações | Nível de Risco Identificado |
| --- | --- | --- | --- | --- | --- | --- |
| 2026-09-22 | Sprint IA / Protótipo v0.1 | Claude (Anthropic) | 'Analisa o PDF e faz a app com os requisitos necessários, apelativa e fácil de usar' + 8 prompts de iteração (ver `isof.docx`) | Protótipo `mnsr-app.html` (página única): roteiros 30/60/90 min, chat, caça ao tesouro com QR simulado, afluência simulada | Revisto por [Nome]. Rejeitados: `window.open()` (bloqueado), geolocalização automática, paleta inicial (contraste). Limitações documentadas: sem backend, sem testes, chat é tabela de palavras-chave | Médio |
| 2026-10-07 | M1 – Passo 4.4 | Claude (Anthropic) | 'Ajuda a fazer o 4.4, com exemplos, e dá dicas para as próximas construções' | Exemplos de User Stories e dicas de escrita | Revisto por [Nome]. User Stories reescritas pela equipa nas issues US-01 a US-06 | Baixo |
| 2026-10-09 | S3 – Passo 4.2 | Claude (Anthropic) | 'Cria roteiros de 15, 30 e 60 min' | Propostas de roteiros por duração | Revisto por [Nome]. [Indicar o que foi aceite/alterado] | Baixo |
| 2026-10-19 | M2 – Ex. 2.1 | Claude (Anthropic) | 'Identifica defeitos de coesão e de acoplamento e propõe refatorização em 3 camadas' | Análise de coesão/acoplamento e esqueleto de `ObraRepository`, `GamificacaoService`, `VisitaController` | Revisto por [Nome]. Resposta em `docs/fichas/ficha4.md`; [indicar alterações] | Médio |
| 2026-10-20 | M2 – Passos 4.2, 4.3, 4.4 | Claude (Anthropic) | 'Ajuda e explica os passos 4.2, 4.3 e 4.4' | Explicações e base para diagramas UML e ADR-001 | Revisto por [Nome]. Diagramas Mermaid e ADR-001 ajustados ao caso MNSR | Médio |
| 2026-11-04 | M3 – Ex. 2.3 | Claude (Anthropic) | 'Ajuda no ponto 1 para perceber melhor e no ponto 4 com código de exemplo' | Explicação sobre mocks e exemplo Mockito `when(...).thenReturn(...)` | Revisto por João Silva. Texto reescrito em `docs/fichas/ficha6.md` | Baixo |
| 2026-12-11 | M0 – Revisão | Claude (Anthropic) | 'Analisa as fichas e o repositório e ajuda-nos a completar a ficha 1' | README, .gitignore, LICENSE, CARTA_IA.md, EQUIPA.md, DIARIO_BORDO_M0.md e conversão deste log | Revisto por [Nome]. Confirmados nomes e números; resposta 2.1 reescrita pela equipa; matriz preenchida por cada elemento | Baixo |
