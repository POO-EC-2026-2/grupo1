# Relatório Individual — Etapa 1 (Projeto Alphafield)

**Aluno:** João Pedro Moreira Cavalcante 

**Matrícula:** 202600671

**GitHub:** `@xXJpm4Xx`   

**Cargo:** Desenvolvedor Frontend  

**Etapa:** 1

**Repositório:** <https://github.com/POO-EC-2026-2/grupo1> 

---

## 1. Atribuição de Cargo e Tarefas

No planejamento inicial do Grupo 1 para o sistema de controle de estoque **Alphafield**, fui designado para o cargo de **Desenvolvedor Frontend**, trabalhando diretamente na branch oficial `feat/interface-javafx`. 

### O que me foi atribuído
De acordo com o cronograma da Etapa 1 e o quadro de issues do repositório, minhas responsabilidades formais englobaram:
* **Modelagem UML (Issue #12):** Elaboração do diagrama de Casos de Uso focado na interação do ator Operador e no gerenciamento de sessão do sistema (`04_uml_joao_pedro_casos_uso.md`), integrando a entrega do laboratório de PlantUML.
* **Identidade Visual (Issue #7):** Criação da classe `EstiloVisual` no pacote `view` para centralizar constantes de estilização CSS inline, garantindo padronização de cores, cartões, botões e *badges* de status.
* **Construção da Interface Gráfica Principal (Issue #8):** Desenvolvimento da classe `AlphafieldApp` utilizando a biblioteca **JavaFX**, estruturando o layout em cinco módulos de navegação (Painel, Estoque, Produtos, Categorias & Fornecedores e Usuários), com componentes como `TableView`, formulários de cadastro e gráfico `PieChart`.
* **Controle de Fluxo, Sessão e Permissões (Issue #9):** Implementação da navegação lateral (`criarBarraLateral` e `trocarConteudo`), integração da autenticação de usuários com a camada de controle (`identificarUsuario` e `trocarUsuario`), restrição visual de botões administrativos conforme o perfil logado (Gerente vs. Operador) e caixas de diálogo de confirmação para ações críticas (exclusões e estornos).

### O que foi exercido na prática
Na prática, além de codificar e testar a camada `view` no BlueJ garantindo a compatibilidade com o JavaFX e as dependências de banco de dados (`+libs/` com SQLite e ORMLite), atuei fortemente na **integração entre o Frontend e o Backend**. Como a interface gráfica depende diretamente das regras de negócio e das consultas ao banco, precisei compreender a fundo a assinatura dos métodos do `EstoqueController`, as entidades do pacote `model` e o tratamento das exceções personalizadas do pacote `exception` para exibir mensagens de erro amigáveis na tela sem travar a aplicação.

---

## 2. Contribuição de Acordo com a Atribuição

### O que foi cumprido
Todas as entregas previstas para a Etapa 1 foram concluídas dentro do cronograma estipulado pelo grupo, respeitando o fluxo de *branches* e *Pull Requests* para a `main`:
1. **Diagrama de Casos de Uso (`docs/uml/04_uml_joao_pedro_casos_uso.md`):** Documentei em PlantUML as ações permitidas ao operador e o fluxo de autenticação, concluindo minha parte do `[LAB] AT-11-17`.
2. **Camada de Estilização (`view/EstiloVisual.java`):** Desenvolvi a classe utilitária contendo constantes `String` com regras CSS inline (fundo principal, estilo da barra lateral, cartões do dashboard, inputs de texto, destaque do botão da seção ativa e cores semânticas para status de estoque). Isso evitou repetição de código de estilo espalhado pela interface.
3. **Aplicação JavaFX (`view/AlphafieldApp.java`):** Implementei a janela principal herdando de `Application`. Os destaques técnicos do código submetido incluem:
   * **Painel (Dashboard):** Exibição dinâmica de indicadores (quantidade total de itens, valor financeiro em estoque) e gráfico de pizza (`PieChart`) agrupando produtos por categoria, além da listagem de alertas de estoque baixo.
   * **Tabelas e Formatação (`TableView`):** Configuração de colunas tipadas, destacando a coluna de preço configurada como `Double` para manter a ordenação numérica correta, mas utilizando um `CellFactory` personalizado para formatar a exibição no real (`pt-BR`, ex: `R$ 150,00`).
   * **Gerenciamento de Sessão e Polimorfismo na UI:** Implementação do modal/fluxo `identificarUsuario()`, que aciona `controller.iniciarSessao(...)`, e o método `trocarUsuario()`, que reconstrói a interface após a troca de login. Utilizei verificação de tipo/perfil para ocultar ou desabilitar botões sensíveis (como estorno de movimentação e aba de gestão de usuários) quando o usuário logado é um `Operador` em vez de `Gerente`.
   * **Segurança de Ações:** Implementação de `Alert` do tipo `CONFIRMATION` antes de efetivar exclusões de cadastros ou estornos de movimentação.

### Lista dos 3 Commits e Documentos Mais Relevantes
1. **Commit 13 — `feat(view): implementa AlphafieldApp e revisão da Etapa 1 (#8, #9, #3)`**
   * *Arquivos:* `view/AlphafieldApp.java`, `relatorios/`, `README.md` (Branch `feat/interface-javafx`).
   * *Relevância:* Commit mais importante da minha atuação, consolidando toda a interface gráfica funcional em JavaFX, conectando as 5 telas ao `EstoqueController` e finalizando os artefatos da Etapa 1.
2. **Commit 12 — `style(view): cria EstiloVisual (#7)`**
   * *Arquivos:* `view/EstiloVisual.java` (Branch `feat/interface-javafx`).
   * *Relevância:* Estabeleceu a identidade visual e a arquitetura de componentes reutilizáveis de estilo antes da montagem das telas principais, fechando a Issue #7.
3. **PR UML 04 — `docs(uml): adiciona casos de uso do operador em PlantUML (#12)`**
   * *Arquivos:* `docs/uml/04_uml_joao_pedro_casos_uso.md` (Branch `feat/interface-javafx`).
   * *Relevância:* Documento de arquitetura que guiou quais ações e restrições de acesso precisariam ser refletidas nos botões e formulários da tela do Operador.

### O que não deu para cumprir e Principais Dificuldades
* **O que ficou pendente (Issue #14):** Os refinamentos avançados de filtros temporais e visualização por *badges* foram formalmente alocados para a Etapa 2 (Issue #14). Embora a estrutura base de métodos como `filtrarMovimentacoesPorPeriodo` (considerando janelas de 7, 30 e 90 dias a partir da data atual, sem permitir datas futuras, além da opção "Todos"), `filtrarProdutos` (separando itens em falta de itens em alerta) e `colunaStatus` já tenha sido esboçada e integrada na versão final do código, o fechamento oficial e os testes exaustivos de borda ficaram planejados para a próxima entrega.
* **Principais Dificuldades:** 
  1. *Sintaxe CSS Inline no JavaFX:* Diferente do CSS tradicional da web que estamos mais acostumados a ver, o JavaFX utiliza propriedades prefixadas com `-fx-` (como `-fx-background-color`, `-fx-border-radius`) e possui regras específicas para estilizar células internas de `TableView` e fatias de `PieChart`.
  2. *Sincronização de Estado na Tela:* Garantir que, após registrar uma entrada/saída de estoque ou cadastrar um produto, tanto a `TableView` quanto os cartões de resumo e o `PieChart` do Painel fossem atualizados imediatamente sem precisar reiniciar a aplicação.
  3. *Fluxo de Git em Equipe:* Como somos iniciantes trabalhando em um repositório compartilhado, manter a branch `feat/interface-javafx` sempre atualizada com os merges da `main` (usando `git pull` e `git merge main` antes de cada novo commit) exigiu bastante atenção para evitar conflitos.

---

## 3. Contribuição Além do Atribuído

Mesmo com foco principal no pacote `view`, colaborei ativamente com os demais integrantes do Grupo 1 para garantir que o sistema compilasse e funcionasse de ponta a ponta:

* **Validação e Feedback na Integração com o Controller e Repositories:** Ao conectar as telas do `AlphafieldApp` aos métodos criados pelo Pedro (`EstoqueController` e `MovimentacaoRepositorio`) e pelo João Guilherme (`ProdutoRepositorio` e `FornecedorRepositorio`), realizei testes reais de fluxo de dados. Identifiquei casos em que campos vazios ou valores negativos digitados nos formulários da interface precisavam disparar a exceção `DadosInvalidosException` (criada pelo Marcelo) no backend, garantindo que a UI capturasse a exceção via blocos `try-catch` e exibisse um `Alert` claro ao usuário em vez de lançar um *stack trace* no console.
* **Auxílio na Padronização de Nomes e Retornos de Métodos:** Colaborei na revisão das assinaturas de getters e listagens nas classes `Produto`, `Categoria` e `Movimentacao` para que o `PropertyValueFactory` e as expressões lambda das colunas do JavaFX conseguissem ler os atributos sem erros de reflexão ou tipos incompatíveis.
* **Apoio na Execução (BlueJ + JavaFX):** Ajudei colegas da equipe a configurar a abertura do projeto no BlueJ, verificando a estrutura da pasta `+libs/` (contendo os `.jar` do SQLite e ORMLite) e a execução da classe `view.AlphafieldApp` para que todos conseguissem visualizar e testar o sistema completo em suas máquinas antes do fechamento da Etapa 1.

---

## 4. Considerações Gerais

### O que aprendi
Como estudante do segundo período de Engenharia de Computação, este projeto foi fundamental para consolidar na prática os pilares da **Programação Orientada a Objetos** vistos em sala:
* **Encapsulamento e Separação de Responsabilidades (Arquitetura MVC):** Ficou muito claro por que a camada `view` não deve conter regras de negócio ou queries SQL diretas. O `AlphafieldApp` apenas captura eventos da interface e delega o processamento ao `EstoqueController`, que por sua vez aciona os repositórios com ORMLite.
* **Herança e Polimorfismo na Prática:** Entendi como a hierarquia entre `Usuario`, `Gerente` e `Operador` reflete diretamente no comportamento dinâmico da interface gráfica, onde o sistema adapta as permissões de tela em tempo de execução conforme o objeto instanciado na sessão.
* **Tratamento de Exceções:** Aprendi a importância de criar exceções específicas do domínio (`EstoqueInsuficienteException`, `OperacaoNaoPermitidaException`, `DadosInvalidosException`) para comunicar falhas de regra de negócio do backend para o frontend de forma limpa.
* **Fluxo Colaborativo com Git e GitHub:** Aprendi a importância de trabalhar com *feature branches* isoladas (`feat/interface-javafx`), commits atômicos e semânticos (`docs`, `style`, `feat`), sincronização frequente com a `main` e revisão de código via *Pull Requests* vinculados a *Issues*.
* **Estilização em JavaFX:** Durante o desenvolvimento da camada de apresentação, realizei um estudo direcionado sobre as particularidades do **CSS inline no JavaFX** (`-fx-background-color`, `-fx-border-radius`, `-fx-text-fill`, espaçamentos e estados visuais) com o objetivo de aplicá-lo diretamente no código do projeto sem depender de folhas de estilo externas, garantindo compatibilidade imediata com a compilação e execução no **BlueJ**. Esse aprofundamento permitiu centralizar a identidade visual da aplicação na classe `EstiloVisual`, estruturando constantes reutilizáveis para cartões, barra lateral, botões e *badges* de status, o que manteve a consistência estética entre todas as telas do `AlphafieldApp` e facilitou a manutenção dos componentes gráficos ao longo da Etapa 1.

### Trabalhos Futuros Pendentes (Etapa 2)
Para a próxima fase do projeto Alphafield, permanecem no radar:
* Concluir a validação e o fechamento oficial da **Issue #14**, refinando os filtros de período (`7d`, `30d`, `90d` e `Todos`), a separação visual entre produtos em falta (estoque zerado) e em alerta (abaixo do mínimo), e o acabamento dos *badges* coloridos na coluna de status.
* Avançar nas demandas da **Issue #15** (planejada para a Etapa 2), aprimorando a experiência do usuário (UX), relatórios de movimentação e eventuais ajustes solicitados pelo professor após a avaliação da Etapa 1.

### Conclusão
O desenvolvimento do frontend do projeto Alphafield representou um desafio técnico muito enriquecedor. Consegui transformar os diagramas UML e as regras de negócio implementadas pela equipe em uma aplicação desktop funcional, organizada e visualmente coerente em JavaFX, cumprindo todas as metas estabelecidas para o meu cargo na Etapa 1 e criando uma boa base para as melhoras previstas na Etapa 2.