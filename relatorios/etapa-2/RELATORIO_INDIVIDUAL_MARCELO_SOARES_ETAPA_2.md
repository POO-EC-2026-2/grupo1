# Alphafield — Relatório individual da Etapa 2

**Marcelo Soares Martins** (202604057)  
Programação Orientada a Objetos, Prof. Marcelo Akira Inuzuka  
Grupo 1, QA e testes. GitHub: `msoaresmartins`

## 1. Minha função no grupo

Na segunda etapa do Alphafield, dei continuidade ao trabalho de garantia de qualidade do sistema, concentrando minha contribuição na ampliação dos testes automatizados e na validação das operações de estoque. Na primeira etapa, fiquei responsável pelas classes de usuário, pelas exceções personalizadas, pelos diagramas do UML 05 e pela implementação inicial do programa de testes no console, que serviram de base para a continuação do meu trabalho. Essas contribuições estão detalhadas no [Relatório individual da Etapa 1](../etapa-1/RELATORIO_INDIVIDUAL_MARCELO_SOARES.md).

## 2. Minhas entregas

Para concluir o trabalho relacionado à issue #15, ampliei de cinco para nove verificações o roteiro automatizado de `TesteSistema.java`, mantendo os testes desenvolvidos na primeira etapa e acrescentando os casos de estorno pelo gerente. Após as cinco verificações anteriores, o roteiro inicia uma sessão com perfil de gerente e estorna a entrada de duas unidades, conferindo se o estoque passa de sete para cinco unidades e se apenas a movimentação de saída permanece no histórico. Em seguida, utilizo o método `esperar` para verificar se uma nova tentativa de estornar a mesma entrada lança `OperacaoNaoPermitidaException`, consultando novamente o banco após a recusa para confirmar que o saldo e o histórico permanecem inalterados. Por último, o gerente estorna a saída de três unidades, e o roteiro verifica se o estoque retorna às oito unidades iniciais e se o histórico fica vazio.

As alterações foram realizadas no método `executarRoteiroQA()` e enviadas pela branch `etapa2-testes`, com 16 linhas adicionadas e uma removida em `TesteSistema.java`. O pull request foi integrado à `main` no dia 6 de dezembro, encerrando a issue #15 e complementando os testes desenvolvidos na primeira etapa. [Commit 33cdeb9](https://github.com/POO-EC-2026-2/grupo1/commit/33cdeb905355ed96124f63dfe9cbcddddb6d4352) · [PR #38](https://github.com/POO-EC-2026-2/grupo1/pull/38) · [Issue #15](https://github.com/POO-EC-2026-2/grupo1/issues/15)

## 3. Dificuldades técnicas e soluções

Um dos principais cuidados que tive nesta etapa foi garantir que os testes não verificassem apenas se o estorno foi aceito ou recusado, mas também se os dados ficaram no estado esperado após cada operação. Para isso, passei a guardar a referência da movimentação de saída, permitindo comparar os identificadores das movimentações e confirmar que o registro restante no histórico após o estorno da entrada era realmente o da saída, em vez de verificar apenas a quantidade de registros. Reaproveitei os métodos `verificar` e `esperar`, desenvolvidos na primeira etapa, para acrescentar os novos casos sem repetir a lógica de validação, mantendo também o uso do banco SQLite temporário para que os testes pudessem ser executados várias vezes sem interferir nos dados de uso normal do sistema.

## 4. Validação e aprendizado

Compilei o projeto no meu computador utilizando Java 21 e executei o roteiro automatizado pelo PowerShell com o comando `java -cp "out;+libs/*" TesteSistema --basico`, obtendo os nove resultados `[PASSOU]`, incluindo as cinco verificações anteriores e as quatro acrescentadas nesta etapa. Também utilizei o menu interativo do `TesteSistema` e a interface gráfica do Alphafield para realizar verificações manuais de operações de estoque, restrições de cadastro e permissões dos usuários. O principal aprendizado desta etapa foi compreender melhor a importância de verificar o estado dos dados após cada operação, pois não basta que o sistema lance a exceção esperada diante de uma solicitação inválida se, durante esse processo, o saldo ou o histórico forem alterados indevidamente.

Para a apresentação final, revisei o funcionamento das minhas contribuições e a integração delas com as demais partes do projeto, retomando os conceitos de herança, polimorfismo, sobrescrita de métodos e tratamento de exceções. Preparei e gravei minha apresentação individual, demonstrando as classes que desenvolvi, os diagramas UML e a execução do roteiro automatizado com as nove verificações. Usei o Codex como apoio na revisão do código e o ChatGPT na revisão deste relatório e na preparação da apresentação.
