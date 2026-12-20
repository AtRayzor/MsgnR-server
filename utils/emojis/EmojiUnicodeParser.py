#!/usr/bin/env python3
"""
Parse Unicode emoji-test.txt into a structured JSON file.

Source: https://www.unicode.org/Public/17.0.0/emoji/emoji-test.txt

Output structure:
{
  "version": "17.0",
  "date": "...",
  "groups": [
    {
      "name": "Smileys & Emotion",
      "subgroups": [
        {
          "name": "face-smiling",
          "emojis": [
            {
              "code_points": "1F600",
              "emoji": "😀",
              "status": "fully-qualified",
              "emoji_version": "E1.0",
              "name": "grinning face"
            },
            ...
          ]
        },
        ...
      ]
    },
    ...
  ]
}
"""

import re
import json
import urllib.request
from typing import Optional


SOURCE_URL = "https://www.unicode.org/Public/17.0.0/emoji/emoji-test.txt"
OUTPUT_FILE = "emoji.json"

# Matches emoji data lines, e.g.:
#   1F600                ; fully-qualified     # 😀 E1.0 grinning face
EMOJI_LINE_RE = re.compile(
    r"^(?P<code_points>[0-9A-F ]+?)\s*;\s*(?P<status>\S+)\s+#\s*(?P<emoji>\S+)\s+(?P<version>E[\d.]+)\s+(?P<name>.+)$"
)


def fetch_text(url: str) -> str:
    print(f"Fetching {url} ...")
    with urllib.request.urlopen(url) as resp:
        return resp.read().decode("utf-8")


def extract_header_meta(lines: list[str]) -> dict:
    """Pull version and date from the file header comments."""
    meta = {}
    for line in lines[:20]:
        if line.startswith("# Date:"):
            meta["date"] = line.split(":", 1)[1].strip()
        elif "Version:" in line:
            m = re.search(r"Version:\s*([\d.]+)", line)
            if m:
                meta["version"] = m.group(1)
    return meta


def parse(text: str) -> dict:
    lines = text.splitlines()
    meta = extract_header_meta(lines)

    groups: list[dict] = []
    current_group: Optional[dict] = None
    current_subgroup: Optional[dict] = None

    for line in lines:
        stripped = line.strip()

        # Group header
        if stripped.startswith("# group:"):
            group_name = stripped[len("# group:"):].strip()
            current_group = {"name": group_name, "subgroups": []}
            groups.append(current_group)
            current_subgroup = None
            continue

        # Subgroup header
        if stripped.startswith("# subgroup:"):
            subgroup_name = stripped[len("# subgroup:"):].strip()
            current_subgroup = {"name": subgroup_name, "emojis": []}
            if current_group is not None:
                current_group["subgroups"].append(current_subgroup)
            continue

        # Skip blank lines and other comments
        if not stripped or stripped.startswith("#"):
            continue

        # Emoji data line
        m = EMOJI_LINE_RE.match(stripped)
        if m and current_subgroup is not None:
            current_subgroup["emojis"].append({
                "codePoints": m.group("code_points").strip(),
                "emoji": m.group("emoji"),
                "status": m.group("status"),
                "emojiVersion": m.group("version"),
                "name": m.group("name").strip(),
            })

    return {
        "version": meta.get("version", "unknown"),
        "date": meta.get("date", "unknown"),
        "groups": groups,
    }


def summarise(data: dict) -> None:
    total_emojis = sum(
        len(sg["emojis"])
        for g in data["groups"]
        for sg in g["subgroups"]
    )
    print(f"  Emoji version : {data['version']}")
    print(f"  Date          : {data['date']}")
    print(f"  Groups        : {len(data['groups'])}")
    print(f"  Subgroups     : {sum(len(g['subgroups']) for g in data['groups'])}")
    print(f"  Total entries : {total_emojis}")


def main() -> None:
    text = fetch_text(SOURCE_URL)
    data = parse(text)

    with open(OUTPUT_FILE, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

    print(f"\nParsed successfully → {OUTPUT_FILE}")
    summarise(data)


if __name__ == "__main__":
    main()