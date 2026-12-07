# Migração V1 → V2 (revisão humana obrigatória)

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

Esta versão foi preparada localmente. Ela **não foi publicada** na conta GitHub.
Não substitua trabalho não commitado, configuração local ou mudanças feitas no GitHub depois da V1.

## Mudanças principais

- Adiciona `workflow-discover`, `workflow-to-spec`, `workflow-to-tickets`.
- Adiciona `workflow-implement-ticket`, `workflow-implement-spec`, `workflow-pr`, `workflow-retro`.
- Mantém `code-review`; `feature-plan` e `feature-implement` foram descontinuadas na V2 para não duplicar papéis.
- Adiciona `docs/GLOSSARY.md`, `docs/ISSUE_TRACKER.md`, `docs/PARALLELISM.md`, `docs/AGENT_COST.md`.
- Atualiza `AGENTS.md`, `docs/WORKFLOW.md` e o template de PR.
- Gate estrutural agora exige a nova documentação; código de CI permanece com checkout padrão.

## Processo seguro

1. Abra o clone local do repositório publicado, confirme `git status` limpo e faça `git pull --ff-only` na branch principal.
2. Crie `git switch -c feat/workflow-v2`.
3. Compare arquivos desta V2 com os já personalizados. Copie apenas os arquivos/trechos que deseja aplicar, sem sobrescrever `.git`.
4. Remova as skills V1 duplicadas **somente se** não forem mais usadas.
5. Rode `python3 scripts/sync_skills.py`, depois `python3 scripts/run_gates.py --mode standard`.
6. Confira `git diff --check` e `git diff` para detectar mudanças não relacionadas.
7. Só após aprovação explícita, faça commit e push e abra um PR; não use force push para esse upgrade.

## Nota sobre o erro anterior de GitHub Actions

O erro visto no screenshot anterior foi em `actions/checkout@v4`, procurando uma referência Git ausente, antes dos gates.
Esta versão **não corrige** retroativamente aquele run e não muda o mecanismo de checkout.
Confirme que o workflow foi reexecutado para um commit existente na branch atual, separadamente da migração da V2.
