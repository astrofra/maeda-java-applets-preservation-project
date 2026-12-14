#!/usr/bin/env python3
"""Smoke-launch real entry points from /tmp, including a relocated distribution."""
from pathlib import Path
import os
import shutil
import subprocess
import tempfile
import time

root = Path(__file__).resolve().parents[2]
jdk = os.environ.get('JAVA_HOME')
env = dict(os.environ)
# All runtime resources are local. Invalid proxy endpoints also catch accidental HTTP dependencies.
env['JAVA_TOOL_OPTIONS'] = '-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=9 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=9'

def launch(label, command):
    with tempfile.TemporaryFile(mode='w+t') as output:
        process = subprocess.Popen(command, cwd='/tmp', env=env, stdout=output, stderr=subprocess.STDOUT)
        try:
            time.sleep(2)
            if process.poll() is not None:
                output.seek(0)
                raise AssertionError(f'{label} exited early: {output.read()}')
            jcmd = str(Path(jdk) / 'bin/jcmd') if jdk else 'jcmd'
            report = subprocess.check_output([jcmd, str(process.pid), 'Thread.print'], text=True)
            assert 'AWT-EventQueue' in report and 'AWT-Shutdown' in report
            output.seek(0)
            text = output.read()
            assert 'Exception' not in text and 'Error:' not in text, text
            print(f'PASS: {label}; live AWT window process launched from /tmp with unreachable HTTP proxies')
        finally:
            if process.poll() is None:
                process.terminate()
                process.wait(timeout=10)

launch('root run-java.sh', [str(root / 'run-java.sh')])
with tempfile.TemporaryDirectory(prefix='chasing sakura ') as temporary:
    relocated = Path(temporary) / 'relocated application'
    shutil.copytree(root / 'desktop/build/install/chasing-sakura', relocated)
    launch('relocated Gradle distribution (path with spaces)', [str(relocated / 'bin/chasing-sakura')])
print('External smoke processes terminated after inspection; normal window-close behavior is covered by GuiSmoke.')
