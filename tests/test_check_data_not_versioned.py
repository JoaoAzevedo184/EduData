from __future__ import annotations
import importlib.util
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "scripts/check_data_not_versioned.py"
spec = importlib.util.spec_from_file_location("check_data_not_versioned", SCRIPT)
checker = importlib.util.module_from_spec(spec)
spec.loader.exec_module(checker)

GITIGNORE = "data/*\n!data/README.md\nresults/\n"


def clean_env(home: Path) -> dict[str, str]:
    """Ambiente sem nenhuma variável GIT_* (hooks definem GIT_DIR, GIT_INDEX_FILE etc.),
    com HOME vazio para não herdar a configuração global do usuário."""
    env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    env["HOME"] = str(home)
    env["XDG_CONFIG_HOME"] = str(home / ".config")
    return env


def git(root: Path, *args: str) -> None:
    # os.environ já está limpo durante os testes (ver setUp)
    subprocess.run(["git", *args], cwd=root, check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def touch(root: Path, rel: str, text: str = "x\n") -> None:
    path = root / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8")


class CheckDataNotVersionedTests(unittest.TestCase):
    def setUp(self):
        # O verificador herda os.environ; sem isto, GIT_DIR/GIT_WORK_TREE do ambiente
        # (ex.: dentro de um hook do Git) fariam os testes consultar o repositório real.
        home = tempfile.TemporaryDirectory()
        self.addCleanup(home.cleanup)
        patcher = mock.patch.dict(os.environ, clean_env(Path(home.name)), clear=True)
        patcher.start()
        self.addCleanup(patcher.stop)

    def repo(self, gitignore: str | None = GITIGNORE) -> Path:
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = Path(tmp.name)
        git(root, "init", "-q")
        if gitignore is not None:
            touch(root, ".gitignore", gitignore)
        touch(root, "data/README.md", "# data\n")
        return root

    def test_valid_repo_passes(self):
        root = self.repo()
        git(root, "add", ".gitignore", "data/README.md")
        self.assertEqual(0, checker.main(root))

    def test_valid_repo_with_readme_not_yet_added_passes(self):
        self.assertEqual(0, checker.main(self.repo()))

    def test_git_failure_fails_the_gate(self):
        with tempfile.TemporaryDirectory() as d:  # não é um repositório Git
            self.assertNotEqual(0, checker.main(Path(d)))

    def test_cli_exit_code_propagates_git_failure(self):
        with tempfile.TemporaryDirectory() as d:
            result = subprocess.run([sys.executable, str(SCRIPT), d], capture_output=True, text=True)
            self.assertNotEqual(0, result.returncode)

    def test_lookalike_readme_name_is_rejected(self):
        root = self.repo()
        touch(root, "data/READMExmd")
        git(root, "add", "-f", "data/READMExmd")
        self.assertNotEqual(0, checker.main(root))

    def test_tracked_file_in_silver_is_rejected(self):
        root = self.repo()
        touch(root, "data/silver/part-0.parquet")
        git(root, "add", "-f", "data/silver/part-0.parquet")
        self.assertNotEqual(0, checker.main(root))

    def test_tracked_file_in_results_is_rejected(self):
        root = self.repo()
        touch(root, "results/run/relatorio.html")
        git(root, "add", "-f", "results/run/relatorio.html")
        self.assertNotEqual(0, checker.main(root))

    def test_ignored_readme_is_rejected(self):
        root = self.repo(gitignore="data/*\nresults/\n")  # sem a exceção !data/README.md
        self.assertNotEqual(0, checker.main(root))

    def test_ignored_readme_is_rejected_even_when_tracked(self):
        root = self.repo(gitignore="data/*\nresults/\n")
        git(root, "add", "-f", "data/README.md")
        self.assertNotEqual(0, checker.main(root))


if __name__ == "__main__":
    unittest.main()
