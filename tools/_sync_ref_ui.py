# -*- coding: utf-8 -*-
"""Extract UI pieces from reference monolithic HTML and compare to project split files."""
from __future__ import annotations

import hashlib
import re
from pathlib import Path

ROOT = Path(r"c:\Users\강동현\Desktop\workspace\new_local_contents")
REF = ROOT / ".tmp_ref_home.html"
OUT = ROOT / ".tmp_ref_extract"


def main() -> None:
    s = REF.read_text(encoding="utf-8")
    print("ref_len", len(s))
    print("style_tags", len(re.findall(r"<style", s, re.I)))
    print("script_tags", len(re.findall(r"<script", s, re.I)))
    print("branch_bids", "branch-bids" in s)
    print("mulpum_jejo", s.count("물품·제조"))
    print("bid_kinds", re.search(r"const BID_KINDS=.{0,120}", s).group(0) if re.search(r"const BID_KINDS=", s) else None)

    OUT.mkdir(exist_ok=True)
    styles = re.findall(r"<style[^>]*>([\s\S]*?)</style>", s, re.I)
    css = "\n\n".join(styles)
    (OUT / "ref-all.css").write_text(css, encoding="utf-8")
    print("css_len", len(css), "sha", hashlib.sha1(css.encode()).hexdigest()[:12])

    # Split scripts that look like app chunks (skip orig-* base64)
    scripts = re.findall(r"<script(?![^>]*src=)([^>]*)>([\s\S]*?)</script>", s, re.I)
    chunks = []
    for attrs, body in scripts:
        if "orig-" in attrs or "application/octet-stream" in attrs:
            continue
        if "type=\"application/json\"" in attrs:
            continue
        if len(body.strip()) < 40:
            continue
        chunks.append(body)
    print("inline_js_chunks", len(chunks), "total_js", sum(len(c) for c in chunks))

    # Save combined app-like JS (non-orig)
    combined = "\n;\n".join(chunks)
    (OUT / "ref-app-combined.js").write_text(combined, encoding="utf-8")

    # Markers for file boundaries used in project split
    markers = [
        ("app-05", "ROUTER", "입찰정보 탭"),
        ("app-13", "const BID_KINDS", "renderBids"),
        ("app-17", "메인 입찰정보", "bidRefreshFromBranches"),
        ("app-12", "m_renderBids", "m_bindBids"),
    ]
    for name, a, b in markers:
        ia, ib = combined.find(a), combined.find(b)
        print(f"marker {name}: {a}@{ia} {b}@{ib}")

    # Compare project css design file
    design = ROOT / "src/main/resources/static/css/app-design.css"
    if design.exists():
        d = design.read_text(encoding="utf-8")
        print("project_design_len", len(d), "sha", hashlib.sha1(d.encode()).hexdigest()[:12])

    body = ROOT / "src/main/webapp/WEB-INF/views/layout/original-body.jsp"
    if body.exists():
        bt = body.read_text(encoding="utf-8")
        print("original_body_len", len(bt))
        print("body_has_orig_daejeon", "orig-daejeon" in bt)

    # Extract body HTML between </style> end and first big script? Or demobar to scripts
    m = re.search(r"</head>\s*<body>([\s\S]*?)<script", s, re.I)
    if m:
        (OUT / "ref-body-snippet.html").write_text(m.group(1)[:5000], encoding="utf-8")
        print("body_start", m.group(1)[:200].replace("\n", " "))


if __name__ == "__main__":
    main()
