# Relatório Individual — Projeto Alphafield (Grupo 1)

**Universidade Federal de Goiás (UFG) — Engenharia de Computação**
**Disciplina:** Programação Orientada a Objetos — Prof. Marcelo Akira Inuzuka
**Aluno:** Ian Nascimento Santos Costa e Souza — Matrícula 202600670
**GitHub:** `@ianz3` | **Cargo:** Arquiteto de Software | **Branch:** `feat/categorias-uml`
**Repositório:** https://github.com/POO-EC-2026-2/grupo1

---

## 1. Atribuição de cargo e tarefas

O Alphafield é um sistema desktop de controle de estoque para pequenas mercearias, feito em Java com JavaFX, ORMLite/SQLite e `ArrayList`. Como **Arquiteto**, fiquei responsável por:

- **Modelagem:** o diagrama de classes do domínio em PlantUML, da atividade [LAB] AT-11-17 (Issue `#12`).
- **Entidade `Categoria`** (Issue `#13`).
- **Persistência de categorias e usuários:** `CategoriaRepositorio` e `UsuarioRepositorio` (Issue `#13`).

Na prática, o papel foi além dos diagramas: como categorias e usuários são usados por quase todo o sistema, meus repositórios viraram um ponto de contato entre as partes dos colegas.

---

## 2. Contribuição de acordo com a atribuição

Todas as tarefas atribuídas a mim foram concluídas e integradas à `main`.

- **Diagrama de classes:** modelei as sete entidades do sistema, com atributos, herança de usuários e multiplicidades. Ele serviu para o grupo combinar nomes e relacionamentos antes de escrever as classes.
- **`Categoria`:** atributos privados, mapeamento ORMLite (nome obrigatório e único) e `toString()` devolvendo o nome, para as categorias aparecerem direito nas caixas de seleção da interface.
- **`CategoriaRepositorio`:** salvar, buscar, listar e excluir, com busca por nome em `ArrayList`. Na exclusão, recusa remover categorias ainda usadas por produtos.
- **`UsuarioRepositorio`:** além do CRUD, busca por login, contagem de gerentes (para o sistema nunca ficar sem um) e bloqueio de exclusão de usuários com movimentações. O método `criarUsuarioPolimorfico` converte o `Usuario` salvo no banco em `Gerente` ou `Operador` conforme o perfil, e é isso que faz as permissões funcionarem de forma polimórfica no controlador.

### Os 3 commits mais relevantes

Meus commits podem ser encontrados no histórico da branch `feat/categorias-uml`: https://github.com/POO-EC-2026-2/grupo1/commits/feat/categorias-uml

| Commit | Data | O que entrega |
| :--- | :--- | :--- |
| `docs(uml): adiciona diagrama de classes do dominio em PlantUML (#12)` | 18/11/2026 | Diagrama de classes do domínio |
| `feat(model): implementa Categoria (#13)` | 21/11/2026 | Entidade `Categoria` com mapeamento ORMLite |
| `feat(repository): implementa CategoriaRepositorio e UsuarioRepositorio (#13)` | 24/11/2026 | Persistência de categorias e usuários |

### Principais dificuldades

A maior foi fazer a hierarquia `Gerente`/`Operador` conviver com o banco, que guarda só um `Usuario`: resolvi guardando o perfil como texto e recriando a subclasse certa na leitura. Também foi delicado evitar excluir categorias e usuários em uso, o que quebraria produtos e o histórico, e fazer os repositórios participarem da transação do controlador (com o `Database.emTransacao` do Pedro). Por fim, deu trabalho manter o UML coerente com o código conforme os colegas entregavam as classes.

---

## 3. Contribuição além do atribuído

Como Arquiteto, procurei ajudar o grupo na estrutura do projeto:

- Conferi se as classes dos colegas continuavam de acordo com o diagrama e avisei quando algo divergia.
- Ajudei colegas a decidir onde cada responsabilidade deveria ficar (controlador ou repositório) e a usar o PlantUML.
- Alinhei minhas classes com as partes dos colegas: produtos (João Guilherme), hierarquia de usuários (Marcelo), `Database` e `EstoqueController` (Pedro) e interface JavaFX (João Pedro).

---

## 4. Considerações gerais

**O que aprendi.** Desenhar o diagrama antes do código ajuda o grupo a conversar sobre responsabilidades, e o PlantUML é prático por ser texto versionável no Git. Vi na prática como herança e polimorfismo evitam condicionais espalhadas, mas que com banco relacional é preciso reconstruir o polimorfismo na leitura. Também pratiquei encapsulamento e ORMLite, entendi melhor a divisão em camadas (o controlador decide as regras e o repositório cuida da persistência e da integridade) e aprendi a trabalhar em equipe com Git, com uma branch por integrante e Pull Requests revisados pelo líder.

**Conclusão.** Minha parte foi dar a base de modelagem do domínio e entregar a persistência de `Categoria` e `Usuario`, das quais os demais módulos dependem. O projeto me ajudou a ver a POO funcionando num sistema completo, e não apenas em exemplos isolados.
