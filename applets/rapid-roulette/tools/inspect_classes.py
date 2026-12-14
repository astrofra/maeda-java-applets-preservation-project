#!/usr/bin/env python3
"""Inventory class files and JARs without a JVM, execution, extraction or network."""

import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import re
import struct
import sys
import zipfile


PLATFORM_PREFIXES = ("java/", "javax/", "jdk/", "sun/", "com/sun/", "org/w3c/dom/", "org/xml/sax/")
MAX_CLASS_BYTES = 16 * 1024 * 1024
DESCRIPTOR_TYPE = re.compile(r"L([^;<>\[\]():]+)(?:;|<)")


class Reader:
    def __init__(self, data):
        self.data = data
        self.offset = 0

    def take(self, count):
        end = self.offset + count
        if end > len(self.data):
            raise ValueError(f"Truncated class at byte {self.offset}")
        value = self.data[self.offset:end]
        self.offset = end
        return value

    def u1(self):
        return self.take(1)[0]

    def u2(self):
        return struct.unpack(">H", self.take(2))[0]

    def u4(self):
        return struct.unpack(">I", self.take(4))[0]


def modified_utf8(raw):
    # JVM strings encode NUL as C0 80 and supplementary characters as surrogate pairs.
    value = raw.replace(b"\xc0\x80", b"\x00").decode("utf-8", errors="surrogatepass")
    return value.encode("utf-16-le", errors="surrogatepass").decode("utf-16-le", errors="surrogatepass")


def inspect_class(data, origin, all_utf8=False):
    reader = Reader(data)
    if reader.take(4) != b"\xca\xfe\xba\xbe":
        raise ValueError("Not a Java class (wrong magic; possibly an HTML error page)")
    minor, major, count = reader.u2(), reader.u2(), reader.u2()
    if count < 1:
        raise ValueError("Empty constant pool")
    pool = [None] * count
    index = 1
    while index < count:
        tag = reader.u1()
        if tag == 1:
            value = modified_utf8(reader.take(reader.u2()))
        elif tag in (7, 8, 16, 19, 20):
            value = reader.u2()
        elif tag in (3, 4):
            value = reader.take(4)
        elif tag in (5, 6):
            value = reader.take(8)
        elif tag in (9, 10, 11, 12, 17, 18):
            value = (reader.u2(), reader.u2())
        elif tag == 15:
            value = (reader.u1(), reader.u2())
        else:
            raise ValueError(f"Unknown constant-pool tag {tag} at index {index}")
        pool[index] = (tag, value)
        if tag in (5, 6):
            if index + 1 >= count:
                raise ValueError("Long/double missing its reserved pool slot")
            index += 1
        index += 1

    def entry(index, expected):
        if not 0 < index < count or pool[index] is None or pool[index][0] != expected:
            raise ValueError(f"Invalid constant-pool reference {index}, expected tag {expected}")
        return pool[index][1]

    def utf8(index):
        return entry(index, 1)

    def class_name(index):
        return utf8(entry(index, 7))

    reader.u2()  # access flags
    name = class_name(reader.u2())
    super_index = reader.u2()
    superclass = class_name(super_index) if super_index else None
    interfaces = [class_name(reader.u2()) for _ in range(reader.u2())]

    def attributes():
        for _ in range(reader.u2()):
            utf8(reader.u2())
            reader.take(reader.u4())

    # Check outer structure and declared lengths; Code payloads are not verified here.
    for _ in range(2):  # fields, methods
        for _ in range(reader.u2()):
            reader.u2()
            utf8(reader.u2())
            utf8(reader.u2())
            attributes()
    attributes()
    if reader.offset != len(data):
        raise ValueError("Unexpected trailing bytes after the class structure")

    utf8_values = sorted({value for item in pool if item is not None for tag, value in [item] if tag == 1})
    direct = set()
    strings = set()
    for item in pool:
        if item is None:
            continue
        tag, value = item
        if tag == 7:
            ref = utf8(value)
            if ref.startswith("["):
                direct.update(DESCRIPTOR_TYPE.findall(ref))
            else:
                direct.add(ref)
        elif tag == 8:
            strings.add(utf8(value))
    direct.discard(name)
    candidates = {ref for value in utf8_values for ref in DESCRIPTOR_TYPE.findall(value)} - direct - {name}
    references = direct | candidates
    result = {
        "origin": origin,
        "name": name,
        "superclass": superclass,
        "interfaces": interfaces,
        "major_version": major,
        "minor_version": minor,
        "bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "class_references": sorted(direct),
        "descriptor_candidates": sorted(candidates),
        "application_references": sorted(ref for ref in references if not ref.startswith(PLATFORM_PREFIXES)),
        "platform_candidates": sorted(ref for ref in references if ref.startswith(PLATFORM_PREFIXES)),
        "strings": sorted(strings),
    }
    if all_utf8:
        result["utf8"] = utf8_values
    return result


def inventory(paths, all_utf8=False):
    classes, errors = [], []
    seen = set()

    def inspect(data, origin):
        try:
            classes.append(inspect_class(data, origin, all_utf8))
        except (ValueError, struct.error) as error:
            errors.append({"origin": origin, "error": str(error)})

    for path in paths:
        sources = sorted(p for p in path.rglob("*") if p.is_file() and p.suffix.lower() in (".class", ".jar", ".zip")) if path.is_dir() else [path]
        for source in sources:
            resolved = source.resolve()
            if resolved in seen:
                continue
            seen.add(resolved)
            try:
                if source.suffix.lower() in (".jar", ".zip"):
                    with zipfile.ZipFile(source) as archive:
                        for info in archive.infolist():
                            if info.is_dir() or not info.filename.endswith(".class"):
                                continue
                            origin = f"{source}!/{info.filename}"
                            try:
                                if info.file_size > MAX_CLASS_BYTES:
                                    raise ValueError("Class exceeds 16 MiB inspection limit")
                                inspect(archive.read(info), origin)
                            except (OSError, ValueError, RuntimeError, zipfile.BadZipFile) as error:
                                errors.append({"origin": origin, "error": str(error)})
                else:
                    if source.stat().st_size > MAX_CLASS_BYTES:
                        raise ValueError("Class exceeds 16 MiB inspection limit")
                    inspect(source.read_bytes(), str(source))
            except (OSError, ValueError, RuntimeError, zipfile.BadZipFile) as error:
                errors.append({"origin": str(source), "error": str(error)})
    names = Counter(item["name"] for item in classes)
    missing = sorted({ref for item in classes for ref in item["application_references"]} - names.keys())
    return {
        "classes": classes,
        "defined_classes": sorted(names),
        "unresolved_application_references": missing,
        "duplicate_class_names": {name: count for name, count in names.items() if count > 1},
        "errors": errors,
        "limitations": [
            "Descriptor candidates are hints, not guaranteed dependencies; inspect bytecode/source.",
            "Platform prefixes are heuristic; verify javax and legacy extensions against the target JDK.",
            "Computed paths and reflection may require further inspection.",
            "Outer class structure is checked, but bytecode and nested attribute payloads are not verified.",
            "JAR variants retain their entry origin; duplicate names need classpath/multi-release analysis.",
        ],
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("paths", nargs="+", type=Path, help="Class, directory, JAR or ZIP")
    parser.add_argument("--all-utf8", action="store_true", help="Include all decoded constant-pool UTF-8 entries")
    args = parser.parse_args()
    report = inventory(args.paths, args.all_utf8)
    print(json.dumps(report, ensure_ascii=True, indent=2))
    return 1 if report["errors"] else 0


if __name__ == "__main__":
    sys.exit(main())
