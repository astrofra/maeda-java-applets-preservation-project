#!/usr/bin/env python3
"""Exercise the three original applets in a local AWT reference host."""

import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
OUTPUT = ROOT / '.build/java-reference'
JAVA_HOME = os.environ.get('MAEDA_JAVA_HOME')


def jdk(command):
    return str(Path(JAVA_HOME) / 'bin' / command) if JAVA_HOME else command


def main():
    for slug, name in (('imda', 'IMDAReference'), ('snow', 'SnowReference'),
                       ('number-racer', 'RacerReference')):
        source = Path(__file__).with_name(f'{name}.java')
        work = ROOT / 'applets' / slug
        archive = work / 'archive/classes'
        output = OUTPUT / slug
        output.mkdir(parents=True, exist_ok=True)
        subprocess.run([jdk('javac'), '--release', '21', '-cp', str(archive),
                        '-d', str(output), str(source)], check=True)
        classpath = os.pathsep.join(map(str, (output, archive)))
        extra = [str(work)] if slug == 'snow' else []
        subprocess.run([jdk('java'), '-Djava.awt.headless=false', '-cp', classpath,
                        name, *extra, str(output / 'reference.png')], check=True)
        print(f'{slug}: archived Java state checks passed', flush=True)


if __name__ == '__main__':
    main()
