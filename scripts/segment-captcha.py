#!/usr/bin/env python3
"""OCR a Bynfor CAPTCHA by splitting cleaned glyphs and reading one character at a time."""
from __future__ import annotations

import subprocess
import sys
import tempfile
from pathlib import Path

from PIL import Image, ImageFilter


WHITELIST = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"


def preprocess(path: str) -> Image.Image:
    src = Image.open(path).convert("L")
    scaled = src.resize((src.size[0] * 4, src.size[1] * 4), Image.LANCZOS)
    binary = scaled.point(lambda p: 0 if p < 110 else 255)
    return binary.filter(ImageFilter.MinFilter(3)).filter(ImageFilter.MaxFilter(3))


def segments(prep: Image.Image) -> list[tuple[int, int]]:
    width, height = prep.size
    cols = [
        sum(1 for y in range(height) if prep.getpixel((x, y)) < 128) for x in range(width)
    ]
    found: list[tuple[int, int]] = []
    in_seg = False
    start = 0
    for x, ink in enumerate(cols):
        if ink > 3 and not in_seg:
            start = x
            in_seg = True
        elif ink <= 3 and in_seg:
            found.append((start, x))
            in_seg = False
    if in_seg:
        found.append((start, width))
    merged: list[tuple[int, int]] = []
    for start, end in found:
        if merged and start - merged[-1][1] < 18:
            merged[-1] = (merged[-1][0], end)
        else:
            merged.append((start, end))
    return [(start, end) for start, end in merged if end - start >= 10]


def ocr_char(image: Image.Image) -> str:
    with tempfile.NamedTemporaryFile(suffix=".png", delete=False) as tmp:
        image.save(tmp.name)
        path = tmp.name
    try:
        out = subprocess.check_output(
            [
                "tesseract",
                path,
                "stdout",
                "-l",
                "eng",
                "--psm",
                "10",
                "-c",
                f"tessedit_char_whitelist={WHITELIST}",
            ],
            stderr=subprocess.DEVNULL,
        )
        return out.decode().strip().replace(" ", "")
    finally:
        Path(path).unlink(missing_ok=True)


def read_segmented(path: str) -> str:
    prep = preprocess(path)
    width, height = prep.size
    chars: list[str] = []
    for start, end in segments(prep):
        glyph = prep.crop((max(0, start - 6), 0, min(width, end + 6), height))
        pad = Image.new("L", (glyph.size[0] + 30, height + 30), 255)
        pad.paste(glyph, (15, 15))
        text = ocr_char(pad)
        if len(text) != 1:
            return ""
        chars.append(text)
    code = "".join(chars)
    if 6 <= len(code) <= 10:
        return code
    return ""


def main() -> int:
    if len(sys.argv) != 2:
        print("usage: segment-captcha.py <input.png>", file=sys.stderr)
        return 2
    print(read_segmented(sys.argv[1]))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
