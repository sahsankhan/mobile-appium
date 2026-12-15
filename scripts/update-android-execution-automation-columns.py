#!/usr/bin/env python3
"""Add/fill Automated + Automated By on Android Execution tab."""
from pathlib import Path

import openpyxl

ROOT = Path(__file__).resolve().parent.parent
XLSM = ROOT / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm"
SHEET = "Android Execution"
COL_AUTOMATED = 33
COL_ASSIGNEE = 34
HEADER_AUTOMATED = "Automated"

# Case IDs with Cucumber automation in bynfor-v3-mobile-automation (repo scan)
AUTOMATED_IDS = {
    "MOB-RR-001",
    "MOB-RR-002",
    "MOB-RR-003",
    "MOB-RR-004",
    "MOB-RR-005",
    "MOB-RR-006",
    "MOB-RR-007",
    "MOB-RR-008",
    "MOB-RR-172",
    "MOB-RR-009",
    "MOB-RR-010",
    "MOB-RR-011",
    "MOB-RR-012",
    "MOB-RR-013",
    "MOB-RR-014",
    "MOB-RR-015",
    "MOB-RR-016",
    "MOB-RR-017",
    "MOB-RR-018",
    "MOB-RR-019",
    "MOB-RR-020",
    "MOB-RR-129",
    "MOB-RR-130",
    "MOB-RR-131",
    "MOB-RR-132",
    "MOB-RR-133",
    "MOB-RR-134",
    "MOB-RR-135",
    "MOB-RR-136",
    "MOB-RR-137",
    "MOB-RR-138",
    "MOB-RR-139",
    "MOB-RR-140",
    "MOB-RR-174",
    "MOB-RR-175",
    "MOB-RR-176",
    "MOB-RR-177",
    "MOB-RR-178",
    "MOB-RR-179",
    "MOB-RR-180",
    "MOB-RR-181",
    "MOB-RR-182",
    "MOB-RR-183",
    "MOB-RR-184",
    "MOB-RR-185",
    "MOB-RR-186",
    "MOB-RR-187",
    "MOB-RR-188",
    "MOB-RR-189",
    "MOB-RR-190",
    "MOB-RR-191",
    "MOB-RR-192",
    "MOB-RR-193",
    "MOB-RR-031",
    "MOB-RR-034",
    "MOB-RR-036",
    "MOB-RR-039",
    "MOB-RR-042",
    "MOB-RR-043",
    "MOB-RR-045",
    "MOB-RR-046",
    "MOB-RR-052",
    "MOB-RR-063",
    "MOB-RR-064",
    "MOB-RR-065",
    "MOB-RR-090",
    "MOB-RR-091",
    "MOB-RR-092",
    "MOB-RR-093",
    "MOB-RR-094",
    "MOB-RR-095",
    "MOB-RR-151",
    "MOB-RR-152",
    "MOB-RR-153",
    "MOB-RR-154",
    "MOB-RR-155",
    "MOB-RR-156",
    "MOB-RR-157",
    "MOB-RR-158",
    "MOB-RR-159",
    "MOB-RR-160",
    "MOB-RR-161",
    "MOB-RR-162",
}


def main() -> None:
    wb = openpyxl.load_workbook(XLSM, keep_vba=True)
    ws = wb[SHEET]
    ws.cell(3, COL_AUTOMATED, HEADER_AUTOMATED)
    filled = 0
    for r in range(4, ws.max_row + 1):
        case_id = ws.cell(r, 1).value
        if not case_id or not str(case_id).startswith("MOB-RR"):
            continue
        cid = str(case_id).strip()
        if cid in AUTOMATED_IDS:
            ws.cell(r, COL_AUTOMATED, "Yes")
            filled += 1
        else:
            ws.cell(r, COL_AUTOMATED, "No")
    wb.save(XLSM)
    wb.close()
    print(f"Updated {XLSM.name}: {filled} rows Automated=Yes (Assignee unchanged — run assign-android-execution-assignees.py)")


if __name__ == "__main__":
    main()