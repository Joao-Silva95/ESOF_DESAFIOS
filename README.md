# App MNSR Digital

> Aplicação móvel gamificada (PWA) para o **Museu Nacional Soares dos Reis** — Palácio dos Carrancas, Porto.

**Unidade Curricular:** Engenharia de Software (LEI) — Universidade Fernando Pessoa, 2026/2027
**Equipa:** XX

| Nome | N.º de estudante |
| --- | --- |
| João Silva | 2024115351 | 
| Rafael Jesus | 2024103592 | 
| Tiago Martins | 40356 | 
| Vitaliy  | 2024100268 | 

---

## 1. Problema a resolver

O diagnóstico de base (baseline) do MNSR mostra um museu com grande valor patrimonial, mas pouca atração e uma visita passiva:

| Indicador | Valor atual | Leitura |
| --- | --- | --- |
| Visitantes/ano | 85.000 | Apenas **7,1%** do turismo cultural do Porto (Lello 1,2 M · Clérigos 800 k · Serralves 500 k) |
| Perfil demográfico | 62% seniores em excursão · 15% jovens (< 25) · 12% famílias | Jovens e famílias sub-representados |
| Tempo de permanência | 42 min por visita | Experiência rápida e pouco envolvente |
| Regresso de residentes (AMP) | < 5% / ano | Sem motivo para voltar |
| Sazonalidade horária | 70% das entradas entre 11h–15h | Picos de lotação e salas vazias no resto do dia |

## 2. Visão do produto

- **PARA** os jovens, famílias e turistas culturais que visitam a cidade do Porto,
- **QUE** procuram uma experiência museológica dinâmica, personalizada e interativa,
- **A APP MNSR DIGITAL** é uma aplicação móvel inteligente e gamificada,
- **QUE** oferece roteiros personalizados pelo tempo disponível, caça ao tesouro por QR Code e um guia conversacional de IA para responder a dúvidas sobre as obras,
- **AO CONTRÁRIO DOS** guias áudio estáticos e brochuras em papel tradicionais,
- **O NOSSO PRODUTO** aumenta o envolvimento do visitante, promove o regresso do público local e permite gerir eficientemente o fluxo nas salas do museu.

### Funcionalidades principais

- **Roteiros dinâmicos** — percursos adaptados ao tempo disponível e à afluência das salas.
- **Gamificação com QR Codes** — desafios e medalhas junto das obras (ex.: *O Desterro*, de Soares dos Reis).
- **Assistente conversacional de IA (RAG)** — respostas baseadas apenas no acervo documentado do museu.
- **Indicador de afluência em tempo real** — para distribuir visitantes fora das horas de pico.
- **Modo offline obrigatório** — as paredes de pedra do Palácio bloqueiam a rede móvel (ver [ADR-001](docs/adr/ADR-001-arquitetura-camadas-rest.md)).

## 3. Requisitos do sistema

- Git ≥ 2.40
- Java 17 (JDK) + Maven 3.9
- Browser moderno com suporte a Service Workers (PWA / modo offline)
- MySQL 8 (ou base de dados em memória para desenvolvimento)

## 4. Instalação

```bash
# 1. Clonar o repositório
git clone https://github.com/Joao-Silva95/ESOF_DESAFIOS.git
cd ESOF_DESAFIOS

# 2. Compilar e correr os testes
mvn clean verify

# 3. Abrir o protótipo de interface (v0.1)
# abrir o ficheiro mnsr-app.html no browser
```

> As instruções de execução do backend serão completadas quando o projeto Maven for criado (Marco M3).

## 5. Estrutura do repositório

```
├── README.md
├── LICENSE
├── .gitignore
├── mnsr-app.html                 # Protótipo de interface v0.1 (gerado com IA, ver AI_LOG)
└── docs/
    ├── AI_LOG.md                 # Registo obrigatório de uso de IA generativa
    ├── CARTA_IA.md               # Carta de IA da Equipa
    ├── EQUIPA.md                 # Perfis dos elementos (via Pull Requests)
    ├── DIARIO_BORDO_M0.md        # Reflexão 2.1 e baseline de competências
    ├── ARQUITETURA.md            # Diagramas UML (Marco M2)
    ├── adr/                      # Registos de decisão de arquitetura
    └── fichas/                   # Respostas aos exercícios das fichas práticas
```

## 6. Convenções de trabalho

- **Branches:** `feature/<marco>-<descricao>` ou `us-XX-<descricao>`. Nunca fazer commit direto na `main`.
- **Commits:** [Conventional Commits](https://www.conventionalcommits.org/) — `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`.
- **Integração:** tudo entra na `main` por Pull Request com pelo menos uma revisão aprovada.
- **IA generativa:** qualquer uso é registado em [`../../Downloads/Ficha1_M0_ESOF_DESAFIOS/Ficha1_M0/docs/AI_LOG.md`](../../Downloads/Ficha1_M0_ESOF_DESAFIOS/Ficha1_M0/docs/AI_LOG.md), segundo a [Carta de IA](docs/CARTA_IA.md).

## 7. Licença

Distribuído sob a licença MIT. Ver [`LICENSE`](LICENSE).
