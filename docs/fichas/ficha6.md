# Ficha 6 — Testes Automatizados, Pirâmide de Testes e TDD (Marco M3)

**Projeto:** App MNSR Digital

---

## Conceitos base: defeito, erro, falha e oráculo

| Conceito | Definição | Exemplo no nosso projeto |
| --- | --- | --- |
| **Defeito** (*bug*, *fault*) | Imperfeição no código-fonte | No `Proc.java` legado, `t = 9` não era validado |
| **Erro** (*error*) | Estado interno incorreto causado pelo defeito durante a execução | A variável `x` fica com `0.0` para um tipo de bilhete inexistente |
| **Falha** (*failure*) | Comportamento observável diferente do especificado | É gravada na BD uma venda de 0 € |
| **Oráculo de teste** | Fonte que diz qual é o resultado correto | A especificação das tarifas (2.1), os critérios BDD das US e os valores do código legado (teste de caracterização) |

Um teste só tem valor se tiver um **oráculo objetivo**: um `assertEquals(new BigDecimal("4.00"), ...)` e não "ver se dá um número razoável".

## Exercício 2.1 — Partições de equivalência e valores-limite (caixa-negra)

Especificação: < 12 anos grátis; 12–25 → 4,00 €; 26–64 → 8,00 €; ≥ 65 → 6,00 €; < 0 ou > 120 → exceção.

| Partição de equivalência | Valores-limite testados | Resultado esperado (oráculo) | Tipo de teste |
| --- | --- | --- | --- |
| **PE1** Idade negativa (inválida) | −1, −100 | `IllegalArgumentException` | Caixa-negra (exceção) |
| **PE2** Infantil (0–11) | 0, 11 | 0,00 € | Caixa-negra (fronteira) |
| **PE3** Jovem (12–25) | 12, 25 | 4,00 € | Caixa-negra (fronteira) |
| **PE4** Adulto (26–64) | 26, 64 | 8,00 € | Caixa-negra (fronteira) |
| **PE5** Sénior (65–120) | 65, 120 | 6,00 € | Caixa-negra (fronteira) |
| **PE6** Idade > 120 (inválida) | 121, 150 | `IllegalArgumentException` | Caixa-negra (exceção) |

A tabela original da ficha **não tinha a PE6**. Sem ela, o limite superior inválido (121) ficava por testar: é a falha típica de "esquecer o outro lado da fronteira".

Os testes estão em `CalculadoraTarifaIdadeTest` (16 casos parametrizados). Os nomes de cada caso indicam a partição, por isso o relatório de testes mostra diretamente que limites foram cobertos.

## Exercício 2.2 — Ciclo TDD (Red → Green → Refactor)

Aplicámos o ciclo a dois componentes, com **um commit por fase** (ver histórico no GitHub):

### `ValidadorRecompensa` (3 QR Codes → voucher "Desconto 10%")
| Fase | O que fizemos | Estado da suite | Commit |
| --- | --- | --- | --- |
| 🔴 **RED** | Escrevemos `tresQrCodesAtribuemVoucherDesconto10()`. A classe existia só com um método que devolvia `false` | ❌ `AssertionFailedError: expected <true> but was <false>` | `test(gamificacao): RED - 3 QR Codes devem atribuir voucher de 10% #3` |
| 🟢 **GREEN** | Código mínimo: `return qrCodesLidos >= 3;` | ✅ passa | `feat(gamificacao): GREEN - atribui voucher a partir de 3 QR Codes #3` |
| 🔵 **REFACTOR** | O `3` mágico passou para o enum `Recompensa`; lista de recompensas desbloqueadas; testes de limites (0, 1, 2, 7, 8, −1) | ✅ continua a passar | `refactor(gamificacao): extrai recompensas para enum e elimina número mágico #3` |

### `CalculadorAfluencia` (Passo 4.2)
| Fase | O que fizemos | Estado da suite | Commit |
| --- | --- | --- | --- |
| 🔴 **RED** | `testDeveRetornarAfluenciaElevadaQuandoVisitantesSuperam500()`; o método devolvia sempre `BAIXA` | ❌ falha | `test(afluencia): RED - mais de 500 visitantes deve dar afluência elevada` |
| 🟢 **GREEN** | `if (visitantes > 500) return ELEVADA; return BAIXA;` | ✅ passa | `feat(afluencia): GREEN - deteta afluência elevada acima de 500` |
| 🔵 **REFACTOR** | Constante `CAPACIDADE_MAXIMA_SALAS = 500`, nível `MEDIA` acima de 50% e validação de negativos, cada um com teste novo | ✅ passa | `refactor(afluencia): introduz CAPACIDADE_MAXIMA_SALAS e nível médio` |

**Porque é que o RED é importante:** ver o teste falhar primeiro prova que ele testa mesmo alguma coisa. Um teste que passa logo à primeira pode ser um **falso positivo**, por exemplo um `assert` que nunca é executado.

## Exercício 2.3 — Isolamento de dependências com mocks

Num teste unitário queremos verificar como o `ServicoAssistenteIA` **trata** as respostas: como formata o texto, o que faz quando a resposta vem vazia ou quando não há rede. Essa lógica é nossa; o motor de IA/RAG remoto não é. Por isso usamos um **mock**:

1. **Isolamento.** Se o teste chamar a API real, passa a depender de um sistema externo. Quando falha, não se sabe se o erro está no nosso serviço ou no servidor. Com o mock, só pode falhar a lógica do `ServicoAssistenteIA`.
2. **Velocidade.** Os testes unitários devem correr em menos de 1 segundo, centenas de vezes por dia. Uma chamada HTTP a um motor de IA demora segundos.
3. **Determinismo.** Falhas de rede (as paredes de pedra do museu), servidor em baixo ou *timeouts* fariam os testes falhar ao acaso sem qualquer defeito no código. O mock devolve sempre a mesma resposta.
4. **Controlo do oráculo.** Um LLM pode dar respostas diferentes à mesma pergunta. Com o mock, definimos exatamente o que o "servidor" devolve, e o teste pode afirmar com certeza qual deve ser a resposta formatada.
5. **Custo.** Cada chamada a uma API de IA tem custo; correr a suite a cada commit e na CI gastaria dinheiro sem benefício.
6. **Casos difíceis de reproduzir.** O mock simula resposta vazia, `null` ou exceção de rede. Com o servidor real, isso é quase impossível de provocar de propósito.

**No nosso código** (`ServicoAssistenteIATest`):
```java
when(clienteRagMock.consultar("O Desterro"))
    .thenReturn("Escultura em mármore de António Soares dos Reis (1872).");

String resposta = servico.responder("  O Desterro  ");

assertEquals("Guia MNSR: Escultura em mármore de António Soares dos Reis (1872).", resposta);
verify(clienteRagMock, times(1)).consultar("O Desterro");   // prova que o espaço foi limpo antes da consulta
```
Outros cenários com mock: `thenReturn("   ")` (US-05 cenário 3, sem informação), `thenReturn(null)`, `thenThrow(new ClienteRagIndisponivelException(...))` (sem rede) e `verifyNoInteractions(clienteRagMock)` (uma pergunta vazia nem chega a consultar o RAG).

**Conclusão:** o mock troca a dependência externa por um objeto controlado. O teste fica rápido, barato, repetível e focado só na nossa lógica. A comunicação real com o RAG fica para os testes de sistema, no topo da pirâmide.

## 3. A nossa pirâmide de testes

| Nível | Componentes | Ferramenta | Nº de testes |
| --- | --- | --- | --- |
| **Base: unitários** (isolados, sem I/O) | `CalculadoraPrecoBilhete`, `CalculadoraTarifaIdade`, `CalculadorAfluencia`, `ValidadorRecompensa`, `RoteiroService`, `Obra` | JUnit 5 (`@Test`, `@ParameterizedTest`) | 47 |
| **Meio: integração** (camadas com dependências simuladas) | `ServicoAssistenteIA` + mock do `ClienteRag`; `BilheteiraService` + repositório falso | Mockito / test doubles | 6 |
| **Topo: sistema / E2E** | Fluxo completo da caça ao tesouro via HTTP (ler QR → voucher) | REST Assured | Planeado para quando existirem os controllers REST (Spring Boot, ADR-002) |

**Total: 53 testes**, todos a correr com `mvn clean verify` em poucos segundos.

## 4. Cobertura de código (JaCoCo)

- Relatório: `mvn clean verify` → abrir `target/site/jacoco/index.html`.
- Regra no `pom.xml`: o build **falha** se a cobertura de **linhas** ou de **ramos** (*branches*) for inferior a **80%**.

| Métrica | Valor obtido | Mínimo |
| --- | --- | --- |
| Linhas (*Line coverage*) | [preencher]% | 80% |
| Ramos (*Branch coverage*) | [preencher]% | 80% |

## 5. Checklist do Marco M3

| Item | Critério | Estado |
| --- | --- | --- |
| M3.1 | Suite 100% automatizada, sem falhas, num só comando (`mvn clean verify`) | ✅ |
| M3.2 | Cobertura de linhas e de ramos ≥ 80% (JaCoCo) | [ ] confirmar no relatório |
| M3.3 | `CalculadorAfluencia` e `ValidadorRecompensa` com histórico TDD (commits RED/GREEN/REFACTOR) | ✅ |
| M3.4 | `ServicoAssistenteIA` isolado com mocks, sem chamadas de rede | ✅ |
| M3.5 | `docs/AI_LOG.md` com a secção "Sessão 6 — Testes & TDD" | [ ] |
