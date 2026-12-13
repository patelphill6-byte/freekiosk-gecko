#!/usr/bin/env python3
"""Create an unsigned FreeKiosk APK with user-supplied Gecko LGPL libraries."""
import argparse
import copy
from pathlib import Path
import re
import shutil
import struct
from zipfile import ZipFile

LIBS = ("liblgpllibs.so", "libmozavcodec.so", "libmozavutil.so")
ABIS = {"armeabi-v7a": (1, 40), "arm64-v8a": (2, 183)}
V1 = re.compile(r"^META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC)|SIG-[^/]+)$", re.I)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("libraries", type=Path, help="directory with one subfolder per Android ABI")
    parser.add_argument("output", type=Path, help="new, unsigned APK")
    args = parser.parse_args()
    replacements = {}
    try:
        for abi, (elf_class, machine) in ABIS.items():
            for lib in LIBS:
                path = args.libraries / abi / lib
                with path.open("rb") as f:
                    header = f.read(20)
                if (header[:4] != b"\x7fELF" or len(header) != 20
                        or header[4:7] != bytes((elf_class, 1, 1))
                        or struct.unpack_from("<HH", header, 16) != (3, machine)):
                    raise ValueError(f"{path}: keine passende ELF-Shared-Library für {abi}")
                replacements[f"lib/{abi}/{lib}"] = path
        with ZipFile(args.apk) as source:
            names = source.namelist()
            if len(names) != len(set(names)):
                raise ValueError("APK enthält doppelte ZIP-Einträge")
            missing = replacements.keys() - set(names)
            if missing:
                raise ValueError("APK-Einträge fehlen: " + ", ".join(sorted(missing)))
            # Rewriting the ZIP also removes the old v2/v3 signing block.
            with args.output.open("xb") as file:
                try:
                    with ZipFile(file, "w") as out:
                        for info in source.infolist():
                            if V1.fullmatch(info.filename):
                                continue
                            path = replacements.get(info.filename)
                            with (path.open("rb") if path else source.open(info)) as data:
                                with out.open(copy.copy(info), "w") as entry:
                                    shutil.copyfileobj(data, entry, length=1024 * 1024)
                except BaseException:
                    args.output.unlink()
                    raise
    except (OSError, ValueError) as error:
        parser.exit(1, f"Fehler: {error}\n")


if __name__ == "__main__":
    main()
