"""Turn TestNG results into a GitHub job summary table plus one error annotation per failed test."""
import os
import sys
import xml.etree.ElementTree as ET

path = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports/testng-results.xml"
if not os.path.exists(path):
    print(f"::warning::No TestNG results at {path} (build likely failed before tests ran)")
    sys.exit(0)

root = ET.parse(path).getroot()
# RETRY: a failed attempt that RetryAnalyzer re-ran (TestNG writes it as SKIP with retried="true")
icon = {"PASS": "✅", "FAIL": "❌", "SKIP": "⏭️", "RETRY": "🔁"}
rows, counts = [], {"PASS": 0, "FAIL": 0, "SKIP": 0, "RETRY": 0}

for cls in root.iter("class"):
    cls_name = cls.get("name", "").rsplit(".", 1)[-1]
    for m in cls.iter("test-method"):
        status = m.get("status", "?")
        if m.get("retried") == "true":
            status = "RETRY"
        name = f"{cls_name}.{m.get('name')}"
        is_config = m.get("is-config") == "true"
        if is_config and status == "PASS":
            continue
        msg = ""
        exc = m.find("exception")
        if exc is not None:
            text = (exc.findtext("message") or exc.get("class") or "").strip()
            msg = text.splitlines()[0][:300] if text else exc.get("class", "")
        if not is_config:
            counts[status] = counts.get(status, 0) + 1
        label = f"{name} (setup)" if is_config else name
        rows.append((status, label, m.get("duration-ms", "0"), msg))
        if status == "FAIL":
            safe = msg.replace("%", "%25").replace("\r", "").replace("\n", " ")
            print(f"::error title={label}::{safe or 'failed'}")

lines = [
    "## Cleartrip UI test results",
    f"**{counts['PASS']} passed · {counts['FAIL']} failed · {counts['SKIP']} skipped · {counts['RETRY']} retried**",
    "",
    "| | Test | Time (s) | Error |",
    "|---|---|---|---|",
]
order = {"FAIL": 0, "RETRY": 1, "SKIP": 2, "PASS": 3}
for status, label, ms, msg in sorted(rows, key=lambda r: (order.get(r[0], 3), r[1])):
    err = msg.replace("|", "\\|")
    lines.append(f"| {icon.get(status, status)} | {label} | {int(ms) / 1000:.1f} | {err} |")

summary = "\n".join(lines) + "\n"
print(summary)
if os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as f:
        f.write(summary)
