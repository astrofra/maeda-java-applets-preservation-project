const base = new URL('./', import.meta.url);
const canvas = document.getElementById('canvas');
const status = document.getElementById('game-status');
const files = [...Array.from({length: 12}, (_, i) => `ims/m${i}.gif`),
  'ims/maeda.gif', 'ims/shiseido.gif', 'numerals.png', 'numeral-widths.txt'];
let failed = false;
function fail(error) {
  if (failed) return;
  failed = true;
  status.hidden = false;
  status.dataset.error = 'true';
  status.setAttribute('role', 'alert');
  status.textContent = `Unable to start Hanabi: ${error.message || error}. Please reload the page.`;
  document.documentElement.dataset.hanabi = 'error';
}
async function resource(name) {
  const abort = new AbortController();
  const timer = setTimeout(() => abort.abort(), 20000);
  try {
    const response = await fetch(new URL(`assets/${name}`, base), {signal: abort.signal});
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const bytes = new Uint8Array(await response.arrayBuffer());
    if (!bytes.length) throw new Error('empty file');
    return [name, bytes];
  } catch (error) { throw new Error(`${name}: ${error.message}`); }
  finally { clearTimeout(timer); }
}
const startupTimer = setTimeout(() => fail(new Error('loading hanabi.js / hanabi.wasm timed out')), 30000);
try {
  if (location.protocol === 'file:') throw new Error('open this package through a local HTTP server or a website');
  const media = await Promise.all(files.map(resource));
  const {default: createHanabi} = await import(new URL('hanabi.js', base));
  const params = new URL(location.href).searchParams;
  const args = params.get('test') === '1' ? ['--test'] : [];
  for (const name of ['date', 'seed']) if (params.has(name)) args.push(`--${name}`, params.get(name));
  const module = await createHanabi({
    canvas, arguments: args,
    locateFile: name => new URL(name, base).href,
    preRun: [mod => {
      mod.FS.mkdir('/assets'); mod.FS.mkdir('/assets/ims');
      for (const [name, bytes] of media) mod.FS.writeFile(`/assets/${name}`, bytes);
    }],
    onAbort: reason => fail(new Error(`hanabi.wasm: ${reason}`)),
    onHanabiError: fail,
    printErr: message => console.error(message),
  });
  if (!failed) {
    window.hanabi = module; // Diagnostics and opt-in deterministic validation.
    document.title = 'Calendar #4 "Hanabi"';
    canvas.addEventListener('pointerdown', () => canvas.focus({preventScroll: true}));
    canvas.addEventListener('contextmenu', event => event.preventDefault());
    window.addEventListener('blur', () => module._hanabi_blur());
    canvas.addEventListener('pointercancel', () => module._hanabi_blur());
    document.addEventListener('visibilitychange', () => module._hanabi_visibility(document.hidden ? 1 : 0));
    window.addEventListener('pagehide', () => module._hanabi_visibility(1));
    window.addEventListener('pageshow', () => module._hanabi_visibility(document.hidden ? 1 : 0));
    if (document.hidden) module._hanabi_visibility(1);
    status.hidden = true;
    document.documentElement.dataset.hanabi = 'ready';
  }
} catch (error) { fail(error); }
finally { clearTimeout(startupTimer); }
