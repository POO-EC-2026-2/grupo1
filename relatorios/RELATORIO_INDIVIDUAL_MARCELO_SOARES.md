# Alphafield — Relatório individual da Etapa 1

**Marcelo Soares Martins** (202604057)  
Programação Orientada a Objetos, Prof. Marcelo Akira Inuzuka  
Grupo 1, QA e testes. GitHub: `msoaresmartins`

## 1. Minha função no grupo

No Alphafield, nosso sistema de estoque para mercearias, fiquei responsável pelas classes de usuário, pelas exceções, pelos diagramas do UML 05 e pelo programa de testes no console. Um caso em que trabalhei com essas partes juntas foi o estorno de uma entrada por um operador, porque o sistema precisa verificar o perfil de quem pediu o estorno, explicar a recusa e manter o estoque como estava. Abri cinco dos seis pull requests da branch `feat/excecoes-usuarios` que entraram na `main` nesta etapa, e o Pedro Henrique abriu o [PR #23](https://github.com/POO-EC-2026-2/grupo1/pull/23) para atualizar o README.

## 2. Minhas entregas

Comecei pela issue #10, em que defini três exceções para situações diferentes no estoque. Uma entrada de quantidade zero gera `DadosInvalidosException`, enquanto uma retirada maior que o saldo disponível gera `EstoqueInsuficienteException`. Já a `OperacaoNaoPermitidaException` serve para os casos em que o usuário tenta fazer algo que seu perfil não permite, como um operador estornar uma entrada. Defini as três no pacote `exception`, como subclasses de `Exception`, e em cada construtor usei `super(mensagem)` para repassar a mensagem de erro. As regras que decidem quando lançar cada exceção ficam no controlador desenvolvido pelo Pedro Henrique. [Commit 9d4a9c1](https://github.com/POO-EC-2026-2/grupo1/commit/9d4a9c1d2afd46dee9316d30bd2386160e3de071) · [PR #18](https://github.com/POO-EC-2026-2/grupo1/pull/18)

Na issue #11, reuni em `Usuario` os dados comuns às contas, como nome, login e perfil, e mantive um construtor vazio para que o ORMLite pudesse criar objetos dessa classe ao ler o banco. As classes `Gerente` e `Operador` herdam de `Usuario` e sobrescrevem os métodos `podeGerenciarUsuarios()` e `podeEstornarMovimentacao()`. No estorno, o controlador usa uma referência do tipo `Usuario` e faz a mesma chamada para ambos, mas obtém verdadeiro para o gerente e falso para o operador. A dificuldade foi manter o perfil escrito na conta coerente com a permissão que o objeto devolvia. [Commit 58e347e](https://github.com/POO-EC-2026-2/grupo1/commit/58e347ec9c1c22310f8bdbe0a3d8a1e3dd6a9c5d) · [PR #19](https://github.com/POO-EC-2026-2/grupo1/pull/19)

Em `TesteSistema.java`, dá para experimentar as operações pelo menu com `Scanner` ou rodar o roteiro automático. Tanto a opção 9 do menu quanto o argumento `--basico` chamam `executarRoteiroQA()`, que usa o controlador e os repositórios para gravar e consultar os dados em um banco SQLite temporário. O commit cita as issues #10 e #11, e na descrição do PR também referenciei a issue #15, que segue aberta para a continuação dos testes. [Commit 1d28180](https://github.com/POO-EC-2026-2/grupo1/commit/1d281807357b6f9c486cb4cb949b4a6f749e745e) · [PR #30](https://github.com/POO-EC-2026-2/grupo1/pull/30) · [Issue #15](https://github.com/POO-EC-2026-2/grupo1/issues/15)

O roteiro começa com oito unidades de arroz e registra a entrada de mais duas e a saída de três. Depois dessas operações, ele confere se sobraram sete unidades tanto no objeto quanto no banco e se as duas movimentações aparecem no histórico. A partir desse saldo, o roteiro tenta registrar uma entrada de zero, retirar oito unidades e estornar a entrada com uma conta de operador, usando o método `esperar` em cada tentativa para conferir se o sistema lançou a exceção prevista com uma mensagem de erro. Por fim, o roteiro consulta o banco de novo para conferir se as recusas preservaram as sete unidades e as duas movimentações.

### Documentação em UML

Na issue #12, entreguei os dois diagramas do UML 05, cada um com sua imagem em PNG, e reuni o código PlantUML dos dois em um arquivo Markdown. No diagrama de classes, mostrei que `Gerente` e `Operador` herdam de `Usuario` e que as três exceções do projeto herdam de `Exception`. No de casos de uso, usei `<<include>>` para representar a verificação de permissão que faz parte tanto do estorno quanto do cadastro, da edição e da exclusão de usuários. [Commit e44be0b](https://github.com/POO-EC-2026-2/grupo1/commit/e44be0b9dfd4442156e340b3dc08e8bdf7836b95) · [PR #21](https://github.com/POO-EC-2026-2/grupo1/pull/21)

## 3. Contribuição complementar à hierarquia de usuários

Na primeira versão, chamar `setPerfil("GERENTE")` em um `Operador` mudava o texto do perfil, embora o objeto continuasse recusando o estorno. Corrigi o construtor de `Usuario` para chamar `setPerfil`, que retira espaços no início e no fim do texto, converte o valor para maiúsculas e aceita apenas os dois perfis previstos. Nas subclasses, `setPerfil` passou a lançar `IllegalArgumentException` se o perfil informado for incompatível com o objeto. [Commit 4f75e82](https://github.com/POO-EC-2026-2/grupo1/commit/4f75e82be66caf8e340df98bb0befe4e3d8d40fa) · [PR #24](https://github.com/POO-EC-2026-2/grupo1/pull/24)

## 4. Aprendizado e pendências

O estorno me ajudou a entender por que um teste precisa conferir o que ficou gravado depois de um erro. Quando o operador tenta estornar uma entrada, a exceção mostra que o sistema identificou a falta de permissão, e a consulta ao saldo e ao histórico permite conferir se os dados continuaram como estavam. Compilei `TesteSistema.java` no meu computador, executando o roteiro `--basico` pelo PowerShell e verificando os cinco resultados `[PASSOU]` no terminal, inclusive o da última verificação, que confirmou que o saldo continuava em sete unidades e o histórico ainda tinha apenas as duas movimentações. Usei o Codex na revisão do código e deste relatório.

Na segunda etapa, ainda preciso testar mais operações pelo menu interativo do `TesteSistema`, como previsto na issue #15.
