// Pictures of the React stories, the reference the Compose components are compared with.
// Run `bun run build-storybook` in packages/react first, then `node scripts/react-shots.mjs [storybook-static]`.
import process from 'node:process';
import { createReadStream, existsSync, mkdirSync, readFileSync } from 'node:fs';
import { createServer } from 'node:http';
import { extname, join, normalize, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

import { chromium } from 'playwright';

const root = fileURLToPath(new URL('..', import.meta.url));
const site = resolve(process.argv[2] ?? join(root, '../react/storybook-static'));
const out = join(root, 'gallery/.vrt/react');
const scenes = JSON.parse(readFileSync(join(root, 'scripts/parity.json'), 'utf8'));
const types = {
    '.html': 'text/html',
    '.js': 'text/javascript',
    '.css': 'text/css',
    '.json': 'application/json',
    '.svg': 'image/svg+xml',
    '.woff2': 'font/woff2',
    '.png': 'image/png',
};

const server = createServer((request, response) => {
    const file = join(site, normalize(new URL(request.url, 'http://localhost').pathname));
    if (!file.startsWith(site) || !existsSync(file)) return response.writeHead(404).end();
    response.writeHead(200, { 'content-type': types[extname(file)] ?? 'application/octet-stream' });
    createReadStream(file).pipe(response);
});
await new Promise((done) => server.listen(0, '127.0.0.1', done));
const base = `http://127.0.0.1:${server.address().port}`;

mkdirSync(out, { recursive: true });
const browser = await chromium.launch();
for (const theme of ['light', 'dark']) {
    for (const { name, story, width = 640, height = 560 } of scenes) {
        const page = await browser.newPage({ viewport: { width, height }, reducedMotion: 'reduce' });
        await page.goto(`${base}/iframe.html?id=${story}&viewMode=story&globals=theme:${theme}`);
        await page.waitForSelector('#storybook-root > *');
        await page.evaluate(() => document.fonts.ready);
        // A play function may still be opening something.
        await page.waitForTimeout(600);
        // The ring a test left behind is not part of the look.
        await page.evaluate(() => document.activeElement?.blur());
        await page.waitForTimeout(200);
        await page.screenshot({ path: join(out, `${name}-${theme}.png`) });
        await page.close();
    }
}
await browser.close();
server.close();
