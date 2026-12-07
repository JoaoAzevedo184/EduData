# Rastreamento de trabalho

> Descreve o processo herdado do template [agentic-workflow-template](https://github.com/JoaoAzevedo184/agentic-workflow-template).

## Escolha por projeto

**Padrão:** arquivos locais em `docs/specs/` e `docs/tickets/`, sem autenticação externa.
**Opcional:** GitHub Issues para acompanhamento distribuído; mantenha identificadores cruzados na spec/ticket.

## GitHub — fluxo manual autorizado

1. Faça login no GitHub CLI (`gh auth login`) e confira `gh repo view`.
2. Para cada spec aprovada, prepare a issue principal com link ao arquivo versionado.
3. Prepare issues menores; indique IDs bloqueadores e critérios de aceite.
4. Se houver suporte no repositório e permissões, use dependências nativas de Issues; caso contrário, descreva bloqueios explicitamente.
5. Só realize `gh issue create`, `gh issue edit` ou operações remotas se o usuário autorizou essas ações.
6. Ao fechar issue, vincule PR e evidências. Não feche automaticamente por mera declaração do agente.

## Regra

O status dos tickets deve ser rastreável, mas arquivos Markdown **não criam Issues nem iniciam subagentes automaticamente**.
