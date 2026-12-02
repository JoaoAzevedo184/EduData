# Regras operacionais do projeto

**Atenção:** `RULES.md` não é um mecanismo universal de autoload. Os agentes chegam a este arquivo via `AGENTS.md`; limites técnicos devem ser aplicados fora do prompt.

## Escopo e segurança

- A especificação aprovada define o escopo; não invente requisitos de produto.
- Opere no menor conjunto de arquivos e permissões possível.
- Nunca copie segredos reais para documentação, exemplos ou logs.
- Ações irreversíveis, produção, gasto financeiro, permissões e acesso a dados sensíveis exigem autorização.
- Se encontrar conflito entre documentação e código, **registre o conflito**; não escolha silenciosamente uma interpretação.
- Não altere gates ou CI como forma de contornar reprovação.

## Qualidade

- Preserve compatibilidade existente quando não houver decisão de quebra aprovada.
- Escreva testes significativos para novos comportamentos e correções.
- Rode checagens adequadas à stack; o template por si não valida aplicações.
- Registre evidências: comando, resultado, código/commit ou diff analisado, e limitações.

## Trabalho multiagente

- Uma pessoa/agente deve ser responsável pela escrita em cada tarefa/worktree.
- Revisores não devem aprovar automaticamente o próprio trabalho.
- Use branches/worktrees separados para execução paralela.
- Prefira revisão independente para mudanças de risco elevado.
- Uma falha de gate exige correção da causa; alterá-lo requer revisão humana.

## Comunicação

- Distinguir claramente: fato verificado, hipótese e decisão pendente.
- Relatórios de agente não substituem avaliação humana em tarefas críticas.
- Nunca declarar testes executados quando foram apenas planejados.
