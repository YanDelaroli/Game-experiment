#!/usr/bin/env python3
"""Valida orçamento, transparência e formatos dos recursos offline isométricos."""

from __future__ import annotations

import sys
import struct
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MEDIA = ROOT / "core/media/src/main/res"

IMAGES = {
    "atlas_adventurers.webp",
    "atlas_foliage.webp",
    "atlas_landmarks.webp",
    "atlas_terrain_materials.webp",
    "campaign_veil_of_ashes.webp",
    "companions_atlas.webp",
    "sprite_adventurer.webp",
    "sprite_campfire.webp",
    "sprite_raider.webp",
    "sprite_mirefang.webp",
}

ATLAS_GRIDS = {
    "atlas_adventurers.webp": (3, 4, 768, 1152),
    "atlas_foliage.webp": (2, 2, 768, 768),
    "atlas_landmarks.webp": (2, 2, 1152, 768),
    "atlas_terrain_materials.webp": (3, 2, 768, 512),
}

TRANSPARENT_IMAGES = {
    "atlas_adventurers.webp",
    "atlas_foliage.webp",
    "atlas_landmarks.webp",
    "sprite_campfire.webp",
}

AUDIO = {
    "cue_step.wav": (0.15, 0.30),
    "cue_melee.wav": (0.30, 0.45),
    "cue_ranged.wav": (0.25, 0.40),
    "cue_magic.wav": (0.55, 0.70),
    "cue_decision.wav": (0.48, 0.62),
    "cue_failure.wav": (0.45, 0.60),
}

AMBIENT = "ambient_veil.ogg"
MAX_PACK_BYTES = 900_000


def fail(message: str) -> None:
    raise AssertionError(message)


def verify_webp(path: Path) -> None:
    data = path.read_bytes()
    if len(data) < 1_000:
        fail(f"Imagem vazia ou pequena demais: {path.name}")
    if data[:4] != b"RIFF" or data[8:12] != b"WEBP":
        fail(f"Cabeçalho WebP inválido: {path.name}")
    if path.name not in ATLAS_GRIDS and path.name not in TRANSPARENT_IMAGES:
        return
    if len(data) < 30:
        fail(f"Cabeçalho WebP truncado: {path.name}")
    chunk = data[12:16]
    if chunk == b"VP8X":
        width = int.from_bytes(data[24:27], "little") + 1
        height = int.from_bytes(data[27:30], "little") + 1
        has_alpha = bool(data[20] & 0x10)
    elif chunk == b"VP8 " and data[23:26] == b"\x9d\x01\x2a":
        width = struct.unpack_from("<H", data, 26)[0] & 0x3FFF
        height = struct.unpack_from("<H", data, 28)[0] & 0x3FFF
        has_alpha = False
    else:
        fail(f"Cabeçalho WebP não suportado: {path.name}")
    if path.name in TRANSPARENT_IMAGES and not has_alpha:
        fail(f"Imagem isométrica sem transparência alfa: {path.name}")
    if path.name == "atlas_terrain_materials.webp" and has_alpha:
        fail("A textura do terreno precisa permanecer completamente opaca.")
    if path.name == "sprite_campfire.webp" and (width, height) != (384, 352):
        fail(f"Dimensões inesperadas na fogueira: {width}x{height}")
    if path.name not in ATLAS_GRIDS:
        return
    columns, rows, expected_width, expected_height = ATLAS_GRIDS[path.name]
    if (width, height) != (expected_width, expected_height):
        fail(f"Dimensões inesperadas em {path.name}: {width}x{height}")
    if width % columns or height % rows:
        fail(f"Grade do atlas não é divisível: {path.name}")


def verify_wave(path: Path, duration_range: tuple[float, float]) -> None:
    with wave.open(str(path), "rb") as source:
        if source.getnchannels() != 1:
            fail(f"Áudio não é mono: {path.name}")
        if source.getsampwidth() != 2:
            fail(f"Áudio não usa PCM 16-bit: {path.name}")
        if source.getframerate() != 22_050:
            fail(f"Taxa inesperada: {path.name}")
        duration = source.getnframes() / source.getframerate()
    if not duration_range[0] <= duration <= duration_range[1]:
        fail(f"Duração inesperada em {path.name}: {duration:.2f}s")


def verify_ogg(path: Path) -> None:
    data = path.read_bytes()
    if not data.startswith(b"OggS"):
        fail(f"Cabeçalho Ogg inválido: {path.name}")
    identification = data.find(b"\x01vorbis")
    if identification < 0 or identification + 16 > len(data):
        fail(f"Identificação Vorbis ausente: {path.name}")
    channels = data[identification + 11]
    sample_rate = struct.unpack_from("<I", data, identification + 12)[0]
    if channels != 1 or sample_rate != 22_050:
        fail(f"Formato Vorbis inesperado: {channels} canal(is), {sample_rate} Hz")

    offset = 0
    last_granule = 0
    while offset < len(data):
        if data[offset:offset + 4] != b"OggS" or offset + 27 > len(data):
            fail(f"Página Ogg inválida em {path.name}")
        granule = struct.unpack_from("<Q", data, offset + 6)[0]
        segment_count = data[offset + 26]
        table_end = offset + 27 + segment_count
        if table_end > len(data):
            fail(f"Tabela Ogg truncada em {path.name}")
        body_size = sum(data[offset + 27:table_end])
        offset = table_end + body_size
        if offset > len(data):
            fail(f"Página Ogg truncada em {path.name}")
        if granule != 0xFFFFFFFFFFFFFFFF:
            last_granule = max(last_granule, granule)
    duration = last_granule / sample_rate
    if not 17.5 <= duration <= 18.5:
        fail(f"Duração inesperada em {path.name}: {duration:.2f}s")


def main() -> int:
    image_dir = MEDIA / "drawable-nodpi"
    audio_dir = MEDIA / "raw"
    for name in sorted(IMAGES):
        path = image_dir / name
        if not path.is_file():
            fail(f"Imagem ausente: {name}")
        verify_webp(path)
    for name, limits in sorted(AUDIO.items()):
        path = audio_dir / name
        if not path.is_file():
            fail(f"Áudio ausente: {name}")
        verify_wave(path, limits)

    ambient = audio_dir / AMBIENT
    if not ambient.is_file():
        fail(f"Áudio ausente: {AMBIENT}")
    verify_ogg(ambient)

    files = [image_dir / name for name in IMAGES]
    files += [audio_dir / name for name in AUDIO]
    files.append(ambient)
    total = sum(path.stat().st_size for path in files)
    if total > MAX_PACK_BYTES:
        fail(f"Pacote de mídia excede {MAX_PACK_BYTES} bytes: {total}")
    print(f"OK: {len(IMAGES)} imagens + {len(AUDIO) + 1} áudios, {total} bytes")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except AssertionError as error:
        print(f"Falha: {error}", file=sys.stderr)
        raise SystemExit(1)
