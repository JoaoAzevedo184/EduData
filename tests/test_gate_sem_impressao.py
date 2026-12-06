from __future__ import annotations
import importlib.util
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "scripts/check_no_row_printing.py"
spec = importlib.util.spec_from_file_location("check_no_row_printing", SCRIPT)
checker = importlib.util.module_from_spec(spec)
spec.loader.exec_module(checker)


def touch(root: Path, rel: str, text: str) -> Path:
    path = root / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8")
    return path


class CheckNoRowPrintingTests(unittest.TestCase):
    def project(self, java: str | None = "class A { long n(D df) { return df.count(); } }\n") -> Path:
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = Path(tmp.name)
        if java is not None:
            touch(root, "src/main/java/br/A.java", java)
        return root

    def test_clean_sources_pass(self):
        self.assertEqual(0, checker.main(self.project()))

    def test_show_call_is_rejected(self):
        self.assertEqual(1, checker.main(self.project("class A { void m(D df) { df.show(); } }\n")))

    def test_show_call_in_nested_package_is_rejected(self):
        root = self.project()
        touch(root, "src/main/java/br/x/y/B.java", "df.show(5, false);\n")
        self.assertEqual(1, checker.main(root))

    def test_show_outside_main_sources_is_ignored(self):
        root = self.project()
        touch(root, "src/test/java/br/T.java", "df.show();\n")
        self.assertEqual(0, checker.main(root))

    def test_missing_source_directory_fails(self):
        self.assertEqual(2, checker.main(self.project(java=None)))

    def test_empty_source_directory_fails(self):
        root = self.project(java=None)
        (root / "src/main/java").mkdir(parents=True)
        self.assertEqual(2, checker.main(root))

    @unittest.skipIf(os.geteuid() == 0, "root ignora permissões")
    def test_unreadable_subdirectory_fails(self):
        root = self.project()
        locked = touch(root, "src/main/java/br/fechado/C.java", "x\n").parent
        locked.chmod(0)
        self.addCleanup(locked.chmod, 0o755)
        self.assertEqual(2, checker.main(root))

    def test_extra_pattern_in_the_list_is_applied(self):
        root = self.project("df.printSchema();\n")
        self.assertEqual(0, checker.main(root))
        self.assertEqual(1, checker.main(root, [".show(", ".printSchema("]))

    def test_empty_pattern_list_fails(self):
        self.assertEqual(2, checker.main(self.project(), []))

    def test_report_names_file_and_line_without_the_source_text(self):
        root = self.project("int a;\ndf.show(); // SENTINELA\n")
        result = subprocess.run([sys.executable, str(SCRIPT), str(root)], capture_output=True, text=True)
        self.assertEqual(1, result.returncode)
        self.assertIn("A.java:2", result.stderr)
        self.assertNotIn("SENTINELA", result.stdout + result.stderr)


if __name__ == "__main__":
    unittest.main()
