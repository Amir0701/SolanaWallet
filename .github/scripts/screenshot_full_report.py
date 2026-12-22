#!/usr/bin/env python3
"""Собирает отчёты Gradle по скриншот-тестам всех модулей в один HTML.

Отчёт Gradle — это много страниц со ссылками друг на друга, CSS и JS, а GitHub
показывает в браузере только одиночный файл. Картинки в страницах классов уже встроены.
Использование: screenshot_full_report.py <корень с отчётами> <выходной .html>
"""
import html
import re
import sys
from pathlib import Path

REPORTS = "**/build/reports/screenshotTest/**/*.html"
# Вкладка «Tests» содержит все тесты класса, вкладка «Failed tests» их только дублирует
TESTS_TAB = re.compile(r'<h2>Tests</h2>(.*?)</div>\s*</div>\s*<div id="footer">', re.DOTALL)
CLASS_TITLE = re.compile(r"<h1>Class (.*?)</h1>")
TEST_TITLE = re.compile(r'<h3 class="([^"]*)">(.*?)</h3>', re.DOTALL)
STATUS = {"success": "✅", "failures": "❌", "errors": "❌", "skipped": "⏭️"}
STYLE = """
body{font-family:system-ui,sans-serif;margin:24px;color:#1b1b1f}
section{border:1px solid #ddd;border-radius:8px;padding:16px;margin:24px 0}
h2{font-size:18px;margin:0 0 4px}.module{color:#666;font-size:13px}
.summary{border-collapse:collapse}.summary td,.summary th{border:1px solid #ddd;padding:6px 10px;text-align:left}
section table{width:100%}h3.failures,h3.errors{color:#b3261e}h3.success{color:#1b7f3b}
img{max-width:100%;border:1px solid #ccc}pre{white-space:pre-wrap;background:#f6f6f6;padding:8px}
"""


def collect(root):
    classes = []
    for page in sorted(root.glob(REPORTS)):
        text = page.read_text(encoding="utf-8")
        title = CLASS_TITLE.search(text)
        if not title:
            continue  # index.html и страницы пакетов: только сводные таблицы
        body = TESTS_TAB.search(text)
        if not body:
            raise SystemExit(f"Неизвестный формат отчёта Gradle: {page}")
        module = page.relative_to(root).as_posix().split("/build/reports/")[0]
        classes.append({
            "module": module,
            "name": title.group(1),
            "body": body.group(1),
            "tests": TEST_TITLE.findall(body.group(1)),
        })
    return classes


def render(classes):
    tests = [test for item in classes for test in item["tests"]]
    failed = sum(status in ("failures", "errors") for status, _ in tests)
    parts = [
        "<!DOCTYPE html><html lang='ru'><head><meta charset='utf-8'>",
        f"<title>Скриншот-тесты</title><style>{STYLE}</style></head><body>",
        f"<h1>Скриншот-тесты: всего {len(tests)}, упало {failed}</h1>",
    ]
    if not classes:
        parts.append("<p>Отчётов нет: возможно, сборка упала до запуска тестов. Смотри лог job.</p>")
    else:
        parts.append("<table class='summary'><tr><th></th><th>Модуль</th><th>Тест</th></tr>")
        for number, item in enumerate(classes):
            for status, name in item["tests"]:
                parts.append(
                    f"<tr><td>{STATUS.get(status, html.escape(status))}</td>"
                    f"<td>{html.escape(item['module'])}</td>"
                    f"<td><a href='#class-{number}'>{name.strip()}</a></td></tr>"
                )
        parts.append("</table>")
    for number, item in enumerate(classes):
        parts.append(
            f"<section id='class-{number}'><h2>{item['name']}</h2>"
            f"<div class='module'>{html.escape(item['module'])}</div>{item['body']}</section>"
        )
    parts.append("</body></html>")
    return "\n".join(parts)


def main():
    root = Path(sys.argv[1]).resolve()
    output = Path(sys.argv[2])
    classes = collect(root)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(render(classes), encoding="utf-8")
    print(f"{len(classes)} screenshot test class(es) -> {output}")


if __name__ == "__main__":
    main()
