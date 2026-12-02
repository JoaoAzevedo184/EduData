# Agentic Workflow Template — edição orientada por especificações

Template **temporário, independente do Orkestr**, para Codex, Claude Code e OpenCode. Converte intenções em especificações testáveis, tarefas com dependências, implementação com testes, revisão, PR e retrospectiva.

> Markdown guia decisões. **Não executa automaticamente o grafo de tickets nem inicia subagentes**. O CI e os scripts executam os gates locais; o usuário autoriza operações remotas e mudanças sensíveis.

## Fluxo

`Descobrir → Especificar → Dividir em tickets → Implementar → Validar → Revisar → Preparar PR → Aprender`

Skills locais (originais deste template, não cópias oficiais do Matt Pocock):

| Skill | Papel |
|---|---|
| `workflow-discover` | Entrevista, termos de domínio, decisões em aberto |
| `workflow-to-spec` | Especificação com critérios de aceite |
| `workflow-to-tickets` | Tickets, dependências e testes |
| `workflow-implement-ticket` | TDD e evidências por tarefa |
| `workflow-implement-spec` | Coordenação limitada: sequencial por padrão |
| `code-review` | Revisão independente do diff |
| `workflow-pr` | Resumo, evidência, risco de merge |
| `workflow-retro` | Melhoria contínua e remoção de regras obsoletas |

## Primeiro uso

1. Publique como template no GitHub, ou inicie um novo projeto a partir deste diretório.
2. Adapte `docs/PROJECT_CONTEXT.md` e `.workflow/gates.json` para comandos **reais** da sua stack.
3. Defina `docs/ISSUE_TRACKER.md`: tickets locais (padrão) ou GitHub Issues autorizadas.
4. Para features, faça descoberta e aprove a spec; depois peça divisão em tickets.
5. Para implementar, escolha um ticket aprovado. Não paralelize trabalho antes de configurar isolamento.
6. Revise diferenças, testes, permissões e prepare PR; faça retros apenas quando fizer sentido.

## Validar

```bash
python3 scripts/run_gates.py --mode standard
python3 scripts/sync_skills.py --check
```

O gate inicial **valida a estrutura do template, não a segurança de aplicações reais**.

## Regras e compatibilidade

- `AGENTS.md`: regras comuns; `CLAUDE.md` referencia `@AGENTS.md`; `RULES.md`: política explícita.
- `.agents/skills/`: fontes canônicas; `.claude/skills/`: cópias sincronizadas por `scripts/sync_skills.py`.
- `docs/WORKFLOW.md`, `docs/PARALLELISM.md` e `docs/AGENT_COST.md`: disciplina operacional.
- `.github/workflows/ci.yml`: gates determinísticos em PR e push, incluindo checkout do commit acionado.
- `docs/ORKESTR_HANDOFF.md`: pontos para futura integração.

## Referências e independência

Inspirado em padrões públicos de Matt Pocock Skills e Superpowers, sem vendorização de suas skills. Para usar os pacotes oficiais, instale-os separadamente e evite duplicar skills de finalidade equivalente: https://github.com/mattpocock/skills e https://github.com/obra/superpowers.

## Licença

Escolha uma licença antes de disponibilizar como código reutilizável publicamente.
