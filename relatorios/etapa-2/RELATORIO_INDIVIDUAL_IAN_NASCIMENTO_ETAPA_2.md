# Relatório Individual — Etapa 2 — Projeto Alphafield (Grupo 1)

**Universidade Federal de Goiás (UFG) — Engenharia de Computação**
**Disciplina:** Programação Orientada a Objetos — Prof. Marcelo Akira Inuzuka
**Aluno:** Ian Nascimento Santos Costa e Souza — Matrícula 202600670
**GitHub:** `@ianz3` | **Cargo:** Arquiteto de Software | **Branch (Etapa 1):** `feat/categorias-uml`
**Repositório:** https://github.com/POO-EC-2026-2/grupo1

---

## 1. Atribuição de cargo e tarefas

Na Etapa 2, com o código das funcionalidades já integrado à `main`, o foco do grupo passou a ser os refinamentos finais e a apresentação em vídeo. Mantive o cargo de **Arquiteto**, agora com estas tarefas:

- **Revisão do código:** revisar o projeto completo, já com as alterações da Etapa 2, para conferir a coerência entre as camadas, o diagrama de classes e as partes de cada integrante.
- **Roteiro da apresentação:** preparar o roteiro do meu bloco do vídeo final.
- **Gravação:** gravar minha parte (00:00–05:00), que abre a apresentação do grupo.

---

## 2. Contribuição de acordo com a atribuição

Todas as tarefas atribuídas a mim nesta etapa foram concluídas.

- **Revisão do código:** percorri os pacotes `model`, `repository`, `controller`, `view` e `exception` na versão final da `main`, incluindo as entregas da Etapa 2 (PR `#38`, ampliação dos testes, e PR `#39`, filtros e alertas do painel). Conferi se o diagrama de classes continuava fiel às entidades e aos relacionamentos implementados e se `CategoriaRepositorio` e `UsuarioRepositorio` seguiam integrados ao `EstoqueController`. Em especial, verifiquei a proteção contra exclusões indevidas, o `contarGerentes` e o `criarUsuarioPolimorfico`.
- **Roteiro:** montei o roteiro do meu bloco em cinco partes, seguindo o guia do grupo:
  1. Introdução ao problema das mercearias e à migração do protótipo em C para Java.
  2. Arquitetura em camadas e UML.
  3. `Categoria` e `CategoriaRepositorio`.
  4. `UsuarioRepositorio` e a reconstrução polimórfica do usuário.
  5. Passagem para o João Guilherme.

  Em vez de um texto para decorar, organizei o roteiro por palavras-chave e trechos de código a mostrar em cada bloco.
- **Gravação:** preparei o ambiente (VS Code com as bibliotecas de `+libs` reconhecidas, código ampliado e arquivos abertos na ordem do roteiro), gravei no OBS e entreguei o arquivo `01_Ian.mp4` para a edição do vídeo final.

### Principais dificuldades

A primeira foi caber em cinco minutos: o conteúdo de arquitetura e de usuários é denso, e foi preciso cortar detalhes para manter a explicação clara. Também tomei cuidado com a autoria. A hierarquia `Gerente`/`Operador` é do Marcelo e o `Database.emTransacao` é do Pedro, então apresentei as duas apenas como pontos de integração com o meu código. Por fim, evitei afirmar comportamentos que não estão no código, como restrições físicas de chave estrangeira no SQLite, e me limitei ao que a revisão confirmou.

---

## 3. Contribuição além do atribuído

- Como o meu bloco abre o vídeo, alinhei a introdução e a passagem com o roteiro geral, para que a apresentação de arquitetura conectasse com as partes seguintes dos colegas.
- Durante a revisão, usei o diagrama de classes como referência para ajudar o grupo a localizar no código as classes e os métodos que cada um apresentaria.

---

## 4. Considerações gerais

**O que aprendi.** Revisar o sistema inteiro, e não só a minha parte, mostrou como a separação em camadas facilita entender o código dos outros: dá para seguir uma ação da interface até o banco sabendo exatamente onde procurar. Preparar a apresentação também exigiu explicar conceitos de POO, como encapsulamento, herança, polimorfismo e a divisão de responsabilidades, de forma objetiva e apoiada no código real. Isso consolidou o que eu tinha implementado na Etapa 1.

**Conclusão.** Na Etapa 2, minha contribuição foi garantir que a arquitetura documentada e o código final estivessem coerentes e apresentar essa base no vídeo, abrindo a apresentação do grupo antes do detalhamento de cada módulo.
