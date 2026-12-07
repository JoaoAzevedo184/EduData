# Protocolo multiagente — revisão, debate e auditoria

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

**Objetivo:** obter avaliações independentes, resolver discordâncias com evidências e
encaminhar uma decisão humana. **Não** cria ou dispara subagentes por si só.

## Modos

| Modo | Skill | Quando usar |
|---|---|---|
| Revisão de produto | `multiagent-prd` | PRD, requisitos, escopo, critérios de aceite |
| Debate adversarial | `multiagent-debate` | Alternativas de arquitetura, segurança, custo, prazo |
| Auditoria independente | `multiagent-audit` | Diff, PR, segurança, testes, arquitetura e riscos |

**Síntese e consenso** são uma etapa dos três modos, não um selo de aprovação:
consenso sem evidências não significa correção. Se houver desacordo material, registre
`disputed` e peça decisão humana.

## Ciclo recomendado

1. **Preparação:** fixe o documento/commit, critérios de avaliação e escopo.
2. **Avaliação independente:** dois agentes distintos analisam os mesmos artefatos
   sem consultar a análise do outro; não confunda duas chamadas do mesmo agente
   com independência entre modelos.
3. **Comparação:** consolide fatos sustentados, objeções, riscos e lacunas.
4. **Debate focalizado:** cada agente responde apenas às divergências de maior impacto,
   fornecendo evidências e reconhecendo incertezas.
5. **Síntese:** reporte `accepted`, `disputed`, `blocked`, `out-of-scope` por achado.
6. **Gate humano:** apresente opções, recomendações, consequências e decisão pendente.

Se só houver **um** agente disponível, faça revisão crítica limitada e declare a
limitação. Não alegue execução de Codex, Claude ou subagentes não iniciados.

## Evidências mínimas

Documento/commit examinado; agentes/ferramentas realmente usados; decisões e
assunções; achados identificáveis e localização (linha/seção/diff); riscos;
argumentos dos dois lados; verificação reproduzível; status e decisão humana.
Use `templates/multiagent-review.md`.

## Limites

- Revisão somente leitura: sem editar PRD/código, abrir issues, enviar PRs,
  alterar CI, baixar dados privados para outros serviços ou fazer push.
- Não aprovar sua própria implementação; não exigir unanimidade artificial.
- Evite ciclos sem fim: no máximo uma rodada de debate adicional por conflito,
  salvo pedido do usuário.
- Se o trabalho exigir automação real entre CLIs, agendamento, arbitragem de estado
  ou worktrees, documente a lacuna e reserve a execução para Orkestr/integração futura.
