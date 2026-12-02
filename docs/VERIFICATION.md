# Comandos e evidências de verificação

## No template vazio

```bash
python3 scripts/run_gates.py --mode standard
python3 -m unittest discover -s tests -v
python3 scripts/sync_skills.py --check
```

## No projeto gerado

Substitua ou complemente `.workflow/gates.json` com comandos **reais** da stack, por exemplo:

- Java/Maven: `./mvnw test` (somente se o wrapper existir).
- Rust: `cargo fmt --check`, `cargo test` (somente se configurados).
- TypeScript: `npm run lint`, `npm test`, `npm run build` (somente se os scripts existirem).
- Python: comandos de testes/lint definidos no projeto.

Não execute sugestões cegamente. Confira scripts e dependências antes de rodar um repositório desconhecido.

## Relatório de execução

Use `templates/evidence.md`. A saída dos scripts informa códigos de saída, mas **não substitui** revisão de segurança ou revisão humana.
