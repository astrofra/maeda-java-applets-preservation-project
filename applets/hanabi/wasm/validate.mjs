// Validate the extracted upload ZIP, outside the repository, over plain nested HTTP.
import assert from 'node:assert/strict';
import {createHash} from 'node:crypto';
import {createServer} from 'node:http';
import {mkdtemp, mkdir, readFile, writeFile, rm} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {execFileSync} from 'node:child_process';
import {chromium, firefox, webkit} from 'playwright';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const zip = path.join(root, 'dist/wasm/hanabi.zip');
const scratch = await mkdtemp(path.join(tmpdir(), 'Hanabi été '));
const site = path.join(scratch, 'gallery', 'Hanabi été');
const output = path.join(root, 'wasm/build/validation');
await mkdir(site, {recursive: true});
await mkdir(output, {recursive: true});
const mime = {'.html': 'text/html; charset=iso-8859-1', '.js': 'text/javascript',
  '.wasm': 'application/wasm', '.css': 'text/css', '.gif': 'image/gif', '.png': 'image/png'};
const server = createServer(async (req, res) => {
  try {
    let name = decodeURIComponent(new URL(req.url, 'http://localhost').pathname);
    if (name.endsWith('/')) name += 'index.html';
    const file = path.resolve(scratch, `.${name}`);
    if (!file.startsWith(scratch + path.sep)) throw new Error('Invalid path');
    const data = await readFile(file);
    res.writeHead(200, {'Content-Type': mime[path.extname(file)] || 'application/octet-stream'});
    res.end(data);
  } catch { res.writeHead(404); res.end('Not found'); }
});
await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
const origin = `http://127.0.0.1:${server.address().port}`;
const url = `${origin}/gallery/Hanabi%20%C3%A9t%C3%A9/`;
const hash = bytes => createHash('sha256').update(bytes).digest('hex');
const value = (page, field, index = 0) => page.evaluate(([f,i]) => window.hanabi._hanabi_value(f,i), [field,index]);
const command = (page, line) => page.evaluate(line => window.hanabi.ccall('hanabi_test_command','string',['string'],[line]), line);
async function ready(page, address = url) {
  await page.goto(address, {timeout: 15000});
  await page.waitForFunction(() => ['ready','error'].includes(document.documentElement.dataset.hanabi), null, {timeout: 15000});
  assert.equal(await page.locator('html').getAttribute('data-hanabi'), 'ready', await page.locator('#game-status').innerText());
}
const report = {date: '2026-10-01', platform: `${process.platform}/${process.arch}`,
  package_sha256: hash(await readFile(zip)), package_path: 'dist/wasm/hanabi.zip', browsers: [], unavailable_browsers: []};
try {
  execFileSync('python3', ['-m', 'zipfile', '-e', zip, site]);
  let hashes = 0;
  for (const line of (await readFile(path.join(site, 'SHA256SUMS'), 'utf8')).trim().split('\n')) {
    const [expected, name] = line.split('  ');
    assert.equal(hash(await readFile(path.join(site, name))), expected, `Package hash: ${name}`); ++hashes;
  }
  for (const [source, packaged] of [
    ['archive/pages/index.html', 'original-page.html'],
    ...['main.css', 'bannerb.gif'].map(n => [`archive/assets/page/${n}`, `page-assets/${n}`]),
    ...Array.from({length:12},(_,i) => `m${i}.gif`).concat(['maeda.gif','shiseido.gif'])
      .map(n => [`archive/assets/ims/${n}`, `assets/ims/${n}`]),
    ...['numerals.png','numeral-widths.txt'].map(n => [`native-sdl2/assets/${n}`,`assets/${n}`]),
  ]) assert.deepEqual(await readFile(path.join(root, source)), await readFile(path.join(site, packaged)), packaged);
  report.package = `${hashes} hashes; original HTML, CSS, banner, fourteen GIFs, atlas and metrics byte-identical`;
  // Regenerate independent references from actual Java/native paths.
  execFileSync(path.join(root, 'tools/compare-native.sh'), [], {timeout: 120000});
  const fixture = (await readFile(path.join(root, 'native-sdl2/build/comparison/scenarios.txt'), 'utf8'))
    .split('\n').filter(l => l && !l.startsWith('#'));
  const native = path.join(root, 'native-sdl2/build/comparison/cpp');
  const expectedStates = await readFile(path.join(native, 'states.txt'), 'utf8');
  const decoded = JSON.parse(execFileSync('python3', ['-c',
    'from PIL import Image; import hashlib,json,sys; from pathlib import Path; p=Path(sys.argv[1]); print(json.dumps({f.stem:hashlib.sha256(Image.open(f).convert("RGBA").tobytes()).hexdigest() for f in list((p/"ims").glob("*.gif"))+[p/"numerals.png"]}))',
    path.join(site, 'assets')], {encoding: 'utf8'}));
  for (const engine of (process.env.HANABI_BROWSERS || 'chromium,firefox,webkit').split(',')) {
    const type = {chromium, firefox, webkit}[engine];
    assert(type, `Unknown browser ${engine}`);
    let browser;
    try {
      browser = await type.launch({headless: true, timeout: 20000,
        ...(engine === 'chromium' ? {channel: process.env.HANABI_CHROMIUM_CHANNEL || 'chrome'} : {})});
    } catch (error) {
      if (engine !== 'webkit') throw error;
      report.unavailable_browsers.push({engine, stage: 'browser process launch, before page load',
        reason: String(error.message).split('Call log:')[0].trim()});
      console.warn('WebKit could not launch on this host; recorded as untested, not passed.');
      continue;
    }
    try {
      const context = await browser.newContext({viewport: {width: 1000, height: 1000},
        deviceScaleFactor: 1, timezoneId: 'Pacific/Honolulu'});
      context.setDefaultTimeout(15000);
      const external = [], errors = [], badResponses = [], requests = new Set();
      await context.route('**/*', route => {
        requests.add(route.request().url());
        if (new URL(route.request().url()).origin === origin) return route.continue();
        external.push(route.request().url()); return route.abort();
      });
      const page = await context.newPage();
      page.on('pageerror', e => errors.push(e.message));
      page.on('console', m => { if (m.type() === 'error') errors.push(m.text()); });
      page.on('response', r => { if (r.status() >= 400) badResponses.push(r.url()); });
      await ready(page, url + '?test=1');
      assert.equal(await page.title(), 'Calendar #4 "Hanabi"');
      assert.equal(await page.locator('applet').count(), 0);
      assert.match(await page.locator('body').innerText(), /Copyright 2005, John Maeda\./);
      assert.match(await page.locator('body').innerText(), /designed for you to waste time instead of save time/);
      assert.equal(await page.locator('a[href^="https://maedastudio.com"]').count(), 4);
      const fixtures = await page.evaluate(lines => {
        const m = window.hanabi;
        const b64 = bytes => {let text='';for(let i=0;i<bytes.length;i+=8192)text+=String.fromCharCode(...bytes.subarray(i,i+8192));return btoa(text);};
        const pixels = () => {
          const rgba=document.getElementById('canvas').getContext('2d').getImageData(0,0,400,420).data;
          const rgb=new Uint8Array(400*420*3);
          for(let i=0,j=0;i<rgba.length;i+=4){rgb[j++]=rgba[i];rgb[j++]=rgba[i+1];rgb[j++]=rgba[i+2];if(rgba[i+3]!==255)throw new Error('Transparent canvas pixel');}
          return b64(rgb);
        };
        m._hanabi_test_assets();
        const assets=Object.fromEntries([...Array.from({length:12},(_,i)=>`m${i}`),'maeda','shiseido','numerals'].map(n=>[n,b64(m.FS.readFile(`/${n}.rgba`))]));
        const raw=Object.fromEntries([...Array.from({length:12},(_,i)=>`ims/m${i}.gif`),'ims/maeda.gif','ims/shiseido.gif','numerals.png','numeral-widths.txt'].map(n=>[n,b64(m.FS.readFile(`/assets/${n}`))]));
        const states=[],frames={};
        for(const line of lines){
          const result=m.ccall('hanabi_test_command','string',['string'],[line]);
          if(result==='ERROR')throw new Error(line);
          if(line.startsWith('MARK ')||line.startsWith('CLOCKMARK '))states.push(result);
          if(line.endsWith(' capture'))frames[line.split(' ')[1]]=pixels();
        }
        return {assets,raw,states:states.join('\n')+'\n',frames};
      }, fixture);
      assert.equal(fixtures.states, expectedStates, `${engine}: Java/native/WASM state and timing snapshots`);
      const renders=path.join(output,engine);await mkdir(renders,{recursive:true});
      await writeFile(path.join(renders,'states.txt'),fixtures.states);
      for(const [name,bytes] of Object.entries(fixtures.assets))assert.equal(hash(Buffer.from(bytes,'base64')),decoded[name],`Decoded ${name}`);
      for(const [name,bytes] of Object.entries(fixtures.raw))assert.equal(hash(Buffer.from(bytes,'base64')),hash(await readFile(path.join(site,'assets',name))),`MEMFS ${name}`);
      for(const [name,pixels] of Object.entries(fixtures.frames)){
        const actual=Buffer.from(pixels,'base64');
        await writeFile(path.join(renders,`${name}.ppm`),Buffer.concat([Buffer.from('P6\n400 420\n255\n'),actual]));
        const expected=(await readFile(path.join(native,`${name}.ppm`))).subarray(-400*420*3);
        assert.equal(hash(actual),hash(expected),`${engine}: actual canvas pixels ${name}`);
      }
      console.log(`${engine}: 303 exact states, 59 exact canvas frames, decoded/independent media passed`);
      // Screenshot of the historical layout and an actual rendered firework frame.
      await command(page,'RESET 0 2026-10-01');
      for(let i=0;i<7;i++)await command(page,`IGNITE 1000 ${i}`);
      await page.evaluate(()=>{const m=window.hanabi;for(let t=1005;t<=3500;t+=5)m.ccall('hanabi_test_command','string',['string'],[`STEP ${t}`]);m.ccall('hanabi_test_command','string',['string'],['PRESENT']);});
      await page.screenshot({path:path.join(output,`${engine}-page.png`),fullPage:true});
      await page.locator('#canvas').screenshot({path:path.join(output,`${engine}-fireworks.png`)});
      // Mouse events go through SDL; the quick click survives release before the next step.
      await command(page,'RUNTIME 1997 2026-10-01 1000');
      let canvas=page.locator('#canvas'),box=await canvas.boundingBox();
      await page.mouse.click(box.x+296,box.y+372);
      await command(page,'POLL 1000');
      assert.equal(await value(page,6),1);assert.equal(await value(page,7),1);assert.equal(await value(page,5),0);
      await command(page,'PULSE 1005');assert.equal(await value(page,11,6),1005);
      await page.mouse.down();await command(page,'POLL 1010');
      await page.mouse.move(box.x+250,box.y+300);await command(page,'POLL 1010');
      assert.equal(await value(page,5),1);assert.equal(await value(page,3),250);
      await page.evaluate(()=>window.dispatchEvent(new Event('blur')));
      assert.equal(await value(page,5),0);assert.equal(await value(page,3),-100);await page.mouse.up();
      await command(page,'RUNTIME 1997 2026-10-01 1000');
      await page.mouse.move(box.x+104,box.y+372);await command(page,'POLL 1000');
      for(let t=1005;t<=1500;t+=5)await command(page,`PULSE ${t}`);
      assert.equal(await value(page,11,0),-1);await command(page,'PULSE 1505');assert.equal(await value(page,11,0),1505);
      // Fractional placement/CSS scaling remains in logical artwork coordinates.
      await canvas.evaluate(c=>{c.style.width='333.5px';c.style.height='350.175px';c.style.transform='translate(0.375px,0.625px)';});
      box=await canvas.boundingBox();await page.mouse.move(box.x+box.width*.6,box.y+box.height*.4);await command(page,'POLL 1510');
      assert(Math.abs(await value(page,3)-240)<=2);assert(Math.abs(await value(page,4)-168)<=2);
      // Browser visibility handler, with controlled DOM visibility events.
      await command(page,'MOTION 1511 136 372');await command(page,'PULSE 1515');
      await page.evaluate(()=>{Object.defineProperty(document,'hidden',{configurable:true,get:()=>true});document.dispatchEvent(new Event('visibilitychange'));});
      assert.equal(await value(page,8),0);assert.equal(await value(page,12,1),-1);
      const stopped=await value(page,1);await command(page,'PULSE 3000');assert.equal(await value(page,1),stopped);
      await page.evaluate(()=>{Object.defineProperty(document,'hidden',{configurable:true,get:()=>false});document.dispatchEvent(new Event('visibilitychange'));delete document.hidden;});
      assert.equal(await value(page,8),1);assert.equal(await value(page,1),stopped+1);assert.equal(await value(page,12,1),-1);
      // Live rAF: local civil date differs from Paris at this fixed UTC instant.
      await page.clock.setFixedTime('2026-10-02T01:00:00Z');await ready(page);
      await page.waitForFunction(()=>window.hanabi._hanabi_value(0,0)>10);
      assert.equal(await value(page,9),20261001);
      const zone=await page.evaluate(()=>Intl.DateTimeFormat().resolvedOptions().timeZone);assert.equal(zone,'Pacific/Honolulu');
      const liveBefore=await page.evaluate(()=>({ticks:hanabi._hanabi_value(1,0),time:hanabi._hanabi_value(10,0)}));
      await page.waitForFunction(t=>hanabi._hanabi_value(1,0)>=t+200,liveBefore.ticks);
      const liveAfter=await page.evaluate(()=>({ticks:hanabi._hanabi_value(1,0),time:hanabi._hanabi_value(10,0),rebases:hanabi._hanabi_value(2,0)}));
      const rate=(liveAfter.ticks-liveBefore.ticks)*1000/(liveAfter.time-liveBefore.time);
      assert(rate>185&&rate<215,`Live fixed-step rate ${rate}`);
      // Local midnight refresh without confusing the monotonic animation clock.
      await page.clock.setFixedTime('2026-10-02T11:00:00Z');
      await page.waitForFunction(()=>hanabi.UTF8ToString(hanabi._hanabi_trace()).startsWith('5 9 '));
      assert.equal(await value(page,9),20261002);
      const beforeGuard=await value(page,1);await command(page,'RESET 0 2024-02-29');
      assert(await value(page,1)>=beforeGuard,'Test mutation is disabled in ordinary play');
      assert.deepEqual(external,[]);assert.deepEqual(errors,[]);assert.deepEqual(badResponses,[]);
      await context.close();
      console.log(`${engine}: mouse/hover, drag, scaling, visibility, local dates and live cadence passed`);
      // Touch uses SDL's one touch-to-mouse stream, not a second JS click handler.
      const touchContext=await browser.newContext({hasTouch:true,deviceScaleFactor:2,viewport:{width:1000,height:1000}});
      touchContext.setDefaultTimeout(15000);const touch=await touchContext.newPage();await ready(touch,url+'?test=1');
      await command(touch,'RUNTIME 1997 2026-10-01 1000');
      await touch.locator('#canvas').tap({position:{x:296,y:372}});await command(touch,'POLL 1000');
      assert.equal(await value(touch,6),1);assert.equal(await value(touch,7),1);assert.equal(await value(touch,5),0);
      await command(touch,'PULSE 1005');assert.equal(await value(touch,11,6),1005);
      await command(touch,'PULSE 1100');assert.equal(await value(touch,6),1);assert.equal(await value(touch,7),1);
      await touch.locator('#canvas').screenshot({path:path.join(output,`${engine}-touch-dpr2.png`)});
      await touchContext.close();
      for(const [name,mode] of [['m0.gif','missing'],['m0.gif','corrupt'],['numerals.png','corrupt'],['numeral-widths.txt','corrupt'],['hanabi.wasm','missing']]){
        const broken=await browser.newPage();broken.setDefaultTimeout(15000);
        await broken.route(`**/${name}`,route=>route.fulfill(mode==='missing'?{status:404,body:'Missing'}:{status:200,body:'Corrupt data'}));
        await broken.goto(url,{timeout:15000});
        await broken.waitForFunction(()=>document.documentElement.dataset.hanabi==='error');
        const message=await broken.locator('#game-status').innerText();assert(message.includes(name),`${mode} ${name}: ${message}`);
        await broken.close();
      }
      report.browsers.push({engine,version:browser.version(),states:303,canvas_frames:59,
        comparison:'State snapshots exactly match Java and native; all canvas RGB pixels exactly match native',
        resources:'15 decoded RGBA images match independent Pillow decoding; 16 MEMFS files byte-identical',
        interaction:'Mouse press/release, short click, hover fuse, drag, blur, fractional CSS scaling, touch at DPR 2 without duplicates',
        timing:'Actual shared runtime: 30/60/144 Hz and jitter, 1202 steps, stall boundary, suspension/resume; DOM visibility hooks',
        live_simulation_steps_per_second:rate,live_stall_rebases:liveAfter.rebases,
        date:'Pacific/Honolulu local date and midnight refresh with fixed Date and live monotonic clock',
        loading:'Extracted ZIP, nested Unicode/space path, local requests only, missing/corrupt resource diagnostics',
        unique_local_requests:requests.size});
      console.log(`${engine} ${browser.version()}: all checks passed`);
    } finally {await browser.close();}
  }
  assert(report.browsers.length > 0, 'At least one browser must be validated');
  await writeFile(path.join(root,'evidence/wasm-validation.json'),JSON.stringify(report,null,2)+'\n');
  console.log('Report: evidence/wasm-validation.json');
} finally {await new Promise(resolve=>server.close(resolve));await rm(scratch,{recursive:true,force:true});}
