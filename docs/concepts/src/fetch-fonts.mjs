// Downloads the OFL webfonts used on the concept boards from Google Fonts
// into docs/concepts/fonts/ and writes a single local fonts.css.
import { mkdir, writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const fontsDir = join(here, '..', 'fonts');
await mkdir(fontsDir, { recursive: true });

const UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36';

const families = [
  ['Saira Stencil One', 'Saira+Stencil+One'],
  ['Barlow Condensed', 'Barlow+Condensed:wght@400;500;600;700'],
  ['Barlow', 'Barlow:ital,wght@0,400;0,500;0,600;1,400'],
  ['Fraunces', 'Fraunces:ital,opsz,wght@0,9..144,400..800;1,9..144,400..800'],
  ['Karla', 'Karla:ital,wght@0,400..800;1,400..800'],
  ['Archivo', 'Archivo:ital,wdth,wght@0,62..125,100..900;1,62..125,100..900'],
  ['JetBrains Mono', 'JetBrains+Mono:wght@400..800'],
];

let out = '/* Local copies of Google Fonts (SIL Open Font License 1.1) for offline concept boards. */\n';
const seen = new Map();

for (const [name, query] of families) {
  const url = `https://fonts.googleapis.com/css2?family=${query}&display=swap`;
  const res = await fetch(url, { headers: { 'User-Agent': UA } });
  if (!res.ok) throw new Error(`CSS fetch failed for ${name}: ${res.status}`);
  let css = await res.text();
  const urls = [...css.matchAll(/url\((https:\/\/fonts\.gstatic\.com\/[^)]+)\)/g)].map((m) => m[1]);
  for (const u of new Set(urls)) {
    if (!seen.has(u)) {
      const file = `${name.toLowerCase().replace(/[^a-z0-9]+/g, '-')}-${seen.size}.woff2`;
      const bin = await fetch(u, { headers: { 'User-Agent': UA } });
      if (!bin.ok) throw new Error(`Font fetch failed: ${u}`);
      await writeFile(join(fontsDir, file), Buffer.from(await bin.arrayBuffer()));
      seen.set(u, file);
    }
    css = css.split(u).join(seen.get(u));
  }
  out += `\n/* ${name} */\n${css.trim()}\n`;
  console.log(`${name}: ${new Set(urls).size} files`);
}

await writeFile(join(fontsDir, 'fonts.css'), out);
console.log(`done — ${seen.size} woff2 files`);
