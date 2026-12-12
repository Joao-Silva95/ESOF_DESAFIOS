# Ficha 3 — Métodos Ágeis, Sprint Planning e Git Colaborativo

**Projeto:** App MNSR Digital 

---

## Exercício 2.1 — Definition of Done (DoD)

| Dimensão | Prática fraca | DoD adotada pela equipa |
| --- | --- | --- |
| **Compilação & código** | "Funciona na minha máquina e não crasha nos testes manuais." | `mvn clean verify` corre sem erros nem avisos num clone limpo; o linter (Checkstyle) não reporta violações. |
| **Testes automatizados** | "Escrevi um teste para o caso feliz e passou." | Testes unitários (e de integração quando há BD/API) para cada critério BDD da US; **cobertura ≥ 80%** do código alterado (JaCoCo); **100%** dos testes a passar. |
| **Revisão de código** | "Pedi ao colega para aprovar rapidamente sem olhar." | PR aprovado por **pelo menos 1 colega** que não seja o autor, com revisão efetiva do *Files changed* e sem comentários por resolver. |
| **Rastreabilidade & IA** | "Gerei o código com IA e fiz commit direto na main." | Trabalho feito numa feature branch; commits no formato Conventional Commits com `#ID` da issue; cartão movido no Sprint Board; uso de IA registado em `docs/AI_LOG.md`. |

**Reflexão sobre os valores ágeis:** a DoD aplica o valor *"software a funcionar mais do que documentação exaustiva"*. Uma US só conta como feita quando é software verificado, e não quando "parece estar pronto". Aplica também o princípio da *atenção contínua à excelência técnica*: sem DoD, cada sprint deixa dívida técnica escondida que atrasa os sprints seguintes.

## Exercício 2.2 — Conventional Commits

Formato: `tipo(escopo): descrição curta no imperativo #ID`

| Commit inadequado | Tipo | Commit corrigido e rastreável |
| --- | --- | --- |
| "fix em cenas do roteiro" | `feat` | `feat(roteiro): adiciona gerador de rotas de 30 minutos #1` |
| "resolvido o bug do QR code" | `fix` | `fix(qrcode): corrige validação de leitura em luz baixa #3` |
| "escrevi texto sobre a app" | `docs` | `docs(readme): atualiza requisitos e guia de instalação` |
| "mudei a estrutura da classe" | `refactor` | `refactor(modelo): aplica separação de camadas no serviço #1` |
| "adicionei testes novos" | `test` | `test(roteiro): adiciona testes unitários ao algoritmo #1` |

### Autocrítica: commits reais do nosso repositório

Aplicámos a convenção a mensagens que nós próprios usámos antes desta ficha:

| Commit real (histórico) | Problema | Como deveria ter sido |
| --- | --- | --- |
| `Update AI_LOG.md` (×12) | Mensagem gerada pelo editor web; não diz o quê nem porquê | `docs(ai-log): regista uso de IA na sessão 3 (roteiros)` |
| `Voltar atrás` | Não indica o que foi revertido | `revert: desfaz alteração ao mnsr-app.html` |
| `Create src` / `Delete src` | Ficheiro criado por engano no editor web e apagado | (evitável usando sempre o IDE + branch) |
| `Código do ex2` | Sem tipo nem escopo | `docs(ficha5): adiciona código legado do exercício 2` |
| `update` | Totalmente vago | `docs(equipa): atualiza tabela de elementos` |

## Exercício 2.3 — Resolução manual de um conflito de merge

**Conflito em `Config.java`:**
```
<<<<<<< HEAD
public static final int TEMPO_MAXIMO_ROTEIRO_MINUTOS = 45;
=======
public static final int TEMPO_MAXIMO_ROTEIRO_MINUTOS = 60; // Ajustado para incluir visita ao Jardim
>>>>>>> feat/us01-gerador-roteiros
```

**Anatomia:**
- `<<<<<<< HEAD` até `=======` → versão que já está na branch atual (`main`): 45 minutos.
- `=======` até `>>>>>>>` → versão da branch que estamos a fundir: 60 minutos, com a justificação do Jardim.

**Intenção de cada programador:** quem escreveu 45 min queria um roteiro curto, só no interior. Quem escreveu 60 min alargou o limite para incluir o jardim do Palácio dos Carrancas, uma regra de negócio nova e justificada no comentário.

**Versão resolvida:**
```java
// Limite de 60 min para acomodar o percurso exterior (Jardim) — decisão acordada em equipa
public static final int TEMPO_MAXIMO_ROTEIRO_MINUTOS = 60;
```
Ficou o valor de 60 porque traz informação nova e justificada. Os três marcadores do Git foram removidos. Antes de fazer commit da resolução, confirmar que o código compila e os testes passam.

## 3. Sprint Planning — Sprint 1

**Capacidade:** 4 elementos × ~7 SP = **~28 SP**. Total planeado: **27 SP**.

| US | Story Points | Tarefas técnicas | Responsável |
| --- | :---: | --- | --- |
| **#1 [US-01]** Roteiro por tempo disponível | 5 | 1. Criar classes de domínio `Obra` e `Roteiro` · 2. Implementar `RoteiroService.gerarPorDuracao()` · 3. Testes unitários dos 3 cenários BDD · 4. Endpoint `POST /api/roteiros` | Rafael Jesus |
| **#2 [US-02]** Roteiro por perfil | 3 | 1. Criar `enum PerfilVisitante` · 2. Adicionar atributo `adequadaCriancas` a `Obra` · 3. Filtro por perfil no `RoteiroService` · 4. Testes (perfil família / sem perfil) | Tiago Martins |
| **#3 [US-03]** Desbloquear pista por QR | 5 | 1. Criar `Pista` e `QrCodeValidator` · 2. `GamificacaoService.validarQr()` · 3. Cache local das pistas (JSON) · 4. Testes: QR certo / errado / offline | Rafael Jesus |
| **#4 [US-04]** Consultar recompensas | 3 | 1. Criar `ProgressoVisitante` (selos, total) · 2. Persistência local sem dados pessoais · 3. Ecrã "Os meus selos" no protótipo · 4. Testes (3/8, 8/8, reabrir app) | Vitaliy |
| **#5 [US-05]** Perguntas ao guia de IA | 8 | 1. Interface `ClienteRag` (para poder usar mock) · 2. `AssistenteService` com recusa de temas externos · 3. Base de documentos do acervo (JSON) · 4. Testes com mock: resposta válida / fora do tema / sem informação | João Silva |
| **#6 [US-06]** Explicações em inglês | 3 | 1. Deteção de idioma (PT/EN) · 2. Mensagem para idiomas não suportados · 3. Testes dos 3 cenários | João Silva |

**Justificação das estimativas (Fibonacci):**
- A **US-05 (RAG) subiu para 8 SP**. É a mais incerta: depende de um serviço externo e exige mocks (ficha 6). Na verificação INVEST da ficha 2 já tínhamos assinalado que não era pequena.
- A US-02, a US-04 e a US-06 são extensões de outras US e reutilizam o que já existe, por isso ficam em 3 SP.
- A US-01 e a US-03 criam o modelo de domínio base, por isso ficam em 5 SP.

## 4. Simulação de conflito (Passo 4.4) — registo

| Campo | Valor |
| --- | --- |
| Ficheiro | `docs/ARQUITETURA.md` |
| Estudante A (merge primeiro) | [Nome] — branch `[...]`, PR #[n] |
| Estudante B (resolveu o conflito) | [Nome] — branch `[...]` |
| Mensagem de erro recebida | `CONFLICT (content): Merge conflict in docs/ARQUITETURA.md` / `Automatic merge failed` |
| Decisão tomada | [o que ficou na versão final e porquê] |
| Commit da resolução | `fix(merge): resolve conflito na secção de arquitetura #[n]` |
