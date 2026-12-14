const base = new URL('./', import.meta.url);
const canvas = document.getElementById('canvas');
const status = document.getElementById('game-status');
const restart = document.getElementById('new-game');
const sound = document.getElementById('sound');
const title = document.title;
const files = ['graphics/font.png', 'graphics/john-maeda.png', 'graphics/shiseido.png',
  ...['9a', '10a', '2b', '3b', '7b', '9b', '10b'].map(n => `aunotes4sm/${n}.au`)];
let failed = false;
function fail(error) {
  if (failed) return;
  failed = true;
  status.hidden = false;
  status.dataset.error = 'true';
  status.setAttribute('role', 'alert');
  status.textContent = `Unable to start Chasing Sakura: ${error.message || error}. Please reload the page.`;
  restart.disabled = sound.disabled = true;
  document.documentElement.dataset.sakura = 'error';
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
const startupTimer = setTimeout(() => fail(new Error('loading sakura.js / sakura.wasm timed out')), 30000);
try {
  if (location.protocol === 'file:') throw new Error('open this package through a local HTTP server or a website');
  const media = await Promise.all(files.map(resource));
  const {default: createSakura} = await import(new URL('sakura.js', base));
  const module = await createSakura({
    canvas,
    arguments: new URL(location.href).searchParams.get('test') === '1' ? ['--test'] : [],
    locateFile: name => new URL(name, base).href,
    preRun: [mod => {
      mod.FS.mkdir('/assets'); mod.FS.mkdir('/assets/graphics'); mod.FS.mkdir('/assets/aunotes4sm');
      for (const [name, bytes] of media) mod.FS.writeFile(`/assets/${name}`, bytes);
    }],
    onAbort: reason => fail(new Error(`sakura.wasm: ${reason}`)),
    onSakuraError: fail,
    printErr: message => console.error(message),
  });
  if (!failed) {
    window.sakura = module; // Diagnostics and reproducible validation, no player-facing tooling.
    document.title = title;
    restart.disabled = sound.disabled = false;
    restart.addEventListener('click', () => module._sakura_restart());
    sound.addEventListener('click', () => {
      module._sakura_sound();
      sound.setAttribute('aria-pressed', String(!!JSON.parse(module.UTF8ToString(module._sakura_status())).sound));
    });
    canvas.addEventListener('pointerdown', () => canvas.focus({preventScroll: true}));
    canvas.addEventListener('contextmenu', event => event.preventDefault());
    window.addEventListener('blur', () => module._sakura_suspend(1));
    window.addEventListener('focus', () => module._sakura_suspend(document.hidden ? 1 : 0));
    document.addEventListener('visibilitychange', () => module._sakura_suspend(document.hidden ? 1 : 0));
    if (document.hidden) module._sakura_suspend(1);
    status.hidden = true;
    document.documentElement.dataset.sakura = 'ready';
  }
} catch (error) { fail(error); }
finally { clearTimeout(startupTimer); }
