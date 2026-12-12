# Diário de Bordo — Marco M0

**Projeto:** App MNSR Digital | **Equipa:** XX
**Elementos:** João Silva · Rafael Jesus · Tiago Martins · Vitaliy

## 1. Questão de reflexão 2.1 — IA sem Engenharia de Software

> *Porque é que a geração automática de código por IA, sem a aplicação rigorosa da Engenharia de Software, cria uma ilusão de produtividade inicial que culmina em dívida técnica insustentável?*

A IA reduz quase a zero o custo de **escrever** código, mas não reduz o custo de o **manter, testar, integrar e evoluir**. O script de 20 linhas do estagiário parece um produto porque funciona no "caminho feliz", no portátil de quem o fez. Mede-se a produtividade em funcionalidades visíveis e não em software fiável — daí a ilusão.

**Vivemos isto no nosso próprio protótipo.** Na sprint de IA (setembro), gerámos o `../mnsr-app.html` com o Claude em cerca de nove prompts: em poucas horas tínhamos roteiros, chat, caça ao tesouro e afluência a funcionar no browser. Parecia quase pronto. Ao analisá-lo com critérios de engenharia, encontrámos (ver `isof.docx`):

- **Gestão de erros e limites:** a geolocalização falhava com "bloqueado", o botão "Começar roteiro" era tratado como pop-up e o texto ficava ilegível no modo escuro. Nenhum destes casos estava previsto — só descobrimos ao usar.
- **Testabilidade:** zero testes automatizados. Toda a validação foi visual. Cada correção pedida à IA podia partir outra coisa sem darmos por isso.
- **Manutenibilidade:** tudo num único ficheiro HTML, sem camadas. O "chatbot de IA" era afinal uma tabela fixa de palavras-chave, e a afluência era aleatória. Para evoluir para backend, RAG real e dados reais é mais barato reescrever do que aproveitar.
- **Colaboração:** o código foi entregue de uma vez ("manda-me o código para meter no GitHub"), sem histórico de decisões nem revisão.

O custo de corrigir um defeito cresce quanto mais tarde é descoberto. A velocidade ganha nas primeiras horas é paga com juros depois: cada mudança fica mais lenta e arriscada, até reescrever ser a única opção. É por isso que, a partir do protótipo, adotámos arquitetura em camadas (ADR-001), testes automatizados, Pull Requests com revisão e o registo de proveniência no AI Log. **A IA acelera; a Engenharia de Software garante que se acelera na direção certa.**

## 2. Diagnóstico de base (baseline) das competências da equipa

Escala: **1** Nulo · **2** Básico · **3** Médio · **4** Avançado (descritores na Ficha 1, Exercício 2.2).
*Cada elemento preenche a sua própria coluna.*

| Área técnica / ferramenta | João | Rafael | Tiago | Vitaliy | Média |
| --- |::| :---: | :---: | :---: | :---: |
| Git & GitHub colaborativo || 3| 3| 3| 3|
| Linguagem principal (Java) |  | 3|3 |3 |3 |
| Engenharia de requisitos & UML |  |3 |3 |3 |3 |
| Automação & CI/CD |  | 3| 3| 3| 3|
| Uso crítico de GenAI (prompts) |  |3 |3 |3 |3 |

### Lacunas identificadas e plano de reforço

| Área com média ≤ 2 | Ação de reforço | Responsável | Até à sessão |
| --- | --- | --- | --- |
| | | | |

## 3. Decisões iniciais da equipa

- **Stack:** Java 17 + Maven (backend REST), PWA (frontend). Justificação: linguagem que todos usam noutras UCs (POO/AED); JUnit + JaCoCo pedidos nas fichas 6–7.
- **Papéis:** Líder de grupo — João Silva · DevOps/Git Lead — Rafael Jesus · QA/Testes — Tiago Martins · Responsável Ética/IA — Vitaliy.
- **Canal de comunicação e reuniões:** [preencher]
