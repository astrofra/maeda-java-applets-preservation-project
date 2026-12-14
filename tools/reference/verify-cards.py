#!/usr/bin/env python3
"""Exercise the recovered greeting-card applets locally, with no CGI transport."""

import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
JAVA_HOME = os.environ.get('MAEDA_JAVA_HOME')


def jdk(command):
    return str(Path(JAVA_HOME) / 'bin' / command) if JAVA_HOME else command


def main():
    for slug, name, bytecode in (
        ('cyberasagao', 'AsagaoReference', 'archive/classes'),
        ('cyberorchid', 'OrchidReference', 'archive/jars/AppletClasses.jar'),
        ('cyberpoinsettia', 'PoinsettiaReference', 'archive/classes'),
    ):
        work = ROOT / 'applets' / slug
        archive = work / bytecode
        destination = ROOT / '.build/java-reference' / slug
        destination.mkdir(parents=True, exist_ok=True)
        reference = Path(__file__).with_name(f'{name}.java')
        subprocess.run([jdk('javac'), '--release', '21', '-cp', str(archive),
                        '-d', str(destination), str(reference)], check=True)
        classpath = os.pathsep.join(map(str, (destination, archive)))
        output = destination if slug == 'cyberpoinsettia' else destination / 'reference.png'
        subprocess.run([jdk('java'), '-Djava.awt.headless=false', '-cp', classpath, name,
                        str(work / 'archive/assets'), str(output)], check=True, timeout=30)


if __name__ == '__main__':
    main()
