#!/usr/bin/env python3
"""Peek Core Release Cases sheet in Bynfor QA xlsm."""
import re
from collections import Counter
from pathlib import Path

import openpyxl

path = Path(__file__).resolve().parent.parent / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm"
wb = openpyxl.load_workbook(path, data_only=True, keep_vba=True)
ws = wb["Core Release Cases"]

for r in range(1, 5):
    cells = [ws.cell(r, c).value for c in range(1, 27)]
    line = [str(x).strip() if x is not None else "" for x in cells]
    if any(line):
        print("ROW", r, ":", [x for x in line if x])

hdr_row = None
for r in range(1, 10):
    rowvals = [str(ws.cell(r, c).value or "").strip().lower() for c in range(1, 27)]
    if any("case id" in x for x in rowvals):
        hdr_row = r
        hdr = [str(ws.cell(r, c).value or "").strip() for c in range(1, 27)]
        print("HDR_ROW", hdr_row)
        for i, h in enumerate(hdr, start=1):
            if h:
                print(f"  C{i}: {h}")
        break

cases = []
suites = Counter()
groups = Counter()
priorities = Counter()
start = hdr_row + 1 if hdr_row else 4
col_map = {
    str(ws.cell(hdr_row, c).value or "").strip(): c
    for c in range(1, 27)
    if ws.cell(hdr_row, c).value
}


def get(row, name, *alts):
    for n in (name,) + alts:
        if n in col_map:
            v = ws.cell(row, col_map[n]).value
            return str(v).strip() if v is not None else ""
    return ""


for r in range(start, ws.max_row + 1):
    cid = get(r, "Case ID", "Test Case ID", "TC ID") or str(ws.cell(r, 1).value or "").strip()
    if not cid or cid.lower() in ("case id", "total"):
        continue
    title = get(r, "Title", "Test Case Title", "Scenario", "Test Scenario")
    suite = get(r, "Suite", "Module", "Feature Area")
    grp = get(r, "Group", "QA Group", "Release Group")
    pri = get(r, "Priority", "Prio")
    if not re.match(r"^[A-Z]{2,4}[-_]\d+", cid, re.I) and not re.match(r"^TC", cid, re.I):
        if not title and not suite:
            continue
    if not (title or suite):
        continue
    cases.append((cid, suite, grp, pri, title[:70] if title else ""))
    if suite:
        suites[suite] += 1
    if grp:
        groups[grp] += 1
    if pri:
        priorities[pri] += 1

print("\nTOTAL_CASE_ROWS:", len(cases))
print("UNIQUE_CASE_IDS:", len({c[0] for c in cases}))
print("\nSUITES:", len(suites))
for s, n in suites.most_common():
    print(f"  {n:3d}  {s}")
print("\nGROUPS:")
for g, n in groups.most_common():
    print(f"  {n:3d}  {g}")
print("\nPRIORITIES:")
for p, n in priorities.most_common():
    print(f"  {n:3d}  {p}")

print("\nSAMPLE CASES:")
for c in cases[:8]:
    print(" ", c)

# iOS / Android execution row counts
for sheet in ("iOS Execution", "Android Execution"):
    w = wb[sheet]
    n = 0
    for r in range(2, w.max_row + 1):
        v = w.cell(r, 1).value
        if v and str(v).strip():
            n += 1
    print(f"\n{sheet} non-empty col-A rows (approx):", n)

wb.close()