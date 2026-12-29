#!/usr/bin/env python3
"""Tap the centre of the on-screen node whose text or description matches, after
scrolling the screen if it is not visible yet.

    tap_text.py "About" [more words to try] [--scroll N]

Exits non-zero when nothing matched, so a CI step fails loudly instead of
capturing a screenshot of the wrong screen.
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ADB = __import__("os").environ.get("ADB", "adb")


def dump():
    subprocess.run([ADB, "shell", "uiautomator", "dump", "/sdcard/ui.xml"], check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    xml = subprocess.run([ADB, "exec-out", "cat", "/sdcard/ui.xml"], check=True,
                         capture_output=True).stdout
    return ET.fromstring(xml)


def find(root, words):
    for node in root.iter("node"):
        text = (node.get("text") or "").strip()
        desc = (node.get("content-desc") or "").strip()
        for word in words:
            if text == word or desc == word or (word in text) or (word in desc):
                bounds = re.findall(r"\d+", node.get("bounds") or "")
                if len(bounds) == 4:
                    x1, y1, x2, y2 = map(int, bounds)
                    if x2 > x1 and y2 > y1:
                        return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    scroll = 0
    for arg in sys.argv[1:]:
        if arg.startswith("--scroll"):
            scroll = int(arg.split("=", 1)[1]) if "=" in arg else 3
    for attempt in range(scroll + 1):
        hit = find(dump(), args)
        if hit:
            subprocess.run([ADB, "shell", "input", "tap", str(hit[0]), str(hit[1])], check=True)
            time.sleep(1.5)
            print(f"tapped {args[0]!r} at {hit}")
            return 0
        if attempt < scroll:
            subprocess.run([ADB, "shell", "input", "swipe", "540", "1700", "540", "700", "300"], check=True)
            time.sleep(1.2)
    print(f"not found: {args}", file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
