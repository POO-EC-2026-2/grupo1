# Relatório Individual — Pedro Henrique Machado Benício

**GitHub:** `@phmbenicio`

**Cargo:** Líder do Grupo (Maintainer)

**Etapa:** 1

**Repositório:** <https://github.com/POO-EC-2026-2/grupo1>

## Responsabilidades previstas

| Issue | Descrição |
| ----- | ----- |
| #1 | Configuração inicial do repositório, bibliotecas SQLite/ORMLite/SLF4J e classe `Database`. |
| #2 | Modelagem e implementação da entidade `Movimentacao` e da classe `MovimentacaoRepositorio`. |
| #3 | Implementação do `EstoqueController` com as regras de negócio, sessão, permissões e movimentações. |
| #12 | Diagramas em PlantUML (sequência de saída de estoque e casos de uso) e revisão da documentação do grupo. |

## Liderança da equipe e organização no GitHub

Como líder do grupo, minha primeira tarefa foi estruturar o repositório `POO-EC-2026-2/grupo1` e organizar o fluxo de trabalho para mim e para os outros quatro integrantes (Ian Nascimento, Marcelo Soares, João Guilherme e João Pedro). Para evitar sobrescrita de código e commits perdidos na `main`, eu estudei na prática como funcionam branches, Pull Requests e resolução de conflitos no Git, e montei um guia passo a passo para o time seguir.

Nesse guia, defini como fluxo padrão o trabalho em branches individuais (`feat/movimentacoes-controller`, `feat/categorias-uml`, `feat/excecoes-usuarios`, `feat/produtos-fornecedores` e `feat/interface-javafx`, além da `feat/model` usada no início para a entidade `Categoria`) integradas via Pull Requests, deixando a `main` reservada para ajustes pontuais quando necessário. Também orientei o pessoal a configurar corretamente o nome e o e-mail verificado da conta do GitHub no Git local, manter a `main` sempre atualizada antes de subir novas alterações, trazer as atualizações da `main` para a própria branch e revisar os arquivos modificados antes de fazer commit.

Na prática, fui eu quem revisou os arquivos alterados e aprovou os merges dos Pull Requests no GitHub (PRs `#16` a `#21` e `#23` a `#31`, além do merge da entrega final da interface JavaFX e da integração dos relatórios individuais da Etapa 1). Essa revisão serviu para acompanhar o que já estava pronto e evitar fechar Issues antes da hora. Um exemplo disso aconteceu no PR `#25`: ele foi aceito como entrega parcial porque trazia apenas os diagramas UML do módulo de produtos, enquanto as classes `Produto.java` e `Fornecedor.java` ainda precisavam ser submetidas em um envio separado antes de encerrar a demanda. Também acompanhei a correção dos perfis de usuário no PR `#24` (commit `4f75e82`) e coordenei a integração em sequência dos repositórios nos PRs `#27`, `#28` e `#29`. Como os cinco repositórios têm dependências circulares entre si (`CategoriaRepositorio` e `FornecedorRepositorio` chamam `ProdutoRepositorio`, que por sua vez também depende deles para validar cadastros, e `UsuarioRepositorio` e `MovimentacaoRepositorio` se referenciam mutuamente), organizei o time para adiantar os arquivos nas branches individuais e integrar o conjunto de forma coordenada, seguido pelos testes no PR `#30` e pela interface JavaFX no PR `#31` e na sua entrega final.

Além das minhas issues originais, acabei assumindo entregas extras para manter o projeto andando: produzi o guia prático de Git e GitHub para alinhar o fluxo da equipe, fiz correções diretas na documentação e nos caminhos das imagens PlantUML no `README.md` (commits `f6bb1dc`, `ff29aa6` e `34053aa`) e ajudei os colegas a resolverem problemas de sincronização de branches, conflitos de merge e inconsistências de entrega antes do fechamento das issues.

## Persistência com SQLite e ORMLite

Para não depender de scripts `.sql` manuais nem misturar SQL puro espalhado pelo sistema, configuramos a persistência usando SQLite com a biblioteca ORMLite. No meu primeiro commit de estruturação do projeto (`d6c1e8f`, complementado pelo envio das bibliotecas em `77d46bd`), adicionei na pasta `+libs/` os cinco JARs necessários: `ormlite-core-6.1.jar`, `ormlite-jdbc-6.1.jar`, `sqlite-jdbc-3.46.0.0.jar`, `slf4j-api-2.0.16.jar` e `slf4j-nop-2.0.16.jar`.

### Conexão e controle de transações (`Database.java`)

A classe `Database`, no pacote `repository`, centraliza a conexão com o arquivo `alphafield.db` usando `JdbcPooledConnectionSource`. No método `getConnection()`, eu adicionei o parâmetro `foreign_keys=on` na URL JDBC do SQLite e chamei `criarTabelas(nova)` logo na abertura da conexão. Caso ocorra algum erro ao criar as tabelas, o bloco `catch` fecha a conexão com `nova.closeQuietly()` para não deixar o recurso preso.

A criação das tabelas usa `TableUtils.createTableIfNotExists` do ORMLite para as cinco entidades (`Categoria`, `Fornecedor`, `Usuario`, `Produto` e `Movimentacao`). Um ponto que precisei ajustar no commit `d7984d9` foi fazer o `criarTabelas()` rodar dentro do método `emTransacao()`. Esse método foi escrito para resolver um problema comum quando tanto o controller quanto os repositórios precisam de transação:

```java
public static <T> T emTransacao(ConnectionSource conexao, Callable<T> acao) throws SQLException {
    if (conexao.getSpecialConnection(null) == null) {
        return TransactionManager.callInTransaction(conexao, acao);
    }
    try {
        return acao.call();
    } catch (SQLException e) {
        throw e;
    } catch (Exception e) {
        throw new SQLException("Falha na operacao.", e);
    }
}
```

Se ainda não existe uma conexão especial ativa, `emTransacao` abre a transação via `TransactionManager.callInTransaction`; se o `EstoqueController` já iniciou uma transação antes, o repositório simplesmente executa `acao.call()` participando da mesma transação. Também implementei os métodos `configurarBanco()`, `usarBancoTeste()` e `limparBancoAtual()`. O `usarBancoTeste()` cria um diretório temporário (`alphafield-qa-`) com um arquivo `teste.db` descartável, e o `limparBancoAtual()` só aceita apagar as tabelas (na ordem inversa das chaves estrangeiras: `Movimentacao`, `Produto`, `Usuario`, `Categoria` e `Fornecedor`) se o banco atual for exatamente esse banco de teste, evitando apagar dados reais por acidente.

### Mapeamento da entidade e repositório (`Movimentacao.java` e `MovimentacaoRepositorio.java`)

Na classe `Movimentacao`, usei `@DatabaseTable(tableName = "movimentacoes")` e mapeei os atributos com `@DatabaseField`. O `id` usa `generatedId = true`, enquanto `produto` e `usuarioResponsavel` usam `foreign = true`, `foreignAutoRefresh = true` e `canBeNull = false`. O `foreignAutoRefresh = true` faz o ORMLite preencher os dados do produto e do usuário automaticamente quando a movimentação é lida do banco, em vez de trazer só o ID. A classe também mantém um construtor vazio `public Movimentacao()`, que o ORMLite exige para instanciar os objetos ao consultar o SQLite. No commit `d7984d9`, removi o `columnDefinition` com SQL literal das anotações de `produto` e `usuarioResponsavel`, deixando a integridade dos vínculos garantida pelas transações dos repositórios.

No `MovimentacaoRepositorio`, criei o DAO com `DaoManager.createDao(Database.getConnection(), Movimentacao.class)`. No método `salvar(Movimentacao movimentacao)`, tudo roda dentro de `Database.emTransacao`: antes de gravar, o repositório verifica se o `Produto` e o `Usuario` realmente existem no banco chamando `ProdutoRepositorio` e `UsuarioRepositorio`. Se o `id` for `0`, chama `movimentacaoDao.create(movimentacao)`; caso contrário, chama `movimentacaoDao.update(movimentacao)` e confere se o retorno foi `1`. O repositório ainda traz `possuiUsuario(int id)` usando `queryBuilder().where().eq("usuarioResponsavel_id", id).countOf() > 0` para impedir a exclusão de usuários com histórico, `excluir()`, `buscarPorId()`, `listar()` e `listarPorProduto(Produto produto)` retornando `ArrayList<Movimentacao>`.

## Lógica de negócio e camada Controller (`EstoqueController.java`)

A classe `EstoqueController` faz a ponte entre a interface (tanto o `TesteSistema` no console quanto o `AlphafieldApp` em JavaFX) e os cinco repositórios do sistema. Assim, a tela não fala direto com o banco nem aplica regras de validação por conta própria; ela só chama os métodos do controller e trata os retornos ou exceções.

O controle de sessão e permissões fica concentrado nos atributos `usuarioLogado` e `idSessao`. No `iniciarSessao()`, o método `autenticarOuCadastrar()` roda em transação: se o login já existir, valida a senha; se não existir, verifica se a tabela de usuários está vazia (`usuarioRepositorio.listar().isEmpty()`). A primeira conta cadastrada no sistema precisa ser do perfil `GERENTE`, e depois disso ninguém pode se autocadastrar como gerente sem que outro gerente já logado faça isso. Antes de operações sensíveis, métodos internos como `conferirSessao()`, `exigirUsuarioLogado()`, `exigirGerente()` e `exigirEstorno()` releem o usuário no banco pelo `idSessao` e checam `podeGerenciarUsuarios()` ou `podeEstornarMovimentacao()`. O controller também barra a exclusão da própria conta logada, impede rebaixar o último gerente (`usuarioRepositorio.contarGerentes() <= 1`) e limpa a senha com `setSenha(null)` ao devolver listas em `listarUsuarios()` e `listarMovimentacoes()`.

Nas movimentações de estoque, `registrarEntrada()` e `registrarSaida()` chamam `movimentar()`, que executa `gravarMovimento()` dentro de `Database.emTransacao`. Dentro dessa mesma transação, o método busca o produto atualizado no banco, calcula o novo saldo em `calcularSaldo()` (usando `long` para evitar overflow de `int`, lançando `EstoqueInsuficienteException` se ficar negativo e validando `Double.isFinite` no valor total), salva o novo saldo no `ProdutoRepositorio` e grava o registro no `MovimentacaoRepositorio` com a data formatada em `dd/MM/uuuu` (`ResolverStyle.STRICT`). Se qualquer etapa falhar, o SQLite faz rollback de tudo. O objeto `produto` em memória usado pela `TableView` só recebe o `setQuantidade()` depois que a transação confirma o commit.

A mesma lógica de atomicidade vale para `estornarMovimentacao()`: somente um gerente pode chamar, a movimentação é recarregada do banco, o sinal da variação é invertido (`ENTRADA` subtrai e `SAIDA` devolve ao estoque), o saldo do produto é recalculado e salvo, e só então o registro é excluído do histórico. Como o `TransactionManager` do ORMLite encapsula exceções verificadas dentro de `SQLException`, os blocos `catch` do controller verificam `e.getCause()` para relançar `DadosInvalidosException`, `EstoqueInsuficienteException` ou `OperacaoNaoPermitidaException` de forma limpa para quem chamou o método.

Por fim, o controller também protege os cadastros contra inconsistências: `editarProdutoPersistido()` verifica se o saldo mudou desde a consulta e impede códigos duplicados; `excluirCategoria()`, `excluirFornecedor()` e `excluirProduto()` checam vínculos antes de deletar; e os métodos de consulta (`buscarProdutos()`, `listarProdutosEmFalta()`, `listarProdutosVencidos()`, `getValorTotalEstoqueDecimal()` e `getUnidadesEstoqueLong()`) repassam os filtros e somatórios para o `ProdutoRepositorio`.

## Evidências de entregas e validação

| Arquivo ou decisão | O que fiz e qual problema resolvi | Commit ou PR efetivo | Validação executada |
| ----- | ----- | ----- | ----- |
| `README.md`, `.gitignore` e `+libs/*.jar` | Criei a estrutura inicial do projeto e adicionei os cinco JARs (ORMLite, SQLite JDBC e SLF4J) para padronizar o ambiente da equipe. | Commits `d6c1e8f` e `77d46bd` (Issue `#1`) | Conferência dos cinco JARs e do histórico na branch `main`. |
| `docs/uml/02_uml_pedro_sequencia.md` e PNGs em `docs/uml/imagens/` | Modelei o diagrama de sequência de saída de estoque e os casos de uso em PlantUML e atualizei o `README.md`. | PR `#17`, commits `15ea322` e `f6bb1dc` (Issue `#12`) | Revisão dos arquivos Markdown e conferência da renderização das imagens na `main`. |
| `model/Movimentacao.java` e `repository/Database.java` | Implementei o mapeamento ORM de `Movimentacao`, a conexão SQLite com `foreign_keys=on`, `emTransacao()` e o banco descartável de testes. Depois removi SQL literal das anotações e coloquei `criarTabelas()` em transação. | PR `#26` (commit `6a25883`) e ajuste direto na `main` em `d7984d9` (Issues `#1` e `#2`) | Revisão dos fontes na `main` e validação da criação das tabelas após a integração dos modelos. |
| `repository/MovimentacaoRepositorio.java` e `controller/EstoqueController.java` | Implementei o DAO de movimentações com checagem transacional de vínculos e o controller completo com sessão, permissões, entrada, saída, estorno e validações. | PR `#29`, commit `80225bd` / merge `e7c8b48` (Issues `#2` e `#3`, integrado em sequência com os PRs `#27` e `#28`) | Compilação completa dos fontes Java com JDK 21 e JavaFX, execução do `TesteSistema` e testes das operações de banco e regras de negócio na base descartável. |
| Coordenação de equipe, guia prático e revisão de PRs | Orientei os 4 colegas no uso de Git/GitHub, revisei e aprovei os PRs `#16` a `#21` e `#23` a `#31`, acompanhei a entrega parcial do PR `#25`, coordenei a integração das dependências circulares dos repositórios e conduzi os merges finais da interface JavaFX e dos relatórios individuais da Etapa 1. | PRs `#16`–`#21`, `#23`–`#31` e merges finais da Etapa 1 na `main` | Conferência de branches, revisão dos arquivos alterados e compilação conjunta antes de cada integração. |

### Commits e documentos mais relevantes

Entre tudo que submeti nesta etapa, os três commits mais importantes foram:

1. **`80225bd` (PR `#29`, merge `e7c8b48`) — `MovimentacaoRepositorio` e `EstoqueController`:** concentrou toda a lógica de negócio do sistema, o controle de sessão e permissões, as movimentações atômicas de entrada/saída e o estorno.
2. **`6a25883` (PR `#26`, merge `bdc66f8`) + ajuste `d7984d9` — `Movimentacao` e `Database`:** definiu a base da persistência com SQLite e ORMLite, o controle de transações compartilhadas (`emTransacao()`) e o banco descartável para testes.
3. **`d6c1e8f` — Estrutura inicial e dependências:** preparou o repositório com as bibliotecas SQLite, ORMLite e SLF4J, garantindo o mesmo ambiente de compilação para os cinco integrantes.

Nos documentos, os mais relevantes foram o `README.md` (onde organizei a documentação geral e a renderização dos diagramas), os diagramas em `docs/uml/02_uml_pedro_sequencia.md` (commit `15ea322`, PR `#17`) e o guia prático de Git/GitHub preparado para orientar o grupo.

### Principais dificuldades e o que não deu para cumprir

As maiores dificuldades técnicas apareceram na integração entre as camadas. No banco de dados, tive que lidar com transações aninhadas entre o controller e os repositórios (resolvido com o método `emTransacao()` em `Database`) e com o fato de o `TransactionManager` do ORMLite encapsular nossas exceções personalizadas dentro de `SQLException`, exigindo desempacotar `e.getCause()` nos blocos `catch`. Outro gargalo foi o gerenciamento das dependências circulares entre os cinco repositórios na hora dos merges, o que exigiu coordenar a ordem dos PRs `#27`, `#28` e `#29` para não quebrar a compilação da `main`.

Em relação às tarefas previstas para mim na Etapa 1 (Issues `#1`, `#2`, `#3` e `#12`), consegui cumprir todas as entregas planejadas. O que não deu tempo de estruturar nesta primeira etapa foi uma bateria separada de testes unitários automatizados (por exemplo, com JUnit) para cobrir cada regra do `EstoqueController` isoladamente; por enquanto, a validação ficou concentrada na classe `TesteSistema` e nos testes manuais com banco descartável.

## Considerações gerais

### O que aprendi

Fazer esse projeto ajudou bastante a juntar tudo o que a gente vê separado nas aulas de POO. Antes eu entendia a teoria de classes, herança e encapsulamento, mas só na prática deu para ver por que faz sentido separar o código em `model`, `repository`, `controller` e `view`, sem isso o projeto vira uma bagunça muito rápido. Também aprendi bastante mexendo com SQLite e ORMLite, principalmente sobre usar transações para não correr o risco de alterar o estoque pela metade se der algum erro no meio do caminho. Além da parte de código, lidar todo dia com branches, Pull Requests e revisão de merges me ensinou muito sobre como organizar um trabalho em grupo no GitHub sem um sobrescrever o que o outro fez.

### Trabalhos futuros pendentes

Depois de fechar essa Etapa 1 (com o merge final da interface JavaFX e dos relatórios do pessoal), ainda ficam algumas coisas para melhorar na continuação do projeto:

- Evoluir a suíte interativa `TesteSistema` via `Scanner` para QA (Issue `#15`) e estruturar testes separados para cada parte do `EstoqueController`, sem depender só de testes manuais.
- Refinar os filtros de período e os badges na interface JavaFX (Issue `#14`), terminando de integrar todas as consultas que já estão prontas no `EstoqueController`.

### Conclusão

No geral, achei que o resultado da Etapa 1 ficou bom. Tivemos alguns contratempos no caminho, principalmente para encaixar os repositórios sem quebrar a compilação e para acostumar todo mundo ao fluxo de Pull Requests, mas no fim o sistema ficou funcionando com banco de dados, regras de negócio no controller e diagramas batendo com o código. Agora já temos uma base bem encaminhada para continuar o projeto na próxima fase da disciplina.