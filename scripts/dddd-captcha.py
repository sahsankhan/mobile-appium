#!/usr/bin/env python3
"""Case-aware ddddocr helper for Bynfor CAPTCHA images."""
import sys

import ddddocr


def main() -> int:
    if len(sys.argv) != 2:
        print("usage: dddd-captcha.py <input.png>", file=sys.stderr)
        return 2
    ocr = ddddocr.DdddOcr(show_ad=False, beta=True)
    with open(sys.argv[1], "rb") as handle:
        print(ocr.classification(handle.read()))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
