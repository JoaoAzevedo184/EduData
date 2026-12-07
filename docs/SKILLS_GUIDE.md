# Guia de Skills — Agentic Workflow Template

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

> **Objetivo:** usar o template como fonte de verdade do processo de engenharia, enquanto skills globais do Claude Code, Codex e OpenCode ampliam capacidades específicas. Não requer instalar ou copiar todas as skills globais.
>
> **Importante:** a presença de `SKILL.md` no disco **não confirma** que o agente carregou a skill, que as dependências existem ou que ela é segura. Consulte os comandos e permissões da ferramenta.

## 1. Separação de responsabilidades

| Camada | Local | Responsabilidade |
|---|---|---|
| Regras | `AGENTS.md`, `CLAUDE.md`, `RULES.md`, `SECURITY.md` | Restrições permanentes, padrões, permissões e verificação |
| Workflow (versionado) | `.agents/skills/workflow-*/SKILL.md`, `.agents/skills/multiagent-*/SKILL.md` | Processo portátil, independente de modelo |
| Espelho do Claude | `.claude/skills/` | Compatibilidade — gerado por `python3 scripts/sync_skills.py` |
| Skills pessoais | Home de cada agente | Ferramentas complementares, **nunca obrigatórias** para executar o template |
| Execução e gates | scripts, testes, CI, Git | Validação observável; não pode depender apenas de instruções Markdown |
| Orkestr (futuro) | Serviço separado | Orquestração efetiva entre agentes, estados, aprovações, isolamento e logs |

**Atenção:** `RULES.md` e `SECURITY.md` não são carregados automaticamente só por existirem. `AGENTS.md`/`CLAUDE.md` devem apontar explicitamente para os documentos que o agente precisa consultar. Regras críticas devem ser complementadas por permissões, testes e CI.

## 2. Matriz de roteamento: qual skill usar em cada etapa

A skill **local** coordena o trabalho; a pessoal entra somente quando relevante, disponível e confiável.

| Etapa | Skill do template | Skills pessoais opcionais encontradas no inventário (exemplos) | Resultado esperado |
|---|---|---|---|
| Ideia e descoberta | `workflow-discover` | `brainstorming`, `product-brainstorming`, `user-research` | Perguntas resolvidas, escopo, restrições e pontos em aberto |
| Pesquisa e decisões | `workflow-discover` | `deep-research`, `architecture`, `software-architecture-design` | Evidências, alternativas, ADR quando necessário |
| Especificação | `workflow-to-spec` | `write-spec`, `writing-plans` | Spec verificável, sem escrever implementação |
| Divisão do trabalho | `workflow-to-tickets` | `writing-plans`, `using-git-worktrees` | Tickets pequenos, dependências, testes de aceite |
| Implementar um ticket | `workflow-implement-ticket` | `test-driven-development`, `executing-plans` | Código, testes, resultados e limitações |
| Implementar spec pequena | `workflow-implement-spec` | `subagent-driven-development`, `dispatching-parallel-agents`, `using-git-worktrees` | Execução controlada; paralelo só com isolamento real |
| Revisão de PRD | `multiagent-prd` | `research-synthesis`, `architecture` | Avaliações independentes e problemas priorizados |
| Debate técnico | `multiagent-debate` | `architecture`, `software-architecture-design` | Matriz de argumentos, evidências e dissensos |
| Auditoria independente | `multiagent-audit` | `claude-security`, `requesting-code-review` | Achados auditáveis, sem alterar código |
| Preparar PR | `workflow-pr` e `code-review` | `verification-before-completion`, `receiving-code-review` | Evidências reais, risco, reversibilidade e checklist |
| Retrospectiva | `workflow-retro` | — | Aprendizados pontuais; eliminar regras obsoletas |

**Não empilhe todas as skills da coluna opcional**: escolha 0–2 por tarefa. O agent deve dizer quais realmente carregou, de onde vieram, e quais verificações executou.

## 3. Perfis especializados opcionais

- **Java/Spring Boot:** `spring-boot-engineer`, `springboot-security`, `springboot-tdd`, `springboot-verification`, `postgresql-best-practices`.
- **Rust:** `rust-best-practices`, `rust-async-patterns`, `rust-patterns`.
- **Frontend:** `frontend-design`, `design-critique`, `accessibility-review`.
- **Arquitetura:** `architecture`, `software-architecture-design`, `codebase-design`.
- **Segurança:** `claude-security`, `springboot-security`; revisão automatizada não dispensa controle de permissões e CI.
- **Multiagentes:** `using-git-worktrees`, `dispatching-parallel-agents`, `subagent-driven-development`, com coordenação da ferramenta; `maestri`/`maestri-manager` existem no inventário, mas exigem suporte/configuração operacional própria.

Essas skills foram **encontradas no inventário fornecido**; **não** se verificou se estão carregáveis ou se os executáveis e serviços exigidos estão disponíveis.

## 4. Como invocar e confirmar

**Claude Code:** abrir a raiz do projeto, consultar `/skills` (quando disponível) e invocar `/workflow-discover`; consultar a skill realmente selecionada.

**Codex:** abrir a raiz do projeto, inspecionar as skills disponíveis e mencionar `$workflow-discover`. Um caminho encontrado no disco não garante disponibilidade na sessão.

**OpenCode:** referenciar `@workflow-discover` ou pedir explicitamente carregamento via ferramenta `skill`, verificando permissões e resolução do ID. Por padrão, OpenCode pode descobrir `.agents/skills` e `.claude/skills`; IDs repetidos seguem regras de precedência, então **verifique qual definição venceu**.

Quando uma skill pessoal específica não estiver disponível no agente, **use o workflow local sem essa dependência** e registre a ausência no relatório.

## 5. Colisão e sobreposição

**Colisão identificada no inventário:** `code-review` existe como skill **do projeto** e **pessoal do Codex**, com descrições diferentes. O Claude Code também documenta uma skill `code-review` embutida, que não aparece no inventário de arquivos pessoais. Não escolha silenciosamente uma delas; reporte a origem. Como melhoria futura, considerar renomear a skill canônica do template para `workflow-code-review`, migrando referências com testes.

As duplicidades entre `.agents/skills` e `.claude/skills` **são espelhos intencionais**, não mais duas skills distintas. Preserve o script de sincronização. As skills `feature-plan` e `feature-implement` são legadas da V1; mantenha só por compatibilidade ou retire numa migração separada, depois de atualizar referências.

Skills pessoais de mesmo nome ou semelhantes (p.ex. `brainstorming`, `write-spec`, `writing-plans`) não devem se sobrepor ao workflow do template. **Uma skill conduz; outras fornecem conhecimento especializado.**

## 6. Multiagentes com segurança e evidências

1. **PRD:** fazer duas avaliações independentes sobre a mesma versão do PRD, sem compartilhar conclusões inicialmente.
2. **Debate:** comparar evidências e divergências; não forçar consenso quando há incerteza.
3. **Auditoria:** conferir a spec aprovada, diff, testes e riscos sem fazer alterações.
4. **Decisão humana:** aprovar decisões significativas e operações sensíveis; nenhuma skill por si só chama outra CLI ou abre worktrees automaticamente.
5. **Execução paralela:** só para tarefas independentes, com worktrees/branches isolados, ownership de arquivos e gates antes da integração.

Formato sugerido: `docs/specs/<id>.md`, `docs/tickets/<id>.md`, `docs/retros/<id>.md` e um relatório de revisão por PR. Evite criar documentos permanentes que não serão atualizados.

## 7. Regras para consumo de contexto e segurança

- Não carregar indiscriminadamente centenas de skills; usar descoberta progressiva.
- Não copiar skills pessoais, tokens, caminhos sensíveis ou inventários completos para repositórios públicos.
- Não executar comandos descritos em skills de terceiros sem auditar o conteúdo e obter autorização relevante.
- Não fazer commit/push, deploy, migração destrutiva ou alteração de credenciais sem autorização específica.
- Garantir verificações concretas: testes, lint, CI e inspeção do diff; nunca reportar “passou” sem executar.
- Não afirmar que uma skill está ativa porque existe no disco. Verificar na interface/CLI do agente.
- Não editar skills pessoais para resolver conflitos durante um PR do template.

## 8. Teste de aceitação do próprio workflow

Use um projeto-piloto pequeno. Execute uma rodada em Claude e outra em Codex. Para cada skill, registre:

| Verificação | Esperado |
|---|---|
| Skill correta carregada? | ID, descrição e caminho real verificados |
| Execução limitada ao escopo? | Nenhuma alteração extra |
| Gate e teste executados? | Comando + saída + status |
| PR revisável? | Diff e evidências consistentes |
| Falha segura? | Interrompe e pede decisão quando necessário |
| Autoinvocação correta? | Pelo menos um caso que deve disparar e um que **não deve** |

### Exemplo de início

```text
Leia AGENTS.md, SECURITY.md e docs/WORKFLOW.md. Use a skill local workflow-discover
para refinar a ideia de uma API de tarefas. Caso haja skill pessoal de brainstorming,
consulte-a apenas como apoio. Não implemente nem faça commit. Informe quais skills
foram efetivamente carregadas e quais dúvidas continuam abertas.
```

## 9. Inventário sem vazar o ambiente

Execute `python3 scripts/inventory_skills.py` para o inventário completo e `python3 scripts/skills_health.py` para o diagnóstico filtrado. Ambos devem produzir arquivos **locais**, ignorados pelo Git.

Verifique `git status --short` e `git check-ignore .workflow/local-skills-inventory.md` antes de publicar. O relatório do inventário completo nunca é necessário para quem usa o template.

## Referências técnicas

- Claude Code Skills: https://code.claude.com/docs/en/skills
- OpenCode Skills e precedência: https://opencode.ai/docs/skills/
- OpenAI — desenvolvimento de skills: https://developers.openai.com/blog/eval-skills
- Padrão Agent Skills: https://agentskills.io/
