from __future__ import annotations
import importlib.util
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("template_validator", ROOT / "scripts/validate_template.py")
validator = importlib.util.module_from_spec(spec)
spec.loader.exec_module(validator)

class TemplateTests(unittest.TestCase):
    def test_actual_template_is_valid(self):
        self.assertEqual([], validator.issues(ROOT))

    def test_missing_files_are_reported(self):
        with tempfile.TemporaryDirectory() as d:
            result = validator.issues(Path(d))
            self.assertTrue(any("AGENTS.md" in message for message in result))

if __name__ == "__main__":
    unittest.main()
