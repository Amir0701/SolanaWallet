#!/usr/bin/env python3
"""Собирает упавшие скриншот-тесты в один HTML без внешних файлов.

GitHub показывает в браузере только одиночный файл без ссылок на CSS и JS,
поэтому картинки встраиваются как base64, стили — inline.
Использование: screenshot_failures_report.py <корень репозитория> <выходной .html>
"""
import base64
import html
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

IMAGE_KEYS = ("Expected", "Actual", "Diff Image")
TITLES = {"Expected": "Эталон", "Actual": "Сейчас", "Diff Image": "Разница"}


def find_image(raw_path, root, module_dir):
    # В сообщении путь от корня проекта, но на всякий случай пробуем и от модуля
    for base in (root, module_dir):
        candidate = (base / raw_path).resolve()
        if candidate.is_file():
            return candidate
    return None


def image_tag(path):
    data = base64.b64encode(path.read_bytes()).decode()
    return f'<img src="data:image/png;base64,{data}">'


def collect_failures(root):
    failures = []
    for xml_file in sorted(root.glob("**/build/test-results/validateDebugScreenshotTest/*.xml")):
        module_dir = xml_file.parents[3]
        module = module_dir.relative_to(root).as_posix()
        for case in ET.parse(xml_file).getroot().iter("testcase"):
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is None:
                continue
            message = problem.get("message") or problem.text or ""
            images = {}
            for key in IMAGE_KEYS:
                match = re.search(rf"^{re.escape(key)}: (.+)$", message, re.MULTILINE)
                if match:
                    found = find_image(match.group(1).strip(), root, module_dir)
                    if found:
                        images[key] = found
            failures.append({
                "module": module,
                "name": f'{case.get("classname", "")} › {case.get("name", "")}',
                "message": message.strip(),
                "images": images,
            })
    return failures


def render(failures):
    parts = [
        "<!DOCTYPE html><html lang='ru'><head><meta charset='utf-8'>",
        "<title>Упавшие скриншот-тесты</title><style>",
        "body{font-family:system-ui,sans-serif;margin:24px;color:#1b1b1f}",
        "section{border:1px solid #ddd;border-radius:8px;padding:16px;margin-bottom:24px}",
        "h2{font-size:16px;margin:0 0 4px}.module{color:#666;font-size:13px}",
        "pre{background:#f6f6f6;padding:8px;white-space:pre-wrap;font-size:12px}",
        ".row{display:flex;gap:16px;flex-wrap:wrap}.row figure{margin:0;flex:1;min-width:240px}",
        "figcaption{font-weight:600;margin-bottom:4px}img{max-width:100%;border:1px solid #ccc}",
        "</style></head><body>",
        f"<h1>Упавшие скриншот-тесты: {len(failures)}</h1>",
    ]
    if not failures:
        parts.append("<p>Результаты тестов без падений: возможно, сборка упала до запуска тестов. Смотри лог job.</p>")
    for failure in failures:
        parts.append("<section>")
        parts.append(f"<h2>{html.escape(failure['name'])}</h2>")
        parts.append(f"<div class='module'>{html.escape(failure['module'])}</div>")
        parts.append(f"<pre>{html.escape(failure['message'])}</pre>")
        if failure["images"]:
            parts.append("<div class='row'>")
            for key in IMAGE_KEYS:
                if key in failure["images"]:
                    parts.append(
                        f"<figure><figcaption>{TITLES[key]}</figcaption>"
                        f"{image_tag(failure['images'][key])}</figure>"
                    )
            parts.append("</div>")
        parts.append("</section>")
    parts.append("</body></html>")
    return "\n".join(parts)


def main():
    root = Path(sys.argv[1]).resolve()
    output = Path(sys.argv[2])
    failures = collect_failures(root)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(render(failures), encoding="utf-8")
    print(f"{len(failures)} failed screenshot test(s) -> {output}")


if __name__ == "__main__":
    main()
