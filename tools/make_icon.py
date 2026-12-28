"""Export the flat Rime vector mod icon from assets/icon.svg.

Writes assets/icon.png (512 px, for Modrinth) and the 128 px icon that ships in the jar for Mod Menu.
"""

from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
SVG = ROOT / "assets/icon.svg"


def main() -> None:
    outputs = {
        ROOT / "assets/icon.png": 512,
        ROOT / "common/src/main/resources/assets/justtyping/icon.png": 128,
    }
    for path, size in outputs.items():
        path.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(
            ["rsvg-convert", "-w", str(size), "-h", str(size), str(SVG), "-o", str(path)],
            check=True,
        )
        print(f"Wrote {path.relative_to(ROOT)} ({size} px)")


if __name__ == "__main__":
    main()
