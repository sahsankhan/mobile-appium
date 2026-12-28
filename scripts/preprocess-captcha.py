#!/usr/bin/env python3
"""Scale and clean a Bynfor CAPTCHA PNG so Tesseract can read strike-through glyphs."""
import sys
from pathlib import Path

from PIL import Image, ImageFilter


def main() -> int:
    if len(sys.argv) != 3:
        print("usage: preprocess-captcha.py <input.png> <output.png>", file=sys.stderr)
        return 2
    src = Image.open(sys.argv[1]).convert("L")
    scaled = src.resize((src.size[0] * 4, src.size[1] * 4), Image.LANCZOS)
    binary = scaled.point(lambda p: 0 if p < 110 else 255)
    cleaned = binary.filter(ImageFilter.MinFilter(3)).filter(ImageFilter.MaxFilter(3))
    Path(sys.argv[2]).parent.mkdir(parents=True, exist_ok=True)
    cleaned.save(sys.argv[2])
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
