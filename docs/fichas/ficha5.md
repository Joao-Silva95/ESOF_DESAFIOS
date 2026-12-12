# Ficha 5 — Qualidade de Código, Code Review e Análise Estática (Momento 1)

**Projeto:** App MNSR Digital | **Equipa:** XX

---

## Exercício 2.1 — Catalogação de code smells no código legado (`Proc.java`)

```java
// CODIGO LEGADO – Módulo de Processamento de Visitas (Museu Soares dos Reis)
public class Proc {
  public double p(int t, int n, String c, boolean s) {
    double x = 0.0;
    if (t == 1) { // Estudo / Grupo Escolar
      x = n * 3.50;
      if (n > 20) x = x * 0.85; // Desconto grupo
    } else if (t == 2) { // Bilhete Geral Senior
      x = n * 5.00;
      if (s) x = x - 1.00;
    } else if (t == 3) { // Jovem / Estudante
      x = n * 2.50;
    }
    if (c != null && c.equals("PORTO_RESIDENTE")) {
      System.out.println("Desconto residente aplicado para Porto");
      x = x * 0.50;
    }
    try {
      java.sql.Connection conn =
        java.sql.DriverManager.getConnection("jdbc:mysql://localhost/mnsr", "root", "123456");
      java.sql.Statement st = conn.createStatement();
      st.executeUpdate("INSERT INTO log VALUES ('" + t + "', '" + x + "')");
    } catch (Exception e) {
      e.printStackTrace();
    }
    return x;
  }
}
```

| # | Code smell | Linhas / elemento | Princípio violado | Refactoring aplicado |
| --- | --- | --- | --- | --- |
| 1 | **Nomes criptográficos** | Classe `Proc`, método `p`, variáveis `t`, `n`, `c`, `s`, `x`, `st` | Nomes significativos | *Rename*: `CalculadoraPrecoBilhete.calcular()`, `PedidoBilhete`, `quantidade`, `preco` |
| 2 | **Números mágicos** | `3.50`, `5.00`, `2.50`, `20`, `0.85`, `1.00`, `0.50` | Evitar literais ocultos | *Replace Magic Number with Constant/Enum*: `TipoBilhete.GRUPO_ESCOLAR(3.50)`, `LIMITE_GRUPO_ESCOLAR_COM_DESCONTO`, `FATOR_DESCONTO_GRUPO` |
| 3 | **Códigos de tipo** | `t == 1`, `t == 2`, `t == 3` | Type safety / legibilidade | *Replace Type Code with Enum*: `TipoBilhete` |
| 4 | **String mágica** | `"PORTO_RESIDENTE"` | Evitar literais ocultos | *Replace with Enum*: `OrigemVisitante.RESIDENTE_PORTO` |
| 5 | **Método longo / várias responsabilidades** | Todo o `p()`: cálculo + descontos + consola + SQL | SRP | *Extract Method* (um método por desconto) + *Extract Class* (`CalculadoraPrecoBilhete`, `BilheteiraService`) |
| 6 | **Lista longa de parâmetros** | `p(int t, int n, String c, boolean s)` | Legibilidade | *Introduce Parameter Object*: `record PedidoBilhete` |
| 7 | **Violação de camadas** | `DriverManager.getConnection(...)` dentro da lógica de negócio | Separação de responsabilidades (SoC) | *Extract Repository*: interface `RegistoVendaRepository` |
| 8 | **Credenciais no código** | `"root"`, `"123456"`, URL da BD | Segurança | Credenciais em variáveis de ambiente (na implementação JDBC) |
| 9 | **SQL por concatenação** | `"INSERT INTO log VALUES ('" + t + ...` | Segurança (SQL injection) | `PreparedStatement` (na implementação JDBC) |
| 10 | **Tratamento de erros silencioso** | `catch (Exception e) { e.printStackTrace(); }` | Robustez | Sem `catch` genérico; erros de dados lançam exceções do repositório |
| 11 | **Efeito secundário oculto** | `System.out.println(...)` na lógica | SRP / sem efeitos ocultos | Removido: o cálculo é uma função pura |
| 12 | **`double` para dinheiro** | `double x`, todos os cálculos | Precisão numérica | `BigDecimal` com arredondamento ao cêntimo |
| 13 | **Falta de validação** | `t = 9` ou `n <= 0` devolvem `0.0` e **gravam na BD** | *Fail fast* | Validação no construtor de `PedidoBilhete` |
| 14 | **Comentários a explicar código confuso** | `// Estudo / Grupo Escolar`, `// Desconto grupo` | O código deve explicar-se a si próprio | Nomes de enums e constantes tornam os comentários desnecessários |

## Exercício 2.2 — Regra do Escoteiro e refatorização segura

### Passo 1 — Proteção por testes (teste de caracterização)
O código legado **não tinha testes**. Antes de mexer, corremos o `Proc.p()` original e registámos os resultados. Estes valores passaram a ser o "contrato" que a versão refatorizada tem de respeitar:

| Tipo (t) | Qtd (n) | Origem (c) | Cartão (s) | Resultado legado | Resultado refatorizado |
| --- | --- | --- | --- | --- | --- |
| 1 Escolar | 10 | — | — | 35.0 | 35.00 ✅ |
| 1 Escolar | 20 | — | — | 70.0 | 70.00 ✅ |
| 1 Escolar | 21 | — | — | 62.475 | 62.48 ✅ (arredondado) |
| 1 Escolar | 30 | PORTO_RESIDENTE | — | 44.625 | 44.63 ✅ (arredondado) |
| 2 Sénior | 1 | — | false | 5.0 | 5.00 ✅ |
| 2 Sénior | 1 | — | true | 4.0 | 4.00 ✅ |
| 2 Sénior | 4 | — | true | 19.0 | 19.00 ✅ |
| 2 Sénior | 2 | PORTO_RESIDENTE | true | 4.5 | 4.50 ✅ |
| 3 Jovem | 4 | — | — | 10.0 | 10.00 ✅ |
| 3 Jovem | 4 | PORTO_RESIDENTE | — | 5.0 | 5.00 ✅ |
| 9 (inválido) | 5 | — | — | 0.0 **e gravava na BD** | `IllegalArgumentException`/`NullPointerException` (alteração intencional, ver abaixo) |

Estes casos estão automatizados em `CalculadoraPrecoBilheteTest.mantemOsPrecosDoCodigoLegado`.

**Alterações de comportamento intencionais (documentadas, não acidentais):**
1. Arredondamento ao cêntimo: um preço de 62,475 € não existe na caixa registadora.
2. Pedidos inválidos são rejeitados em vez de gravar 0 € na base de dados.

### Passos 2 a 4 — Transformações atómicas, testes a cada passo e commits isolados
| # | Transformação | Commit |
| --- | --- | --- |
| 1 | Criar projeto Maven + JUnit 5 + Checkstyle | `build: cria projeto Maven com JUnit 5 e Checkstyle #11` |
| 2 | Testes de caracterização com os valores do legado | `test(bilheteira): adiciona testes de caracterização do cálculo de preços #11` |
| 3 | Códigos 1/2/3 e "PORTO_RESIDENTE" → enums | `refactor(bilheteira): substitui códigos mágicos por TipoBilhete e OrigemVisitante #11` |
| 4 | 4 parâmetros → `PedidoBilhete` com validação | `refactor(bilheteira): agrupa parâmetros em PedidoBilhete #11` |
| 5 | Um método privado por desconto; `BigDecimal` | `refactor(bilheteira): extrai descontos para métodos da CalculadoraPrecoBilhete #11` |
| 6 | SQL → `RegistoVendaRepository`; serviço orquestra | `refactor(bilheteira): isola registo de vendas em repositório #11` |
| 7 | Módulo de roteiros com enums de domínio (secção 3) | `feat(roteiros): gera roteiro por duração com as obras mais populares #1` |
| 8 | Testes da US-01 | `test(roteiros): adiciona testes dos cenários da US-01 #1` |

Depois de cada passo: `mvn test` → 100% verde.

## Exercício 2.3 — Análise estática (linters)

| Ferramenta | Linguagem | O que deteta | Onde a usamos |
| --- | --- | --- | --- |
| **Checkstyle** | Java | Convenções de nomes, números mágicos, tamanho de métodos, complexidade ciclomática, imports | `mvn validate` / `mvn verify` (falha o build se houver violações) e, mais tarde, a CI (ficha 8) |
| **SonarLint** | Java, JS, Python… | Bugs, vulnerabilidades (SQL injection, credenciais), code smells, em tempo real | Plugin no IntelliJ |
| ESLint | JavaScript | Estilo e erros do frontend PWA | (futuro, no frontend) |
| Pylint / Flake8 | Python | PEP 8, variáveis não usadas | Não usado (stack Java, ver ADR-002) |

### As nossas regras (`checkstyle.xml`) e o smell que cada uma apanha
| Regra Checkstyle | Smell do 2.1 |
| --- | --- |
| `MethodName`, `ParameterName`, `LocalVariableName` (mínimo 3 letras) | #1 nomes criptográficos |
| `MagicNumber` | #2 números mágicos |
| `MethodLength` (máx. 20 linhas), `CyclomaticComplexity` (máx. 6) | #5 método longo |
| `ParameterNumber` (máx. 4) | #6 parâmetros |
| `IllegalCatch`, `RegexpSinglelineJava` (printStackTrace, System.out) | #10, #11 |
| `RegexpSinglelineJava` (`getConnection("...")`) | #8 credenciais no código |
| `NeedBraces`, `EqualsAvoidNull` | `if (n > 20) x = ...` sem chavetas; `c.equals("...")` |

### Relatório do linter — antes e depois
| | Checkstyle | SonarLint (IntelliJ) |
| --- | --- | --- |
| **Antes** (`Proc.java`) | [preencher] avisos | [preencher] issues |
| **Depois** (pacotes `bilheteira` e `roteiros`) | 0 avisos (`mvn verify` passa) | [preencher] issues |

> Estimativa do "antes" pelas regras acima: cerca de 20–25 avisos (1 nome de método, 4 nomes de parâmetro, 2 nomes de variável, 6 números mágicos, 2 `if` sem chavetas, catch genérico, `System.out`, `printStackTrace`, credenciais, `equals` com literal, complexidade ciclomática 8 > 6, método com mais de 20 linhas). **Correr e registar o número real.**

## 3. Refatorização do módulo de roteiros — metas da ficha

| Meta | Como foi cumprida |
| --- | --- |
| Separar cálculo de tempo do acesso a dados | `RoteiroService` (cálculo) usa a interface `ObraRepository` (dados) |
| Eliminar strings/números mágicos | `DuracaoRoteiro.CURTO_30MIN / MEDIO_60MIN / LONGO_90MIN`, `CategoriaObra.ESCULTURA…`, `TEMPO_DESLOCACAO_ENTRE_OBRAS_MIN` |
| Preparar o padrão Strategy (ficha 11) | A seleção das obras está isolada em `obrasPorPopularidade()`: bastará trocar este critério por uma interface `CriterioSelecao` |
| Nomes do domínio do museu | `Obra`, `listarObrasEmExibicao()`, `tempoContemplacaoMin`, testes com *O Desterro* e *Flor Agreste* |

## 4. Peer Code Review (Passo 4.4)

| Critério | Pergunta | Estado |
| --- | --- | --- |
| Nomes significativos | Os nomes expressam o domínio do museu, sem siglas? | [ ] Sim [ ] Não |
| Tamanho de métodos e SRP | Cada método tem menos de 20 linhas e uma só responsabilidade? | [ ] Sim [ ] Não |
| Ausência de duplicação (DRY) | Não há lógica de cálculo ou acesso a dados duplicada? | [ ] Sim [ ] Não |
| Proteção por testes | `mvn verify` passa? Há testes para casos-limite (20/21 alunos, quantidade 0)? | [ ] Sim [ ] Não |
| Sem efeitos secundários ocultos | Os métodos não fazem I/O nem alteram estado global sem o declarar? | [ ] Sim [ ] Não |

**Revisor:** [Nome] — PR #[n] — comentários deixados: [n]
