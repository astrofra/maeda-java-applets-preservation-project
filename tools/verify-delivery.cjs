/* Exercise the extracted upload archive over HTTP. Install Playwright 1.63.0. */
const assert = require('node:assert/strict');
const { execFileSync, spawn } = require('node:child_process');
const fs = require('node:fs/promises');
const path = require('node:path');
const os = require('node:os');
const { chromium, firefox, webkit } = require('playwright');
const engines = { chromium, firefox, webkit };
const root = path.resolve(__dirname, '..');

async function verify(browser, base, slug, size, screenshots) {
    const context = await browser.newContext({ timezoneId: 'Pacific/Auckland', viewport: {width: 860, height: 680} });
    const page = await context.newPage();
    const errors = [];
    page.on('pageerror', error => errors.push(error.message));
    page.on('request', request => assert.ok(request.url().startsWith(base) || request.url().startsWith('data:'), request.url()));
    page.on('response', response => { if (!response.ok()) errors.push(`${response.status()} ${response.url()}`); });
    await page.goto(base, { waitUntil: 'networkidle', timeout: 15000 });
    const tile = page.locator(`.mosaic a[href="${slug}/"] img`);
    assert.deepEqual(await tile.evaluate(img => [img.naturalWidth, img.naturalHeight]), size, `${slug} thumbnail`);
    await tile.click();
    assert.equal(page.url(), `${base}${slug}/`, `${slug} gallery link`);
    const canvas = page.locator('#canvas');
    await canvas.waitFor({ timeout: 10000 });
    assert.deepEqual(await canvas.evaluate(element => [element.width, element.height]), size, slug);
    await page.waitForFunction(() => {
        const canvas = document.querySelector('#canvas');
        if (canvas.dataset.ready === 'true') return true;
        const context = canvas.getContext('2d');
        if (!context) return false;
        const image = context.getImageData(0, 0, canvas.width, canvas.height).data;
        return image.some((value, i) => i % 4 !== 3 && value > 150);
    }, null, { timeout: 10000 }).catch(async error => {
        const status = await page.locator('#artwork-status').allTextContents();
        throw new Error(`${slug}: artwork never loaded (${[...errors, ...status].join(', ')})`, {cause: error});
    });
    await page.waitForTimeout(slug === 'cyberpoinsettia' ? 4500 : 100);
    const before = await canvas.screenshot({path: path.join(screenshots, `${slug}-initial.png`)});
    const initialPixels = await canvas.evaluate(surface => {
        const pixels = surface.getContext('2d').getImageData(0, 0, surface.width, surface.height).data;
        return pixels.some((channel, index) => index % 4 !== 3 && channel !== pixels[index % 4]);
    });
    const box = await canvas.boundingBox();
    if (slug === 'sony3') {
        await page.mouse.move(box.x + 200, box.y + 280);
        await page.mouse.down();
        await page.waitForTimeout(50);
        await page.mouse.move(box.x + 205, box.y + 398, {steps: 5});
    } else if (slug === 'number-racer') {
        await page.mouse.move(box.x + 300, box.y + 187);
        await page.mouse.down();
    } else if (slug === 'morigolf') {
        await page.mouse.click(box.x + 60, box.y + 25);
    } else if (slug === 'moritree') {
        await canvas.focus();
        for (const key of ['q', 'a', 's', 'd', 'f']) await page.keyboard.press(key, {delay: 80});
    } else if (slug === 'cyberasagao') {
        await canvas.click({position: {x: 145, y: 22}});
        await canvas.click({position: {x: 171, y: 164}});
    } else if (slug === 'cyberorchid') {
        await canvas.click({position: {x: 105, y: 22}});
        await canvas.click({position: {x: 35, y: 222}});
    } else {
        await page.mouse.move(box.x + size[0] * 0.62, box.y + size[1] * 0.68);
        await page.mouse.down();
    }
    await page.waitForTimeout(1400);
    const after = await canvas.screenshot({path: path.join(screenshots, `${slug}-interaction.png`)});
    await page.mouse.up();
    assert.ok(!before.equals(after), `${slug}: canvas changed after input or animation`);
    if (slug !== 'symmetry') assert.ok(initialPixels, `${slug}: initial canvas contains artwork`);
    assert.deepEqual(errors, [], slug);
    await context.close();
}

async function exactCanvasPng(canvas, filename) {
    const data = await canvas.evaluate(surface => surface.toDataURL('image/png').split(',')[1]);
    await fs.writeFile(filename, Buffer.from(data, 'base64'));
}

async function deterministic(browser, base, captures) {
    const page = await browser.newPage({ timezoneId: 'Pacific/Auckland' });
    const time = Date.UTC(2028, 1, 29, 0, 0, 0);
    for (const slug of ['line', 'jeans', 'orbit', 'umiaki', 'do-re-mi-chi', 'sony3', 'symmetry',
                        'snow', 'imda', 'number-racer', 'moriwater', 'moritree', 'morigolf', 'cyberasagao', 'cyberorchid',
                        'cyberpoinsettia', 'cyberpoinsettia-pickup']) {
        await page.goto(`${base}${slug}/?test=1`, {waitUntil: 'networkidle', timeout: 15000});
        await page.waitForFunction(() => window.artwork, null, {timeout: 10000});
        await page.evaluate(({slug, time}) => {
            const art = window.artwork;
            const step = (ms, event = 0, x = 0, y = 0, key = 0) => art._maeda_test_step(time + ms, event, x, y, key);
            const expect = (field, value) => {
                const actual = art._maeda_state(field);
                if (actual !== value) throw Error(`${slug}: state ${field} is ${actual}, expected ${value}`);
            };
            const click = (ms, x, y) => {
                step(ms, 501, x, y);
                step(ms + 45, 502, x, y);
            };
            step(0, 503, 167, 130);
            expect(-1, 1);
            if (slug === 'line') {
                expect(0, 1);
                expect(3, 1);
                expect(4, 367);
                step(100, 501, 167, 130);
                step(7600);
                expect(1, 150);
                expect(0, 72);
                step(20100, 506, 200, 136);
                expect(1, 400);
                expect(0, 1728);
                step(60100);
                expect(0, 6220800);
                expect(2, 1);
                step(60200, 502, 200, 136);
                expect(2, 0);
                step(120300);
                expect(0, 1);
            } else if (slug === 'jeans') {
                expect(0, 0);
                expect(1, 189);
                expect(2, 0xff0000);
                step(100, 501, 100, 120);
                expect(0, 100);
                expect(1, 120);
                expect(-1, 2);
                step(200, 502, 200, 20);
                expect(0, 100);
                expect(-1, 2);
            } else if (slug === 'orbit') {
                expect(0, 1);
                expect(3, 1);
                step(100, 501, 180, 90);
                expect(0, 2);
                step(200, 506, 250, 100);
                expect(4, 74);
                step(300, 502, 250, 100);
                step(400, 501, 10, 285);
                step(500, 502, 10, 285);
                expect(0, 1);
            } else if (slug === 'umiaki') {
                expect(0, 0);
                expect(1, 1);
                expect(2, 29);
                expect(3, 29);
                step(100, 501, 162, 240);
                expect(0, 1);
                expect(4, 1);
                step(625, 502, 185, 241);
                expect(4, 0);
                step(650);
                step(800, 501, 185, 241);
                expect(0, 0);
                expect(4, 1);
                step(1350, 502, 185, 241);
                expect(4, 0);
            } else if (slug === 'symmetry') {
                step(20);
                expect(0, 167);
                expect(1, 130);
                step(100, 501, 183, 142);
                expect(0, 183);
                expect(4, 1);
                step(140, 506, 235, 169);
                step(150);
                expect(0, 235);
                expect(1, 169);
                step(190, 502, 234, 176);
                expect(4, 0);
            } else if (slug === 'sony3') {
                expect(0, 0);
                const x = art._maeda_state(2), y = art._maeda_state(3);
                step(100, 501, x, y);
                expect(4, 1);
                step(200, 506, 208, 399);
                step(300, 506, 209, 399);
                expect(0, 1);
                step(400, 502, 209, 399);
                expect(4, 0);
            } else if (slug === 'snow') {
                expect(0, 6);
                expect(1, 1);
                expect(2, 29);
                for (let i = 0; i <= 80; ++i) {
                    const angle = i * Math.PI / 14;
                    step(25 * (i + 1), 503, 200 + (104 * Math.cos(angle) | 0), 200 + (104 * Math.sin(angle) | 0));
                }
                expect(0, 7);
                expect(3, 1);
            } else if (slug === 'imda') {
                expect(0, 0);
                expect(1, 31);
                step(1700);
                expect(0, 1);
                expect(2, 14);
                step(1900, 501, 290, 100);
                expect(3, 1);
                step(2010, 502, 290, 100);
                expect(3, 0);
            } else if (slug === 'number-racer') {
                expect(0, 0);
                expect(1, 3);
                expect(2, 1);
                const x = art._maeda_state(6), y = art._maeda_state(7);
                step(100, 501, x, y);
                step(110, 502, x, y);
                expect(0, 1);
                for (let ms = 120; ms <= 3370; ms += 50) step(ms, 503, 396, 252);
                expect(4, 1);
            } else if (slug === 'moriwater') {
                expect(0, 0);
                expect(1, 200);
                step(100, 501, 150, 100);
                expect(0, 1);
                expect(2, 202);
                step(140, 502, 150, 100);
                for (let ms = 185; ms <= 640; ms += 45) step(ms, 503, 150, 100);
                expect(4, 1);
            } else if (slug === 'moritree') {
                expect(0, 45);
                expect(1, 45);
                step(100, 401, 200, 125, 'q'.charCodeAt(0));
                expect(1, 49);
                step(160, 401, 200, 125, ' '.charCodeAt(0));
                expect(2, 1);
            } else if (slug === 'morigolf') {
                expect(0, 0);
                step(100, 501, 60, 25);
                step(140, 502, 60, 25);
                expect(0, 1);
                expect(1, 2);
                expect(2, 222);
                expect(3, 428);
                for (let ms = 200; ms <= 1550; ms += 40) step(ms, 503, 128, 251);
                expect(7, -256);
                step(1600, 501, 230, 180);
                expect(4, 1);
                step(1700, 506, 126, 183);
                step(1740, 502, 126, 183);
                expect(4, 0);
                expect(5, 0);
                expect(8, 1);
            } else if (slug === 'cyberasagao') {
                expect(0, -1);
                click(100, 145, 22);
                click(200, 150, 178);
                expect(1, 1);
                click(310, 201, 22);
                click(400, 223, 172);
                expect(2, 1);
                click(510, 233, 22);
                step(610, 501, 100, 214);
                step(650, 506, 110, 233);
                step(690, 502, 110, 233);
                expect(3, 1);
                click(800, 278, 22);
                click(900, 329, 446);
                expect(4, 1);
                click(1010, 329, 446);
                expect(4, 0);
                click(1120, 323, 22);
                expect(5, 1);
            } else if (slug === 'cyberorchid') {
                expect(0, -1);
                click(100, 150, 200);
                expect(7, 1);
                click(200, 30, 20);
                click(320, 270, 397);
                click(430, 396, 208);
                expect(1, 695);
                expect(2, 669);
                click(540, 100, 20);
                click(650, 37, 220);
                expect(3, 4);
                click(770, 36, 355);
                click(890, 250, 112);
                expect(3, 7);
                expect(4, 1);
                click(1010, 150, 20);
                click(1140, 170, 61);
                step(1250, 501, 150, 179);
                step(1300, 506, 171, 210);
                step(1350, 502, 171, 210);
                expect(5, 1);
                expect(6, 3);
                click(1450, 227, 20);
                expect(0, 3);
            } else if (slug === 'cyberpoinsettia') {
                expect(0, 0);
                expect(2, 1);
                for (let ms = 100; ms <= 13500; ms += 100) step(ms, 503, 167, 130);
                expect(0, art._maeda_state(1));
                click(13600, 201, 327);
                expect(3, 0);
                const x = art._maeda_state(4), y = art._maeda_state(5);
                step(13760, 501, x + 36, y + 8);
                step(13810, 506, x + 36, y + 8);
                step(13850, 502, x + 36, y + 8);
                expect(2, 4);
                click(14500, 246, 385);
                step(15200);
                step(15300);
                expect(0, 3);
            } else if (slug === 'cyberpoinsettia-pickup') {
                expect(0, 0);
                expect(3, 0);
                step(3600, 401, 167, 130, 10);
                expect(4, 'The original card service is unavailable.'.length);
            } else if (slug === 'do-re-mi-chi') {
                expect(0, 0);
                expect(1, 3);
                expect(3, 33);
                const x = art._maeda_state(6), y = art._maeda_state(7);
                step(100, 501, x, y);
                expect(0, 1);
                step(110, 502, x, y);
                expect(1, 3);
                expect(2, 0);
                step(1310);
                expect(2, 1);
                if (art._maeda_command(2)) throw Error('new game command failed');
                step(1320);
                expect(0, 0);
                expect(1, 3);
            }
        }, {slug, time});
        if (slug === 'jeans') {
            await page.reload({waitUntil: 'networkidle'});
            await page.waitForFunction(() => window.artwork);
            const canvas = page.locator('#canvas');
            await page.evaluate(time => window.artwork._maeda_test_step(time, 0, 0, 0), time);
            await exactCanvasPng(canvas, path.join(captures, 'jeans-seeded-initial.png'));
            await page.evaluate(time => window.artwork._maeda_test_step(time + 100, 501, 100, 120), time);
            await exactCanvasPng(canvas, path.join(captures, 'jeans-seeded-pressed.png'));
        }
        if (slug === 'do-re-mi-chi') {
            const sound = page.getByRole('button', {name: 'sound'});
            await sound.click();
            assert.equal(await sound.getAttribute('aria-pressed'), 'true');
            await page.evaluate(time => {
                window.artwork._maeda_test_step(time + 1500, 0, 0, 0);
                window.artwork._maeda_test_step(time + 2200, 0, 0, 0);
                if (!window.artwork._maeda_state(4)) throw Error('No sound submitted to SDL');
            }, time);
            await sound.click();
            assert.equal(await sound.getAttribute('aria-pressed'), 'false');
        }
        if (slug === 'number-racer') {
            await page.getByRole('button', {name: 'new game'}).click();
            await page.evaluate(time => {
                const art = window.artwork;
                art._maeda_test_step(time + 3430, 0, 0, 0);
                if (art._maeda_state(0) !== 0 || art._maeda_state(1) !== 3) throw Error('New game did not reset the race');
            }, time);
        }
    }
    await page.close();
}

async function golfCourses(browser, base) {
    const page = await browser.newPage();
    const courses = {hito: [471, 446], hikari: [470, 450], nan: [98, 38], ni: [113, 122], ma: [153, 433]};
    for (const [name, position] of Object.entries(courses)) {
        await page.goto(`${base}morigolf/${name}.html?test=1`);
        await page.waitForFunction(() => window.artwork);
        const opening = await page.evaluate(() => {
            const time = Date.UTC(2028, 1, 29);
            window.artwork._maeda_test_step(time, 0, 0, 0);
            window.artwork._maeda_test_step(time + 100, 501, 60, 25);
            return [window.artwork._maeda_state(2), window.artwork._maeda_state(3)];
        });
        assert.deepEqual(opening, position, name);
        const href = await page.locator(`a[href="${name}.html"] img`).getAttribute('border');
        assert.equal(href, '1');
    }
    await page.goto(`${base}morigolf/`);
    const tutorial = page.locator('a[href="tutorial.html"]');
    await tutorial.click();
    await page.waitForFunction(() => document.querySelector('video').readyState >= 1);
    assert.deepEqual(await page.locator('video').evaluate(video => [video.videoWidth, video.videoHeight]), [266, 266]);
    await page.close();
}

async function asagaoMessage(browser, base) {
    const page = await browser.newPage({viewport: {width: 860, height: 680}});
    await page.goto(`${base}cyberasagao/`);
    await page.waitForFunction(() => document.querySelector('#canvas').dataset.ready === 'true');
    const canvas = page.locator('#canvas');
    const click = (x, y) => canvas.click({position: {x, y}});
    const message = () => canvas.evaluate(surface => Array.from(surface.getContext('2d').getImageData(32, 63, 135, 14).data));
    await click(278, 22);
    await page.waitForTimeout(100);
    const initial = await message();
    await click(329, 446);
    await page.keyboard.type(' Maeda', {delay: 35});
    await click(329, 446);
    await page.waitForTimeout(100);
    assert.notDeepEqual(await message(), initial, 'CyberAsagao message edit changed the live artwork');
    await page.close();
}

async function poinsettiaPickup(browser, base) {
    const page = await browser.newPage();
    await page.goto(`${base}cyberpoinsettia/?test=1`);
    await page.getByRole('link', {name: 'here', exact: true}).click();
    assert.equal(page.url(), `${base}cyberpoinsettia-pickup/`);
    // Three nodes and five UTF-16 code units encoded as the Java applet writes them.
    const values = [3, 0, 189, 325, 103, 2, 1, 2, 1, 160, 282, 114, 0,
                    2, 218, 285, 103, 0, 5, 72, 101, 108, 108, 111];
    const card = Buffer.alloc(values.length * 2);
    values.forEach((value, i) => card.writeInt16BE(value, i * 2));
    await page.goto(`${base}cyberpoinsettia-pickup/?test=1#hexdata=${card.toString('hex')}`);
    await page.waitForFunction(() => window.artwork);
    const state = await page.evaluate(() => {
        const art = window.artwork, time = Date.UTC(2028, 1, 29);
        for (let ms = 0; ms <= 24000; ms += 100) art._maeda_test_step(time + ms, 0, 0, 0);
        return [art._maeda_state(0), art._maeda_state(1), art._maeda_state(2), art._maeda_state(3)];
    });
    assert.deepEqual(state, [3, 3, 3, 1], 'Poinsettia displays a local card with its three encoded nodes');
    await page.close();
}

async function main() {
    const temporary = await fs.mkdtemp(path.join(os.tmpdir(), 'maeda-wasm-'));
    const folder = 'Portage Maéda';
    const site = path.join(temporary, folder);
    const screenshots = path.join(root, '.build', 'browser');
    await fs.mkdir(screenshots, {recursive: true});
    await fs.mkdir(site);
    execFileSync('unzip', ['-q', path.join(root, 'dist/wasm/maeda-studio-wasm.zip'), '-d', site]);
    execFileSync('shasum', ['-a', '256', '-c', 'SHA256SUMS'], {cwd: site});
    const server = spawn('python3', ['-u', '-m', 'http.server', '0', '--bind', '127.0.0.1'], {
        cwd: temporary,
        stdio: ['ignore', 'pipe', 'ignore'],
    });
    try {
        const port = await new Promise((resolve, reject) => {
            server.on('error', reject);
            server.on('exit', code => reject(new Error(`HTTP server exited with ${code}`)));
            server.stdout.on('data', data => {
                const match = /port (\d+)/.exec(String(data));
                if (match) resolve(match[1]);
            });
        });
        const base = `http://127.0.0.1:${port}/${encodeURIComponent(folder)}/`;
        for (const name of (process.env.MAEDA_BROWSERS || 'chromium').split(',')) {
            const browser = await engines[name].launch({ ...(name === 'chromium' ? {channel: 'chrome'} : {}) });
            try {
                const captures = path.join(screenshots, name);
                await fs.mkdir(captures, {recursive: true});
                for (const [slug, size] of Object.entries({
                    'chasing-sakura': [300, 400], 'flora-calendar': [400, 400],
                    hanabi: [400, 420], 'rapid-roulette': [500, 250], line: [460, 400], jeans: [283, 190],
                    orbit: [400, 300], umiaki: [400, 400], 'do-re-mi-chi': [500, 250], sony3: [400, 400], symmetry: [400, 400],
                    snow: [400, 400], imda: [640, 320], 'number-racer': [600, 320],
                    moriwater: [300, 400], moritree: [400, 400], morigolf: [256, 256],
                    cyberasagao: [400, 460], cyberorchid: [404, 410],
                    cyberpoinsettia: [400, 420], 'cyberpoinsettia-pickup': [380, 420],
                })) {
                    await verify(browser, base, slug, size, captures);
                    console.log(`${name}: ${slug} live canvas passed`);
                }
                await deterministic(browser, base, captures);
                await golfCourses(browser, base);
                await asagaoMessage(browser, base);
                await poinsettiaPickup(browser, base);
                console.log(`${name} ${browser.version()}: running canvases, interactions, local requests, package hashes and deterministic port states and the do re mi-chi audio control passed`);
            } finally { await browser.close(); }
        }
    } finally {
        server.kill();
        await fs.rm(temporary, {recursive: true, force: true});
    }
}

main().catch(error => { console.error(error); process.exitCode = 1; });
