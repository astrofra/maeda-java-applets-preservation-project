const base = new URL('./', import.meta.url);
const canvas = document.getElementById('canvas');
const status = document.getElementById('game-status');
const restart = document.getElementById('new-game');
const files = ['shiseido.png', 'john-maeda.png', 'font.png', 'curved-numerals.txt'];
let failed = false;
function fail(error) {
  if (failed) return; // Keep the first, filename-specific diagnostic.
  failed = true;
  status.hidden = false;
  status.dataset.error = 'true';
  status.setAttribute('role', 'alert');
  status.textContent = `Unable to start Rapid Roulette: ${error.message || error}. Please reload the page.`;
  restart.disabled = true;
  document.documentElement.dataset.roulette = 'error';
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
const startupTimer = setTimeout(() => fail(new Error('loading roulette.js / roulette.wasm timed out')), 30000);
try {
  if (location.protocol === 'file:') throw new Error('open this package through a local HTTP server or a website');
  const media = await Promise.all(files.map(resource));
  const {default: createRoulette} = await import(new URL('roulette.js', base));
  const module = await createRoulette({
    canvas,
    arguments: new URL(location.href).searchParams.get('test') === '1' ? ['--test'] : [],
    locateFile: name => new URL(name, base).href,
    preRun: [mod => {
      mod.FS.mkdir('/assets');
      for (const [name, bytes] of media) mod.FS.writeFile(`/assets/${name}`, bytes);
    }],
    onAbort: reason => fail(new Error(`roulette.wasm: ${reason}`)),
    onRouletteError: fail,
    printErr: message => console.error(message),
  });
  if (!failed) {
    // Exposed for reproducible tests and diagnostics, never needed by the player.
    window.roulette = module;
    document.title = 'rapid roulette';
    restart.disabled = false;
    restart.addEventListener('click', () => module._roulette_restart());
    canvas.addEventListener('pointerdown', () => canvas.focus({preventScroll: true}));
    canvas.addEventListener('contextmenu', event => event.preventDefault());
    window.addEventListener('blur', () => module._roulette_release(document.hidden ? 1 : 0));
    document.addEventListener('visibilitychange', () => module._roulette_release(document.hidden ? 1 : 0));
    status.hidden = true;
    document.documentElement.dataset.roulette = 'ready';
  }
} catch (error) { fail(error); }
finally { clearTimeout(startupTimer); }
