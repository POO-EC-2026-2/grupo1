# Relatório Individual — Pedro Henrique Machado Benício

**GitHub:** `@phmbenicio`

**Cargo:** Líder do Grupo (Maintainer)

**Etapa:** 2

**Repositório:** <https://github.com/POO-EC-2026-2/grupo1>

**Relatório da Etapa 1:** [Relatório Individual — Pedro Henrique Machado Benício](../etapa-1/RELATORIO_INDIVIDUAL_PEDRO_HENRIQUE.md)

## Responsabilidades previstas

| Issue / Demanda | Descrição |
| --- | --- |
| #14 | Revisão e merge das melhorias de filtros e alertas na interface JavaFX (`etapa2-interface`). |
| #15 | Revisão e merge da evolução dos testes de estorno e QA (`etapa2-testes`). |
| `README.md` | Inclusão dos relatórios individuais da Etapa 1, atualização geral da documentação para a Etapa 2 e adição do vídeo da apresentação. |
| Fechamento do grupo | Reunião de todos os relatórios individuais da Etapa 2 e envio em commit na `main` junto com os vídeos da apresentação. |

## Liderança do grupo e fechamento das Issues #14 e #15

Na Etapa 2, o meu foco como líder do grupo foi fechar as duas issues que tinham ficado pendentes no final da Etapa 1 (`#14` e `#15`) e manter o repositório organizado até a entrega final. Como a base do sistema já estava rodando desde a primeira fase, o trabalho aqui foi mais de revisão, integração e cuidado para nada quebrar na `main`.

Na prática, fui eu quem revisou os arquivos alterados e aprovou os merges dos dois Pull Requests principais dessa fase:

* **PR `#38` (`POO-EC-2026-2/etapa2-testes`, merge `dd999f1`):** fechou a **Issue `#15`**. Essa entrega trouxe o commit `33cdeb9` (`test: verifica estornos do gerente e repetição de estorno`, feito pelo `@msoaresmartins`), que ajudou a testar melhor as regras de estorno e permissão que eu tinha feito no `EstoqueController` na Etapa 1.
* **PR `#39` (`POO-EC-2026-2/etapa2-interface`, merge `10bb9af`):** fechou a **Issue `#14`**. Ele trouxe o commit `70018ca` (`feat: preserva filtros do painel e distingue alertas`, feito pelo `@xXJpm4Xx`), ajustando o comportamento dos filtros e a forma como os alertas aparecem na interface JavaFX.

Além dos PRs de código, também fiquei responsável por organizar o fechamento da segunda fase com o pessoal: reuni os relatórios individuais da Etapa 2 de todos os integrantes e subi tudo em um commit na `main` junto com os vídeos da apresentação.

## Ajustes no `README.md` e entrega final

Junto com a revisão dos PRs, acabei assumindo toda a parte de manter o `README.md` atualizado para refletir o que já estava pronto no repositório:

* No commit `dea0d61` (`Update README.md (Adicionar os Relatórios Individuais)`), editei o `README.md` para colocar os links de todos os relatórios individuais da Etapa 1.
* No commit `9aa331a` (`Update README.md (Atualização Etapa 2)`), fiz uma revisão geral no `README.md` para atualizar a documentação depois dos merges dos PRs `#38` e `#39`.
* Por fim, fiz o commit final subindo todos os relatórios individuais da Etapa 2 junto com os vídeos da apresentação e atualizando os links no `README.md` para fechar a entrega do grupo.

## Evidências de entregas e validação

| Arquivo ou decisão | O que fiz e qual problema resolvi | Commit ou PR efetivo | Validação executada |
| --- | --- | --- | --- |
| `README.md` (Relatórios Etapa 1) | Editei o `README.md` para adicionar os links dos relatórios individuais da Etapa 1 e deixar tudo centralizado na página inicial. | Commit `dea0d61` | Conferência dos links e da renderização do Markdown direto no GitHub. |
| Merge da suíte de testes (Issue `#15`) | Revisei e fiz o merge do PR `#38` (`etapa2-testes`), integrando o commit `33cdeb9` que verifica estornos do gerente e repetição de estorno. | PR `#38`, merge `dd999f1` | Revisão dos arquivos alterados no GitHub e conferência na `main`. |
| Merge da interface JavaFX (Issue `#14`) | Revisei e fiz o merge do PR `#39` (`etapa2-interface`), integrando o commit `70018ca` que preserva filtros do painel e distingue alertas. | PR `#39`, merge `10bb9af` | Revisão dos arquivos alterados no GitHub e conferência de que o merge entrou sem conflitos na `main`. |
| `README.md` (Atualização Etapa 2) | Atualizei o `README.md` para deixar a documentação batendo com o estado final do sistema após o fechamento das issues. | Commit `9aa331a` | Revisão do texto e dos links renderizados na `main`. |
| Relatórios da Etapa 2 e vídeos da apresentação | Reuni todos os relatórios individuais da Etapa 2 da equipe e fiz o commit junto com os vídeos da apresentação na `main`. | Commit final dos relatórios da Etapa 2 e vídeos na `main` | Conferência dos arquivos de relatório, dos links dos vídeos e da exibição final no GitHub. |

### Commits e documentos mais relevantes

Entre o que eu fiz nessa etapa, os pontos mais importantes foram:

1. **`dd999f1` (PR `#38`) e `10bb9af` (PR `#39`):** foram os dois merges que fecharam as Issues `#15` e `#14` que faltavam, trazendo os testes de estorno e os ajustes de filtros e alertas na interface para a `main`.
2. **`9aa331a` e `dea0d61` (`README.md`):** deixaram a documentação principal do projeto organizada, com acesso fácil aos relatórios individuais e às atualizações da Etapa 2.
3. **Commit final com os relatórios da Etapa 2 e os vídeos da apresentação:** centralizou e fechou a entrega completa do grupo no repositório.

### Principais dificuldades e o que não deu para cumprir

Diferente da Etapa 1, nessa fase não tivemos tantos problemas técnicos pesados de compilação ou dependências circulares, porque a estrutura principal do banco e do controller já estava pronta. A maior dificuldade foi mais de organização na reta final: revisar os últimos PRs com calma para não quebrar o que já estava funcionando, manter o `README.md` sempre em dia com as mudanças e reunir os relatórios de todo mundo para subir tudo junto com os vídeos da apresentação dentro do prazo.

Em relação ao que estava previsto para a Etapa 2, conseguimos fechar tudo o que faltava (Issues `#14` e `#15`, atualização do `README.md`, vídeos da apresentação e relatórios finais).

## Considerações gerais

### O que aprendi

Nessa Etapa 2 deu para ver bem como funciona a parte de manutenção e fechamento de um projeto. Mesmo quando o grosso do código já está pronto, revisar testes importantes (como o de repetição de estorno), conferir ajustes de interface e manter o `README.md` bem organizado faz muita diferença para entregar um repositório fácil de entender e sem pontas soltas.

### Conclusão

No geral, achei que o resultado da Etapa 2 fechou muito bem o projeto. Conseguimos resolver as duas issues que tinham ficado da primeira fase, atualizar toda a documentação e subir os relatórios de todo mundo junto com os vídeos da apresentação na `main`. Olhando o repositório agora, dá para ver claramente a evolução do grupo tanto na parte de POO quanto na organização com Git e GitHub.