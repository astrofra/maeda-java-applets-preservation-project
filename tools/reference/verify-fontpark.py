#!/usr/bin/env python3
"""Exercise the published FontPark panels directly from their three archived JARs."""

import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
JAVA_HOME = os.environ.get('MAEDA_JAVA_HOME')


def jdk(command):
    return str(Path(JAVA_HOME) / 'bin' / command) if JAVA_HOME else command


def main():
    for slug in ('moriwater', 'moritree', 'morigolf'):
        work = ROOT / 'applets' / slug
        archive = work / 'archive/jars/AppletClasses.jar'
        dest = ROOT / '.build/java-reference' / slug
        dest.mkdir(parents=True, exist_ok=True)
        subprocess.run([jdk('javac'), '--release', '21', '-cp', str(archive), '-d', str(dest),
                        str(Path(__file__).with_name('FontParkReference.java'))], check=True)
        classpath = os.pathsep.join(map(str, (dest, archive)))
        subprocess.run([jdk('java'), '-Djava.awt.headless=false', '-cp', classpath, 'FontParkReference',
                        slug, str(work / 'archive/assets'), str(dest / 'reference.png')], check=True)


if __name__ == '__main__':
    main()
