#!/usr/bin/env python3

from __future__ import annotations

import argparse
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path


ROOT = Path(__file__).resolve().parent
DEFAULT_INPUT_PATH = ROOT / "applets"
DEFAULT_OUTPUT_DIR = ROOT / "source"

KNOWN_JAR_PATTERNS = {
    "cfr": [
        "/opt/homebrew/Cellar/cfr-decompiler/*/libexec/*.jar",
        "/usr/local/Cellar/cfr-decompiler/*/libexec/*.jar",
    ],
    "procyon": [
        "/opt/homebrew/Cellar/procyon-decompiler/*/libexec/*.jar",
        "/usr/local/Cellar/procyon-decompiler/*/libexec/*.jar",
    ],
}

BREW_FORMULAE = {
    "cfr": "cfr-decompiler",
    "procyon": "procyon-decompiler",
}


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description=(
            "Decompile one Java class or every class in a directory with CFR "
            "and Procyon, then store the generated sources under source/cfr "
            "and source/procyon."
        )
    )
    parser.add_argument(
        "input_path",
        nargs="?",
        default=str(DEFAULT_INPUT_PATH),
        help=(
            "Path to a .class file or to a directory containing .class files "
            f"(default: {DEFAULT_INPUT_PATH})"
        ),
    )
    parser.add_argument(
        "-o",
        "--output-dir",
        default=str(DEFAULT_OUTPUT_DIR),
        help=f"Directory that will receive the decompiled sources (default: {DEFAULT_OUTPUT_DIR})",
    )
    parser.add_argument(
        "--java",
        default=os.environ.get("JAVA_BIN", "java"),
        help="Java executable to use (default: java, or JAVA_BIN if set)",
    )
    parser.add_argument(
        "--cfr-jar",
        default=os.environ.get("CFR_JAR"),
        help="Explicit path to the CFR jar (default: auto-detect or CFR_JAR)",
    )
    parser.add_argument(
        "--procyon-jar",
        default=os.environ.get("PROCYON_JAR"),
        help="Explicit path to the Procyon jar (default: auto-detect or PROCYON_JAR)",
    )
    return parser.parse_args()


def run_and_capture(command: list[str]) -> str:
    result = subprocess.run(
        command,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        check=True,
    )
    return result.stdout.strip()


def discover_brew_jar(tool_name: str) -> list[Path]:
    brew = shutil.which("brew")
    if not brew:
        return []

    formula = BREW_FORMULAE[tool_name]
    try:
        prefix = run_and_capture([brew, "--prefix", formula])
    except (subprocess.CalledProcessError, FileNotFoundError):
        return []

    libexec = Path(prefix) / "libexec"
    if not libexec.is_dir():
        return []

    return sorted(path for path in libexec.glob("*.jar") if path.is_file())


def discover_known_jars(tool_name: str) -> list[Path]:
    matches: list[Path] = []
    for pattern in KNOWN_JAR_PATTERNS[tool_name]:
        matches.extend(sorted(Path("/").glob(pattern.lstrip("/"))))
    return [path for path in matches if path.is_file()]


def resolve_jar(tool_name: str, explicit_path: str | None) -> Path:
    candidates: list[Path] = []

    if explicit_path:
        explicit_candidate = Path(explicit_path).expanduser().resolve()
        if not explicit_candidate.is_file():
            raise FileNotFoundError(f"{tool_name} jar not found: {explicit_candidate}")
        candidates.append(explicit_candidate)

    candidates.extend(discover_brew_jar(tool_name))
    candidates.extend(discover_known_jars(tool_name))

    seen: set[Path] = set()
    ordered_candidates: list[Path] = []
    for candidate in candidates:
        resolved = candidate.resolve()
        if resolved in seen or not resolved.is_file():
            continue
        seen.add(resolved)
        ordered_candidates.append(resolved)

    if ordered_candidates:
        return ordered_candidates[0]

    env_var = "CFR_JAR" if tool_name == "cfr" else "PROCYON_JAR"
    formula = BREW_FORMULAE[tool_name]
    raise FileNotFoundError(
        f"Unable to locate the {tool_name} jar. "
        f"Pass --{tool_name}-jar, set {env_var}, or install `{formula}`."
    )


def run_decompiler(name: str, command: list[str]) -> None:
    print(f"[{name}] {' '.join(command)}", flush=True)
    subprocess.run(command, check=True)


def copy_generated_files(source_dir: Path, target_dir: Path) -> list[Path]:
    generated_files: list[Path] = []
    for path in sorted(source_dir.rglob("*")):
        if not path.is_file():
            continue

        relative_path = path.relative_to(source_dir)
        destination = target_dir / relative_path
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(path, destination)
        generated_files.append(destination)

    return generated_files


def reset_generated_output(output_dir: Path) -> None:
    for tool_dir_name in ("cfr", "procyon"):
        tool_dir = output_dir / tool_dir_name
        if tool_dir.exists():
            shutil.rmtree(tool_dir)
        tool_dir.mkdir(parents=True, exist_ok=True)


def collect_class_files(input_path: Path) -> list[Path]:
    if input_path.is_file():
        if input_path.suffix != ".class":
            raise FileNotFoundError(f"Input file is not a .class file: {input_path}")
        return [input_path]

    if input_path.is_dir():
        class_files = sorted(path.resolve() for path in input_path.rglob("*.class") if path.is_file())
        if not class_files:
            raise FileNotFoundError(f"No .class files found in directory: {input_path}")
        return class_files

    raise FileNotFoundError(f"Input path not found: {input_path}")


def decompile_with_cfr(java_bin: str, cfr_jar: Path, class_file: Path, output_dir: Path) -> list[Path]:
    with tempfile.TemporaryDirectory(prefix="cfr-output-") as tmp_dir:
        temp_output = Path(tmp_dir)
        run_decompiler(
            "CFR",
            [
                java_bin,
                "-jar",
                str(cfr_jar),
                str(class_file),
                "--outputdir",
                str(temp_output),
            ],
        )
        return copy_generated_files(temp_output, output_dir / "cfr")


def decompile_with_procyon(
    java_bin: str,
    procyon_jar: Path,
    class_file: Path,
    output_dir: Path,
) -> list[Path]:
    with tempfile.TemporaryDirectory(prefix="procyon-output-") as tmp_dir:
        temp_output = Path(tmp_dir)
        run_decompiler(
            "Procyon",
            [
                java_bin,
                "-jar",
                str(procyon_jar),
                "-o",
                str(temp_output),
                str(class_file),
            ],
        )
        return copy_generated_files(temp_output, output_dir / "procyon")


def main() -> int:
    args = parse_args()

    input_path = Path(args.input_path).expanduser().resolve()
    output_dir = Path(args.output_dir).expanduser().resolve()

    try:
        class_files = collect_class_files(input_path)
    except FileNotFoundError as error:
        print(error, file=sys.stderr)
        return 1

    try:
        cfr_jar = resolve_jar("cfr", args.cfr_jar)
        procyon_jar = resolve_jar("procyon", args.procyon_jar)
    except FileNotFoundError as error:
        print(error, file=sys.stderr)
        return 1

    output_dir.mkdir(parents=True, exist_ok=True)
    if input_path.is_dir():
        reset_generated_output(output_dir)

    print(f"Input path: {input_path}", flush=True)
    print(f"Output dir: {output_dir}", flush=True)
    print(f"CFR jar: {cfr_jar}", flush=True)
    print(f"Procyon jar: {procyon_jar}", flush=True)

    cfr_outputs: list[Path] = []
    procyon_outputs: list[Path] = []

    try:
        for class_file in class_files:
            print(f"Decompiling {class_file}", flush=True)
            cfr_outputs.extend(decompile_with_cfr(args.java, cfr_jar, class_file, output_dir))
            procyon_outputs.extend(decompile_with_procyon(args.java, procyon_jar, class_file, output_dir))
    except subprocess.CalledProcessError as error:
        print(f"Decompiler failed with exit code {error.returncode}: {error.cmd}", file=sys.stderr)
        return error.returncode or 1
    except FileNotFoundError as error:
        print(f"Executable not found: {error}", file=sys.stderr)
        return 1

    for path in cfr_outputs + procyon_outputs:
        print(f"Generated {path}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
