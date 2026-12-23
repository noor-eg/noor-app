#!/usr/bin/env python3
"""
Downloads Quran page images (1..604) and clean search text during build time,
flattens transparency onto white RGB, and compresses pages into small WebP files.

Environment variables (optional):
  WEBP_QUALITY   WebP quality 1..100 (default: 35)
  TARGET_WIDTH   Resize width in pixels, 0 keeps original 1260px (default: 900)
  WORKERS        Parallel download/convert workers (default: 8)
"""

from __future__ import annotations

import json
import os
import shutil
import subprocess
import sys
import tempfile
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

ROOT_DIR = Path(__file__).resolve().parent.parent
ASSETS_DIR = ROOT_DIR / "app" / "src" / "main" / "assets"
PAGES_DIR = ASSETS_DIR / "pages"
TEXT_FILE = ASSETS_DIR / "quran_simple.txt"

WEBP_QUALITY = int(os.environ.get("WEBP_QUALITY", "35"))
TARGET_WIDTH = int(os.environ.get("TARGET_WIDTH", "900"))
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


def is_valid_webp(path: Path) -> bool:
    if not path.is_file() or path.stat().st_size < 1024:
        return False
    with path.open("rb") as f:
        header = f.read(12)
    return len(header) == 12 and header[:4] == b"RIFF" and header[8:12] == b"WEBP"


def convert_png_to_webp(png_path: Path, webp_path: Path, has_cwebp: bool) -> None:
    from PIL import Image

    with Image.open(png_path) as img:
        # Flatten transparency onto pure white RGB so removing alpha channel shrinks WebP
        # and dark-mode color inversion in ReaderScreen turns white into pure black.
        if img.mode in ("RGBA", "LA") or (img.mode == "P" and "transparency" in img.info):
            rgba = img.convert("RGBA")
            bg = Image.new("RGB", rgba.size, (255, 255, 255))
            bg.paste(rgba, mask=rgba.split()[3])
            rgb = bg
        else:
            rgb = img.convert("RGB")

        if TARGET_WIDTH > 0 and rgb.width > TARGET_WIDTH:
            new_height = round(rgb.height * (TARGET_WIDTH / rgb.width))
            rgb = rgb.resize((TARGET_WIDTH, new_height), Image.Resampling.LANCZOS)

        tmp_webp = webp_path.with_suffix(".webp.tmp")
        if has_cwebp:
            tmp_flat = webp_path.with_suffix(".flat.png.tmp")
            try:
                rgb.save(tmp_flat, format="PNG")
                subprocess.run(
                    [
                        "cwebp",
                        "-quiet",
                        "-m", "6",
                        "-q", str(WEBP_QUALITY),
                        "-sns", "80",
                        "-segments", "4",
                        "-sharp_yuv",
                        str(tmp_flat),
                        "-o", str(tmp_webp),
                    ],
                    check=True,
                )
            finally:
                tmp_flat.unlink(missing_ok=True)
        else:
            rgb.save(tmp_webp, format="WEBP", quality=WEBP_QUALITY, method=6)

        if not is_valid_webp(tmp_webp):
            tmp_webp.unlink(missing_ok=True)
            raise RuntimeError(f"Generated invalid WebP: {webp_path.name}")
        tmp_webp.replace(webp_path)


def process_page(page: int, temp_dir: Path, has_cwebp: bool) -> tuple[int, bool]:
    name = f"page{page:03d}"
    webp_path = PAGES_DIR / f"{name}.webp"
    if is_valid_webp(webp_path):
        return page, True

    png_url = f"{BASE_URL}/{name}.png"
    png_path = temp_dir / f"{name}.png"
    try:
        data = fetch_bytes(png_url)
        png_path.write_bytes(data)
        convert_png_to_webp(png_path, webp_path, has_cwebp)
        return page, False
    finally:
        png_path.unlink(missing_ok=True)


def prepare_search_text() -> bool:
    if TEXT_FILE.is_file() and TEXT_FILE.stat().st_size >= MIN_VALID_TEXT_BYTES:
        line_count = sum(1 for _ in TEXT_FILE.open("r", encoding="utf-8"))
        if line_count >= MIN_VALID_AYAH_COUNT:
            return True

    print("Downloading Quran search text index...")
    raw = fetch_bytes(TEXT_URL, timeout=45)
    payload = json.loads(raw.decode("utf-8"))
    if payload.get("code") != 200 or payload.get("status") != "OK":
        raise RuntimeError(f"Unexpected API response from {TEXT_URL}")

    surahs = payload["data"]["surahs"]
    lines: list[str] = []
    for surah in surahs:
        s_num = int(surah["number"])
        if not (1 <= s_num <= 114):
            continue
        for ayah in surah["ayahs"]:
            a_num = int(ayah["numberInSurah"])
            page = max(1, min(TOTAL_PAGES, int(ayah["page"])))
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

    if len(lines) < MIN_VALID_AYAH_COUNT:
        raise RuntimeError(f"Too few ayahs parsed: {len(lines)} < {MIN_VALID_AYAH_COUNT}")

    tmp_text = TEXT_FILE.with_suffix(".txt.tmp")
    tmp_text.write_text("\n".join(lines) + "\n", encoding="utf-8")
    tmp_text.replace(TEXT_FILE)
    print(f"Saved search index: {len(lines)} ayahs ({TEXT_FILE.stat().st_size / 1024:.1f} KB)")
    return False


def main() -> int:
    PAGES_DIR.mkdir(parents=True, exist_ok=True)
    ASSETS_DIR.mkdir(parents=True, exist_ok=True)

    # Ensure Pillow is available
    try:
        import PIL  # noqa: F401
    except ImportError:
        print("ERROR: Pillow (python3-pil) is required to convert PNG pages to WebP.", file=sys.stderr)
        return 1

    has_cwebp = shutil.which("cwebp") is not None
    print(
        f"Preparing assets: quality={WEBP_QUALITY}, target_width={TARGET_WIDTH or 'original'}, "
        f"encoder={'cwebp' if has_cwebp else 'Pillow'}"
    )

    text_cached = prepare_search_text()
    if text_cached:
        print("Search index already cached and valid.")

    cached_count = 0
    converted_count = 0
    with tempfile.TemporaryDirectory(prefix="noor_pages_") as td:
        temp_dir = Path(td)
        with ThreadPoolExecutor(max_workers=WORKERS) as pool:
            futures = {pool.submit(process_page, p, temp_dir, has_cwebp): p for p in range(1, TOTAL_PAGES + 1)}
            for idx, fut in enumerate(as_completed(futures), start=1):
                _, was_cached = fut.result()
                if was_cached:
                    cached_count += 1
                else:
                    converted_count += 1
                if idx % 100 == 0 or idx == TOTAL_PAGES:
                    print(f"Pages ready: {idx}/{TOTAL_PAGES} (cached: {cached_count}, built: {converted_count})")

    valid_pages = sum(1 for p in range(1, TOTAL_PAGES + 1) if is_valid_webp(PAGES_DIR / f"page{p:03d}.webp"))
    if valid_pages != TOTAL_PAGES:
        print(f"ERROR: Expected {TOTAL_PAGES} valid WebP pages, found {valid_pages}.", file=sys.stderr)
        return 1

    total_pages_bytes = sum(f.stat().st_size for f in PAGES_DIR.glob("page*.webp"))
    text_bytes = TEXT_FILE.stat().st_size
    print(
        f"Assets complete: {valid_pages} WebP pages = {total_pages_bytes / (1024 * 1024):.2f} MB, "
        f"search text = {text_bytes / 1024:.1f} KB"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
