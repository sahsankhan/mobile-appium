#!/usr/bin/env python3
"""Analyze Bynfor mobile QA xlsm: sheet names, modules, case counts."""
import json
import base64
import re
import sys
from pathlib import Path

import openpyxl

AGENT_JSON = Path(
    r"C:\Users\DC\.cursor\projects\c-Users-DC-Downloads-mobile-appium\agent-tools\b58bcca4-e19a-41f5-97fe-7c16d2f15c6c.txt"
)
OUT_XLSM = Path(__file__).resolve().parent.parent / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm"


def load_workbook_path() -> Path:
    if OUT_XLSM.exists():
        return OUT_XLSM
    if not AGENT_JSON.exists():
        raise SystemExit(f"Missing download: {AGENT_JSON}")
    data = json.loads(AGENT_JSON.read_text(encoding="utf-8"))
    OUT_XLSM.parent.mkdir(parents=True, exist_ok=True)
    OUT_XLSM.write_bytes(base64.b64decode(data["base64"]))
    return OUT_XLSM


def row_texts(row) -> list[str]:
    return [str(c.value).strip() if c.value is not None else "" for c in row]


def looks_like_header(cells: list[str]) -> bool:
    joined = " ".join(cells).lower()
    hints = ("test case", "tc id", "case id", "scenario", "module", "test id", "steps", "expected")
    return sum(1 for h in hints if h in joined) >= 2


def count_data_rows(ws, header_row: int | None) -> int:
    start = (header_row + 1) if header_row else 1
    count = 0
    for r in range(start, ws.max_row + 1):
        cells = row_texts(ws[r])
        if not any(cells):
            continue
        # Skip section headers that are single filled cell
        non_empty = [c for c in cells if c]
        if len(non_empty) == 1 and len(non_empty[0]) < 80:
            continue
        # Likely test row if first cols have id-like or numeric content
        first = cells[0] if cells else ""
        if re.match(r"^(TC[-_]?\d+|\d+[\.\)]|MOB[-_]?|BYF[-_]?\d+)", first, re.I):
            count += 1
            continue
        if cells[0] and cells[1]:  # id + title pattern
            count += 1
            continue
        if len(non_empty) >= 3:
            count += 1
    return count


def find_mobile_sheet(wb) -> str | None:
    for name in wb.sheetnames:
        if "mobile" in name.lower():
            return name
    return None


def detect_module_column(header: list[str]) -> int | None:
    for i, h in enumerate(header):
        hl = h.lower()
        if hl in ("module", "area", "feature", "section", "component", "screen"):
            return i
        if "module" in hl or "feature" in hl:
            return i
    return None


def main():
    path = load_workbook_path()
    wb = openpyxl.load_workbook(path, read_only=True, data_only=True, keep_vba=True)
    print("FILE:", path.name)
    print("SHEETS:", len(wb.sheetnames))
    for s in wb.sheetnames:
        print(" -", s)

    mobile = find_mobile_sheet(wb)
    if not mobile:
        # fallback: sheet with most rows
        mobile = max(wb.sheetnames, key=lambda n: wb[n].max_row)

    ws = wb[mobile]
    print("\nMOBILE_SHEET:", mobile)
    print("MAX_ROW:", ws.max_row, "MAX_COL:", ws.max_column)

    # Find header row (first 15 rows)
    header_row_idx = None
    header_cells: list[str] = []
    for r in range(1, min(16, ws.max_row + 1)):
        cells = row_texts(ws[r])
        if looks_like_header(cells):
            header_row_idx = r
            header_cells = cells
            break
    if header_row_idx:
        print("HEADER_ROW:", header_row_idx)
        print("COLUMNS:", [c for c in header_cells if c][:20])

    mod_col = detect_module_column(header_cells) if header_cells else None

    # Count cases + modules
    modules: dict[str, int] = {}
    case_count = 0
    start = (header_row_idx + 1) if header_row_idx else 1

    for r in range(start, ws.max_row + 1):
        cells = row_texts(ws[r])
        if not any(cells):
            continue
        non_empty = [c for c in cells if c]
        if len(non_empty) == 1 and len(non_empty[0]) < 100 and not non_empty[0][0].isdigit():
            # subsection title — treat as module name
            module_hint = non_empty[0]
            if mod_col is None:
                current_module = module_hint
            continue

        is_case = False
        first = cells[0] if cells else ""
        if re.match(r"^(TC[-_]?\d+|\d+[\.\)]|MOB[-_]?|BYF[-_]?\d+)", first, re.I):
            is_case = True
        elif len(non_empty) >= 3 and (cells[0] or cells[1]):
            is_case = True

        if not is_case:
            continue

        case_count += 1
        mod_name = "Unspecified"
        if mod_col is not None and mod_col < len(cells) and cells[mod_col]:
            mod_name = cells[mod_col]
        elif mod_col is None and len(cells) > 1:
            # try column B or C as module
            for idx in (1, 2, 3):
                if idx < len(cells) and cells[idx] and len(cells[idx]) < 60:
                    if not re.match(r"^(verify|check|user|tap|enter)", cells[idx], re.I):
                        mod_name = cells[idx]
                        break
        modules[mod_name] = modules.get(mod_name, 0) + 1

    print("\nTOTAL_CASES_ESTIMATE:", case_count)

    # Per-sheet counts
    print("\nPER_SHEET_ROW_COUNTS (non-empty rows after row 1):")
    for name in wb.sheetnames:
        w = wb[name]
        n = sum(1 for r in range(2, w.max_row + 1) if any(row_texts(w[r])))
        print(f"  {name}: {n}")

    print("\nMODULES (from mobile sheet):")
    for mod, cnt in sorted(modules.items(), key=lambda x: (-x[1], x[0])):
        print(f"  {cnt:4d}  {mod}")

    wb.close()


if __name__ == "__main__":
    main()