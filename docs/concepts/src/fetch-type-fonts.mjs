// Downloads candidate typefaces for the WhichWatch type lab into docs/concepts/fonts/
// and writes type-fonts.css. Everything here is SIL OFL 1.1; the licence texts
// live beside the font files.
//
// Sources:
//   M PLUS 1, M PLUS 1 Code, Michroma, DotGothic16 — github.com/google/fonts (ofl/)
//   Departure Mono — github.com/rektdeckard/departure-mono releases (manual, licence in zip)
//   DSEG7 Classic — github.com/keshikan/DSEG releases (manual, licence at repo root)
import { writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const fontsDir = join(here, '..', 'fonts');

const files = [
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/mplus1/MPLUS1%5Bwght%5D.ttf', 'MPLUS1-Variable.ttf'],
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/mplus1/OFL.txt', 'OFL-MPLUS1.txt'],
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/mplus1code/MPLUS1Code%5Bwght%5D.ttf', 'MPLUS1Code-Variable.ttf'],
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/michroma/Michroma-Regular.ttf', 'Michroma-Regular.ttf'],
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/michroma/OFL.txt', 'OFL-Michroma.txt'],
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/dotgothic16/DotGothic16-Regular.ttf', 'DotGothic16-Regular.ttf'],
  ['https://raw.githubusercontent.com/google/fonts/main/ofl/dotgothic16/OFL.txt', 'OFL-DotGothic16.txt'],
];

for (const [url, name] of files) {
  const res = await fetch(url);
  if (!res.ok) throw new Error(`Fetch failed: ${url} (${res.status})`);
  await writeFile(join(fontsDir, name), Buffer.from(await res.arrayBuffer()));
  console.log(`saved ${name}`);
}

console.log('M PLUS 1 Code shares the M PLUS 1 OFL text.');
console.log('Still manual: departure-mono.woff2, dseg7-classic-{regular,bold}.woff2 (releases).');
