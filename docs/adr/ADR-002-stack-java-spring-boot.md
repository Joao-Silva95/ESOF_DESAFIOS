# ADR-002: Backend em Java 17 com Spring Boot e Maven

* **Status:** Aceite (Accepted)
* **Data:** 2026-12-12
* **Decisores:** Equipa XX (João Silva, Rafael Jesus, Tiago Martins, Vitaliy)

---

## 1. Contexto (Context)

A ADR-001 definiu uma arquitetura em 3 camadas com API REST. É preciso escolher a tecnologia do backend antes de começar a implementação (fichas 5–7), tendo em conta que:

- todos os elementos da equipa programam em **Java** noutras UCs (POO, AED);
- as fichas seguintes pedem testes unitários com **JUnit**, mocks com **Mockito** e relatórios de cobertura com **JaCoCo**;
- o prazo é curto, por isso a curva de aprendizagem tem de ser baixa.

## 2. Opções consideradas

| Opção | Prós | Contras |
| --- | --- | --- |
| **Java 17 + Spring Boot + Maven** | Linguagem conhecida por todos; injeção de dependências facilita testes com mocks; integra JUnit 5, Mockito e JaCoCo | Arranque inicial mais "pesado"; anotações exigem algum estudo |
| Python + FastAPI | Código curto; boa integração com bibliotecas de IA/RAG | Só 1 elemento domina Python; perderíamos tempo a aprender |
| Node.js + Express | Mesma linguagem do frontend PWA | Ninguém na equipa domina JavaScript de backend |

## 3. Decisão (Decision)

Usar **Java 17 + Spring Boot 3 + Maven** no backend, com:
- `@RestController` na camada de apresentação da API;
- `@Service` na camada de negócio;
- `@Repository` (Spring Data JPA) na camada de dados;
- **injeção de dependências por construtor**, para permitir substituir repositórios e o cliente RAG por mocks nos testes.

## 4. Consequências (Consequences)

### Positivas
* Toda a equipa contribui desde o primeiro sprint.
* Estrutura de camadas imposta pelas anotações do Spring, alinhada com a ADR-001.
* Pipeline de testes e cobertura (`mvn verify` + JaCoCo) pronta para a CI (ficha 8).

### Negativas / Riscos
* A integração com o serviço RAG fica atrás de uma interface `ClienteRag`, porque as melhores bibliotecas de IA são em Python. Mitigação: a implementação real pode chamar um serviço externo por HTTP.
* O frontend PWA (JavaScript) e o backend usam linguagens diferentes.
