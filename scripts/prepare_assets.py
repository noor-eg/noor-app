#!/usr/bin/env python3
"""
Downloads Quran page images (1..604) in their original PNG quality without
compression, resizing, or conversion, along with the clean search text index
and exact Juz/Hizb/Rub page boundaries during build time.

Environment variables (optional):
  WORKERS        Parallel download workers (default: 8)
"""

from __future__ import annotations

import json
import os
import sys
import time
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

BASE_URL = "https://android.quran.com/data/width_1260"
TEXT_URL = "https://api.alquran.cloud/v1/quran/quran-simple-clean"
TOTAL_PAGES = 604
MIN_VALID_AYAH_COUNT = 6200
MIN_VALID_TEXT_BYTES = 300_000
MAX_RETRIES = 4
USER_AGENT = "NoorAndroidBuild/1.0"
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"

ROOT_DIR = Path(__file__).resolve().parent.parent
ASSETS_DIR = ROOT_DIR / "app" / "src" / "main" / "assets"
PAGES_DIR = ASSETS_DIR / "pages"
TEXT_FILE = ASSETS_DIR / "quran_simple.txt"
DIVISIONS_FILE = ASSETS_DIR / "divisions.txt"

WORKERS = int(os.environ.get("WORKERS", "8"))


def fetch_bytes(url: str, timeout: int = 30) -> bytes:
    last_err: Exception | None = None
    for attempt in range(1, MAX_RETRIES + 1):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
            with urllib.request.urlopen(req, timeout=timeout) as resp:
                if resp.status != 200:
                    raise RuntimeError(f"HTTP {resp.status} for {url}")
                return resp.read()
        except Exception as exc:
            last_err = exc
            if attempt < MAX_RETRIES:
                time.sleep(0.8 * attempt)
    raise RuntimeError(f"Failed to download {url} after {MAX_RETRIES} attempts: {last_err}")


def is_valid_png(path: Path) -> bool:
    if not path.is_file() or path.stat().st_size < 1024:
        return False
    with path.open("rb") as f:
        header = f.read(8)
    return header == PNG_SIGNATURE


def process_page(page: int) -> tuple[int, bool]:
    name = f"page{page:03d}"
    png_path = PAGES_DIR / f"{name}.png"
    if is_valid_png(png_path):
        return page, True

    png_url = f"{BASE_URL}/{name}.png"
    data = fetch_bytes(png_url)
    if len(data) < 1024 or not data.startswith(PNG_SIGNATURE):
        raise RuntimeError(f"Downloaded invalid PNG: {name}.png")

    tmp_png = png_path.with_suffix(".png.tmp")
    tmp_png.write_bytes(data)
    tmp_png.replace(png_path)
    return page, False


def is_valid_text_file() -> bool:
    if TEXT_FILE.is_file() and TEXT_FILE.stat().st_size >= MIN_VALID_TEXT_BYTES:
        line_count = sum(1 for _ in TEXT_FILE.open("r", encoding="utf-8"))
        return line_count >= MIN_VALID_AYAH_COUNT
    return False


def is_valid_divisions_file() -> bool:
    if not DIVISIONS_FILE.is_file():
        return False
    line_count = sum(1 for _ in DIVISIONS_FILE.open("r", encoding="utf-8"))
    return line_count == TOTAL_PAGES


def prepare_text_and_divisions() -> bool:
    text_ok = is_valid_text_file()
    divisions_ok = is_valid_divisions_file()
    if text_ok and divisions_ok:
        return True

    print("Downloading Quran search text index and division boundaries...")
    raw = fetch_bytes(TEXT_URL, timeout=45)
    payload = json.loads(raw.decode("utf-8"))
    if payload.get("code") != 200 or payload.get("status") != "OK":
        raise RuntimeError(f"Unexpected API response from {TEXT_URL}")

    surahs = payload["data"]["surahs"]
    lines: list[str] = []
    page_first_rub: dict[int, int] = {}
    page_last_rub: dict[int, int] = {}
    rub_last_page: dict[int, int] = {}

    for surah in surahs:
        s_num = int(surah["number"])
        if not (1 <= s_num <= 114):
            continue
        for ayah in surah["ayahs"]:
            a_num = int(ayah["numberInSurah"])
            page = max(1, min(TOTAL_PAGES, int(ayah["page"])))
            rub = max(1, min(240, int(ayah.get("hizbQuarter", 1))))
            text = (
                str(ayah["text"])
                .replace("\n", " ")
                .replace("\r", " ")
                .replace("|", " ")
                .strip()
            )
            if not text or a_num <= 0:
                continue

            lines.append(f"{s_num}|{a_num}|{page}|{text}")
            if page not in page_first_rub:
                page_first_rub[page] = rub
            page_last_rub[page] = rub
            rub_last_page[rub] = page

    if len(lines) < MIN_VALID_AYAH_COUNT:
        raise RuntimeError(f"Too few ayahs parsed: {len(lines)} < {MIN_VALID_AYAH_COUNT}")

    if not text_ok:
        tmp_text = TEXT_FILE.with_suffix(".txt.tmp")
        tmp_text.write_text("\n".join(lines) + "\n", encoding="utf-8")
        tmp_text.replace(TEXT_FILE)
        print(f"Saved search index: {len(lines)} ayahs ({TEXT_FILE.stat().st_size / 1024:.1f} KB)")

    if not divisions_ok:
        # Map each page to the highest rub (if any) that completes on that page
        page_completed_rub: dict[int, int] = {}
        for rub in range(1, 241):
            last_p = rub_last_page.get(rub)
            if last_p is not None:
                prev = page_completed_rub.get(last_p, 0)
                if rub > prev:
                    page_completed_rub[last_p] = rub

        div_lines: list[str] = []
        last_seen_rub = 1
        for page in range(1, TOTAL_PAGES + 1):
            start_rub = page_first_rub.get(page, last_seen_rub)
            end_rub = page_last_rub.get(page, start_rub)
            completed_rub = page_completed_rub.get(page, 0)
            last_seen_rub = end_rub
            div_lines.append(f"{page}|{start_rub}|{end_rub}|{completed_rub}")

        tmp_div = DIVISIONS_FILE.with_suffix(".txt.tmp")
        tmp_div.write_text("\n".join(div_lines) + "\n", encoding="utf-8")
        tmp_div.replace(DIVISIONS_FILE)
        print(f"Saved division boundaries: {len(div_lines)} pages ({DIVISIONS_FILE.stat().st_size / 1024:.1f} KB)")

    return False


def main() -> int:
    PAGES_DIR.mkdir(parents=True, exist_ok=True)
    ASSETS_DIR.mkdir(parents=True, exist_ok=True)

    print(f"Preparing assets: original PNG quality (no compression/conversion), workers={WORKERS}")

    text_cached = prepare_text_and_divisions()
    if text_cached:
        print("Search index and division boundaries already cached and valid.")

    cached_count = 0
    downloaded_count = 0
    with ThreadPoolExecutor(max_workers=WORKERS) as pool:
        futures = {pool.submit(process_page, p): p for p in range(1, TOTAL_PAGES + 1)}
        for idx, fut in enumerate(as_completed(futures), start=1):
            _, was_cached = fut.result()
            if was_cached:
                cached_count += 1
            else:
                downloaded_count += 1
            if idx % 100 == 0 or idx == TOTAL_PAGES:
                print(
                    f"Pages ready: {idx}/{TOTAL_PAGES} "
                    f"(cached: {cached_count}, downloaded: {downloaded_count})"
                )

    valid_pages = sum(1 for p in range(1, TOTAL_PAGES + 1) if is_valid_png(PAGES_DIR / f"page{p:03d}.png"))
    if valid_pages != TOTAL_PAGES:
        print(f"ERROR: Expected {TOTAL_PAGES} valid PNG pages, found {valid_pages}.", file=sys.stderr)
        return 1

    total_pages_bytes = sum(f.stat().st_size for f in PAGES_DIR.glob("page*.png"))
    text_bytes = TEXT_FILE.stat().st_size
    div_bytes = DIVISIONS_FILE.stat().st_size
    print(
        f"Assets complete: {valid_pages} original PNG pages = {total_pages_bytes / (1024 * 1024):.2f} MB, "
        f"search text = {text_bytes / 1024:.1f} KB, divisions = {div_bytes / 1024:.1f} KB"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
