const canvas = document.querySelector('#canvas');
const status = document.querySelector('#artwork-status');

try {
    const { default: createArtwork } = await import(new URL(canvas.dataset.module, import.meta.url));
    const files = await Promise.all(JSON.parse(canvas.dataset.assets).map(async (name) => {
        const response = await fetch(new URL(`assets/${name}`, import.meta.url));
        if (!response.ok) throw new Error(`${name}: HTTP ${response.status}`);
        return [name, new Uint8Array(await response.arrayBuffer())];
    }));
    if (canvas.hasAttribute('data-pickup')) {
        const hexdata = new URLSearchParams(location.hash.slice(1)).get('hexdata');
        if (hexdata) files.push(['pickup.hex', new TextEncoder().encode(hexdata)]);
        window.addEventListener('hashchange', () => location.reload());
    }
    const title = document.title;
    const manual = new URLSearchParams(location.search).get('test') === '1';
    let error;
    const runtime = await createArtwork({
        canvas,
        arguments: manual ? ['--test'] : [],
        locateFile: (name) => new URL(name, import.meta.url).href,
        preRun: [(module) => {
            module.FS.mkdir('/assets');
            for (const [name, data] of files) {
                const slash = name.lastIndexOf('/');
                if (slash !== -1) module.FS.mkdirTree(`/assets/${name.slice(0, slash)}`);
                module.FS.writeFile(`/assets/${name}`, data);
            }
        }],
        onArtworkError: (message) => {
            error = message;
            status.textContent = message;
            status.hidden = false;
        },
    });
    document.title = title;
    if (error) throw new Error(error);
    if (canvas.dataset.entryCommand && runtime._maeda_command(Number(canvas.dataset.entryCommand)) !== 0) {
        throw new Error('Unable to open the selected artwork configuration');
    }
    if (manual) window.artwork = runtime;
    for (const button of document.querySelectorAll('button[data-command]')) {
        button.addEventListener('click', () => {
            if (runtime._maeda_command(Number(button.dataset.command)) === 0 && button.hasAttribute('aria-pressed')) {
                button.setAttribute('aria-pressed', String(Boolean(runtime._maeda_state(5))));
            }
        });
    }
    canvas.dataset.ready = 'true';
    status.hidden = true;
} catch (error) {
    status.textContent = error.message;
}
