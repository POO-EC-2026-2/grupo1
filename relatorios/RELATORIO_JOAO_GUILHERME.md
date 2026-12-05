# Relatório individual: módulo de produtos e fornecedores

**Autor:** João Guilherme Passos Rocha de Andrade (@52joaog22)
**Disciplina:** Programação Orientada a Objetos, Engenharia de Computação (UFG)
**Projeto:** Alphafield, sistema de controle de estoque para mercearias (Grupo 1)
**Repositório:** https://github.com/POO-EC-2026-2/grupo1
**Referência técnica:** README da Versão 10
**Etapa:** 1

## 1. Atribuição de cargo e tarefas

No grupo fiquei com o cargo de Backend, responsável pelo módulo de produtos, pelo módulo de fornecedores, pelos repositórios correspondentes e pelas buscas e filtros sobre `ArrayList`. As issues são a #4, a #5 e a #6, na branch planejada `feat/produtos-fornecedores`.

Meu trabalho teve três partes: a modelagem UML do módulo, as entidades `Fornecedor` e `Produto` mapeadas no ORMLite e os repositórios `FornecedorRepositorio` e `ProdutoRepositorio`. Segundo o README, a classe `Database`, a `Movimentacao`, o `MovimentacaoRepositorio` e o `EstoqueController` são do Pedro, e `Categoria` é do Ian. Do `Database` dependo de `getConnection()` e `emTransacao(...)`.

### 1.1 Fluxo de Git e GitHub

Cada tarefa fica em uma branch com prefixo `feat/`, `fix/` ou `refactoring/`, e entra na `main` por Pull Request revisado pelo Líder, o Pedro. No Kanban, uma issue só vai para Done depois do merge.

[PREENCHER: como foi seu uso do Git, com quantos PRs abriu, conflitos e como foram resolvidos, e comentários recebidos na revisão.]

## 2. Contribuição de acordo com a atribuição

O README da V10 descreve partes do sistema que não estão nos arquivos que commitei. Quando isso acontece, indico no texto. Os commits foram feitos nesta ordem: UML, `Fornecedor.java`, `Produto.java`, `FornecedorRepositorio.java` e `ProdutoRepositorio.java`.

### 2.1 Modelagem UML

O diagrama de classes é um recorte, sem os métodos auxiliares. No caso de uso, cadastrar e editar incluem a validação. O código que commitei cobre só parte dela: o preço em `Produto.interpretarPreco`, a data em `estaVencido()` e a existência de categoria e fornecedor em `ProdutoRepositorio.salvar`. O README descreve a validação completa no cadastro, em uma camada que não enviei. O diagrama também não mostra o bloqueio de exclusão de produto com movimentações, que existe em `ProdutoRepositorio.excluir`.

### 2.2 Fornecedor

`Fornecedor` tem `cnpj` obrigatório e único no banco, sem conferência de dígitos. O construtor sem argumentos é exigido pelo ORMLite, que cria os objetos por reflexão. O `toString()` devolve o nome da empresa, o que facilita a exibição em listas da interface.

### 2.3 Produto

Os relacionamentos `categoria` e `fornecedor` usam `foreign` com `foreignAutoRefresh`. A anotação não cria restrição de chave estrangeira no banco. A garantia vem da verificação feita pelos repositórios, como o README também afirma.

A validade é guardada como texto `dd/MM/uuuu` e convertida só em `estaVencido()`, com `ResolverStyle.STRICT`. Esse é o ponto frágil: uma data ilegível faz `estaVencido()` devolver `false` sem aviso.

O preço é um `double`. `interpretarPreco` aceita vírgula ou ponto, mas o ponto é sempre decimal, então `1.000` vira 1,00. Os totais usam `BigDecimal.valueOf(preco)`, que preserva o valor como foi digitado, enquanto o construtor com `double` exporia o valor binário.

O status segue esta ordem: Vencido, Em Falta (quantidade menor ou igual ao mínimo), Quase em Falta (até mínimo + max(1, mínimo/5)) e Em Estoque.

### 2.4 FornecedorRepositorio

`salvar` decide entre inserir e atualizar pelo `id`. Se o `update` não atingir exatamente uma linha, o registro foi removido por outra operação. `excluir` verifica o uso por produtos e remove dentro da mesma transação. A busca por empresa filtra em memória, seguindo a abordagem híbrida do README. Há uma inconsistência: `toLowerCase()` sem `Locale`, enquanto `ProdutoRepositorio` usa `Locale.ROOT`.

### 2.5 ProdutoRepositorio

`salvar` confere categoria e fornecedor dentro de `Database.emTransacao` antes de gravar. `excluir` bloqueia a remoção se `MovimentacaoRepositorio.listarPorProduto` encontrar movimentações.

Nas buscas, `buscarPorCodigo` percorre a lista inteira, mesmo com código único. `buscarPorNome` também compara o código, o que o nome não deixa claro. `listarEmFalta` usa a regra de quantidade diretamente, sem passar por `getStatusEstoque()`, então um produto vencido e em falta aparece nas duas listas.

Há versões `double` e `BigDecimal` para o valor do estoque, e `int` e `long` para as unidades. O estouro de contagem é lançado como `SQLException`, o que não é o ideal. O README prevê exceções próprias do projeto, como `DadosInvalidosException` e `OperacaoNaoPermitidaException`.

### 2.6 Camadas

Meu código fica na camada de persistência e integridade. O controlador aplica as regras de negócio e a tela mostra o resultado. Os controladores de produto não estão nos arquivos enviados, então descrevo o papel deles pelo README. Como a regra de integridade fica no repositório, ela vale independentemente de quem chama o método.

### 2.7 Principais entregas

Estas são as três entregas mais relevantes, na numeração e nas datas do cronograma da Seção 3.1 do README.

1. Commit 05, `feat(model): implementa Produto e Fornecedor`, previsto para 22/11: mapeamento ORMLite, regras de validade e preço e status de estoque.
2. Commit 08, `feat(repository): implementa FornecedorRepositorio`, previsto para 25/11: persistência e proteção contra exclusão em uso.
3. Commit 09, `feat(repository): implementa ProdutoRepositorio e filtros ArrayList`, previsto para 26/11: verificação de vínculos, buscas e somatórios.

### 2.8 Dificuldades

A principal foi decidir onde cada regra deve morar: no modelo, no repositório ou no controlador. Também escolhi entre consultar com o `Dao` e filtrar com `ArrayList`, o que simplifica as buscas, mas carrega a tabela inteira. E o dinheiro segue `double` no modelo, solução que considero provisória.

## 3. Contribuição além do atribuído

Ajudei nos arquivos `Movimentacao.java` e `MovimentacaoRepositorio.java`, que são do Pedro, em duas frentes: resolução de bugs e vínculo com o módulo de produtos.

[PREENCHER: bugs resolvidos, como foram identificados e em qual commit ou PR foram corrigidos.]

O vínculo aparece em três pontos. `ProdutoRepositorio.excluir` usa `listarPorProduto` dentro da transação para bloquear a exclusão. `MovimentacaoRepositorio.salvar` confere o produto com `ProdutoRepositorio.buscarPorId` antes de gravar. E `Movimentacao.produto`, como `Produto.categoria`, é `foreign` com `foreignAutoRefresh`. A comparação de ids em `listarPorProduto` depende de o `id` ser gerado pelo ORMLite.

## 4. Considerações gerais

### 4.1 O que aprendi

Com o ORMLite, aprendi que as anotações têm efeitos diferentes e que `foreign` não garante integridade sozinho. Também aprendi que `double` serve para guardar o preço, mas `BigDecimal` é o tipo certo para somar valores. E modelar o UML me obrigou a conferir onde a validação realmente estava.

### 4.2 Trabalhos pendentes

- Tratar a validade ilegível em `estaVencido()` e confirmar onde fica a validação completa do cadastro na V10.
- Substituir o `double` do preço por centavos em `long` ou por um persister para `BigDecimal`, e definir o tratamento do separador de milhar.
- Trocar as buscas que carregam a tabela inteira por consultas no SQLite, começando por `buscarPorCodigo`.
- Receber a data atual como parâmetro em `estaVencido()`, para testar sem depender do relógio.
- Padronizar `Locale.ROOT`, separar ou renomear `buscarPorNome`, validar o formato do CNPJ e usar as exceções previstas no README.
- Conferir se a bancada `revisao/qa` cobre `getStatusEstoque()` e `interpretarPreco()`. Se não cobrir, criar testes automatizados, ligados à issue #15.
- Atualizar o caso de uso com o bloqueio de exclusão e com a validação real da V10.

### 4.3 Conclusão

O módulo cumpre o planejado para a Etapa 1. As entidades estão mapeadas, os repositórios persistem e consultam, e as regras de integridade principais estão implementadas. O cadastro completo da V10 vai além do que commitei, e o que commitei é a base dessa camada. Os pontos abertos são de qualidade, sobretudo validade, precisão monetária e consultas no banco.
