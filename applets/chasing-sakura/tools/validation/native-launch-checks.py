#!/usr/bin/env python3
"""Check the shell launcher and an installed native tree from another cwd."""
from pathlib import Path
import os
import subprocess
import tempfile
root=Path(__file__).resolve().parents[2]
def run(command,**kwargs):
    return subprocess.run([str(x) for x in command],check=True,capture_output=True,text=True,**kwargs)
with tempfile.TemporaryDirectory(prefix='chasing sakura ') as tmp:
    target=Path(tmp)/'relocated application'
    run(['cmake','--install',root/'native-sdl2/build','--prefix',target,'--config','Release'])
    env=dict(os.environ,PATH='/usr/bin:/bin')
    env.pop('JAVA_HOME',None)
    result=run([target/'chasing-sakura','--frames','60','--report',Path(tmp)/'relocated.txt'],cwd='/tmp',env=env)
    print('PASS: relocated native executable and assets in path with spaces, cwd=/tmp, without JDK in PATH')
    print((Path(tmp)/'relocated.txt').read_text().strip())
    run([root/'run-cpp.sh','--frames','60','--report',Path(tmp)/'launcher.txt'],cwd='/tmp')
    print('PASS: root run-cpp.sh builds and launches from /tmp')
    print((Path(tmp)/'launcher.txt').read_text().strip())
print('These executables link the installed SDL2; this is not a bundled-SDL distribution test.')
