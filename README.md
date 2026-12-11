# Alphafield — Sistema de Controle de Estoque para Mercearias (Grupo 1)

> **Universidade Federal de Goiás (UFG) — Engenharia de Computação**<br>
> **Disciplina:** Programação Orientada a Objetos (POO) | **Docente:** Prof. Marcelo Akira Inuzuka<br>
> **Status:** Etapa 1 concluída | Etapa 2 concluída
---

## Sumário

- [Seção 1 — Introdução](#seção-1--introdução)
- [Seção 2 — Plano do Projeto](#seção-2--plano-do-projeto)
- [Seção 3 — Divisão de Tarefas e Responsabilidades](#seção-3--divisão-de-tarefas-e-responsabilidades)
- [Seção 4 — Modelagem Inicial (UML com PlantUML)](#seção-4--modelagem-inicial-uml-com-plantuml)
- [Seção 5 — Relatórios Individuais (Etapas 1 e 2)](#seção-5--relatórios-individuais-etapas-1-e-2)
- [Seção 6 — Vídeos da Apresentação](#seção-6--vídeos-da-apresentação)
- [Fluxo de Branches e Pull Requests](#fluxo-de-branches-e-pull-requests)
- [Como executar o projeto](#como-executar-o-projeto)
---

## Seção 1 — Introdução

### 1.1. Contextualização e descrição do problema

Pequenas mercearias de bairro frequentemente controlam suas mercadorias de forma manual em cadernos ou planilhas isoladas. Esse processo acarreta problemas operacionais constantes:

1. **Ruptura de estoque:** ausência de alertas automáticos quando um produto atinge sua quantidade mínima de segurança.
2. **Perdas por perecibilidade:** falta de acompanhamento sistemático das datas de validade dos lotes nas prateleiras.
3. **Divergências de saldo:** erros manuais ao somar entradas de fornecedores, registrar baixas diárias ou estornar lançamentos equivocados.

### 1.2. Justificativa e motivação

Concebido inicialmente como um protótipo estruturado em linguagem C no semestre anterior, o **Alphafield** foi remodelado sob o paradigma da **Programação Orientada a Objetos em Java**. A motivação central é oferecer um software desktop ágil, intuitivo e independente de internet para computadores de balcão, aplicando encapsulamento, herança, polimorfismo, `ArrayList`, exceções personalizadas, ORMLite/SQLite e arquitetura em camadas (MVC).

### 1.3. Soluções semelhantes e referências técnicas

- **Programa NEX (Nextar):** referência para cadastro ágil de produtos e fornecedores, entrada/saída e alerta visual de estoque mínimo.
- **MarketUP:** referência para organização por categorias e painel analítico do inventário.
- **Kyte:** referência para catálogo enxuto e diferenciação de perfis de operadores.
- **LGPD e ISO/IEC 25010:** referência para minimizar os dados cadastrais, facilitar o uso da interface e tornar o saldo mais confiável.

---

## Seção 2 — Plano do Projeto

### 2.1. Objetivo geral

Desenvolver uma aplicação desktop em Java com interface gráfica em **JavaFX** e persistência em **SQLite via ORMLite** para o gerenciamento completo de estoque de pequenas mercearias, organizada nos pacotes `model`, `repository`, `controller`, `view` e `exception`.

### 2.2. Objetivos específicos

1. **Implementar cinco módulos CRUD completos:** Categoria, Fornecedor, Usuário, Produto e Movimentação.
2. **Identificação dinâmica e polimorfismo de sessão:** validar nome, login e senha no início da execução e instanciar `Gerente` ou `Operador` de acordo com o perfil realmente salvo para o usuário.
3. **Abordagem híbrida:** persistir com `Dao<T, Integer>` do ORMLite e carregar registros em `ArrayList` para buscas, filtros, ordenações e cálculos.
4. **Robustez com exceções personalizadas:** validar entradas e permissões com `DadosInvalidosException`, `EstoqueInsuficienteException` e `OperacaoNaoPermitidaException`.
5. **Autenticação local simples:** conferir login e senha no SQLite e aplicar permissões por perfil. Nesta etapa acadêmica não há criptografia de senha, JWT ou autenticação remota.

### 2.3. Decisões técnicas, ambiente e interface em JavaFX

Após as aulas práticas de JavaFX com banco de dados, ORM e collections, a equipe adotou **JavaFX + ORMLite/SQLite + ArrayList**. Para manter o projeto simples, portátil e fácil de compilar em diferentes ambientes, a interface (`AlphafieldApp`) e os estilos (`EstiloVisual`) foram construídos em classes Java puras, sem FXML, CSS externo ou `module-info.java`.

Em relação ao ambiente de desenvolvimento, o projeto foi iniciado no **BlueJ**, mas a equipe optou por migrar para o **Visual Studio Code (VS Code)** ao longo do desenvolvimento por oferecer uma visualização mais clara e prática da estrutura de pacotes, classes e integrações com Git.

### 2.4. Escopo de estornos (funcionalidade descartada)

Durante o planejamento inicial, a equipe avaliou implementar uma mecânica de estornos auditáveis em que, em vez de remover o lançamento estornado do histórico, o sistema manteria o registro com a indicação de **quem realizou o estorno** e **qual foi o motivo**. Por decisão de escopo da disciplina, essa funcionalidade **não foi incorporada ao projeto**: o estorno foi encerrado com a reversão transacional do saldo no `EstoqueController` e a remoção do registro estornado, validada pela suíte de testes de regressão na Etapa 2.


---

## Seção 3 — Divisão de Tarefas e Responsabilidades

| Integrante | GitHub | Cargo | Responsabilidades e módulos | Issues (Etapa 1) |
| :--- | :--- | :--- | :--- | :--- |
| **Pedro Henrique Machado Benício** | `@phmbenicio` | **Líder (Maintainer)** | Gestão de branches/PRs, `Database.java`, movimentações e `EstoqueController.java`. | `#1`, `#2`, `#3` |
| **Ian Nascimento Santos Costa e Souza** | `@ianz3` | **Arquiteto** | UML em PlantUML, documentação, `Categoria.java`, `CategoriaRepositorio.java` e `UsuarioRepositorio.java`. | `#12`, `#13` |
| **Marcelo Soares Martins** | `@msoaresmartins` | **QA / Testes** | Exceções personalizadas e hierarquia `Usuario`, `Gerente` e `Operador`. | `#10`, `#11` |
| **João Pedro Moreira Cavalcante** | `@xXJpm4Xx` | **Frontend** | `EstiloVisual.java`, `AlphafieldApp.java`, painel, `PieChart`, `TableView` e modais. | `#7`, `#8`, `#9` |
| **João Guilherme Passos Rocha de Andrade** | `@52joaog22` | **Backend** | Produto, fornecedor, repositórios e buscas/filtros com `ArrayList`. | `#4`, `#5`, `#6` |

### 3.1. Organização de Entregas e Commits (Etapa 1)

O trabalho foi integrado de forma incremental em pequenas entregas. A tabela abaixo resume a organização de Pull Requests e commits utilizados na Etapa 1.

| Entrega | Responsável | PR / commit | Issue(s) |
| --- | --- | --- | --- |
| Diagrama de classes do domínio e configuração inicial do projeto | Ian / Pedro | PR UML 01; Commit 01 `chore: estrutura inicial e dependências SQLite/ORMLite` | #12, #1 |
| Sequência de saída de estoque e exceções personalizadas | Pedro / Marcelo | PR UML 02; Commit 02 `feat(exception): cria exceções personalizadas` | #12, #10 |
| Modelagem do módulo de produtos e hierarquia de usuários | João Guilherme / Marcelo | PR UML 03; Commit 03 `feat(model): implementa Usuario, Gerente e Operador` | #4, #11 |
| Casos de uso do operador e entidade Categoria | João Pedro / Ian | PR UML 04; Commit 04 `feat(model): implementa Categoria` | #12, #13 |
| Herança/exceções do gerente e entidades Produto/Fornecedor | Marcelo / João Guilherme | PR UML 05; Commit 05 `feat(model): implementa Produto e Fornecedor` | #12, #4, #5 |
| Movimentação e conexão SQLite | Pedro | Commit 06 `feat(database): implementa Movimentacao e conexão ORMLite` | #1, #2 |
| Repositórios de Categoria e Usuário | Ian | Commit 07 `feat(repository): implementa CategoriaRepositorio e UsuarioRepositorio` | #13 |
| Repositório de Fornecedor | João Guilherme | Commit 08 `feat(repository): implementa FornecedorRepositorio` | #5 |
| Repositório de Produto, filtros e somatórios | João Guilherme | Commit 09 `feat(repository): implementa ProdutoRepositorio e filtros ArrayList` | #4, #6 |
| Repositório de movimentações e regras do controlador | Pedro | Commit 10 `feat(controller): implementa MovimentacaoRepositorio e EstoqueController` | #2, #3 |
| Testes interativos e validação dos fluxos da Etapa 1 | Marcelo | Commit 11 `test: adiciona TesteSistema e valida exceções` | #10, #11 |
| Identidade visual JavaFX | João Pedro | Commit 12 `style(view): cria EstiloVisual` | #7 |
| Telas JavaFX, painel, tabelas e revisão de integração | João Pedro / Pedro | Commit 13 `feat(view): implementa AlphafieldApp e revisão da Etapa 1` | #8, #9, #3 |

### 3.2. Organização de Entregas e Commits (Etapa 2)

Na Etapa 2, foram concluídos os refinamentos de interface e a ampliação da suíte de testes de regressão referentes às Issues **#14** e **#15**, integrados à `main` via Pull Requests revisados pelo Líder (Maintainer):

| Entrega | Responsável | PR / commit | Issue(s) |
| --- | --- | --- | --- |
| Testes de regressão para estornos do gerente e bloqueio de estorno repetido | Marcelo / Pedro (merge) | PR #38; Commit `33cdeb9` `test: verifica estornos do gerente e repetição de estorno` | #15 |
| Preservação dos filtros do painel e diferenciação visual de alertas | João Pedro / Pedro (merge) | PR #39; Commit `70018ca` `feat: preserva filtros do painel e distingue alertas` | #14 |

---

## Seção 4 — Modelagem Inicial (UML com PlantUML)

Os artefatos detalhados da atividade **[LAB] AT-11-17: Básico de UML com PlantUML** estão na pasta [`docs/uml/`](./docs/uml/):

- [01 — Diagrama de Classes do Domínio (Ian Nascimento)](./docs/uml/01_uml_ian_classes.md)
- [02 — Diagrama de Sequência e Caso de Uso: Saída de Estoque (Pedro Henrique)](./docs/uml/02_uml_pedro_sequencia.md)
- [03 — Diagrama de Classes e Caso de Uso: Módulo de Produtos (João Guilherme)](./docs/uml/03_uml_joao_guilherme_produto.md)
- [04 — Diagrama de Caso de Uso (Operador) e Sequência de Sessão (João Pedro)](./docs/uml/04_uml_joao_pedro_casos_uso.md)
- [05 — Diagrama de Classes (Herança e Exceções) e Caso de Uso: Gerente (Marcelo Soares)](./docs/uml/05_uml_marcelo_heranca_excecoes.md)

### 4.1. Diagrama de classes geral

![Diagrama de Classes Geral](./docs/uml/imagens/01_uml_ian_classes.png)

### 4.2. Diagrama de casos de uso

![Diagrama de Casos de Uso](./docs/uml/imagens/02_uml_pedro_casos_uso.png)

### 4.3. Diagrama de sequência — saída de estoque

![Diagrama de Sequência - Saída de Estoque](./docs/uml/imagens/02_uml_pedro_sequencia.png)

---

## Seção 5 — Relatórios Individuais (Etapas 1 e 2)

Os relatórios individuais de participação e entregas estão organizados por etapa dentro da pasta [`relatorios/`](./relatorios/).

### 5.1. Relatórios Individuais — Etapa 1

Disponíveis em [`relatorios/etapa-1/`](./relatorios/etapa-1/):

- [Relatório Individual — Pedro Henrique Machado Benício](./relatorios/etapa-1/RELATORIO_INDIVIDUAL_PEDRO_HENRIQUE.md)
- [Relatório Individual — Ian Nascimento Santos Costa e Souza](./relatorios/etapa-1/relatorio_individual_ian_nascimento.md)
- [Relatório Individual — Marcelo Soares Martins](./relatorios/etapa-1/RELATORIO_INDIVIDUAL_MARCELO_SOARES.md)
- [Relatório Individual — João Pedro Moreira Cavalcante](./relatorios/etapa-1/RELATORIO_INDIVIDUAL_JOAO_PEDRO.md)
- [Relatório Individual — João Guilherme Passos Rocha de Andrade](./relatorios/etapa-1/RELATORIO_JOAO_GUILHERME.md)

### 5.2. Relatórios Individuais — Etapa 2

Disponíveis em [`relatorios/etapa-2/`](./relatorios/etapa-2/):

- [Relatório Individual (Etapa 2) — Pedro Henrique Machado Benício](./relatorios/etapa-2/RELATORIO_INDIVIDUAL_PEDRO_HENRIQUE_ETAPA2.md)
- [Relatório Individual (Etapa 2) — Ian Nascimento Santos Costa e Souza](./relatorios/etapa-2/RELATORIO_INDIVIDUAL_IAN_NASCIMENTO_ETAPA_2.md)
- [Relatório Individual (Etapa 2) — Marcelo Soares Martins](./relatorios/etapa-2/RELATORIO_INDIVIDUAL_MARCELO_SOARES_ETAPA_2.md)
- [Relatório Individual (Etapa 2) — João Pedro Moreira Cavalcante](./relatorios/etapa-2/RELATORIO_INDIVIDUAL_JOAO_PEDRO_ETAPA_2.md)
- [Relatório Individual (Etapa 2) — João Guilherme Passos Rocha de Andrade](./relatorios/etapa-2/Relatorio_Joao_Guilherme_Etapa_2.md)

---

## Seção 6 — Vídeos da Apresentação

Os vídeos de demonstração do sistema e das contribuições individuais estão hospedados externamente devido ao limite de tamanho de arquivos do GitHub.

### 6.1. Vídeo Completo (Apresentação Geral)

- [Apresentação Completa do Projeto — Grupo 1](https://drive.google.com/file/d/1dN6s722HOa_qPNzVrm7NYta6LAuXn5id/view?usp=drive_link)

### 6.2. Vídeos Individuais

- [Vídeo Individual — Pedro Henrique Machado Benício](https://drive.google.com/file/d/1jyDK1sXvcUsKpvuQjnJIU1Ll8-WTzmNP/view?usp=drive_link)
- [Vídeo Individual — Ian Nascimento Santos Costa e Souza](https://drive.google.com/file/d/1VyObpUtM32yvsw7vrGMQTLotqMNAnJ8S/view?usp=drive_link)
- [Vídeo Individual — Marcelo Soares Martins](https://drive.google.com/file/d/1xxXIQRKAXM9b7sfWBsq9odu3lEKep_HJ/view?usp=drive_link)
- [Vídeo Individual — João Pedro Moreira Cavalcante](https://drive.google.com/file/d/1QiqnK_CnWxWm_muf5nTgGDjhss_QFfNB/view?usp=drive_link)
- [Vídeo Individual — João Guilherme Passos Rocha de Andrade](https://drive.google.com/file/d/1fSKc3EPhp9ZytUM55sG90lpb6QDGhPpk/view?usp=drive_link)


---

## Fluxo de Branches e Pull Requests

As branches seguem nomenclatura descritiva (`feat/`, `fix/`, `refactoring/` ou `etapa2-`) e são integradas à `main` por Pull Request revisado pelo Líder (Maintainer). Todas as issues planejadas — `#1` a `#13` (Etapa 1) e `#14` a `#15` (Etapa 2) — foram concluídas e integradas à `main`.

| Branch | Responsável | Principais issues |
| --- | --- | --- |
| `feat/excecoes-usuarios` | Marcelo | #10, #11 |
| `feat/categorias-uml` | Ian | #12, #13 |
| `feat/produtos-fornecedores` | João Guilherme | #4, #5, #6 |
| `feat/movimentacoes-controller` | Pedro | #1, #2, #3 |
| `feat/interface-javafx` | João Pedro | #7, #8, #9 |
| `etapa2-testes` | Marcelo | #15 |
| `etapa2-interface` | João Pedro | #14 |

---

## Como executar o projeto

### Pré-requisitos

- **JDK 17 ou superior** (recomenda-se uma distribuição com JavaFX embutido, como **Liberica Full JDK** ou **Azul Zulu FX**, ou um JDK padrão acompanhado do **JavaFX SDK**).
- As dependências de persistência e log já acompanham o projeto na pasta `+libs/`:
  - `ormlite-core-6.1.jar`
  - `ormlite-jdbc-6.1.jar`
  - `sqlite-jdbc-3.46.0.0.jar`
  - `slf4j-api-2.0.16.jar`
  - `slf4j-nop-2.0.16.jar`

### Executando pelo terminal

A partir da pasta raiz `Alphafield/`:

**1. Compilar o projeto**

- **Windows (PowerShell ou CMD):**
  ```powershell
  javac -encoding UTF-8 --module-path "CAMINHO_DO_JAVAFX_SDK\lib" --add-modules javafx.controls -cp "+libs/*" -d out exception/*.java model/*.java repository/*.java controller/*.java view/*.java TesteSistema.java
  ```
- **Linux / macOS:**
  ```bash
  javac -encoding UTF-8 --module-path "/caminho/do/javafx-sdk/lib" --add-modules javafx.controls -cp "+libs/*" -d out exception/*.java model/*.java repository/*.java controller/*.java view/*.java TesteSistema.java
  ```

> Se o seu JDK já incluir JavaFX (ex.: Liberica Full JDK ou Azul Zulu FX), remova os argumentos `--module-path ... --add-modules javafx.controls` dos comandos acima e abaixo.

**2. Iniciar a aplicação gráfica (`AlphafieldApp`)**

- **Windows (PowerShell ou CMD):**
  ```powershell
  java --module-path "CAMINHO_DO_JAVAFX_SDK\lib" --add-modules javafx.controls -cp "out;+libs/*" view.AlphafieldApp
  ```
- **Linux / macOS:**
  ```bash
  java --module-path "/caminho/do/javafx-sdk/lib" --add-modules javafx.controls -cp "out:+libs/*" view.AlphafieldApp
  ```

**3. Executar a suíte de testes (`TesteSistema`)**

- **Windows (PowerShell ou CMD):**
  ```powershell
  java -cp "out;+libs/*" TesteSistema
  ```
- **Linux / macOS:**
  ```bash
  java -cp "out:+libs/*" TesteSistema
  ```

### Executando pelo VS Code ou BlueJ

- **VS Code:** abra a pasta `Alphafield/` com o *Extension Pack for Java* instalado, adicione os arquivos `.jar` de `+libs/` em *Referenced Libraries* (caso não sejam detectados automaticamente) e execute o método `main` de `view/AlphafieldApp.java` (ou `TesteSistema.java`). Se o JDK não incluir JavaFX, configure `"vmArgs": "--module-path \"CAMINHO_DO_JAVAFX_SDK/lib\" --add-modules javafx.controls"` em `.vscode/launch.json`.
- **BlueJ:** abra a pasta `Alphafield/` como projeto (a pasta `+libs/` é carregada automaticamente), compile as classes e execute `view.AlphafieldApp.main` ou `TesteSistema.main`.

### Como entrar como gerente

Na janela de identificação, preencha **Nome**, **Login** e **Senha**. No primeiro acesso a um banco sem usuários, mude **Perfil inicial** de **OPERADOR** para **GERENTE** e clique em **OK**. Isso cria o primeiro gerente nesse banco.

**Exemplo para a demonstração:** nome `Gerente Demo`, login `gerente.demo`, senha `Demo123!`. São valores de exemplo que você pode cadastrar no primeiro acesso. O projeto não traz um gerente com senha padrão.

Ao reabrir o sistema na mesma pasta, use o login e a senha que você cadastrou. A aplicação lê o perfil salvo no banco local `alphafield.db`. Selecionar GERENTE na tela não promove um operador. Se já existem usuários, entre com uma conta de gerente cadastrada; outro gerente pode criar contas desse perfil na tela de usuários.
