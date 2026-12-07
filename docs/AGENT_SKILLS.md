# Resolução e uso de skills — Claude Code, Codex e OpenCode

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

## Localizações

| Agente | Usuário (todos os projetos locais) | Repositório |
|---|---|---|
| Claude Code | `~/.claude/skills/<nome>/SKILL.md` | `.claude/skills/<nome>/SKILL.md` |
| Codex | `~/.agents/skills/<nome>/SKILL.md` | `.agents/skills/<nome>/SKILL.md` |
| OpenCode | `~/.config/opencode/skills/<nome>/SKILL.md` | `.opencode/skills/` ou diretórios compatíveis, incluindo `.agents/skills/` conforme a versão |

**Skills canônicas deste template:** `.agents/skills/`.
Execute `python3 scripts/sync_skills.py` para espelhar os `SKILL.md` em `.claude/skills/`.
Depois, `python3 scripts/sync_skills.py --check` verifica a paridade.

## Regra de resolução

1. Verifique quais skills e ferramentas estão de fato disponíveis na sessão atual.
2. Prefira a skill do projeto para os protocolos de workflow (ex.: `multiagent-prd`).
3. Use skills globais relevantes **se estiverem instaladas e acessíveis a esse agente**.
4. Se uma skill opcional não existir, siga o procedimento básico sem inventar execução.
5. Nunca instale/copiei terceiros automaticamente, nem altere permissões sem aprovação.
6. Se houver nomes iguais em fontes diferentes, identifique a skill escolhida antes de usá-la.

**Skills globais no computador não são compartilhadas automaticamente entre Codex,
Claude Code, sessões remotas e containers.** Plugins ou integrações têm ainda regras
próprias. Evite depender de uma skill global para atender um requisito obrigatório do CI.

## Invocação manual

- Claude Code: `/multiagent-prd`, `/multiagent-audit`, `/multiagent-debate`.
- Codex: `$multiagent-prd`, `$multiagent-audit`, `$multiagent-debate`.

O texto em `SKILL.md` **não executa** outra CLI automaticamente. Se quiser que Claude
chame um Codex externo, é preciso oferecer a ferramenta/integração apropriada com
permissões e isolamento. Se ela não existir, colha análises em sessões separadas.

## Exemplo de uso em um PRD

1. Claude Code: `/multiagent-prd docs/PRD.md` — primeira revisão independente.
2. Codex: `$multiagent-prd docs/PRD.md` — segunda revisão independente, sem ler a primeira.
3. Compare achados; use `multiagent-debate` **somente nos pontos contestados**.
4. Humano aprova decisões e revisões; edições do PRD ocorrem em etapa posterior.

## Fontes oficiais

- Claude Code: https://code.claude.com/docs/en/skills
- Codex: https://learn.chatgpt.com/docs/build-skills
- OpenCode: https://opencode.ai/docs/skills
