# ADR-001: Adoção de Arquitetura em Camadas com API RESTful e Caching Offline

* **Status:** Aceite (Accepted)
* **Data:** 2026-10-20
* **Decisores:** Equipa de Engenharia de Software (Grupo XX — João Silva, Rafael Jesus, Tiago Martins, Vitaliy)

---

## 1. Contexto (Context)

As paredes espessas de pedra do Palácio dos Carrancas (Museu Nacional Soares dos Reis - MNSR) provocam zonas cegas de conectividade 4G/Wi-Fi em diversas galerias de escultura e exposição. Adicionalmente, a aplicação necessita de responder em menos de 1,5 segundos durante os picos de visitação (com um volume anual de cerca de 85.000 visitantes) para garantir uma experiência interativa e gamificada fluida.

Para responder a estes desafios e evitar o acoplamento excessivo entre a interface do utilizador, as regras do jogo e a base de dados, é necessário definir uma arquitetura de software modular, escalável e resiliente a falhas de rede.

---

## 2. Opções consideradas (Considered Options)

| Opção | Descrição | Porque foi descartada / escolhida |
| --- | --- | --- |
| **A. Monólito (uma só classe/módulo)** | Tudo junto, como o `GestorMuseu` do exercício 2.1 | ❌ Baixa coesão e alto acoplamento; impossível testar isoladamente; mudar BD ou UI obriga a reescrever tudo |
| **B. 3 camadas + REST, só online** | Separação de responsabilidades, mas a app depende sempre da rede | ❌ Falha nas galerias sem 4G/Wi-Fi (paredes de pedra do Palácio dos Carrancas) |
| **C. 3 camadas + REST + cache Offline-First** | Separação de responsabilidades e dados essenciais guardados no telemóvel | ✅ Escolhida: resolve a coesão/acoplamento **e** a conectividade |

---

## 3. Decisão (Decision)

Decidiu-se adotar uma **Arquitetura em 3 Camadas (3-Tier)** com um Backend baseado em **API RESTful** e uma estratégia de armazenamento e caching local **"Offline-First"** no cliente móvel (PWA / IndexedDB).

As responsabilidades ficam divididas da seguinte forma:
1. **Camada de Apresentação (Frontend PWA / Mobile):** Responsável exclusivamente pela interface visual, captura de interações (ex.: scan de QR Codes) e renderização do estado do jogo. Os dados essenciais das obras e roteiros são descarregados e armazenados localmente na entrada do museu.
2. **Camada de Lógica de Negócio (Services / Domain):** Processa as regras da visita, valida a progressão e calcula os pontos e recompensas de gamificação através de serviços dedicados (`GamificacaoService`, `RoteiroService`).
3. **Camada de Acesso a Dados (Persistence / Repositories):** Trata do isolamento do acesso à base de dados via padrões Repository (`ObraRepository`), expondo dados através de endpoints HTTP RESTful estruturados em JSON.

---

## 4. Consequências (Consequences)

### Positivas:
* **Resiliência Offline:** Funcionamento contínuo e garantido da aplicação para os visitantes, mesmo em galerias sem sinal Wi-Fi ou conectividade de rede móvel.
* **Elevada Coesão e Baixo Acoplamento:** Separação clara de responsabilidades (SoC), facilitando a manutenção, testes unitários isolados e futuras evoluções no código.
* **Independência de Tecnologia de UI/BD:** Permite alterar o cliente (ex.: evoluir de PWA para Flutter/React Native) ou a base de dados (ex.: transitar de MySQL para PostgreSQL) sem impacto na lógica do negócio.
* **Desempenho:** Resposta instantânea da interface devido ao acesso a dados em cache local.

### Negativas / Riscos:
* **Complexidade na Sincronização:** Exige implementar mecanismos de sincronização em segundo plano para atualizar os pontos e conquistas do utilizador quando a ligação de rede for restabelecida.
* **Gestão de Armazenamento Local:** Necessidade de gerir os limites de armazenamento local do dispositivo do utilizador (ex.: IndexedDB) e garantir a invalidação correta da cache quando existirem atualizações no acervo do museu.
