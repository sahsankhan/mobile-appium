#!/usr/bin/env python3
"""
Split Android Execution MOB-RR-* rows between Ahsan Khan and Bobby (~50/50).

Complex cases skew to Bobby (~68% of the top complexity pool); Ahsan keeps the rest
including ~32% of complex items and half of simpler work.

Writes column AG / 34 "Assignee" on docs/Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm.
"""
from __future__ import annotations

import re
from collections import Counter
from pathlib import Path

import openpyxl

ROOT = Path(__file__).resolve().parent.parent
XLSM = ROOT / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm"
SHEET = "Android Execution"
HDR_ROW = 3
COL_CASE_ID = 1
COL_ASSIGNEE = 34

AHSAN = "Ahsan Khan"
BOBBY = "Bobby"

COMPLEX_SUITE_HINTS = (
    "seller",
    "sealed bid",
    "auction",
    "finance",
    "wallet",
    "payout",
    "referral",
    "distributor",
    "offer",
    "returns",
    "refund",
    "tax",
)
COMPLEX_OBJECTIVE_KEYWORDS = (
    "stripe",
    "payment",
    "3ds",
    "avalara",
    "escrow",
    "commission",
    "counter",
    "accept",
    "approval",
    "admin",
    "payout",
    "settlement",
    "tie-break",
    "immutable",
    "multi-seller",
    "duplicate",
)


def complexity_score(
    *,
    priority: str,
    group: str,
    suite: str,
    objective: str,
    automated: str,
) -> int:
    score = 0
    if priority == "P0":
        score += 2
    elif priority == "P1":
        score += 1
    if "G2" in group:
        score += 2
    if "G4" in group:
        score += 2
    suite_l = suite.lower()
    if any(hint in suite_l for hint in COMPLEX_SUITE_HINTS):
        score += 1
    obj_l = objective.lower()
    score += min(3, sum(1 for kw in COMPLEX_OBJECTIVE_KEYWORDS if kw in obj_l))
    if automated.lower() == "yes":
        score -= 1
    return score


def assign_cases(case_rows: dict[str, dict]) -> dict[str, str]:
    items = []
    for cid, meta in case_rows.items():
        items.append(
            {
                "id": cid,
                "score": complexity_score(
                    priority=meta["priority"],
                    group=meta["group"],
                    suite=meta["suite"],
                    objective=meta["objective"],
                    automated=meta["automated"],
                ),
            }
        )
    items.sort(key=lambda x: (-x["score"], x["id"]))

    n = len(items)
    target_bobby = (n + 1) // 2
    target_ahsan = n // 2
    cut = int(n * 0.45)
    complex_pool = items[:cut]
    simple_pool = items[cut:]
    bobby_complex_slots = int(len(complex_pool) * 0.68 + 0.5)

    assignment: dict[str, str] = {}
    for entry in complex_pool[:bobby_complex_slots]:
        assignment[entry["id"]] = BOBBY
    for entry in complex_pool[bobby_complex_slots:]:
        assignment[entry["id"]] = AHSAN

    for entry in simple_pool:
        bobby_count = sum(1 for v in assignment.values() if v == BOBBY)
        ahsan_count = sum(1 for v in assignment.values() if v == AHSAN)
        if bobby_count < target_bobby and ahsan_count >= target_ahsan:
            assignment[entry["id"]] = BOBBY
        elif ahsan_count < target_ahsan and bobby_count >= target_bobby:
            assignment[entry["id"]] = AHSAN
        elif bobby_count <= ahsan_count and bobby_count < target_bobby:
            assignment[entry["id"]] = BOBBY
        else:
            assignment[entry["id"]] = AHSAN

    return assignment


def load_sheet(ws: openpyxl.worksheet.worksheet.Worksheet) -> tuple[dict[str, dict], dict[str, list[int]]]:
    case_meta: dict[str, dict] = {}
    rows_by_id: dict[str, list[int]] = {}
    for r in range(HDR_ROW + 1, ws.max_row + 1):
        cid = str(ws.cell(r, COL_CASE_ID).value or "").strip()
        if not re.match(r"^MOB-RR-", cid, re.I):
            continue
        rows_by_id.setdefault(cid, []).append(r)
        if cid in case_meta:
            continue
        case_meta[cid] = {
            "suite": str(ws.cell(r, 2).value or "").strip(),
            "priority": str(ws.cell(r, 3).value or "").strip(),
            "group": str(ws.cell(r, 4).value or "").strip(),
            "objective": str(ws.cell(r, 7).value or ""),
            "automated": str(ws.cell(r, 33).value or "").strip(),
        }
    return case_meta, rows_by_id


def print_summary(
    assignment: dict[str, str],
    case_meta: dict[str, dict],
) -> None:
    by_person = Counter(assignment.values())
    print(f"Assignees: {dict(by_person)} (unique cases: {len(assignment)})")

    scored = [
        (cid, complexity_score(
            priority=case_meta[cid]["priority"],
            group=case_meta[cid]["group"],
            suite=case_meta[cid]["suite"],
            objective=case_meta[cid]["objective"],
            automated=case_meta[cid]["automated"],
        ))
        for cid in assignment
    ]
    for threshold in (5, 4, 3):
        bobby_hi = sum(
            1 for cid, s in scored if assignment[cid] == BOBBY and s >= threshold
        )
        ahsan_hi = sum(
            1 for cid, s in scored if assignment[cid] == AHSAN and s >= threshold
        )
        print(f"  complexity score >= {threshold}: Bobby {bobby_hi}, Ahsan {ahsan_hi}")

    for person in (BOBBY, AHSAN):
        suites = Counter(
            case_meta[cid]["suite"] for cid, who in assignment.items() if who == person
        )
        print(f"\n{person} — top suites:")
        for suite, count in suites.most_common(8):
            print(f"    {count:3d}  {suite}")


def main() -> None:
    wb = openpyxl.load_workbook(XLSM, keep_vba=True)
    ws = wb[SHEET]
    case_meta, rows_by_id = load_sheet(ws)
    assignment = assign_cases(case_meta)

    updated_rows = 0
    for cid, rows in rows_by_id.items():
        who = assignment[cid]
        for r in rows:
            ws.cell(r, COL_ASSIGNEE, who)
            updated_rows += 1

    wb.save(XLSM)
    wb.close()
    print(f"Updated {updated_rows} rows on {XLSM.name} ({SHEET})")
    print_summary(assignment, case_meta)


if __name__ == "__main__":
    main()