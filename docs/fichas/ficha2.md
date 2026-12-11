# Ficha 2 — Engenharia de Requisitos (Marco M1)

**Projeto:** App MNSR Digital | **Equipa:** XX

---

## Exercício 2.1 — Deteção e correção de requisitos ambíguos

| Requisito informal | Defeito | Reescrita verificável |
| --- | --- | --- |
| **RF-01:** "A app deve ser rápida e carregar tudo num instante ao abrir." | Vago e não quantificado: "rápida" e "num instante" não se medem. Não diz em que rede, em que dispositivo, nem qual o limite. Na verdade é um RNF de desempenho, não um RF. | **RNF-01 (Desempenho):** o ecrã principal deve ficar totalmente renderizado em menos de **1,5 s** com 4G/Wi-Fi e em menos de **2,5 s** em modo offline (cache), num smartphone de gama média (Android 10+/iOS 15+). |
| **RF-02:** "O guia de IA tem de ser muito inteligente e não alucinar sobre os quadros." | Subjetivo: "inteligente" não é um critério de engenharia. Não define taxa de acerto aceitável nem limita o domínio das respostas. | **RNF-02 (Fiabilidade da IA):** o assistente RAG responde **apenas** com base nos documentos do acervo do MNSR, com fidelidade factual **≥ 98%** num conjunto de teste de 100 perguntas validadas pelo museu, e recusa temas externos ao acervo. |
| **RF-03:** "O utilizador deve conseguir ver tudo sobre a escultura O Desterro." | Incompleto: "tudo" não diz que informação aparece nem em que formato. | **RF-03 (Conteúdo de obras):** o visitante vê a ficha técnica de *O Desterro* (autor, ano, material, dimensões), um texto explicativo de até **200 palavras**, um áudio de **60 s** e uma galeria com pelo menos **4 fotos HD**. |
| **RF-04:** "A aplicação deve ser super segura para as crianças que fazem a caça ao tesouro." | Segurança vaga: não refere o RGPD, que dados se podem recolher, nem controlo parental. | **RNF-04 (Privacidade/RGPD):** a gamificação infantil **não recolhe nem guarda dados pessoais identificáveis (PII)**, funciona com perfis anónimos gerados no dispositivo e não usa geolocalização contínua. |

## Exercício 2.2 — Classificação ISO/IEC 25010

| Enunciado | Tipo | Característica ISO/IEC 25010 |
| --- | --- | --- |
| Ler QR Codes junto às esculturas para desbloquear pistas | **RF** | Adequação Funcional (completude funcional) |
| Continuar operacional em salas sem Wi-Fi/4G | **RNF** | Confiabilidade — tolerância a falhas / disponibilidade |
| Botões de navegação com pelo menos 48×48 dp | **RNF** | Usabilidade — acessibilidade |
| Comunicações com o backend em HTTPS/TLS 1.3 | **RNF** | Segurança — confidencialidade / integridade |
| Sincronizar a lista de roteiros em menos de 1,0 s após o arranque | **RNF** | Eficiência de Desempenho — comportamento temporal |
| Executável em Android 10+ e iOS 15+ sem alterar o código base | **RNF** | Compatibilidade / Portabilidade — adaptabilidade |

**Regra usada:** um RF diz **o que** o sistema faz (uma ação que o utilizador vê). Um RNF diz **como** o faz (com que rapidez, segurança, fiabilidade, em que plataformas).

## Exercício 2.3 — Os 3 Cs aplicados a "Roteiros Temáticos por Tempo" (US-01)

**1. Card**
> **[US-01] Gerar roteiro por tempo disponível**
> **Como** visitante do museu com tempo limitado,
> **quero** escolher a duração da minha visita (30, 60 ou 90 minutos),
> **para que** a app me recomende as obras a ver sem ultrapassar o meu tempo.

**2. Conversation** — perguntas feitas ao Product Owner (docente/curador) e decisões tomadas:

| Pergunta da equipa | Decisão do PO |
| --- | --- |
| E se o visitante só tiver 15 minutos? | Há uma opção "Visita expresso" com as 3 obras-chave do museu (inclui *O Desterro*). |
| O tempo inclui as deslocações entre salas? | Sim. Tempo do roteiro = contemplação (≈ 3–5 min por obra) + caminhada entre salas. |
| E se uma sala do roteiro estiver lotada? | A app troca essa obra por outra equivalente numa sala com menos afluência (ligação a EPIC afluência). |
| O roteiro pode ser alterado depois de gerado? | Sim, o visitante pode retirar obras. O tempo estimado é recalculado. |
| Tem de funcionar sem rede? | Sim, é obrigatório. O roteiro gerado fica guardado em cache local. |

**3. Confirmation** — critérios de aceitação BDD (ver issue #1):
- Cenário 1: roteiro de 30 min com 5 a 7 obras e tempo total ≤ 30 min.
- Cenário 2: roteiro previamente gerado abre em modo offline em < 1,0 s, com indicador "Modo Offline".
- Cenário 3: com 15 min, a app propõe a "Visita expresso" com 3 obras.

## Princípios INVEST — verificação do backlog

| US | I (Independente) | N (Negociável) | V (Valor) | E (Estimável) | S (Pequena) | T (Testável) |
| --- | :---: | :---: | :---: | :---: | :---: | :---: |
| US-01 Roteiro por tempo | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-02 Roteiro por perfil | ⚠️ depende da US-01 | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-03 Desbloquear pista por QR | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-04 Ver recompensas | ⚠️ depende da US-03 | ✅ | ✅ | ✅ | ✅ | ✅ |
| US-05 Perguntar ao guia IA | ✅ | ✅ | ✅ | ⚠️ RAG é incerto | ⚠️ pode ser grande | ✅ |
| US-06 Explicação em inglês | ⚠️ depende da US-05 | ✅ | ✅ | ✅ | ✅ | ✅ |

As dependências são aceitáveis porque estão dentro do mesmo EPIC. A US-05 deverá ser partida em tarefas técnicas no Sprint Planning (ficha 3).
