# Changelog

Formato baseado em [Keep a Changelog 1.1.0](https://keepachangelog.com/pt-BR/1.1.0/). Versionamento segue [Semantic Versioning 2.0.0](https://semver.org/lang/pt-BR/).

## Política de versões (aprovada em 06/12/2026)

- **A versão do software não é a versão do PRD.** O PRD está na v1.1 e tem histórico próprio em `docs/project/PRD.md`. A versão do software começa em 0.1.0.
- Enquanto o MVP P0 não estiver concluído, as versões são `0.y.z`: a API e as saídas podem mudar sem aviso.
- Aumenta-se o *minor* (`0.y`) ao concluir um marco. Cada marco é definido pelo **resultado**; os tickets são só referência:
  - 0.1.0: planejamento e proteção de dados (T-001). **Feito.**
  - 0.2.0: base técnica pronta (T-002 a T-008).
  - 0.3.0: dados inspecionados e Silver (T-009 a T-014).
  - 0.4.0: mineração protocolada (T-015 a T-021).
  - 0.5.0: saídas — CSV, gráficos e relatório (T-022 a T-024).
  - 0.6.0: baseline e README final (T-025 a T-027).
- Aumenta-se o *patch* (`0.y.z`) para correções.
- A versão **1.0.0** sai quando o T-028 (revisão conjunta, teste de compreensão e checklists) estiver concluído. A publicação de resultados exige autorização separada e não é implícita na versão.
- Depois de 1.0.0, valem as regras normais do SemVer.

## [Unreleased]

### Added

- `README.md` reescrito para o EduData: pergunta norteadora, status, limites do projeto, stack planejada, dados, estrutura e verificação. Substitui o README do template.
- `CHANGELOG.md`, com a política de versões.
- `LICENSE` (MIT) para o código e a documentação do repositório.

Estas mudanças entram na versão 0.2.0.

## [0.1.0] - 2026-12-06

Planejamento do MVP e primeira proteção de dados (PR #1). A tag `v0.1.0` aponta para `b2db57c` (merge do PR #1).

### Added

- PRD v1.1 (`docs/project/PRD.md`) e cópias arquivadas do v1.0 e do v1.1 anterior às correções da auditoria (`docs/project/archive/`).
- Revisões independentes A (Claude) e B (Codex) do PRD v1.0, síntese das decisões e auditoria do PRD v1.1 (`docs/reviews/`).
- SPEC-001, EduData MVP P0, com status `approved` (`docs/specs/001-edudata-mvp.md`).
- 28 tickets locais (T-001 a T-028) com índice, ordem de execução, dependências e cobertura dos requisitos (`docs/tickets/001-edudata-mvp/`).
- T-001: `data/README.md`, com as camadas de dados e as regras de uso.
- T-001: gates `data-fora-do-git`, `results-fora-do-git` e `data-results-nao-versionados` em `.workflow/gates.json`, documentados em `docs/VERIFICATION.md`.
- T-001: `scripts/check_data_not_versioned.py` e `tests/test_check_data_not_versioned.py`.

### Changed

- `.gitignore` passa a ignorar `data/*` (exceto `data/README.md`) e `results/`.

### Security

- Microdados e resultados locais ficam fora do Git.

[Unreleased]: https://github.com/JoaoAzevedo184/EduData/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/JoaoAzevedo184/EduData/releases/tag/v0.1.0
