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

### Gate `data-fora-do-git` (EduData, SPEC-001 F1-01)

Garante que `data/` e `results/` não entram no Git. Roda em todos os modos via `python3 scripts/run_gates.py --mode <modo>`, com três gates em `.workflow/gates.json`:

```bash
git check-ignore -q data/bronze/probe                # gate data-fora-do-git
git check-ignore -q results/probe                    # gate results-fora-do-git
python3 scripts/check_data_not_versioned.py          # gate data-results-nao-versionados
```

O terceiro gate roda `git ls-files -z -- data/ results/` e reprova se o Git falhar, se qualquer caminho rastreado for diferente do literal `data/README.md` (comparação sem regex) ou se `git check-ignore --no-index -q -- data/README.md` não retornar 1 (README ignorado ou erro do Git). Testes: `python3 -m unittest tests.test_check_data_not_versioned -v`, com repositórios Git temporários.

Não execute sugestões cegamente. Confira scripts e dependências antes de rodar um repositório desconhecido.

## Relatório de execução

Use `templates/evidence.md`. A saída dos scripts informa códigos de saída, mas **não substitui** revisão de segurança ou revisão humana.
