"""One table of every CI stage's result for the job summary, plus site/run.json for the project page.

Reads the `needs` context as JSON from NEEDS_JSON (set in the workflow).
"""
import json
import os
from datetime import datetime, timezone

STAGES = [  # job id in ci.yml, label, what it guards
    ("secrets", "🔑 Secret scan", "Gitleaks: no secrets anywhere in git history"),
    ("sast", "🧠 SAST", "CodeQL: no high/critical security issues in our Java code"),
    ("dependencies", "📦 Dependency scan", "Trivy: no fixable high/critical CVEs in libraries; SBOM"),
    ("ui-tests", "🧪 UI tests", "Selenium + TestNG against cleartrip.com"),
]
ICON = {"success": "✅", "failure": "❌", "cancelled": "⏹️", "skipped": "⏭️"}

needs = json.loads(os.environ.get("NEEDS_JSON") or "{}")
server, repo = os.environ.get("GITHUB_SERVER_URL", "https://github.com"), os.environ.get("GITHUB_REPOSITORY", "")
run_url = f"{server}/{repo}/actions/runs/{os.environ.get('GITHUB_RUN_ID', '')}"
pages = os.environ.get("PAGES_URL", "")

stages = [{"id": job, "label": label, "guards": guards, "result": needs.get(job, {}).get("result", "unknown")}
          for job, label, guards in STAGES]
lines = ["## Pipeline summary", "", "| Stage | Result | Guards |", "|---|---|---|"]
lines += [f"| {s['label']} | {ICON.get(s['result'], '❔')} {s['result']} | {s['guards']} |" for s in stages]
lines += ["", f"**Reports:** [Allure report]({pages}/allure/) · [Security report]({pages}/security/) · "
              f"[Project overview]({pages}/) — published from `main`; on other branches download the artifacts below."
          if pages else ""]
text = "\n".join(lines) + "\n"
print(text)
if os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as fh:
        fh.write(text)

os.makedirs("site", exist_ok=True)
with open("site/run.json", "w", encoding="utf-8") as fh:
    json.dump({
        "run_number": os.environ.get("GITHUB_RUN_NUMBER"), "run_url": run_url,
        "commit": os.environ.get("GITHUB_SHA", "")[:7], "event": os.environ.get("GITHUB_EVENT_NAME"),
        "finished_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "stages": stages,
    }, fh, indent=2)
