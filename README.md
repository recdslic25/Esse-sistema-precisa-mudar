# Refatoração de um Sistema de Notas — Princípios de Projeto (Cap. 5)

Projeto desenvolvido para a atividade prática **“Esse sistema precisa mudar!”**, baseada no **Capítulo 5 — Princípios de Projeto** do livro *Engenharia de Software Moderna* (Marco Tulio Valente).

O objetivo é refatorar a classe original `SistemaNotas` em Java para eliminar três problemas clássicos de projeto — **exposição dos dados**, **acúmulo de responsabilidades** e **dependência direta do MySQL** — aplicando **Ocultamento de Informação**, **Coesão / Princípio da Responsabilidade Única (SRP)** e **Acoplamento / Princípio da Inversão de Dependências (DIP)**.

---

## Integrantes do Grupo

- **Ronaldo Ewertom Costa dos Santos**

---

## Estrutura do Projeto

```text
sistema-notas/
├── README.md
├── .gitignore
└── src/
    └── sistemanotas/
        ├── Main.java                       # Demonstração dos 4 cenários exigidos
        ├── RegistroNotas.java              # Gestão e validação das notas + cálculo da média
        ├── RepositorioNotas.java           # Interface de persistência (abstração)
        ├── RepositorioNotasMySQL.java      # Implementação simulada para MySQL
        ├── RepositorioNotasPostgreSQL.java # Implementação alternativa simulada para PostgreSQL
        ├── ServicoEmail.java               # Envio de e-mails (simulado via console)
        └── ServicoNotas.java               # Serviço coordenador das operações
```

---

## Como Compilar e Executar

### Pré-requisitos

- **JDK 11 ou superior** instalado (testado com OpenJDK 21).

### Compilação

No terminal, a partir da pasta raiz do projeto (`sistema-notas/`), execute:

```bash
javac -encoding UTF-8 -d out src/sistemanotas/*.java
```

### Execução

```bash
java -cp out sistemanotas.Main
```

> **Dica no Windows (PowerShell):** caso os acentos não apareçam corretamente no terminal, execute `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8` antes de rodar o comando `java`.

### Saída esperada

```text
=== 1. Adição de notas válidas e cálculo da média ===
Média inicial (sem notas): 0.00
Notas registradas: [8.0, 9.0, 7.0]
Média calculada: 8.00

=== 2. Validação de nota inválida (12.0) e proteção da coleção ===
Exceção capturada ao tentar adicionar 12.0: Nota inválida (12.0). Informe um valor numérico finito entre 0 e 10.
Notas após tentativa inválida: [8.0, 9.0, 7.0]
Média permanece inalterada: 8.00
Proteção confirmada: tentativa de alterar a lista retornada foi bloqueada.

=== 3. Persistência (MySQL) e envio de e-mail ===
[MySQL] Abrindo conexão com o banco de dados MySQL...
[MySQL] Notas salvas com sucesso para a matrícula 2026001: [8.0, 9.0, 7.0]
[E-mail] Conectando ao servidor de e-mail...
[E-mail] Notificação enviada para aluno@universidade.edu.br -> Notas: [8.0, 9.0, 7.0] | Média: 8.00

=== 4. Substituição do MySQL por PostgreSQL sem alterar ServicoNotas ===
[PostgreSQL] Abrindo conexão com o banco de dados PostgreSQL...
[PostgreSQL] Notas salvas com sucesso para a matrícula 2026001: [8.0, 9.0, 7.0]
[E-mail] Conectando ao servidor de e-mail...
[E-mail] Notificação enviada para aluno@universidade.edu.br -> Notas: [8.0, 9.0, 7.0] | Média: 8.00
```

---

## Como Cada Um dos Três Problemas Foi Resolvido

### 1. Exposição dos dados

- **Problema original:** o atributo `public ArrayList<Double> notas` era público, permitindo que código cliente executasse `sistema.notas.add(...)` diretamente sem qualquer validação, inserindo notas inválidas (como `12.0`, valores negativos, `NaN` ou infinito) e acoplando clientes à estrutura de dados interna.
- **Solução aplicada:**
  - Classe **`RegistroNotas`**:
    - O atributo `notas` foi tornado `private final List<Double> notas = new ArrayList<>()`, escondendo a estrutura de dados interna e utilizando o tipo de interface `List<Double>`.
    - O método **`adicionarNota(double nota)`** centraliza a entrada de dados e valida se o valor é finito (`Double.isFinite(nota)`) e está no intervalo `[0.0, 10.0]`. Valores fora dessa regra são rejeitados com `IllegalArgumentException`.
    - O método **`getNotas()`** retorna `Collections.unmodifiableList(new ArrayList<>(notas))`, disponibilizando consulta somente leitura sem permitir que clientes alterem a coleção interna (tentativas de mutação lançam `UnsupportedOperationException`).
    - O método **`calcularMedia()`** preserva o cálculo da média aritmética e continua retornando `0.0` quando não há notas cadastradas.

### 2. Acúmulo de responsabilidades

- **Problema original:** a classe `SistemaNotas` concentrava três interesses distintos: regras de negócio das notas, persistência em banco de dados e envio de e-mails.
- **Solução aplicada:** as responsabilidades foram distribuídas em classes pequenas e coesas:
  - **`RegistroNotas`**: responsável exclusivamente pelas regras de negócio das notas (`adicionarNota`, `getNotas`, `calcularMedia`).
  - **`RepositorioNotas`**, **`RepositorioNotasMySQL`** e **`RepositorioNotasPostgreSQL`**: responsáveis exclusivamente pela persistência das notas (`salvar(String matricula, List<Double> notas)`).
  - **`ServicoEmail`**: responsável exclusivamente pelo envio de notificações por e-mail (`enviar(String destinatario, List<Double> notas, double media)`).
  - **`ServicoNotas`**: serviço coordenador que orquestra o fluxo entre o registro de notas, a persistência e a notificação (`adicionarNota`, `consultarNotas`, `calcularMedia`, `salvarNotas`, `enviarNotasPorEmail`).

### 3. Dependência do MySQL

- **Problema original:** o método `salvarNoMySQL` vinculava diretamente a classe de notas à tecnologia MySQL, tornando qualquer troca de banco de dados custosa e sujeita a modificações no código principal.
- **Solução aplicada:**
  - Criação da interface **`RepositorioNotas`** com o contrato `void salvar(String matricula, List<Double> notas)`.
  - Implementação concreta **`RepositorioNotasMySQL`** (e a alternativa **`RepositorioNotasPostgreSQL`**) implementando `RepositorioNotas`.
  - A classe **`ServicoNotas`** declara o atributo `private final RepositorioNotas repositorioNotas` e recebe o repositório pelo **construtor** (`ServicoNotas(RepositorioNotas, ServicoEmail)` e `ServicoNotas(RegistroNotas, RepositorioNotas, ServicoEmail)`), utilizando o tipo da interface em vez de uma classe concreta.
  - O método **`ServicoNotas.salvarNotas(String matricula)`** delega a persistência à abstração `repositorioNotas.salvar(...)`, sem conhecer qual banco está sendo utilizado.

---

## Relação com os Princípios de Projeto (Capítulo 5)

| Princípio / Propriedade | Conceito no Cap. 5 (*Engenharia de Software Moderna*) | Como foi aplicado na refatoração |
| --- | --- | --- |
| **Ocultamento de Informação** (*Information Hiding* / Encapsulamento) | Proposto por David Parnas (1972): classes devem esconder decisões de projeto sujeitas a mudanças atrás de uma interface pública estável, evitando vazamento de informação (*information leakage*). | `RegistroNotas` oculta `notas` como `private`, impõe as regras de validação em `adicionarNota` e devolve uma coleção imutável em `getNotas()`. Se a estrutura interna mudar no futuro, os clientes não são impactados. |
| **Responsabilidade Única (SRP) e Coesão** | Toda classe deve implementar um único serviço ou interesse (*separation of concerns*) e ter apenas um motivo para ser modificada, maximizando a coesão. | Separação entre `RegistroNotas` (domínio das notas), `RepositorioNotas*` (persistência), `ServicoEmail` (notificação) e `ServicoNotas` (coordenação). Mudanças no envio de e-mail ou no banco não exigem alterações nas regras de cálculo/validação das notas. |
| **Inversão de Dependências (DIP) e Acoplamento Aceitável** | “Prefira Interfaces a Classes”: clientes devem depender de abstrações estáveis (interfaces) e não de implementações concretas instáveis, promovendo acoplamento aceitável em vez de acoplamento ruim. | `ServicoNotas` depende da interface `RepositorioNotas` (injetada via construtor), e não de `RepositorioNotasMySQL`. Além disso, coleções são declaradas como `List<Double>` em vez de `ArrayList<Double>`. |

---

## Como Substituir o MySQL por Outra Implementação Sem Alterar `ServicoNotas`

Como `ServicoNotas` depende exclusivamente da interface `RepositorioNotas` recebida no construtor, trocar o MySQL por qualquer outro mecanismo de persistência (como PostgreSQL, MongoDB, arquivo ou memória) exige apenas **duas etapas**, sem modificar nenhuma linha de `ServicoNotas`:

1. **Criar uma nova classe que implemente `RepositorioNotas`:**

   ```java
   package sistemanotas;

   import java.util.List;

   public class RepositorioNotasPostgreSQL implements RepositorioNotas {
       @Override
       public void salvar(String matricula, List<Double> notas) {
           System.out.println("[PostgreSQL] Abrindo conexão com o banco de dados PostgreSQL...");
           System.out.println("[PostgreSQL] Notas salvas com sucesso para a matrícula " + matricula + ": " + notas);
       }
   }
   ```

2. **Injetar a nova implementação no construtor de `ServicoNotas` (no ponto de composição, como `Main`):**

   ```java
   RepositorioNotas repositorioPostgreSQL = new RepositorioNotasPostgreSQL();
   ServicoNotas servicoNotas = new ServicoNotas(registroNotas, repositorioPostgreSQL, servicoEmail);
   servicoNotas.salvarNotas("2026001");
   ```

Dessa forma, o código do serviço coordenador permanece intacto e fechado para modificações, enquanto o sistema se mantém flexível e aberto para novas tecnologias de persistência.
