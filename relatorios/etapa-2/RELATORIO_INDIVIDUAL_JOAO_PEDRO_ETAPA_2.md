# Relatório Individual — Etapa 2 (Projeto Alphafield)

**Aluno:** João Pedro Moreira Cavalcante 

**Matrícula:** 202600671

**GitHub:** `@xXJpm4Xx`   

**Cargo:** Desenvolvedor Frontend  

**Etapa:** 2

**Repositório:** <https://github.com/POO-EC-2026-2/grupo1> 

---

## 1. Resumo da Contribuição
Na Etapa 2 do projeto **Alphafield**, atuei diretamente no refinamento e evolução da interface gráfica desenvolvida em **JavaFX**, com foco na usabilidade, na consistência do estado da navegação e na clareza visual dos indicadores de estoque. As implementações foram concentradas na camada `view/`, mantendo o desacoplamento em relação às regras de negócio e validações da camada `controller/`.

---

## 2. Alterações Técnicas Realizadas

### 2.1. Preservação do Filtro de Período no Painel (`view/AlphafieldApp.java`)
* **Problema resolvido:** Anteriormente, ao alternar entre as abas do sistema (como *Produtos*, *Estoque* ou *Usuários*) e retornar ao *Painel*, a seleção do filtro temporal das movimentações era perdida.
* **Solução implementada:** Ajuste no controle de estado da tela principal em `AlphafieldApp.java` para preservar o período selecionado (`7d`, `30d`, `90d` ou `Todos`) e as datas correspondentes durante a navegação entre abas e atualizações do painel.

### 2.2. Distinção Visual de Alertas e Status (`view/EstiloVisual.java` e `view/AlphafieldApp.java`)
* **Problema resolvido:** Necessidade de diferenciar rapidamente na leitura da tabela de produtos e nos indicadores do painel os itens que estão **em falta** daqueles que estão **vencidos** (além dos estados *em estoque* e *quase em falta*).
* **Solução implementada:** Refinamento das constantes de estilização inline em `EstiloVisual.java` e aplicação de badges visuais distintos em `AlphafieldApp.java`, garantindo contraste e identificação imediata do status de cada produto sem depender de arquivos `.css` externos.

---

## 3. Fluxo de Versionamento e Integração (Git / GitHub)
Todo o desenvolvimento seguiu o fluxo colaborativo adotado pelo grupo:
1. Criação da branch dedicada `etapa2-interface` a partir da `main` atualizada (base `dea0d61`).
2. Atualização e revisão via `git diff` dos arquivos `view/AlphafieldApp.java` e `view/EstiloVisual.java`.
3. Registro do commit semântico:
   ```bash
   git commit -m "feat(view): mantém o período do painel e distingue os alertas"
   ```
4. Abertura do Pull Request (`Refina filtros e indicadores da interface`) vinculado ao fechamento da **Issue `#14`** (`Closes #14`), seguido de revisão e integração à branch `main`.

---

## 4. Compilação, Testes e Validação
A entrega foi compilada e validada em ambiente Windows com **JDK 21** e **JavaFX SDK 21**:
* **Testes automatizados (`TesteSistema --basico`):** Execução sem erros de regressão (5 testes aprovados na branch isolada de interface e 9 linhas `[PASSOU]` após a integração completa da Etapa 2 na `main`).
* **Validação funcional na interface (`view.AlphafieldApp`):**
  * Seleção do período `7d` no painel, navegação para outras abas e retorno confirmando a manutenção do filtro e das datas.
  * Conferência visual da distinção de cores entre produtos *Em Falta* e *Vencidos*.
  * Verificação do comportamento da interface para perfis **Gerente** e **Operador**, respeitando as restrições aplicadas pela camada de controle.