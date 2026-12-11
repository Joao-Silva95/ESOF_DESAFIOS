# Carta de IA da Equipa

**Projeto:** App MNSR Digital | **Equipa:** XX | **Versão:** 1.0 (Marco M0)

## 1. Princípio fundamental — responsabilidade humana

A IA generativa é uma ferramenta de apoio, nunca um autor. **Cada linha de código, texto ou diagrama que entra no repositório é da responsabilidade do elemento que o submete e do colega que o revê**, independentemente de ter sido gerado por IA.

## 2. Usos permitidos

- Esclarecer conceitos, documentação de bibliotecas e mensagens de erro.
- Gerar rascunhos de documentação, testes ou código de estrutura (*boilerplate*), sempre revistos.
- Sugerir casos de teste e cenários-limite.
- Rever código escrito pela equipa (como segunda opinião, não como aprovação).

## 3. Usos proibidos

- Submeter output de IA sem o ler, compreender e testar.
- Usar IA em provas individuais (T1, T2) ou quando o docente o proíba.
- Colar no prompt dados pessoais, credenciais, chaves de API ou dados não públicos do museu.
- Apresentar como próprio trabalho gerado por IA sem o registar.

## 4. Regras de validação

1. **Registo obrigatório:** toda a interação relevante é registada em [`../../../Downloads/Ficha1_M0_ESOF_DESAFIOS/Ficha1_M0/docs/AI_LOG.md`](../../../Downloads/Ficha1_M0_ESOF_DESAFIOS/Ficha1_M0/docs/AI_LOG.md) no próprio dia.
2. **Compreensão:** quem submete deve conseguir explicar o código na arguição oral sem ajuda.
3. **Testes:** código gerado por IA só entra na `main` acompanhado de testes que o validem, incluindo casos-limite.
4. **Revisão por pares:** o Pull Request indica na descrição que houve uso de IA e qual a entrada no AI Log.
5. **Verificação de factos:** conteúdos sobre o museu e as obras são confirmados em fontes oficiais do MNSR (risco de alucinação).

## 5. Classificação de risco

| Nível | Exemplos | Exigência mínima |
| --- | --- | --- |
| Baixo | Documentação, explicações, formatação | Leitura e revisão pelo autor |
| Médio | Código de lógica de negócio, testes, configurações | Testes automatizados + revisão por um colega |
| Alto | Segurança, autenticação, dados de utilizadores, conteúdos factuais do assistente RAG | Testes + revisão por dois colegas + validação do Responsável Ética/IA |

## 6. Papéis

- **Responsável Ética/IA :** mantém esta carta, verifica o AI Log antes de cada entrega de marco.
- **Todos os elementos:** cumprem e registam.

## 7. Compromisso

Ao fazer merge do seu perfil em `EQUIPA.md`, cada elemento declara ter lido e aceite esta Carta.

| Nome | Data |
| --- | --- |
| João Silva | 2026-12-11 |
| Rafael Jesus | 2026-12-11  |
| Tiago Martins | 2026-12-11  |
| Vitaliy | 2026-12-11  |
