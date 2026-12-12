"""Turn SARIF files from the security scanners (Gitleaks, CodeQL, Trivy) into readable reports.

  summary  Markdown table for the GitHub job summary; `--fail-on high` makes it a gate (exit 1).
  html     One self-contained security dashboard (all scanners + optional CycloneDX SBOM).

Usage:
  python3 sarif_report.py summary --title "SAST (CodeQL)" [--fail-on high] reports/*.sarif
  python3 sarif_report.py html --out site/security/index.html [--sbom sbom.cdx.json] a.sarif b.sarif ...
"""
import argparse
import html
import json
import os
import re
import sys
from datetime import datetime, timezone

LEVELS = ["critical", "high", "medium", "low", "info"]
ICON = {"critical": "🟥", "high": "🟧", "medium": "🟨", "low": "🟦", "info": "⬜"}
TOOL_LABEL = {
    "gitleaks": ("Secrets", "Gitleaks", "Passwords, tokens and keys committed anywhere in git history"),
    "codeql": ("SAST", "CodeQL", "Static analysis of our Java code for vulnerabilities and quality issues"),
    "trivy": ("Dependencies", "Trivy", "Known CVEs in every Maven library we ship, direct and transitive"),
}


def tool_key(run):
    name = run.get("tool", {}).get("driver", {}).get("name", "unknown").lower()
    return next((k for k in TOOL_LABEL if k in name), name)


def rules_of(run):
    """Rules by id, from the driver and (CodeQL) from query-pack extensions."""
    rules = {}
    components = [run.get("tool", {}).get("driver", {})] + run.get("tool", {}).get("extensions", [])
    for comp in components:
        for rule in comp.get("rules", []) or []:
            rules[rule.get("id")] = rule
    return rules


def classify(result, rule, tool):
    """Returns (kind, severity): kind is 'security' or 'quality'."""
    props = (rule or {}).get("properties", {}) or {}
    tags = [str(t).lower() for t in props.get("tags", [])]
    score = props.get("security-severity")
    if tool == "gitleaks":
        return "security", "high"  # any committed secret is serious
    if score not in (None, ""):
        s = float(score)
        return "security", "critical" if s >= 9 else "high" if s >= 7 else "medium" if s >= 4 else "low"
    for lvl in ("critical", "high", "medium", "low"):
        if lvl in tags:
            return "security", lvl
    level = result.get("level") or (rule or {}).get("defaultConfiguration", {}).get("level") or "warning"
    kind = "security" if "security" in tags else "quality"
    return kind, {"error": "medium", "warning": "low", "note": "info", "none": "info"}.get(level, "low")


def plain(text):
    """SARIF messages use markdown links like [CVE-1](https://...) or [x](1); keep the label only."""
    return re.sub(r"\[([^\]]+)\]\([^)]*\)", r"\1", text or "").strip()


def detail(tool, message):
    """Trivy repeats the package facts in every message; show them as one line instead."""
    if tool == "trivy":
        facts = dict(re.findall(r"^(Package|Installed Version|Fixed Version): (.+)$", message, re.M))
        if "Package" in facts:
            fix = facts.get("Fixed Version")
            return f"{facts['Package']} {facts.get('Installed Version', '')}" + (f"  →  fixed in {fix}" if fix else "  (no fix yet)")
    return message


def load(paths):
    findings, tools = [], {}
    for path in paths:
        try:
            with open(path, encoding="utf-8") as fh:
                doc = json.load(fh)
        except (OSError, ValueError) as e:
            print(f"::warning::Skipping unreadable SARIF {path}: {e}")
            continue
        for run in doc.get("runs", []):
            tool = tool_key(run)
            version = run.get("tool", {}).get("driver", {}).get("semanticVersion") or \
                run.get("tool", {}).get("driver", {}).get("version", "")
            if tool == "gitleaks":
                version = ""  # its SARIF always says v8.0.0, whatever the real version
            tools.setdefault(tool, {"version": version, "count": 0})
            rules = rules_of(run)
            for res in run.get("results", []) or []:
                rule = rules.get(res.get("ruleId")) or {}
                kind, sev = classify(res, rule, tool)
                loc = (res.get("locations") or [{}])[0].get("physicalLocation", {})
                uri = loc.get("artifactLocation", {}).get("uri", "")
                line = loc.get("region", {}).get("startLine")
                title = plain((rule.get("shortDescription") or {}).get("text") or rule.get("name") or res.get("ruleId"))
                findings.append({
                    "tool": tool, "kind": kind, "severity": sev, "rule": res.get("ruleId", ""),
                    "title": title, "message": detail(tool, plain(res.get("message", {}).get("text", "")))[:600],
                    "location": f"{uri}:{line}" if uri and line else uri, "help": rule.get("helpUri", ""),
                })
                tools[tool]["count"] += 1
    order = {lvl: i for i, lvl in enumerate(LEVELS)}
    findings.sort(key=lambda f: (order[f["severity"]], f["tool"], f["rule"]))
    return findings, tools


def counts(findings):
    return {lvl: sum(1 for f in findings if f["severity"] == lvl) for lvl in LEVELS}


# ---------------------------------------------------------------------------------------------- summary
def summary(args):
    findings, _ = load(args.sarif)
    c = counts(findings)
    status = "✅ no findings" if not findings else f"⚠️ {len(findings)} finding(s)"
    lines = [f"### {args.title}: {status}", ""]
    if findings:
        lines += ["| " + " | ".join(f"{ICON[l]} {l.title()}" for l in LEVELS) + " |",
                  "|" + "---|" * len(LEVELS),
                  "| " + " | ".join(str(c[l]) for l in LEVELS) + " |", "",
                  "<details><summary>Findings</summary>", "",
                  "| Severity | Rule | Title | Location |", "|---|---|---|---|"]
        for f in findings[:100]:
            rule = f"[{f['rule']}]({f['help']})" if f["help"] else f["rule"]
            lines.append(f"| {ICON[f['severity']]} {f['severity']} | {rule} | {f['title'].replace('|', '/')} "
                         f"| `{f['location']}` |")
        if len(findings) > 100:
            lines.append(f"| | | … {len(findings) - 100} more in the security report | |")
        lines += ["", "</details>"]
    text = "\n".join(lines) + "\n"
    print(text)
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as fh:
            fh.write(text)
    if args.fail_on:
        blocking = [f for f in findings if f["kind"] == "security"
                    and LEVELS.index(f["severity"]) <= LEVELS.index(args.fail_on)]
        for f in blocking:
            print(f"::error title={f['rule']}::{f['severity'].upper()} {f['title']} ({f['location']})")
        if blocking:
            print(f"Gate failed: {len(blocking)} security finding(s) at '{args.fail_on}' or above.")
            return 1
    return 0


# ---------------------------------------------------------------------------------------------- html
def sbom_components(path):
    if not path or not os.path.exists(path):
        return None
    with open(path, encoding="utf-8") as fh:
        bom = json.load(fh)
    comps = [c for c in bom.get("components", []) if c.get("type") in ("library", None)]
    return sorted(({"name": f"{c.get('group', '')}:{c.get('name', '')}".lstrip(":"), "version": c.get("version", ""),
                    "purl": c.get("purl", "")} for c in comps), key=lambda c: c["name"])


def render_html(args):
    findings, tools = load(args.sarif)
    sbom = sbom_components(args.sbom)
    e = html.escape
    repo = os.environ.get("GITHUB_REPOSITORY", "local run")
    sha = os.environ.get("GITHUB_SHA", "")[:7]
    run_url = (f"{os.environ.get('GITHUB_SERVER_URL', 'https://github.com')}/{repo}/actions/runs/"
               f"{os.environ['GITHUB_RUN_ID']}") if os.environ.get("GITHUB_RUN_ID") else ""
    when = datetime.now(timezone.utc).strftime("%d %b %Y, %H:%M UTC")

    cards = []
    for key in [k for k in TOOL_LABEL if k in tools] + [k for k in tools if k not in TOOL_LABEL]:
        area, name, purpose = TOOL_LABEL.get(key, (key.title(), key, ""))
        mine = [f for f in findings if f["tool"] == key]
        c = counts(mine)
        clean = not mine
        bars = "".join(f'<span class="pill {l}" title="{l}">{c[l]} {l}</span>' for l in LEVELS if c[l])
        cards.append(f"""
      <article class="card {'ok' if clean else 'warn'}">
        <div class="card-top"><span class="area">{e(area)}</span><span class="status">{'Clean' if clean else f'{len(mine)} findings'}</span></div>
        <h3>{e(name)} <small>{e(tools[key]['version'])}</small></h3>
        <p>{e(purpose)}</p>
        <div class="pills">{bars or '<span class="pill none">0 findings</span>'}</div>
      </article>""")
    if sbom is not None:
        cards.append(f"""
      <article class="card ok">
        <div class="card-top"><span class="area">SBOM</span><span class="status">CycloneDX</span></div>
        <h3>{len(sbom)} components</h3>
        <p>Software bill of materials: every library in the build, with its exact version and package URL.</p>
        <div class="pills"><a class="pill none" href="#sbom">View list ↓</a></div>
      </article>""")

    rows = "".join(f"""
        <tr data-tool="{e(f['tool'])}" data-sev="{e(f['severity'])}">
          <td><span class="pill {e(f['severity'])}">{e(f['severity'])}</span></td>
          <td>{e(TOOL_LABEL.get(f['tool'], (f['tool'],))[0])}</td>
          <td>{f'<a href="{e(f["help"])}" target="_blank" rel="noopener">{e(f["rule"])}</a>' if f['help'] else e(f['rule'])}</td>
          <td><strong>{e(f['title'])}</strong><div class="msg">{e(f['message'])}</div></td>
          <td><code>{e(f['location'])}</code></td>
        </tr>""" for f in findings)
    table = f"""
      <div class="filters" role="toolbar" aria-label="Filter findings">
        <input id="q" type="search" placeholder="Search rule, package, file…" aria-label="Search findings">
        {''.join(f'<button class="chip" data-sev="{l}" aria-pressed="false">{l}</button>' for l in LEVELS if counts(findings)[l])}
      </div>
      <table><thead><tr><th>Severity</th><th>Scanner</th><th>Rule</th><th>Finding</th><th>Location</th></tr></thead>
      <tbody>{rows}</tbody></table>""" if findings else """
      <div class="empty"><div class="big">✓</div><h3>No findings</h3><p>Every scanner finished clean on this commit.</p></div>"""
    sbom_html = ""
    if sbom:
        sbom_rows = "".join(f"<tr><td>{e(c['name'])}</td><td>{e(c['version'])}</td><td><code>{e(c['purl'])}</code></td></tr>"
                            for c in sbom)
        sbom_html = f"""
    <section id="sbom"><h2>Software bill of materials</h2>
      <details><summary>{len(sbom)} components (CycloneDX)</summary>
      <table><thead><tr><th>Component</th><th>Version</th><th>Package URL</th></tr></thead><tbody>{sbom_rows}</tbody></table>
      </details></section>"""

    page = f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Security report · {e(repo)}</title>
<style>
  :root {{ --bg:#0b1020; --s1:#121933; --s2:#18213f; --line:#26325c; --text:#e8ecff; --muted:#9aa6cf;
    --critical:#ef4444; --high:#f97316; --medium:#eab308; --low:#60a5fa; --info:#94a3b8; --ok:#22c55e; }}
  * {{ box-sizing:border-box }}
  body {{ margin:0; font:15px/1.55 system-ui,-apple-system,"Segoe UI",Roboto,sans-serif; background:var(--bg); color:var(--text) }}
  a {{ color:#a5b4fc }}
  header {{ padding:40px 6vw 24px; background:radial-gradient(1200px 300px at 10% -20%,#3b2a8a55,transparent),var(--bg); border-bottom:1px solid var(--line) }}
  h1 {{ margin:0 0 6px; font-size:28px }} h2 {{ font-size:20px; margin:32px 0 14px }}
  .meta {{ color:var(--muted); font-size:14px }} .meta code {{ color:var(--text) }}
  main {{ padding:8px 6vw 60px; max-width:1400px }}
  .cards {{ display:grid; grid-template-columns:repeat(auto-fit,minmax(250px,1fr)); gap:16px; margin-top:24px }}
  .card {{ background:var(--s1); border:1px solid var(--line); border-radius:14px; padding:18px; position:relative; overflow:hidden;
    animation:rise .5s ease both }} .card:nth-child(2){{animation-delay:.08s}} .card:nth-child(3){{animation-delay:.16s}} .card:nth-child(4){{animation-delay:.24s}}
  .card::before {{ content:""; position:absolute; inset:0 0 auto 0; height:3px; background:var(--ok) }}
  .card.warn::before {{ background:linear-gradient(90deg,var(--high),var(--medium)) }}
  .card h3 {{ margin:8px 0 4px; font-size:19px }} .card h3 small {{ color:var(--muted); font-weight:500; font-size:12px }}
  .card p {{ color:var(--muted); margin:0 0 12px; font-size:13.5px }}
  .card-top {{ display:flex; justify-content:space-between; font-size:12px; text-transform:uppercase; letter-spacing:.08em; color:var(--muted) }}
  .card.ok .status {{ color:var(--ok) }} .card.warn .status {{ color:var(--high) }}
  .pills {{ display:flex; flex-wrap:wrap; gap:6px }}
  .pill {{ display:inline-block; padding:2px 9px; border-radius:99px; font-size:12px; font-weight:600; text-transform:capitalize;
    background:#ffffff14; color:var(--text); text-decoration:none }}
  .pill.critical {{ background:#ef444433; color:#fecaca }} .pill.high {{ background:#f9731633; color:#fed7aa }}
  .pill.medium {{ background:#eab30833; color:#fef08a }} .pill.low {{ background:#60a5fa33; color:#bfdbfe }} .pill.info {{ background:#94a3b833 }}
  .filters {{ display:flex; gap:8px; flex-wrap:wrap; margin-bottom:12px }}
  input[type=search] {{ flex:1; min-width:240px; background:var(--s1); border:1px solid var(--line); color:var(--text); border-radius:10px; padding:9px 12px; font:inherit }}
  .chip {{ background:var(--s1); color:var(--text); border:1px solid var(--line); border-radius:99px; padding:6px 14px; font:inherit; font-size:13px; cursor:pointer; text-transform:capitalize }}
  .chip[aria-pressed=true] {{ background:#6366f1; border-color:#6366f1 }}
  table {{ width:100%; border-collapse:collapse; background:var(--s1); border:1px solid var(--line); border-radius:12px; overflow:hidden; font-size:14px }}
  th, td {{ text-align:left; padding:10px 12px; border-bottom:1px solid var(--line); vertical-align:top }}
  th {{ background:var(--s2); color:var(--muted); font-weight:600; font-size:12px; text-transform:uppercase; letter-spacing:.05em }}
  tr:hover td {{ background:#ffffff06 }} code {{ font:12.5px ui-monospace,SFMono-Regular,Menlo,Consolas,monospace; word-break:break-all }}
  td:nth-child(3), td:nth-child(5) {{ white-space:nowrap }}
  .msg {{ color:var(--muted); font-size:12.5px; white-space:pre-line; margin-top:4px }}
  .empty {{ text-align:center; padding:48px; background:var(--s1); border:1px dashed var(--line); border-radius:14px }}
  .empty .big {{ font-size:46px; color:var(--ok); animation:pop .6s cubic-bezier(.2,1.6,.4,1) both }}
  details summary {{ cursor:pointer; color:#a5b4fc; margin-bottom:10px }}
  @keyframes rise {{ from {{ transform:translateY(14px) }} }}
  @keyframes pop {{ from {{ transform:scale(.3) }} }}
  @media (prefers-reduced-motion: reduce) {{ * {{ animation:none !important }} }}
</style></head>
<body>
  <header>
    <h1>🔐 Security report</h1>
    <div class="meta"><code>{e(repo)}</code>{f' @ <code>{e(sha)}</code>' if sha else ''} · generated {e(when)}
      {f' · <a href="{e(run_url)}">pipeline run</a>' if run_url else ''}</div>
  </header>
  <main>
    <section class="cards">{''.join(cards)}</section>
    <section><h2>Findings ({len(findings)})</h2>{table}</section>
    {sbom_html}
  </main>
<script>
  const q = document.getElementById('q'), chips = [...document.querySelectorAll('.chip')];
  function apply() {{
    const on = chips.filter(c => c.getAttribute('aria-pressed') === 'true').map(c => c.dataset.sev);
    const term = (q ? q.value : '').toLowerCase();
    document.querySelectorAll('tbody tr[data-sev]').forEach(r => {{
      r.hidden = (on.length && !on.includes(r.dataset.sev)) || (term && !r.textContent.toLowerCase().includes(term));
    }});
  }}
  chips.forEach(c => c.addEventListener('click', () => {{
    c.setAttribute('aria-pressed', c.getAttribute('aria-pressed') !== 'true'); apply(); }}));
  if (q) q.addEventListener('input', apply);
</script>
</body></html>
"""
    os.makedirs(os.path.dirname(os.path.abspath(args.out)), exist_ok=True)
    with open(args.out, "w", encoding="utf-8") as fh:
        fh.write(page)
    print(f"Security report: {args.out} ({len(findings)} findings from {', '.join(tools) or 'no scanners'})")
    return 0


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    s = sub.add_parser("summary")
    s.add_argument("--title", required=True)
    s.add_argument("--fail-on", choices=LEVELS[:-1])
    s.add_argument("sarif", nargs="*")
    h = sub.add_parser("html")
    h.add_argument("--out", required=True)
    h.add_argument("--sbom")
    h.add_argument("sarif", nargs="*")
    args = ap.parse_args()
    return summary(args) if args.cmd == "summary" else render_html(args)


if __name__ == "__main__":
    sys.exit(main())
