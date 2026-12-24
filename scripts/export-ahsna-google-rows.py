#!/usr/bin/env python3
"""Print AG:AH row numbers for Ahsan commerce case IDs (paste into Google Sheets batch)."""
import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
IDS = [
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
]
xml = zipfile.ZipFile(ROOT / "docs" / "Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm").read("xl/worksheets/sheet5.xml").decode(
    "utf-8", errors="ignore"
)
for cid in IDS:
    i = xml.find(f"><is><t>{cid}</t>")
    if i < 0:
        print(cid, "NOT FOUND")
        continue
    chunk = xml[max(0, i - 120) : i]
    m = re.findall(r'<c r="A(\d+)"', chunk)
    print(f"AG{m[-1]}:AH{m[-1]}  {cid}")