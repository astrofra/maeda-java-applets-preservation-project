// Validate the extracted upload ZIP over HTTP, independently of the source tree.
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
const zip = path.join(root, 'dist/wasm/chasing-sakura.zip');
const scratch = await mkdtemp(path.join(tmpdir(), 'Chasing Sakura été '));
const site = path.join(scratch, 'gallery', 'Sakura été');
const output = path.join(root, 'wasm/build/validation');
const captures = path.join(root, 'reference/wasm');
for (const dir of [site, output, captures]) await mkdir(dir, {recursive: true});
const mime = {'.html': 'text/html; charset=iso-8859-1', '.js': 'text/javascript',
  '.wasm': 'application/wasm', '.css': 'text/css', '.gif': 'image/gif', '.png': 'image/png'};
const server = createServer(async (req, res) => {
  try {
    let name = decodeURIComponent(new URL(req.url, 'http://localhost').pathname);
    if (name.endsWith('/')) name += 'index.html';
    const file = path.resolve(scratch, `.${name}`);
    if (!file.startsWith(scratch + path.sep)) throw new Error('Invalid path');
    const bytes = await readFile(file);
    res.writeHead(200, {'Content-Type': mime[path.extname(file)] || 'application/octet-stream'});
    res.end(bytes);
  } catch { res.writeHead(404); res.end('Not found'); }
});
await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
const origin = `http://127.0.0.1:${server.address().port}`;
const url = `${origin}/gallery/Sakura%20%C3%A9t%C3%A9/`;
const hash = bytes => createHash('sha256').update(bytes).digest('hex');
const status = page => page.evaluate(() => JSON.parse(window.sakura.UTF8ToString(window.sakura._sakura_status())));
const event = (page, ns, op = 7, x = 0, y = 0) => page.evaluate(a => window.sakura._sakura_test_event(...a), [ns, op, x, y]);
async function ready(page, address = url) {
  await page.goto(address, {timeout: 15000});
  await page.waitForFunction(() => document.documentElement.dataset.sakura === 'ready', null, {timeout: 15000});
}
const report = {platform: `${process.platform}/${process.arch}`, package_sha256: hash(await readFile(zip)),
  package_path: 'dist/wasm/chasing-sakura.zip', browsers: []};
try {
  execFileSync('python3', ['-m', 'zipfile', '-e', zip, site]);
  let hashes = 0;
  for (const line of (await readFile(path.join(site, 'SHA256SUMS'), 'utf8')).trim().split('\n')) {
    const [expected, name] = line.split('  ');
    assert.equal(hash(await readFile(path.join(site, name))), expected, name); ++hashes;
  }
  const resources = JSON.parse(await readFile(path.join(root, 'evidence/runtime-assets.json'), 'utf8'));
  for (const [source, packaged] of [
    ['archive/pages/page.html', 'original-page.html'],
    ...['main.css', 'bannerw.gif'].map(n => [`archive/pages/${n}`, `page-assets/${n}`]),
    ...resources.map(r => [r.path, r.path.replace('desktop/', '')]),
  ]) assert.deepEqual(await readFile(path.join(root, source)), await readFile(path.join(site, packaged)), packaged);
  report.package = `${hashes} hashes; original HTML/CSS/banner and 10 runtime files byte-identical`;
  // Regenerate references using the actual Java/native model and clock paths.
  execFileSync('python3', [path.join(root, 'tools/compare-cpp.py')], {timeout: 120000});
  const comparison = path.join(root, 'native-sdl2/build/comparison');
  const rows = (await readFile(path.join(comparison, 'java/replay.txt'), 'utf8')).trim().split('\n').map(l => l.split(/\s+/));
  const nativeStates = await readFile(path.join(comparison, 'cpp/states.csv'), 'utf8');
  const nativePixels = JSON.parse(execFileSync('python3', ['-c',
    'from PIL import Image; import hashlib,json,sys; from pathlib import Path; p=Path(sys.argv[1]); print(json.dumps({f.stem:hashlib.sha256(Image.open(f).convert("RGBA").tobytes()).hexdigest() for f in p.glob("*.ppm")}))',
    path.join(comparison, 'cpp')], {encoding: 'utf8'}));
  const schedules = {};
  for (const name of ['30hz', '60hz', '144hz', 'jitter', 'long-stall']) schedules[name] = {
    events: (await readFile(path.join(comparison, `${name}.events`), 'utf8')).trim().split('\n').map(l => l.split(' ')),
    expected: await readFile(path.join(comparison, `cpp/${name}.csv`), 'utf8'),
  };
  for (const engine of (process.env.SAKURA_BROWSERS || 'chromium,firefox').split(',')) {
    const type = {chromium, firefox, webkit}[engine];
    assert(type, `Unknown browser ${engine}`);
    const browser = await type.launch({headless: true, timeout: 15000,
      ...(engine === 'chromium' ? {channel: process.env.SAKURA_CHROMIUM_CHANNEL || 'chrome'} : {})});
    try {
      const context = await browser.newContext({viewport: {width: 900, height: 900},
        deviceScaleFactor: 1, timezoneId: 'Europe/Paris'});
      context.setDefaultTimeout(15000);
      const external = [], errors = [], badResponses = [];
      await context.route('**/*', route => {
        if (new URL(route.request().url()).origin === origin) return route.continue();
        external.push(route.request().url()); return route.abort();
      });
      const page = await context.newPage();
      page.on('pageerror', e => errors.push(e.message));
      page.on('console', m => { if (m.type() === 'error') errors.push(m.text()); });
      page.on('response', r => { if (r.status() >= 400) badResponses.push(r.url()); });
      await ready(page, url + '?test=1');
      assert.equal(await page.title(), 'oikake zakura');
      assert.equal(await page.locator('applet').count(), 0);
      assert.equal(await page.locator('table').count(), 2);
      assert((await page.locator('body').innerText()).includes('Copyright 2005, John Maeda.'));
      const replay = await page.evaluate(async rows => {
        const m = window.sakura, canvas = document.getElementById('canvas');
        m._sakura_replay_start();
        const frames = {}; let states = '';
        for (const row of rows) {
          states += m.UTF8ToString(m._sakura_replay_tick(...row.slice(0, 6).map(Number)));
          if (row[6] !== '-') {
            const pixels = canvas.getContext('2d').getImageData(0, 0, 300, 400).data;
            const digest = await crypto.subtle.digest('SHA-256', pixels);
            frames[row[6]] = {hash: [...new Uint8Array(digest)].map(v => v.toString(16).padStart(2, '0')).join(''), png: canvas.toDataURL()};
          }
        }
        return {states, frames};
      }, rows);
      await writeFile(path.join(output, `${engine}-states.csv`), replay.states);
      assert.equal(hash(replay.states), hash(nativeStates), `${engine} model states`);
      for (const [tag, frame] of Object.entries(replay.frames)) {
        assert.equal(frame.hash, nativePixels[tag], `${engine} canvas ${tag}`);
        await writeFile(path.join(captures, `${engine}-${tag}.png`), Buffer.from(frame.png.split(',')[1], 'base64'));
      }
      const pcm = await page.evaluate(() => {
        const m = window.sakura;
        return [8, 9, 13, 14, 18, 20, 21].map(n => {
          const p = m._sakura_pcm(n);return [n, Array.from(m.HEAPU8.subarray(p, p + m._sakura_pcm_size(n)))];
        });
      });
      for (const [n, bytes] of pcm) assert.deepEqual(Buffer.from(bytes), await readFile(path.join(comparison, `cpp/note-${n}.pcm`)));
      for (const r of resources) {
        const bytes = await page.evaluate(name => Array.from(window.sakura.FS.readFile('/' + name)), r.path.replace('desktop/', ''));
        assert.equal(hash(Buffer.from(bytes)), r.sha256);
      }
      console.log(`${engine}: 814 model states, 6 actual canvas frames and 7 PCM decodes match native/Java references`);
      const timing = {};
      for (const [name, scenario] of Object.entries(schedules)) {
        const actual = await page.evaluate(events => {
          const m = window.sakura, ops = {move: 0, press: 1, release: 2, suspend: 3, resume: 4, restart: 5, poll: 6};
          m._sakura_test_reset();
          let text = '';
          for (const [ns, op, x, y] of events) {
            m._sakura_test_event(Number(ns), ops[op], Number(x), Number(y));
            text += m.UTF8ToString(m._sakura_test_timing());
          }
          return text;
        }, scenario.events);
        assert.equal(hash(actual), hash(scenario.expected), `${engine} ${name} actual Runtime`);
        timing[name] = {states: scenario.events.length, sha256: hash(actual)};
      }
      console.log(`${engine}: 30/60/144 Hz, jitter and long-stall schedules match both desktop ports`);
      // Actual browser/SDL input with manually controlled time, independent of rAF.
      await ready(page, url + '?test=1');
      await event(page, 10000000);
      const canvas = page.locator('#canvas'); let box = await canvas.boundingBox();
      await page.mouse.move(box.x + 30, box.y + 378); await page.mouse.down();
      await event(page, 20000000);
      assert.equal((await status(page)).state, 1, 'START activates on press');
      assert.equal((await status(page)).down, 1);
      await page.mouse.up(); await event(page, 30000000);
      assert.equal((await status(page)).down, 0);
      assert.equal((await status(page)).presses, 1); assert.equal((await status(page)).releases, 1);
      // CSS fractional scaling and placement; coordinates remain logical pixels.
      await canvas.evaluate(c => { c.style.width = '375.5px'; c.style.height = `${375.5 * 4 / 3}px`; c.style.transform = 'translate(.375px,.625px)'; });
      box = await canvas.boundingBox();
      await page.mouse.move(box.x + box.width * .6, box.y + box.height * .4); await event(page, 40000000);
      assert(Math.abs((await status(page)).x - 180) <= 1); assert(Math.abs((await status(page)).y - 160) <= 1);
      await page.mouse.down(); await event(page, 50000000);
      await page.mouse.move(box.x + box.width + 20, box.y + 200); await page.mouse.up(); await event(page, 60000000);
      assert.equal((await status(page)).down, 0, 'Release outside the canvas');
      assert.equal((await status(page)).releases, 2);
      await page.locator('#new-game').click(); await event(page, 70000000);
      assert.equal((await status(page)).state, 0); assert.equal((await status(page)).releases, 2, 'HTML release must not tick the game');
      await page.mouse.move(box.x + 30 * box.width / 300, box.y + 378 * box.height / 400);
      await page.mouse.down({button: 'right'}); await event(page, 80000000);
      assert.equal((await status(page)).state, 1);
      await page.evaluate(() => window.dispatchEvent(new Event('blur')));
      const paused = await status(page); assert.equal(paused.suspended, 1); assert.equal(paused.down, 0);
      await event(page, 1080000000); assert.equal((await status(page)).ticks, paused.ticks);
      await page.mouse.up({button: 'right'});
      await page.evaluate(() => window.dispatchEvent(new Event('focus')));
      await event(page, 1090000000); assert.equal((await status(page)).ticks, paused.ticks + 1);
      // Controlled document lifecycle exercises the actual visibility listener.
      await page.evaluate(() => {
        Object.defineProperty(document, 'hidden', {configurable: true, value: true});
        document.dispatchEvent(new Event('visibilitychange'));
      });
      const hidden = await status(page); assert.equal(hidden.suspended, 1);
      await event(page, 2090000000); assert.equal((await status(page)).ticks, hidden.ticks);
      await page.evaluate(() => {
        delete document.hidden;
        document.dispatchEvent(new Event('visibilitychange'));
      });
      await event(page, 2100000000); assert.equal((await status(page)).ticks, hidden.ticks + 1);
      // Actual RAF cadence, gameplay and audio callback in the browser.
      await ready(page);
      await page.waitForFunction(() => JSON.parse(sakura.UTF8ToString(sakura._sakura_status())).ticks > 10);
      box = await canvas.boundingBox();
      await page.mouse.click(box.x + 30, box.y + 378);
      await page.locator('#sound').click();
      for (let y = 50; y <= 350; y += 50) {
        await page.mouse.move(box.x + 15, box.y + y);
        await page.mouse.move(box.x + 285, box.y + y, {steps: 20});
      }
      try {
        await page.waitForFunction(() => {
          const s = JSON.parse(sakura.UTF8ToString(sakura._sakura_status()));
          return s.hits > 5 && s.nonSilentCallbacks > 0;
        });
      } catch (error) {
        console.error('Live browser diagnostics:', {status: await status(page), errors});
        throw error;
      }
      const live = await status(page);
      assert.equal(live.sound, 1);
      await page.screenshot({path: path.join(captures, `${engine}-page.png`), fullPage: true});
      const cadence = await page.evaluate(async () => {
        const s = () => JSON.parse(sakura.UTF8ToString(sakura._sakura_status()));
        const a = s(), start = performance.now();
        await new Promise(r => setTimeout(r, 2000));
        return {elapsed_ms: performance.now() - start, ticks: s().ticks - a.ticks};
      });
      assert(Math.abs(cadence.ticks - cadence.elapsed_ms / 10) < 12, JSON.stringify(cadence));
      await page.locator('#sound').click(); assert.equal((await status(page)).sound, 0);
      await page.locator('#new-game').click();
      await page.waitForFunction(() => JSON.parse(sakura.UTF8ToString(sakura._sakura_status())).state === 0);
      assert.deepEqual(external, []); assert.deepEqual(errors, []); assert.deepEqual(badResponses, []);
      await context.close();
      // HiDPI and a different browser time zone; touch must emit a single pair.
      const touchContext = await browser.newContext({hasTouch: true, deviceScaleFactor: 2, timezoneId: 'Asia/Kathmandu'});
      touchContext.setDefaultTimeout(15000);
      const touch = await touchContext.newPage();
      await ready(touch, url + '?test=1'); await event(touch, 10000000);
      await touch.locator('#canvas').tap({position: {x: 30, y: 378}}); await event(touch, 20000000);
      let t = await status(touch);
      assert.equal(t.state, 1); assert.equal(t.presses, 1); assert.equal(t.releases, 1); assert.equal(t.down, 0);
      assert(Math.abs(t.x - 30) <= 1); assert(Math.abs(t.y - 378) <= 1);
      await event(touch, 100000000); t = await status(touch);
      assert.equal(t.presses, 1); assert.equal(t.releases, 1);
      await ready(touch);
      await touch.waitForFunction(() => JSON.parse(sakura.UTF8ToString(sakura._sakura_status())).ticks > 10);
      const clock = await touch.evaluate(() => {
        const format = d => [String(d.getHours() % 12 || 12).padStart(2, ' '),
          String(d.getMinutes()).padStart(2, '0'), String(d.getSeconds()).padStart(2, '0')].join(d.getSeconds() % 2 ? ' ' : ':');
        return {actual: JSON.parse(sakura.UTF8ToString(sakura._sakura_status())).clock,
          expected: [format(new Date()), format(new Date(Date.now() - 1000))],
          zone: Intl.DateTimeFormat().resolvedOptions().timeZone};
      });
      assert(clock.expected.includes(clock.actual), JSON.stringify(clock));
      assert(['Asia/Kathmandu', 'Asia/Katmandu'].includes(clock.zone));
      await touchContext.close();
      for (const [name, mode] of [['font.png', 'missing'], ['font.png', 'corrupt'], ['9a.au', 'corrupt'], ['sakura.wasm', 'missing']]) {
        const broken = await browser.newPage(); broken.setDefaultTimeout(15000);
        await broken.route(`**/${name}`, route => route.fulfill(mode === 'missing'
          ? {status: 404, body: 'Missing'} : {status: 200, body: 'Corrupt data'}));
        await broken.goto(url, {timeout: 15000});
        await broken.waitForFunction(() => document.documentElement.dataset.sakura === 'error');
        const message = await broken.locator('#game-status').innerText();
        assert(message.includes(name), `${mode} ${name}: ${message}`);
        assert(await broken.locator('#new-game').isDisabled()); assert(await broken.locator('#sound').isDisabled());
        await broken.close();
      }
      report.browsers.push({engine, version: browser.version(), model_states_identical: rows.length,
        actual_canvas_frames_identical_to_native: Object.keys(replay.frames), original_pcm_decodes_identical: 7,
        memfs_files_identical: resources.length, timing, live: {...live, cadence},
        interaction: 'START on press; release; outside release; HTML controls; right button; fractional scaling; controlled blur/visibility pause/resume; touch at DPR 2 without duplicates',
        clock, loading: 'Nested spaces/Unicode path; local-only requests; missing/corrupt PNG, corrupt AU, missing WASM errors'});
      console.log(`${engine} ${browser.version()}: all checks passed`);
    } finally { await browser.close(); }
  }
  await writeFile(path.join(root, 'evidence/wasm-validation.json'), JSON.stringify(report, null, 2) + '\n');
  console.log('Report: evidence/wasm-validation.json');
} finally {
  await new Promise(resolve => server.close(resolve));
  await rm(scratch, {recursive: true, force: true});
}
