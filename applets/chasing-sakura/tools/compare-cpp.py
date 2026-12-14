#!/usr/bin/env python3
"""Compare real Java/C++ state, pixels, PCM, and fixed-step schedulers. Needs JDK and Pillow."""
from pathlib import Path
import json
import os
import subprocess
from PIL import Image, ImageChops

root=Path(__file__).resolve().parents[1]
build=root/'native-sdl2/build'
comparison=build/'comparison'
java= comparison/'java';cpp=comparison/'cpp'
for p in (java,cpp,root/'desktop/build/checks'):p.mkdir(parents=True,exist_ok=True)
env=dict(os.environ,TZ='Europe/Paris')
def run(*args):
    return subprocess.run([str(a) for a in args],cwd=root,env=env,check=True,capture_output=True,text=True)
run('javac','--release','21','-cp',root/'desktop/build/standalone/classes','-d',root/'desktop/build/checks',
    root/'tools/validation/NativeReference.java',root/'tools/validation/TimingReference.java')
classpath=str(root/'desktop/build/checks')+os.pathsep+str(root/'desktop/build/standalone/classes')
run('java','-Djava.awt.headless=true','-Duser.timezone=Europe/Paris','-cp',classpath,'NativeReference',java)
run(build/'sakura_reference',root/'desktop/assets',java/'replay.txt',cpp)
jstates=(java/'states.csv').read_bytes();cstates=(cpp/'states.csv').read_bytes()
assert jstates==cstates,'Java/native model-state difference'
report={'model_frames_identical':len(jstates.splitlines()),'pcm_samples_identical':0,'raster':{},'timing':{}}
for p in java.glob('note-*.pcm'):
    assert p.read_bytes()==(cpp/p.name).read_bytes(),p.name
    report['pcm_samples_identical']+=1
for p in sorted(java.glob('*.png')):
    a=Image.open(p).convert('RGB');b=Image.open(cpp/p.with_suffix('.ppm').name).convert('RGB')
    diff=ImageChops.difference(a,b)
    raw=diff.tobytes()
    pixels=sum(1 for i in range(0,len(raw),3) if raw[i:i+3]!=b'\0\0\0')
    # Different AWT/software edge coverage is measured, not described as pixel equality.
    assert pixels/120000<=0.02,(p.name,pixels)
    report['raster'][p.stem]={'different_pixels':pixels,'total_pixels':120000,'different_percent':round(pixels/1200,4)}
    b.save(cpp/p.name)

final_states=[]
for mode in ('30hz','60hz','144hz','jitter','long-stall'):
    callbacks=set()
    if mode.endswith('hz'):
        hz=int(mode[:-2]);callbacks={i*1_000_000_000//hz for i in range(1,5*hz+1)}
    else:
        now=0;gaps=[3,17,41,130,9,67,11]
        while now<5000:
            now+=gaps[len(callbacks)%len(gaps)];callbacks.add(min(now,5000)*1_000_000)
    events={250:('press',30,378),260:('release',30,378),500:('move',150,200),850:('move',250,100),
            1500:('press',20,100),2000:('suspend',0,0),2200:('move',50,50),3000:('resume',0,0),
            3500:('move',100,300),4800:('restart',0,0),5000:('poll',0,0)}
    if mode=='long-stall':callbacks={ns for ns in callbacks if not 3_600_000_000<ns<4_300_000_000}
    timeline={ns:('poll',0,0) for ns in callbacks}
    timeline.update({ms*1_000_000:v for ms,v in events.items()})
    path=comparison/(mode+'.events')
    path.write_text(''.join(f'{ns} {e} {x} {y}\n' for ns,(e,x,y) in sorted(timeline.items())))
    jfile=java/(mode+'.csv');cfile=cpp/(mode+'.csv')
    run('java','-Djava.awt.headless=true','-Duser.timezone=Europe/Paris','-cp',classpath,'TimingReference',path,jfile)
    run(build/'sakura_timing',root/'desktop/assets',path,cfile)
    assert jfile.read_bytes()==cfile.read_bytes(),'Java/native timing mismatch: '+mode
    final=jfile.read_text().splitlines()[-1]
    values=final.split(',');report['timing'][mode]={'event_states_identical':len(jfile.read_text().splitlines()),'ticks':int(values[0]),'discarded_ns':int(values[1])}
    if mode!='long-stall':final_states.append(final)
assert len(set(final_states))==1,'Presentation rates changed final state'
(root/'evidence/cpp-comparison.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(report,indent=2))
