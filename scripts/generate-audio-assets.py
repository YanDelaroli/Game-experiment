#!/usr/bin/env python3
"""Gera localmente a trilha e os efeitos PCM originais do Módulo 15."""

from __future__ import annotations

import math
import random
import shutil
import struct
import subprocess
import tempfile
import wave
from pathlib import Path

RATE = 22_050
PEAK = 0.82
OUTPUT = Path(__file__).resolve().parents[1] / "core/media/src/main/res/raw"


def clamp(value: float) -> float:
    return max(-1.0, min(1.0, value))


def envelope(time: float, duration: float, attack: float = 0.02, release: float = 0.18) -> float:
    start = min(1.0, time / max(attack, 0.001))
    end = min(1.0, (duration - time) / max(release, 0.001))
    return max(0.0, min(start, end))


def write_wave_path(path: Path, duration: float, source) -> None:
    frames = bytearray()
    count = round(duration * RATE)
    for index in range(count):
        time = index / RATE
        sample = int(clamp(source(time, duration)) * PEAK * 32767)
        frames.extend(struct.pack("<h", sample))
    with wave.open(str(path), "wb") as target:
        target.setnchannels(1)
        target.setsampwidth(2)
        target.setframerate(RATE)
        target.writeframes(frames)


def write_wave(name: str, duration: float, source) -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)
    write_wave_path(OUTPUT / name, duration, source)


def write_ambient_ogg() -> None:
    OUTPUT.mkdir(parents=True, exist_ok=True)
    ffmpeg = shutil.which("ffmpeg")
    if ffmpeg is None:
        raise RuntimeError("ffmpeg é necessário para regenerar ambient_veil.ogg")
    with tempfile.TemporaryDirectory(prefix=".ambient-", dir=OUTPUT) as directory:
        source = Path(directory) / "ambient.wav"
        write_wave_path(source, 18.0, ambient)
        subprocess.run(
            [
                ffmpeg,
                "-hide_banner",
                "-loglevel", "error",
                "-y",
                "-i", str(source),
                "-map_metadata", "-1",
                "-fflags", "+bitexact",
                "-flags:a", "+bitexact",
                "-c:a", "libvorbis",
                "-q:a", "4",
                str(OUTPUT / "ambient_veil.ogg"),
            ],
            check=True,
        )


def ambient(time: float, duration: float) -> float:
    fade = min(1.0, time / 1.5, (duration - time) / 1.5)
    pulse = 0.72 + 0.28 * math.sin(2 * math.pi * time / 7.5) ** 2
    drone = (
        math.sin(2 * math.pi * 73.42 * time) * 0.11
        + math.sin(2 * math.pi * 110.0 * time + 0.4) * 0.07
        + math.sin(2 * math.pi * 146.83 * time + 1.1) * 0.045
    )
    air = math.sin(2 * math.pi * 0.13 * time) * math.sin(2 * math.pi * 220.0 * time) * 0.018
    bells = 0.0
    for start, frequency in ((2.0, 293.66), (6.5, 349.23), (11.0, 261.63), (15.0, 220.0)):
        local = time - start
        if 0.0 <= local < 2.7:
            bells += math.sin(2 * math.pi * frequency * local) * math.exp(-local * 1.8) * 0.075
            bells += math.sin(2 * math.pi * frequency * 2.01 * local) * math.exp(-local * 2.4) * 0.025
    return fade * (drone * pulse + air + bells)


def step(time: float, duration: float) -> float:
    rng = random.Random(1500 + int(time * RATE))
    falloff = math.exp(-time * 24.0)
    return falloff * (math.sin(2 * math.pi * 92 * time) * 0.48 + (rng.random() * 2 - 1) * 0.12)


def melee(time: float, duration: float) -> float:
    progress = time / duration
    frequency = 1100 - progress * 760
    hiss = math.sin(2 * math.pi * frequency * time) * (1.0 - progress) * 0.32
    impact = math.sin(2 * math.pi * 105 * time) * math.exp(-time * 18.0) * 0.48
    return envelope(time, duration, 0.004, 0.12) * (hiss + impact)


def ranged(time: float, duration: float) -> float:
    twang = math.sin(2 * math.pi * (280 + 90 * math.sin(time * 40)) * time)
    whistle = math.sin(2 * math.pi * (900 - time * 1200) * time)
    return envelope(time, duration, 0.003, 0.16) * (twang * 0.28 + whistle * 0.22)


def magic(time: float, duration: float) -> float:
    rise = 280 + 760 * (time / duration)
    shimmer = math.sin(2 * math.pi * rise * time) * 0.20
    fifth = math.sin(2 * math.pi * rise * 1.5 * time + 0.5) * 0.13
    return envelope(time, duration, 0.03, 0.24) * (shimmer + fifth)


def decision(time: float, duration: float) -> float:
    note = 293.66 if time < duration * 0.46 else 440.0
    local = time if time < duration * 0.46 else time - duration * 0.46
    return math.sin(2 * math.pi * note * local) * math.exp(-local * 6.0) * 0.34


def failure(time: float, duration: float) -> float:
    frequency = 210 - 95 * (time / duration)
    return envelope(time, duration, 0.008, 0.22) * math.sin(2 * math.pi * frequency * time) * 0.38


def main() -> None:
    write_ambient_ogg()
    write_wave("cue_step.wav", 0.22, step)
    write_wave("cue_melee.wav", 0.38, melee)
    write_wave("cue_ranged.wav", 0.34, ranged)
    write_wave("cue_magic.wav", 0.62, magic)
    write_wave("cue_decision.wav", 0.55, decision)
    write_wave("cue_failure.wav", 0.52, failure)


if __name__ == "__main__":
    main()
