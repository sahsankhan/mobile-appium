#!/usr/bin/env python3
"""Print Android Execution rows for one Suite name."""
import sys
from pathlib import Path

import openpyxl

path = Path(__file__).resolve().parent.parent / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm"
suite = sys.argv[1] if len(sys.argv) > 1 else "Account & Onboarding"

wb = openpyxl.load_workbook(path, data_only=True)
ws = wb["Android Execution"]
print("Suite:", suite)
print("Case ID\tPriority\tStatus\tObjective")
for r in range(4, ws.max_row + 1):
    if ws.cell(r, 2).value != suite:
        continue
    cid = ws.cell(r, 1).value
    if not cid or not str(cid).startswith("MOB-RR"):
        continue
    print(
        f"{cid}\t{ws.cell(r, 3).value}\t{ws.cell(r, 18).value}\t"
        f"{str(ws.cell(r, 7).value or '')[:100]}"
    )
wb.close()