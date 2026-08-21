#!/usr/bin/env python3
"""Fail the build when a required RPG regression suite was not actually executed."""

from __future__ import annotations

import argparse
import sys
import xml.etree.ElementTree as xml
from pathlib import Path


REQUIRED_SUITES = {
    "core/model": "test",
    "core/rules": "test",
    "core/inventory": "test",
    "core/progression": "test",
    "core/procedural": "test",
    "core/journal": "test",
    "core/combat": "test",
    "core/exploration": "test",
    "core/narrative": "test",
    "core/world": "test",
    "core/npc": "test",
    "core/faction": "test",
    "core/campaign": "test",
    "core/data": "testDebugUnitTest",
    "core/ui": "testDebugUnitTest",
    "core/media": "testDebugUnitTest",
    "app": "testDebugUnitTest",
}

FINAL_REGRESSION_CLASSES = {
    "CampaignRegressionAuditTest",
    "SaveCompatibilityAuditTest",
    "FinalJourneyRegressionTest",
    "IsometricAnimationTest",
    "IsometricCampLayoutTest",
    "IsometricCharacterAnchorsTest",
    "IsometricSpriteAtlasTest",
    "IsometricTerrainVisualsTest",
    "WorldCollisionMapTest",
}


def inspect_reports(project: Path, minimum_tests: int) -> int:
    problems: list[str] = []
    executed_classes: set[str] = set()
    total_tests = 0

    for module, task in REQUIRED_SUITES.items():
        report_directory = project / module / "build" / "test-results" / task
        reports = sorted(report_directory.glob("TEST-*.xml"))
        if not reports:
            problems.append(f"{module}:{task}: nenhum relatório JUnit encontrado")
            continue

        module_tests = 0
        for report in reports:
            try:
                suite = xml.parse(report).getroot()
                tests = int(suite.attrib.get("tests", "0"))
                failures = int(suite.attrib.get("failures", "0"))
                errors = int(suite.attrib.get("errors", "0"))
                skipped = int(suite.attrib.get("skipped", "0"))
            except (OSError, ValueError, xml.ParseError) as error:
                problems.append(f"{report}: relatório inválido: {error}")
                continue

            executed_classes.add(suite.attrib.get("name", "").rsplit(".", 1)[-1])
            module_tests += tests
            total_tests += tests
            if failures or errors or skipped:
                problems.append(
                    f"{report.name}: {failures} falha(s), {errors} erro(s), "
                    f"{skipped} teste(s) ignorado(s)"
                )

        if module_tests == 0:
            problems.append(f"{module}:{task}: nenhum teste foi executado")
        print(f"{module}:{task}: {module_tests} testes aprovados")

    missing_regressions = FINAL_REGRESSION_CLASSES - executed_classes
    if missing_regressions:
        problems.append(
            "Suítes finais ausentes: " + ", ".join(sorted(missing_regressions))
        )
    if total_tests < minimum_tests:
        problems.append(
            f"A matriz executou somente {total_tests} testes; mínimo: {minimum_tests}"
        )

    print(f"Total: {total_tests} testes em {len(REQUIRED_SUITES)} módulos")
    if problems:
        for problem in problems:
            print(f"FALHA: {problem}", file=sys.stderr)
        return 1
    print("OK: a matriz final de regressão foi executada integralmente.")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--project",
        type=Path,
        default=Path(__file__).resolve().parent.parent,
        help="diretório raiz do projeto Android",
    )
    parser.add_argument(
        "--minimum-tests",
        type=int,
        default=405,
        help="quantidade mínima de testes obrigatórios",
    )
    arguments = parser.parse_args()
    return inspect_reports(arguments.project, arguments.minimum_tests)


if __name__ == "__main__":
    raise SystemExit(main())
