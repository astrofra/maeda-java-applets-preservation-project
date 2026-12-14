// Test the extracted upload ZIP, outside the source tree, under a nested URL.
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
const zip = path.join(root, 'dist/wasm/rapid-roulette.zip');
const scratch = await mkdtemp(path.join(tmpdir(), 'Rapid Roulette été '));
const site = path.join(scratch, 'gallery', 'Roulette été');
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
const url = `${origin}/gallery/Roulette%20%C3%A9t%C3%A9/`;
const hash = bytes => createHash('sha256').update(bytes).digest('hex');
const value = (page, n) => page.evaluate(n => window.roulette._roulette_value(n), n);
const trace = page => page.evaluate(() => window.roulette.UTF8ToString(window.roulette._roulette_trace()).split(' ').map(Number));
const step = (page, ...args) => page.evaluate(args => window.roulette._roulette_test_step(...args), args);
async function ready(page, address = url) {
  await page.goto(address, {timeout: 15000});
  await page.waitForFunction(() => document.documentElement.dataset.roulette === 'ready', null, {timeout: 15000});
}
const report = {platform: `${process.platform}/${process.arch}`, package_sha256: hash(await readFile(zip)),
  package_path: 'dist/wasm/rapid-roulette.zip', browsers: []};
try {
  execFileSync('python3', ['-m', 'zipfile', '-e', zip, site]);
  let hashes = 0;
  for (const line of (await readFile(path.join(site, 'SHA256SUMS'), 'utf8')).trim().split('\n')) {
    const [expected, name] = line.split('  ');
    assert.equal(hash(await readFile(path.join(site, name))), expected, `Package hash: ${name}`); ++hashes;
  }
  for (const [source, packaged] of [
    ['archive/pages/page.html', 'original-page.html'],
    ...['main.css', 'bannerw.gif'].map(n => [`archive/assets/page/${n}`, `page-assets/${n}`]),
    ...['shiseido.png', 'john-maeda.png', 'font.png', 'curved-numerals.txt'].map(n => [`native-sdl2/assets/${n}`, `assets/${n}`]),
  ]) assert.deepEqual(await readFile(path.join(root, source)), await readFile(path.join(site, packaged)), packaged);
  report.package = `${hashes} hashes; original HTML, CSS, banner and 4 converted resources byte-identical`;
  // Regenerate references from the production Java/native timing paths.
  execFileSync(path.join(root, 'tools/compare-timing.sh'), [], {timeout: 120000});
  const timingRows = (await readFile(path.join(root, 'native-sdl2/build/timing-scenarios.txt'), 'utf8'))
    .split('\n').filter(l => l && !l.startsWith('#')).map(l => l.split(/\s+/));
  const timingExpected = await readFile(path.join(root, 'native-sdl2/build/timing-native.txt'), 'utf8');
  report.timing_reference_sha256 = hash(Buffer.from(timingExpected));
  const native = path.join(output, 'native');
  await mkdir(native, {recursive: true});
  const timeline = await readFile(path.join(root, 'native-sdl2/tests/timeline.txt'), 'utf8');
  const rows = timeline.split('\n').filter(l => l && !l.startsWith('#')).map(l => l.split(/\s+/));
  execFileSync(path.join(root, 'native-sdl2/build/roulette_tests'),
    [path.join(site, 'assets'), path.join(root, 'native-sdl2/tests/timeline.txt'), native], {cwd: scratch});
  const decoded = JSON.parse(execFileSync('python3', ['-c',
    'from PIL import Image; import hashlib,json,sys; from pathlib import Path; p=Path(sys.argv[1]); print(json.dumps({f.stem:hashlib.sha256(Image.open(f).convert("RGBA").tobytes()).hexdigest() for f in p.glob("*.png")}))',
    path.join(site, 'assets')], {encoding: 'utf8'}));
  const engines = (process.env.ROULETTE_BROWSERS || 'chromium,firefox').split(',');
  for (const engine of engines) {
    const type = {chromium, firefox, webkit}[engine];
    assert(type, `Unknown browser ${engine}`);
    const browser = await type.launch({headless: true, timeout: 15000,
      ...(engine === 'chromium' ? {channel: process.env.ROULETTE_CHROMIUM_CHANNEL || 'chrome'} : {})});
    try {
      const context = await browser.newContext({viewport: {width: 900, height: 800},
        deviceScaleFactor: 1, timezoneId: 'Pacific/Honolulu'});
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
      assert.equal(await page.title(), 'rapid roulette');
      assert.equal(await page.locator('applet').count(), 0);
      assert.match(await page.locator('body').innerText(), /Copyright 2005, John Maeda\./);
      assert.equal(await page.locator('a[href^="https://maedastudio.com"]').count(), 4);
      // The same C++ fixtures as native, sampled from the actual SDL canvas.
      const fixtures = await page.evaluate(rows => {
        const m = window.roulette;
        const b64 = bytes => {
          let text = '';
          for (let i = 0; i < bytes.length; i += 8192) text += String.fromCharCode(...bytes.subarray(i, i + 8192));
          return btoa(text);
        };
        const pixels = () => {
          const rgba = document.getElementById('canvas').getContext('2d').getImageData(0, 0, 500, 250).data;
          const rgb = new Uint8Array(500 * 250 * 3);
          for (let i = 0, j = 0; i < rgba.length; i += 4) {
            rgb[j++] = rgba[i]; rgb[j++] = rgba[i + 1]; rgb[j++] = rgba[i + 2];
            if (rgba[i + 3] !== 255) throw new Error('Unexpected transparent canvas pixel');
          }
          return b64(rgb);
        };
        m._roulette_test_assets();
        const assets = Object.fromEntries(['shiseido', 'john-maeda', 'font'].map(n => [n, b64(m.FS.readFile(`/${n}.rgba`))]));
        const raw = Object.fromEntries(['shiseido.png', 'john-maeda.png', 'font.png', 'curved-numerals.txt']
          .map(n => [n, b64(m.FS.readFile(`/assets/${n}`))]));
        const frames = {}, fields = [], states = [];
        m._roulette_test_reset();
        for (let frame = 0; frame < 800; ++frame) {
          m._roulette_test_field(frame);
          fields.push(`${frame} ${m.UTF8ToString(m._roulette_trace())}`);
          if (frame % 100 === 0) frames[`field-${frame}`] = pixels();
        }
        m._roulette_test_reset();
        let time = 10000;
        for (const [label, op, a, b] of rows) {
          const code = {TICK: 0, DOWN: 1, UP: 2, KEY: 3, NEW: 4}[op];
          if (op === 'TICK') time += Number(a);
          m._roulette_test_step(time, 36930, code, Number(a || 0), Number(b || 0));
          states.push(`${label} ${m.UTF8ToString(m._roulette_trace())}`);
          if (op === 'TICK') frames[label] = pixels();
        }
        return {assets, raw, frames, fields: fields.join('\n') + '\n', timeline: states.join('\n') + '\n'};
      }, rows);
      for (const [name, bytes] of Object.entries(fixtures.assets)) assert.equal(hash(Buffer.from(bytes, 'base64')), decoded[name], `Decoded ${name}`);
      for (const [name, bytes] of Object.entries(fixtures.raw)) assert.equal(hash(Buffer.from(bytes, 'base64')), hash(await readFile(path.join(site, 'assets', name))), `MEMFS ${name}`);
      const renders = path.join(output, engine);
      await mkdir(renders, {recursive: true});
      for (const name of ['fields', 'timeline']) {
        await writeFile(path.join(renders, `${name}.txt`), fixtures[name]);
        assert.equal(fixtures[name], await readFile(path.join(native, `${name}.txt`), 'utf8'), `${engine}: ${name} states`);
      }
      for (const [name, pixels] of Object.entries(fixtures.frames)) {
        const actual = Buffer.from(pixels, 'base64');
        await writeFile(path.join(renders, `${name}.ppm`), Buffer.concat([Buffer.from('P6\n500 250\n255\n'), actual]));
        const expected = (await readFile(path.join(native, `${name}.ppm`))).subarray(-500 * 250 * 3);
        assert.equal(hash(actual), hash(expected), `${engine}: canvas ${name}`);
      }
      console.log(`${engine}: 846 exact states, 27 canvas frames, external/decoded assets passed`);
      const timingActual = await page.evaluate(rows => {
        const m = window.roulette, traces = [];
        const operations = {PULSE: 0, MARK: 0, MOVE: 1, DOWN: 2, UP: 3, KEY: 4,
          NEW: 5, SUSPEND: 6, RESUME: 7, BLUR: 8, DRAG: 9};
        for (const [label, op, t, x, y] of rows) {
          if (op === 'RESET') { m._roulette_test_reset(); continue; }
          m._roulette_test_event(Number(t), operations[op], Number(x || 0), Number(y || 0));
          if (op === 'MARK') traces.push(`${label} ${m.UTF8ToString(m._roulette_trace())} ` +
            [1, 2, 3, 4, 9, 8].map(n => m._roulette_value(n)).join(' '));
        }
        return traces.join('\n') + '\n';
      }, timingRows);
      assert.equal(timingActual, timingExpected, `${engine}: timing across Java/native/WASM`);
      await writeFile(path.join(renders, 'timing.txt'), timingActual);
      console.log(`${engine}: 32 timing checkpoints match Java and native, including input and suspension`);
      // Real SDL mouse input, including original down-to-activate semantics.
      await ready(page, url + '?test=1');
      await step(page, 10000, 36930, 0, 0, 0);
      const canvas = page.locator('#canvas');
      let box = await canvas.boundingBox();
      await page.mouse.move(box.x + 250, box.y + 114);
      await page.mouse.down();
      await step(page, 10000, 36930, 5, 0, 0);
      assert.equal((await trace(page))[0], 1, 'START activates on press');
      assert.equal(await value(page, 4), 1);
      await page.mouse.up();
      await step(page, 10000, 36930, 5, 0, 0);
      assert.equal(await value(page, 4), 0);
      assert.equal(await value(page, 5), 1); assert.equal(await value(page, 6), 1);
      await step(page, 11499, 36930, 0, 0, 0); assert.equal((await trace(page))[8], 0);
      await step(page, 11500, 36930, 0, 0, 0); assert.equal((await trace(page))[8], 1);
      await page.screenshot({path: path.join(output, `${engine}-page.png`), fullPage: true});
      await canvas.screenshot({path: path.join(output, `${engine}-playing.png`)});
      await page.keyboard.press('i');
      await step(page, 11500, 36930, 5, 0, 0); assert.equal((await trace(page))[1], 2);
      await page.mouse.down(); await step(page, 11500, 36930, 5, 0, 0);
      await page.evaluate(() => window.dispatchEvent(new Event('blur')));
      assert.equal(await value(page, 4), 0, 'Blur releases a held click');
      await page.mouse.up();
      // Fractional placement and CSS scaling must preserve logical coordinates.
      await canvas.evaluate(c => { c.style.width = '333.5px'; c.style.height = '166.75px'; c.style.transform = 'translate(0.375px, 0.625px)'; });
      box = await canvas.boundingBox();
      await page.mouse.move(box.x + box.width * .6, box.y + box.height * .4);
      await step(page, 11500, 36930, 5, 0, 0);
      assert(Math.abs(await value(page, 2) - 300) <= 2);
      assert(Math.abs(await value(page, 3) - 100) <= 2);
      await page.locator('#new-game').click();
      assert.equal((await trace(page))[0], 0);
      assert.equal((await trace(page))[4], 3);
      await page.mouse.click(box.x + box.width * .5, box.y + box.height * (114 / 250), {button: 'right'});
      await step(page, 11500, 36930, 5, 0, 0);
      assert.equal((await trace(page))[0], 1, 'Original game also accepts the right mouse button');
      // Different display callback frequencies must yield exactly the same model.
      const schedules = await page.evaluate(() => {
        const m = window.roulette;
        return [30, 60, 144].map(hz => {
          m._roulette_test_reset();
          for (let i = 0; i <= hz; ++i) m._roulette_test_step(10000 + Math.round(i * 1000 / hz), 36930, 6, 0, 0);
          return {ticks: m._roulette_value(1), trace: m.UTF8ToString(m._roulette_trace())};
        });
      });
      for (const s of schedules) { assert.equal(s.ticks, 101); assert.deepEqual(s, schedules[0]); }
      // Long gaps consume game time but never replay thousands of held clicks.
      await page.evaluate(() => window.roulette._roulette_test_reset());
      await step(page, 10000, 36930, 1, 250, 114);
      await step(page, 10000, 36930, 2, 250, 114);
      await step(page, 11500, 36930, 0, 0, 0);
      await step(page, 72000, 36930, 6, 0, 0);
      assert.equal((await trace(page))[0], 4); assert.equal(await value(page, 4), 0);
      assert.equal(await value(page, 1), 1);
      // Live rAF and browser-local clock, in a time zone different from the host.
      await ready(page);
      await page.waitForFunction(() => window.roulette._roulette_value(0) > 10);
      const clock = await page.evaluate(() => {
        const format = d => {
          const separator = d.getSeconds() % 2 ? ' ' : ':';
          return [String(d.getHours() % 12 || 12).padStart(2, ' '),
            String(d.getMinutes()).padStart(2, '0'), String(d.getSeconds()).padStart(2, '0')].join(separator);
        };
        return {actual: window.roulette.UTF8ToString(window.roulette._roulette_clock()),
          expected: [format(new Date()), format(new Date(Date.now() - 1000))],
          zone: Intl.DateTimeFormat().resolvedOptions().timeZone};
      });
      assert(clock.expected.includes(clock.actual), JSON.stringify(clock)); assert.equal(clock.zone, 'Pacific/Honolulu');
      const before = await value(page, 1);
      await page.waitForFunction(n => window.roulette._roulette_value(1) > n + 20, before);
      assert.deepEqual(external, []); assert.deepEqual(errors, []); assert.deepEqual(badResponses, []);
      await context.close();
      console.log(`${engine}: mouse, clock, animation, scheduler, scaling and restart passed`);
      const touchContext = await browser.newContext({hasTouch: true, deviceScaleFactor: 2});
      touchContext.setDefaultTimeout(15000);
      const touch = await touchContext.newPage();
      await ready(touch, url + '?test=1');
      await step(touch, 10000, 36930, 0, 0, 0);
      await touch.locator('#canvas').tap({position: {x: 250, y: 114}});
      await step(touch, 10000, 36930, 5, 0, 0);
      assert.equal((await trace(touch))[0], 1);
      assert.equal(await value(touch, 5), 1); assert.equal(await value(touch, 6), 1);
      assert.equal(await value(touch, 4), 0);
      assert(Math.abs(await value(touch, 2) - 250) <= 1);
      assert(Math.abs(await value(touch, 3) - 114) <= 1);
      await step(touch, 11600, 36930, 5, 0, 0);
      assert.equal(await value(touch, 5), 1); assert.equal(await value(touch, 6), 1);
      await touchContext.close();
      for (const [name, mode] of [['font.png', 'missing'], ['font.png', 'corrupt'], ['curved-numerals.txt', 'corrupt'], ['roulette.wasm', 'missing']]) {
        const broken = await browser.newPage();
        broken.setDefaultTimeout(15000);
        await broken.route(`**/${name}`, route => route.fulfill(mode === 'missing'
          ? {status: 404, body: 'Missing'} : {status: 200, body: 'Corrupt data'}));
        await broken.goto(url);
        await broken.waitForFunction(() => document.documentElement.dataset.roulette === 'error');
        const message = await broken.locator('#game-status').innerText();
        assert(message.includes(name), `${mode} ${name}: ${message}`);
        assert(await broken.locator('#new-game').isDisabled());
        await broken.close();
      }
      report.browsers.push({engine, version: browser.version(), geometry: '800 field + 46 timeline states identical to native C++ / Java',
        canvas: '27 actual Canvas 2D RGB frames identical to native C++',
        decoded_assets: '3 RGBA images identical to independent Pillow PNG decoder; all 4 MEMFS files byte-identical',
        interaction: 'START on press, release, right button, countdown, keyboard I, blur, new game, fractional CSS scaling, touch at DPR 2 without duplicates',
        timing: '32 checkpoints identical to production Java/native timing paths: 30/60/144 Hz + jitter, 401 steps over 4 seconds including origin, timed input, gap threshold, short pause/resume, long stall, restart, blur',
        clock: 'Pacific/Honolulu browser-local clock; live rAF verified',
        loading: 'nested path with spaces/Unicode, local-only requests, missing/corrupt PNG, corrupt numeral text, missing WASM errors'});
      console.log(`${engine} ${browser.version()}: all checks passed`);
    } finally { await browser.close(); }
  }
  await writeFile(path.join(root, 'evidence/wasm-validation.json'), JSON.stringify(report, null, 2) + '\n');
  console.log('Report: evidence/wasm-validation.json');
} finally {
  await new Promise(resolve => server.close(resolve));
  await rm(scratch, {recursive: true, force: true});
}
