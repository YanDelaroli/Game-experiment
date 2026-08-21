#!/usr/bin/env python3
"""Exercise a real debug APK, local saves and navigation without any connectivity."""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as xml
from pathlib import Path


APPLICATION_ID = "com.yandelaroli.rpgsolo"
MAIN_ACTIVITY = APPLICATION_ID + "/com.yandelaroli.rpgsolo.app.MainActivity"
SUMMARY_PATTERN = re.compile(r"(\d+) de (\d+) verificaç(?:ão|ões) aprovadas")
POSITION_PATTERN = re.compile(r"Posição: (\d+), (\d+)")


class SmokeFailure(RuntimeError):
    pass


def adb(*arguments: str, check: bool = True) -> str:
    completed = subprocess.run(
        ["adb", *arguments],
        check=False,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        encoding="utf-8",
        errors="replace",
        timeout=45,
    )
    if check and completed.returncode:
        raise SmokeFailure(
            f"adb {' '.join(arguments)} falhou ({completed.returncode}): "
            f"{completed.stdout.strip()}"
        )
    return completed.stdout


def shell(*arguments: str, check: bool = True) -> str:
    return adb("shell", *arguments, check=check)


class Device:
    def __init__(self) -> None:
        size = shell("wm", "size")
        match = re.search(r"(?:Override|Physical) size:\s*(\d+)x(\d+)", size)
        if match is None:
            raise SmokeFailure(f"Não foi possível identificar a resolução: {size}")
        self.width = int(match.group(1))
        self.height = int(match.group(2))

    def hierarchy(self) -> xml.Element:
        for _ in range(4):
            output = shell(
                "uiautomator", "dump", "/sdcard/rpg-final-regression.xml", check=False
            )
            if "UI hierchary dumped" not in output and "UI hierarchy dumped" not in output:
                time.sleep(0.7)
                continue
            content = adb("exec-out", "cat", "/sdcard/rpg-final-regression.xml")
            try:
                return xml.fromstring(content)
            except xml.ParseError:
                time.sleep(0.7)
        raise SmokeFailure("Não foi possível obter uma hierarquia Android válida.")

    @staticmethod
    def node_label(node: xml.Element) -> str:
        return node.attrib.get("text", "") or node.attrib.get("content-desc", "")

    def find(self, text: str, *, exact: bool = True) -> xml.Element | None:
        for node in self.hierarchy().iter("node"):
            for label in (node.attrib.get("text", ""), node.attrib.get("content-desc", "")):
                if ((label == text) if exact else (text in label)):
                    return node
        return None

    def find_class(
        self, class_name: str, *, description: str | None = None
    ) -> xml.Element | None:
        for node in self.hierarchy().iter("node"):
            if node.attrib.get("class", "") != class_name:
                continue
            if description is None or node.attrib.get("content-desc", "") == description:
                return node
        return None

    def locate_class(
        self, class_name: str, *, description: str | None = None, scrolls: int = 18
    ) -> xml.Element:
        for _ in range(scrolls + 1):
            node = self.find_class(class_name, description=description)
            if node is not None:
                return node
            self.scroll()
        detail = class_name if description is None else f"{class_name}: {description}"
        raise SmokeFailure(f"Não foi possível localizar o componente {detail!r}.")

    def wait_for(self, text: str, *, timeout: float = 40, exact: bool = True) -> xml.Element:
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            node = self.find(text, exact=exact)
            if node is not None:
                return node
            time.sleep(0.7)
        raise SmokeFailure(f"A tela esperada não apareceu: {text!r}")

    def tap(self, node: xml.Element) -> None:
        bounds = node.attrib.get("bounds", "")
        match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if match is None:
            raise SmokeFailure(f"Elemento sem limites tocáveis: {self.node_label(node)!r}")
        left, top, right, bottom = map(int, match.groups())
        if left >= right or top >= bottom:
            raise SmokeFailure(f"Elemento invisível: {self.node_label(node)!r}: {bounds}")
        shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
        time.sleep(0.35)

    def scroll(self, *, down: bool = True) -> None:
        x = self.width // 2
        start = int(self.height * (0.78 if down else 0.28))
        end = int(self.height * (0.28 if down else 0.78))
        shell("input", "swipe", str(x), str(start), str(x), str(end), "300")
        time.sleep(0.2)

    def locate_text(self, text: str, *, exact: bool = True, scrolls: int = 18) -> xml.Element:
        for _ in range(scrolls + 1):
            node = self.find(text, exact=exact)
            if node is not None:
                return node
            self.scroll()
        raise SmokeFailure(f"Não foi possível localizar o controle {text!r}.")

    def tap_text(self, text: str, *, exact: bool = True, scrolls: int = 18) -> None:
        self.tap(self.locate_text(text, exact=exact, scrolls=scrolls))

    def position(self) -> tuple[int, int]:
        for node in self.hierarchy().iter("node"):
            match = POSITION_PATTERN.search(self.node_label(node))
            if match is not None:
                return int(match.group(1)), int(match.group(2))
        raise SmokeFailure("A posição do personagem não foi encontrada no acampamento.")

    def wait_for_checks(self) -> tuple[int, int]:
        deadline = time.monotonic() + 240
        while time.monotonic() < deadline:
            for node in self.hierarchy().iter("node"):
                match = SUMMARY_PATTERN.search(self.node_label(node))
                if match is not None:
                    return int(match.group(1)), int(match.group(2))
            time.sleep(1)
        raise SmokeFailure("A autoverificação interna não terminou em quatro minutos.")


def enable_airplane_mode(api_level: int) -> None:
    shell("settings", "put", "global", "airplane_mode_on", "1")
    shell(
        "am",
        "broadcast",
        "-a",
        "android.intent.action.AIRPLANE_MODE",
        "--ez",
        "state",
        "true",
        check=False,
    )
    if api_level >= 29:
        shell("svc", "wifi", "disable")
        shell("svc", "data", "disable")
    if shell("settings", "get", "global", "airplane_mode_on").strip() != "1":
        raise SmokeFailure("O emulador não entrou em modo avião.")
    if api_level >= 29:
        print("Conectividade: modo avião ativado; Wi-Fi e dados móveis desligados.", flush=True)
    else:
        print(
            "Conectividade: modo avião ativado; o Android antigo gerencia seus rádios sem comandos privilegiados.",
            flush=True,
        )


def launch() -> None:
    shell("am", "start", "-W", "-n", MAIN_ACTIVITY)


def create_character(device: Device, name: str) -> None:
    device.tap_text("Criar personagem")
    device.wait_for("Nome do personagem")
    device.wait_for("Prévia isométrica 2.5D", exact=False)
    name_input = device.find_class("android.widget.EditText")
    if name_input is None:
        raise SmokeFailure("O campo de nome do personagem não está acessível.")
    device.tap(name_input)
    shell("input", "text", name)
    shell("input", "keyevent", "111")
    # O Android 35 pode ocultar o valor visual; a descrição estável identifica o Spinner.
    device.tap(device.locate_class("android.widget.Spinner", description="Corpo", scrolls=8))
    device.tap_text("Robusto", scrolls=2)
    updated_avatar = None
    for _ in range(5):
        updated_avatar = device.find("Prévia isométrica 2.5D animada. Corpo Robusto", exact=False)
        if updated_avatar is not None:
            break
        device.scroll(down=False)
    if updated_avatar is None:
        raise SmokeFailure("A alteração de corpo não atualizou a prévia isométrica.")
    device.tap_text("Distribuição sugerida")
    for skill in ("Combate direto", "Pontaria", "Sobrevivência"):
        device.tap_text(skill, exact=False)
    device.tap_text("Criar e iniciar")
    device.wait_for("Acampamento")
    device.wait_for("terreno texturizado e fogueira detalhada", exact=False)
    print(
        f"Personagem {name} criado offline com avatar 2.5D robusto, atributos e habilidades válidos.",
        flush=True,
    )


def verify_navigation(device: Device) -> None:
    device.tap_text("Explorar o mapa da Fronteira")
    device.wait_for("Mapa da Fronteira")
    device.wait_for("Mapa isométrico 2.5D da Fronteira com árvores visíveis, terreno texturizado", exact=False)
    shell("input", "keyevent", "4")
    device.wait_for("Acampamento")

    device.tap_text("Entrar na arena de combate")
    device.wait_for("Arena de treinamento")
    shell("input", "keyevent", "4")
    device.wait_for("Acampamento")

    device.tap_text("Iniciar campanha: O Véu de Cinzas")
    device.wait_for("O Véu de Cinzas")
    device.tap_text("Organizar a evacuação com Iara", exact=False)
    device.locate_text("Convidar Brann Varo", exact=False)
    time.sleep(1.4)
    shell("am", "force-stop", APPLICATION_ID)
    launch()
    device.wait_for("Jornada encontrada")
    device.tap_text("Continuar")
    device.wait_for("Acampamento")
    device.tap_text("Continuar campanha: O Véu de Cinzas")
    device.locate_text("Convidar Brann Varo", exact=False)
    print("Exploração, combate e campanha navegaram offline; ato e decisão foram restaurados.", flush=True)


def run(apk: Path, expected_api: int) -> None:
    if not apk.is_file():
        raise SmokeFailure(f"APK inexistente: {apk}")
    actual_api = shell("getprop", "ro.build.version.sdk").strip()
    if actual_api != str(expected_api):
        raise SmokeFailure(f"API incorreta: esperada {expected_api}, encontrada {actual_api}.")

    adb("install", "-r", str(apk))
    enable_airplane_mode(expected_api)
    launch()
    device = Device()
    device.wait_for("RPG SOLO OFFLINE")

    device.tap_text("Verificar os Módulos 1 a 19")
    passed, total = device.wait_for_checks()
    if passed != total or total < 25:
        raise SmokeFailure(f"Autoverificação incompleta: {passed}/{total} aprovadas.")
    print(f"Autoverificação: {passed}/{total} sistemas aprovados em Android API {actual_api}.", flush=True)

    shell("input", "keyevent", "4")
    device.wait_for("RPG SOLO OFFLINE")
    name = f"RegressaoAPI{expected_api}"
    create_character(device, name)
    before = device.position()
    device.tap_text("Mover para cima")
    blocked = device.position()
    if blocked != before:
        raise SmokeFailure(
            f"O personagem atravessou o pilar: posição inicial {before}, final {blocked}."
        )
    device.wait_for("Movimento bloqueado: um pilar.")
    print(f"Colisão física: o pilar manteve o personagem na posição {blocked}.", flush=True)
    device.tap_text("Mover para a direita")
    after = device.position()
    if after == before:
        raise SmokeFailure(f"O movimento isométrico não alterou a posição {before}.")
    time.sleep(1.4)

    shell("am", "force-stop", APPLICATION_ID)
    launch()
    device.wait_for("Jornada encontrada")
    device.wait_for(name, exact=False)
    device.tap_text("Continuar")
    device.wait_for("Acampamento")
    restored = device.position()
    if restored != after:
        raise SmokeFailure(f"Save perdido após reinício: esperado {after}, restaurado {restored}.")
    print(f"Save SQLite persistiu personagem e posição {restored} após encerrar o processo.", flush=True)
    verify_navigation(device)

    if shell("settings", "get", "global", "airplane_mode_on").strip() != "1":
        raise SmokeFailure("O modo avião foi desativado durante a jornada.")
    print(f"OK: jornada Android API {actual_api} concluída integralmente sem internet.", flush=True)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", required=True, type=Path)
    parser.add_argument("--api-level", required=True, type=int)
    arguments = parser.parse_args()
    try:
        run(arguments.apk, arguments.api_level)
    except (SmokeFailure, subprocess.TimeoutExpired) as error:
        print(f"FALHA: {error}", file=sys.stderr)
        print("Últimos registros Android relevantes:", file=sys.stderr)
        print(adb("logcat", "-d", "-t", "120", check=False), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
