# Relatório final: módulo de produtos e fornecedores

**Autor:** João Guilherme Passos Rocha de Andrade (@52joaog22)
**Disciplina:** Programação Orientada a Objetos, Engenharia de Computação (UFG)
**Projeto:** Alphafield, sistema de controle de estoque para mercearias (Grupo 1)
**Repositório:** https://github.com/POO-EC-2026-2/grupo1
**Referência técnica:** README da Versão 10
**Etapa:** 2 (relatório final)

## 1. Atribuição de cargo e tarefas

No grupo continuei como Backend, responsável pelo módulo de produtos, pelo módulo de fornecedores e pelos repositórios correspondentes. O README não atribui a mim issues específicas na Etapa 2. Depois da Etapa 1, meu trabalho foi o polimento do código, a revisão geral da minha parte e o vídeo de apresentação.

### 1.1 Fluxo de Git e GitHub

Pela regra do grupo, as alterações entram na `main` por Pull Request revisado pelo Líder, o Pedro.

Nesta etapa, a dificuldade mais concreta com Git foi no Git Bash, ao localizar cada pasta do projeto por causa de um bug que gerou uma pasta duplicada. Essa dificuldade está descrita na seção 2.4.

## 2. Contribuição de acordo com a atribuição

As entregas da Etapa 1 estão descritas no relatório individual anterior. Esta seção trata do que foi feito depois dela.

### 2.1 Revisão geral da minha parte

Fiz uma revisão geral da minha parte, que cobriu o código dos módulos de produtos e fornecedores.

### 2.2 Polimento do código

Fiz o polimento do código do meu módulo.



### 2.3 Vídeo da apresentação

O vídeo de apresentação foi produzido com base no roteiro da Etapa 1, com duração máxima de 5 minutos, e segue a ordem dos commits: abertura, contexto, fluxo no GitHub, modelagem UML, entidade Fornecedor, entidade Produto, FornecedorRepositorio, ProdutoRepositorio, movimentações e fechamento. O vídeo está disponível em https://drive.google.com/file/d/1GZIY2J5kProgvaeybR_cEFAVnGKbPTBy/view?usp=drive_link.

### 2.4 Dificuldades encontradas

Na Etapa 2 encontrei três dificuldades. A primeira foi fazer o vídeo caber no limite máximo de 5 minutos. A segunda foi falar com fluidez durante a gravação. A terceira foi no Git Bash: um bug gerou uma pasta duplicada no projeto, o que dificultou localizar cada pasta durante os comandos.

## 3. Contribuição além do atribuído

Ajudei nos arquivos `Movimentacao.java` e `MovimentacaoRepositorio.java`, que são do Pedro, na resolução de bugs e no vínculo com o módulo de produtos, como descrito no relatório da Etapa 1. [PREENCHER: o bug resolvido, como foi identificado e em qual commit ou PR foi corrigido.]


## 4. Considerações gerais

### 4.1 O que aprendi

Gravar o vídeo mostrou que explicar o código em voz alta é mais difícil do que escrevê-lo, sobretudo com o limite de 5 minutos. O problema com a pasta duplicada no Git Bash reforçou a importância de conferir a estrutura do repositório antes de executar comandos. Da Etapa 1, continuo levando três pontos: as anotações do ORMLite têm efeitos diferentes, `foreign` não garante integridade sozinho, e `BigDecimal` é o tipo certo para somar valores.

### 4.2 Trabalhos futuros

Os itens da tabela da seção 2.3 marcados como pendentes continuam como trabalho futuro. O README registra as issues #14 e #15 como concluídas pelo grupo, nos PRs #39 e #38. O PR #38, porém, trata de estornos do gerente, e não de `getStatusEstoque()` nem de `interpretarPreco()`. Por isso, a cobertura de testes automatizados desses dois métodos continua pendente, e a bancada `revisao/qa`, citada no README da V10, precisa ser conferida para saber se a cobre.

Também continua pendente a atualização do caso de uso, com o bloqueio de exclusão de produto com movimentações e com a validação como ela está na V10.

### 4.3 Conclusão

O projeto está concluído, e a minha parte fica registrada neste relatório: a revisão geral e o polimento do código dos módulos de produtos e fornecedores, o vídeo de apresentação e a ajuda nos arquivos de movimentação. As pendências que ainda restam estão identificadas na tabela da seção 2.3 e na seção 4.2.