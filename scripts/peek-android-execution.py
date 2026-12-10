#!/usr/bin/env python3
"""Analyze Android Execution sheet only (no dashboard totals)."""
import re
from collections import Counter
from pathlib import Path

import openpyxl

path = Path(__file__).resolve().parent.parent / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm"
wb = openpyxl.load_workbook(path, data_only=True, keep_vba=True)
ws = wb["Android Execution"]

print("SHEET: Android Execution")
print("max_row:", ws.max_row, "max_col:", ws.max_column)
print()

# Dump first 8 rows to find headers
for r in range(1, 12):
    row = []
    for c in range(1, min(ws.max_column + 1, 35)):
        v = ws.cell(r, c).value
        if v is not None and str(v).strip():
            row.append((c, str(v).strip()[:80]))
    if row:
        print(f"R{r}:", row)

# Header row: col A is case id (labeled "f" on this sheet); MOB-RR-* starts row 4
hdr_row = 3
for r in range(1, 15):
    vals = [str(ws.cell(r, c).value or "").strip().lower() for c in range(1, 35)]
    if "suite" in vals and "status" in vals:
        hdr_row = r
        break

hdr = [str(ws.cell(hdr_row, c).value or "").strip() for c in range(1, ws.max_column + 1)]
col_map = {h: i for i, h in enumerate(hdr, start=1) if h}
print("\nHEADER_ROW:", hdr_row)
for c in range(1, ws.max_column + 1):
    h = hdr[c - 1] if c - 1 < len(hdr) else ""
    if h:
        print(f"  C{c}: {h}")

def col(row, *names):
    for n in names:
        if n in col_map:
            v = ws.cell(row, col_map[n]).value
            if v is not None:
                return str(v).strip()
    return ""


cases = []
statuses = Counter()
suites = Counter()
groups = Counter()
seen_ids = set()
dup_ids = []

for r in range(hdr_row + 1, ws.max_row + 1):
    cid = str(ws.cell(r, 1).value or "").strip()
    if not cid:
        continue
    low = cid.lower()
    if low in ("case id", "total", "summary") or cid.startswith("="):
        continue
  # MOB-RR-### pattern
    if not re.match(r"^MOB[-_]RR[-_]\d+", cid, re.I):
        continue
    if cid in seen_ids:
        dup_ids.append((r, cid))
    seen_ids.add(cid)

    suite = col(r, "Suite", "Module")
    grp = col(r, "Group", "QA Group")
    status = col(r, "Status", "Execution Status", "Android Status", "Result", "Test Result")
    prio = col(r, "Priority")
    obj = col(r, "Objective", "Title")[:60]

    cases.append((cid, suite, grp, prio, status, r))
    if suite:
        suites[suite] += 1
    if grp:
        groups[grp] += 1
    if status:
        statuses[status] += 1
    else:
        statuses["(blank status)"] += 1

print("\n--- FROM ANDROID EXECUTION TAB ONLY ---")
print("DATA_ROWS (MOB-RR-*):", len(cases))
print("UNIQUE_CASE_IDS:", len(seen_ids))
if dup_ids:
    print("DUPLICATE_IDS:", dup_ids[:10], f"... total {len(dup_ids)}")

print("\nSTATUS (Android Execution):")
for s, n in statuses.most_common():
    print(f"  {n:4d}  {s}")

print("\nSUITES:")
for s, n in suites.most_common():
    print(f"  {n:3d}  {s}")

print("\nGROUPS:")
for g, n in groups.most_common():
    print(f"  {n:3d}  {g}")

# Rows that look like data but non-MOB id
other_rows = 0
for r in range(hdr_row + 1, ws.max_row + 1):
    a = str(ws.cell(r, 1).value or "").strip()
    if a and not re.match(r"^MOB", a, re.I) and a.lower() not in ("case id", "total"):
        if any(ws.cell(r, c).value for c in range(2, 8)):
            other_rows += 1
print("\nNon-MOB-prefixed rows with data in cols B-G:", other_rows)

print("\nFIRST 5 Android rows:")
for c in cases[:5]:
    print(" ", c)
print("\nLAST 3 Android rows:")
for c in cases[-3:]:
    print(" ", c)

wb.close()