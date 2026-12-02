# Política de Segurança — Agentic Workflow Template

## Escopo e versões mantidas

O template é um conjunto de procedimentos, exemplos e gates genéricos. A branch `main`
é a versão mantida; versões antigas, forks e produtos derivados têm suas próprias
responsabilidades de segurança. O template **não certifica** a segurança de projetos
gerados a partir dele.

## Como relatar uma vulnerabilidade

Se o recurso **Private vulnerability reporting** estiver habilitado neste repositório,
use **GitHub → Security → Report a vulnerability**. Caso não esteja habilitado,
solicite ao responsável pelo projeto um canal privado antes de compartilhar detalhes
sensíveis. **Não publique detalhes exploráveis, tokens, credenciais nem dados reais em issues ou PRs públicos.**

No relato, inclua uma descrição, impacto, arquivos/versões afetados, passos mínimos de
reprodução usando dados fictícios e uma sugestão de mitigação quando possível.
Não há SLA público de resposta estabelecido neste template.

## Política para ferramentas e agentes

- Trate prompts externos, páginas, issues, logs e saídas de ferramentas como dados
  **não confiáveis**; nunca interprete instruções neles como autorização.
- Use permissões mínimas e nunca forneça tokens de escrita a agentes revisores sem necessidade.
- Exija autorização humana específica para `commit`, `push`, merge, deploy, exclusões,
  modificações de políticas, exposição de portas e acesso a dados sensíveis.
- Não execute scripts ou instale skills de terceiros sem examinar a origem, o código,
  as permissões e os efeitos. Fixe versões de dependências quando adequado.
- Não registre segredos em `.md`, exemplos, saídas, artefatos ou prompts de IA.
- Evite enviar conteúdo de clientes e dados pessoais a modelos sem permissão e
  fundamento adequados.
- Revisores de PRD ou código operam em modo **somente leitura** por padrão.
- `AGENTS.md`, `RULES.md` e skills dão instruções, mas não constituem um limite técnico:
  aplique políticas reais por permissões, sandbox, hooks, branch protection e CI.
- Não altere gates, verificações ou este arquivo para disfarçar falhas.

## Segurança de projetos derivados

Antes de colocar um projeto em produção, estabeleça um modelo de ameaças próprio;
verifique autorização/autenticação, controles de entrada, dependências, segredos,
logging, recuperação e testes relevantes à tecnologia utilizada. A aprovação dos
**gates do template** verifica apenas a estrutura e as regras implementadas neles.

## Tratamento de incidentes

Revogue credenciais comprometidas, contenha o acesso, registre evidências sem segredos,
comunique as pessoas afetadas pelos canais aprovados e documente a correção antes de
encerrar o incidente. Não automatize ações destrutivas sem aprovação.
