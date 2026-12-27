// Builds type-lab.html — an 80s-Japanese-watch type comparison on the Mint Dial base.
import { writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { watchSprite, watchData } from './watch-art.mjs';

const here = dirname(fileURLToPath(import.meta.url));
const out = join(here, '..', 'type-lab.html');

const ph = (k, size = 44) => {
  const w = watchData[k];
  return `<span class="ph" style="width:${size}px;height:${size}px;background:${w.ph}"><svg viewBox="0 0 200 200" preserveAspectRatio="xMidYMid slice" aria-hidden="true"><use href="#${w.sym}"/></svg></span>`;
};

const STACKS = [
  {
    no: '01',
    name: 'Module 7',
    kick: 'Digital-first · closest to Casio',
    desc: 'A square extended wordmark, a clean Japanese gothic for everything you read, case-print mono labels, and seven-segment digits for totals only.',
    faces: {
      word: "400 24px 'Michroma'",
      head: "800 26px/1.05 'M PLUS 1'",
      body: "400 12.5px/1.45 'M PLUS 1'",
      tile: "700 13.5px/1.1 'M PLUS 1'",
      label: "400 9px 'Departure Mono'",
      labelSm: "400 8.5px 'Departure Mono'",
      num: "700 25px 'DSEG7 Classic'",
      numSm: "700 16px 'DSEG7 Classic'",
      ui: "600 12px 'M PLUS 1'",
    },
    roles: [
      ['Wordmark', 'WhichWatch.', "400 20px 'Michroma'"],
      ['Headings & body', 'What are you wearing today?', "700 16px 'M PLUS 1'"],
      ['Micro-labels', 'AUTOMATIC · 41 DAYS UNWORN', "400 10.5px 'Departure Mono'"],
      ['Totals', '16&nbsp;&nbsp;&nbsp;41&nbsp;&nbsp;&nbsp;214', "700 19px 'DSEG7 Classic'"],
    ],
    why: 'Hits the brief head-on: the wordmark reads square and electronic, the mono reads like printed case legends, and the LCD digits turn wear totals into the app’s signature.',
    watch: 'Four families — Michroma has only one weight, so hierarchy rests on M PLUS 1 800. DSEG7 is unreadable in sentences; totals only. Subset M PLUS 1 to Latin to keep the APK small.',
  },
  {
    no: '02',
    name: 'Quartz 1980',
    kick: 'Seiko catalogue · quieter',
    desc: 'One gothic family does headings and body, its monospaced sibling handles labels and registers, and seven-segment digits appear only on the headline totals.',
    faces: {
      word: "800 25px 'M PLUS 1'",
      head: "800 26px/1.05 'M PLUS 1'",
      body: "400 12.5px/1.45 'M PLUS 1'",
      tile: "700 13.5px/1.1 'M PLUS 1'",
      label: "500 9px 'M PLUS 1 Code'",
      labelSm: "500 8.5px 'M PLUS 1 Code'",
      num: "700 25px 'DSEG7 Classic'",
      numSm: "700 16px 'DSEG7 Classic'",
      ui: "600 12px 'M PLUS 1'",
    },
    roles: [
      ['Wordmark', 'WhichWatch.', "800 20px 'M PLUS 1'"],
      ['Headings & body', 'What are you wearing today?', "700 16px 'M PLUS 1'"],
      ['Micro-labels', 'AUTOMATIC · 41 DAYS UNWORN', "500 10.5px 'M PLUS 1 Code'"],
      ['Totals', '16&nbsp;&nbsp;&nbsp;41&nbsp;&nbsp;&nbsp;214', "700 19px 'DSEG7 Classic'"],
    ],
    why: 'Keeps the Japanese type DNA and the LCD totals, with one fewer family and cleaner small-text legibility than a pixel mono. Feels like a Seiko catalogue that happens to have a digital register.',
    watch: 'Less overtly “Casio” — the wordmark is a bold gothic, not a square extended face. If the 80s digital reference is the main point, this softens it.',
  },
  {
    no: '03',
    name: 'Mint Dial, today',
    kick: 'Current locked base',
    desc: 'Fraunces headings and watch names, Karla for UI and body, JetBrains Mono for tracked labels and stats. No digital face — the warmth is the point.',
    faces: {
      word: "600 23px 'Fraunces'",
      head: "600 26px/1.06 'Fraunces'",
      body: "400 12.5px/1.45 'Karla'",
      tile: "600 13.5px/1.1 'Fraunces'",
      label: "700 8.5px 'Karla'",
      labelSm: "700 8px 'Karla'",
      num: "600 24px 'Fraunces'",
      numSm: "600 16px 'Fraunces'",
      ui: "400 12px 'Karla'",
    },
    roles: [
      ['Wordmark', 'WhichWatch.', "600 20px 'Fraunces'"],
      ['Headings & body', 'What are you wearing today?', "600 16px 'Fraunces'"],
      ['Micro-labels', 'AUTOMATIC · 41 DAYS UNWORN', "700 10.5px 'Karla'"],
      ['Totals', '16 · 41 · 214', "600 20px 'Fraunces'"],
    ],
    why: 'Already proven on the board: calm, readable, porcelain-dial warmth with a gold highlight. Strongest choice if WhichWatch should feel like a nice object rather than a gadget.',
    watch: 'Nothing here says Japanese watch design. If that thread matters, this baseline is the odd one out.',
  },
];

const sample = (s) => {
  const f = s.faces;
  const numSmall = s.no === '03' ? f.num.replace('24px', '14px') : f.num.replace('25px', '14px');
  return `<div class="sample">
    <div class="s-top">
      <span class="s-word" style="font:${f.word}">WhichWatch.</span>
      <span class="s-date" style="font:${f.label}">SUN 27 DEC</span>
    </div>
    <h3 class="s-h" style="font:${f.head}">What are you wearing today?</h3>
    <p class="s-lede" style="font:${f.body}">Tap a watch to log it. Pick more than one if you swap later.</p>
    <div class="s-tiles">
      <div class="s-tile sel">
        ${ph('seiko', 46)}
        <span class="s-tx"><span class="s-t" style="font:${f.tile}">Seiko 5 Sports</span><span class="s-sub" style="font:${f.labelSm}">AUTOMATIC</span></span>
      </div>
      <div class="s-tile">
        ${ph('autavia', 46)}
        <span class="s-tx"><span class="s-t" style="font:${f.tile}">Heuer Autavia</span><span class="s-sub" style="font:${f.labelSm}">AUTOMATIC</span></span>
      </div>
    </div>
    <div class="s-stats">
      <div class="s-stat"><span class="s-n" style="font:${f.num}">16</span><span class="s-l" style="font:${f.label}">WEARS</span></div>
      <div class="s-stat"><span class="s-n" style="font:${f.num}">15</span><span class="s-l" style="font:${f.label}">DAYS LOGGED</span></div>
      <div class="s-stat"><span class="s-n" style="font:${f.num}">4</span><span class="s-l" style="font:${f.label}">WATCHES WORN</span></div>
    </div>
    <div class="s-list">
      <div class="s-row"><span class="s-name" style="font:${f.body.replace('12.5px', '13.5px')}">Citizen Promaster</span><span class="s-days" style="font:${f.numSm}">41</span><span class="s-unit" style="font:${f.ui}">days</span></div>
      <div class="s-row"><span class="s-name" style="font:${f.body.replace('12.5px', '13.5px')}">Casio A158W</span><span class="s-days" style="font:${f.numSm}">63</span><span class="s-unit" style="font:${f.ui}">days</span></div>
    </div>
  </div>`;
};

const stackCard = (s) => `<article class="stack">
  <header class="st-head">
    <span class="st-no">${s.no}</span>
    <div><h2>${s.name}</h2><p class="st-kick">${s.kick}</p></div>
  </header>
  <p class="st-desc">${s.desc}</p>
  <div class="roles">
    ${s.roles.map(([r, t, font]) => `<div class="role"><span class="role-k">${r}</span><span class="role-s" style="font:${font}">${t}</span></div>`).join('')}
  </div>
  ${sample(s)}
  <div class="verdict">
    <p><b>Why it works</b> ${s.why}</p>
    <p><b>Watch-outs</b> ${s.watch}</p>
  </div>
</article>`;

const BENCH = [
  {
    name: 'Michroma',
    meta: 'Extended square grotesque · one weight (400) · Google Fonts, SIL OFL',
    spec: `<span style="font:400 23px 'Michroma'">WHICHWATCH · CASIO A158W · SEIKO 1980</span>`,
    verdict: 'Wordmark &amp; caps', ok: true,
  },
  {
    name: 'M PLUS 1',
    meta: 'Japanese gothic · variable 100–900 · M+ project, SIL OFL',
    spec: `<span style="font:800 24px 'M PLUS 1'">What are you wearing? 0123456789</span><br><span style="font:400 15px 'M PLUS 1';color:#2F5F6C">Aa Bb Cc · Collecting dust · 41 days unworn</span>`,
    verdict: 'UI workhorse', ok: true,
  },
  {
    name: 'M PLUS 1 Code',
    meta: 'Monospaced sibling · variable 100–700 · SIL OFL',
    spec: `<span style="font:500 15px 'M PLUS 1 Code'">SUN 27 DEC · AUTOMATIC · 41 DAYS UNWORN · 0123456789</span>`,
    verdict: 'Labels &amp; data', ok: true,
  },
  {
    name: 'Departure Mono',
    meta: 'Pixel monospace · one weight (400) · Helena Zhang, SIL OFL',
    spec: `<span style="font:400 18px 'Departure Mono'">NOT LOGGED · 41 DAYS · 4 OF 14 · 9:00</span>`,
    verdict: 'Case-print chips', ok: true,
  },
  {
    name: 'DSEG7 Classic',
    meta: 'Seven-segment LCD · 400 / 700 · keshikan, SIL OFL',
    spec: `<span style="font:700 27px 'DSEG7 Classic'">16</span><span class="dseg-gap"></span><span style="font:700 27px 'DSEG7 Classic'">15</span><span class="dseg-gap"></span><span style="font:700 27px 'DSEG7 Classic'">41</span><span class="dseg-gap"></span><span style="font:700 27px 'DSEG7 Classic'">63</span><span class="dseg-gap"></span><span style="font:700 27px 'DSEG7 Classic'">214</span><span class="dseg-gap"></span><span style="font:700 27px 'DSEG7 Classic'">9:00</span>`,
    verdict: 'Totals only', ok: true,
  },
  {
    name: 'DotGothic16',
    meta: '16-pixel dot-matrix gothic · one weight (400) · Fontworks, SIL OFL',
    spec: `<span style="font:400 21px 'DotGothic16'">What are you wearing today? 0123456789</span>`,
    verdict: 'Rejected — novelty', ok: false,
  },
];

const benchRow = (b) => `<div class="bench-row">
  <div class="b-id"><span class="b-name">${b.name}</span><span class="b-meta">${b.meta}</span></div>
  <div class="b-spec">${b.spec}</div>
  <div class="b-verdict"><span class="tag ${b.ok ? 'ok' : 'no'}">${b.verdict}</span></div>
</div>`;

const html = `<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>WhichWatch — type lab</title>
<link rel="stylesheet" href="fonts/fonts.css">
<link rel="stylesheet" href="fonts/type-fonts.css">
<style>
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; }
body { background: #DDF2EA; color: #114B5F; font-family: 'Karla', sans-serif; -webkit-font-smoothing: antialiased; }
.board { width: 1920px; margin: 0 auto; padding: 40px 56px 34px; }
.head { display: flex; justify-content: space-between; align-items: flex-end; gap: 48px; margin-bottom: 22px; }
.tagline { margin: 0 0 9px; font: 700 10.5px/1 'Karla'; letter-spacing: 1.9px; text-transform: uppercase; color: #2F5F6C; }
h1 { margin: 0; font: 800 46px/1 'Karla'; letter-spacing: -.02em; color: #114B5F; }
.head-note { margin: 0; max-width: 680px; font: 400 14.5px/1.55 'Karla'; color: #2F5F6C; text-align: right; }
.head-note b { color: #114B5F; font-weight: 700; }

.stacks { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; align-items: stretch; }
.stack { background: #FFFFFF; border-radius: 20px; padding: 22px 22px 20px; display: flex; flex-direction: column; box-shadow: 0 1px 0 rgba(17, 75, 95, .08); }
.st-head { display: flex; align-items: center; gap: 12px; }
.st-no { flex: none; width: 34px; height: 34px; border-radius: 50%; background: #114B5F; color: #FCBF49; display: grid; place-items: center; font: 700 12px 'Karla'; letter-spacing: .04em; }
.st-head h2 { margin: 0; font: 700 24px/1.05 'Karla'; letter-spacing: -.01em; color: #114B5F; }
.st-kick { margin: 3px 0 0; font: 700 9.5px/1 'Karla'; letter-spacing: 1.5px; text-transform: uppercase; color: #7F557D; }
.st-desc { margin: 12px 0 0; font: 400 13.5px/1.5 'Karla'; color: #2F5F6C; min-height: 61px; }

.roles { margin-top: 10px; border-top: 1px solid rgba(17, 75, 95, .12); }
.role { display: flex; align-items: baseline; gap: 12px; padding: 8px 0 7px; border-bottom: 1px solid rgba(17, 75, 95, .12); min-height: 40px; }
.role-k { flex: none; width: 104px; font: 700 8.5px 'Karla'; letter-spacing: 1.3px; text-transform: uppercase; color: #3D6C78; }
.role-s { color: #114B5F; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; min-width: 0; }

.sample { margin-top: 14px; background: #CAF7E2; border-radius: 16px; padding: 18px 18px 16px; color: #114B5F; flex: 1; }
.s-top { display: flex; align-items: baseline; justify-content: space-between; gap: 10px; }
.s-word { color: #114B5F; white-space: nowrap; }
.s-date { color: #3D6C78; white-space: nowrap; }
.s-h { margin: 13px 0 0; color: #114B5F; letter-spacing: -.012em; }
.s-lede { margin: 6px 0 0; color: #2F5F6C; }
.s-tiles { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-top: 12px; }
.s-tile { display: flex; align-items: center; gap: 9px; padding: 7px; background: #F7FFFB; border-radius: 11px; border: 1px solid rgba(17, 75, 95, .14); min-width: 0; }
.s-tile.sel { background: #FCBF49; border: 2px solid #114B5F; padding: 6px; }
.s-tile .ph { border-radius: 8px; flex: none; display: block; position: relative; overflow: hidden; }
.s-tile .ph svg { width: 100%; height: 100%; display: block; }
.s-tx { display: flex; flex-direction: column; gap: 4px; min-width: 0; }
.s-t { color: #114B5F; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.s-sub { color: #3D6C78; white-space: nowrap; letter-spacing: .2px; }
.s-tile.sel .s-sub { color: #114B5F; }
.s-stats { display: grid; grid-template-columns: 1fr 1.25fr 1.45fr; align-items: end; margin-top: 11px; background: #FCBF49; border-radius: 12px; padding: 11px 13px 10px; }
.s-stat { padding-left: 11px; border-left: 1px solid rgba(17, 75, 95, .22); display: flex; flex-direction: column; gap: 5px; min-width: 0; }
.s-stat:first-child { border-left: 0; padding-left: 1px; }
.s-n { color: #114B5F; line-height: .9; }
.s-l { color: #114B5F; white-space: nowrap; letter-spacing: .3px; }
.s-list { margin-top: 10px; background: #F7FFFB; border-radius: 11px; padding: 4px 12px; }
.s-row { display: flex; align-items: baseline; gap: 5px; padding: 7px 0; }
.s-row + .s-row { border-top: 1px solid rgba(17, 75, 95, .12); }
.s-name { flex: 1; color: #114B5F; }
.s-days { color: #114B5F; line-height: 1; }
.s-unit { color: #3D6C78; }

.verdict { margin-top: 14px; display: flex; flex-direction: column; gap: 8px; }
.verdict p { margin: 0; font: 400 12.5px/1.48 'Karla'; color: #2F5F6C; }
.verdict b { display: inline; font-weight: 700; color: #114B5F; }

.bench { margin-top: 22px; background: #FFFFFF; border-radius: 20px; padding: 20px 24px 8px; }
.bench-head { display: flex; align-items: baseline; justify-content: space-between; margin-bottom: 6px; }
.bench-head h2 { margin: 0; font: 700 20px/1.1 'Karla'; letter-spacing: -.01em; color: #114B5F; }
.bench-head span { font: 500 12px 'Karla'; color: #3D6C78; }
.bench-row { display: grid; grid-template-columns: 300px 1fr 190px; gap: 26px; align-items: center; padding: 11px 0; border-top: 1px solid rgba(17, 75, 95, .1); }
.b-id { display: flex; flex-direction: column; gap: 3px; }
.b-name { font: 700 14.5px/1.1 'Karla'; color: #114B5F; }
.b-meta { font: 400 11px/1.35 'Karla'; color: #3D6C78; }
.b-spec { color: #114B5F; line-height: 1.5; min-width: 0; }
.dseg-gap { display: inline-block; width: 22px; }
.b-verdict { text-align: right; }
.tag { display: inline-block; padding: 5px 10px 4px; border-radius: 999px; font: 700 10px/1 'Karla'; letter-spacing: .8px; text-transform: uppercase; white-space: nowrap; }
.tag.ok { background: #CAF7E2; color: #114B5F; }
.tag.no { background: #7F557D; color: #F4FFFB; }

.bottom { display: grid; grid-template-columns: 1.55fr 1fr; gap: 22px; margin-top: 22px; align-items: stretch; }
.refs { background: #FFFFFF; border-radius: 20px; padding: 19px 24px 18px; display: grid; grid-template-columns: repeat(3, 1fr); gap: 22px; }
.ref h3 { margin: 0 0 5px; font: 700 12.5px/1.1 'Karla'; color: #114B5F; letter-spacing: .01em; }
.ref h3 span { color: #7F557D; }
.ref p { margin: 0; font: 400 12.2px/1.5 'Karla'; color: #2F5F6C; }
.rec { background: #114B5F; border-radius: 20px; padding: 19px 24px 18px; color: #CAF7E2; }
.rec-k { margin: 0 0 7px; font: 700 10px/1 'Karla'; letter-spacing: 1.8px; text-transform: uppercase; color: #FCBF49; }
.rec p { margin: 0; font: 400 13px/1.52 'Karla'; color: #D7F5EA; }
.rec b { color: #FFFFFF; font-weight: 700; }

.foot { display: flex; justify-content: space-between; margin-top: 18px; font: 500 11px/1.4 'Karla'; color: #2F5F6C; letter-spacing: .02em; }
</style>
</head>
<body>
${watchSprite}
<div class="board">
  <header class="head">
    <div>
      <p class="tagline">Type lab · Mint Dial base · 80s Japanese watch design</p>
      <h1>Which face fits WhichWatch?</h1>
    </div>
    <p class="head-note">Three stacks set on the <b>same Mint Dial screens</b> and the same sample data. Every face is <b>SIL OFL</b> and can ship inside the APK — no network fonts.</p>
  </header>

  <section class="stacks">
    ${STACKS.map(stackCard).join('\n')}
  </section>

  <section class="bench">
    <div class="bench-head"><h2>Faces on the bench</h2><span>Latin specimen · what each was kept or cut for</span></div>
    ${BENCH.map(benchRow).join('\n')}
  </section>

  <section class="bottom">
    <div class="refs">
      <div class="ref"><h3>Casio <span>F-91W / A158W</span></h3><p>Seven-segment LCD, tiny tracked capitals printed on the case, and a wordmark widely identified as Eurostile Bold Extended — square, wide, geometric.</p></div>
      <div class="ref"><h3>Seiko <span>1980 · DZB028</span></h3><p>Seiko’s dot-matrix Quartz Digital replaced seven-segment bars with a 328-dot strip. The catalogues around it stayed quiet: clean grotesques, white space, the watch doing the talking.</p></div>
      <div class="ref"><h3>Tokyo <span>1980s graphic design</span></h3><p>Bold wide grotesques on tight grids. M+ is a Japanese-led open type project, so M PLUS 1 sets Latin and kana in one voice — useful if Japanese text ever appears.</p></div>
    </div>
    <div class="rec">
      <p class="rec-k">Recommendation</p>
      <p><b>Stack 01 — Module 7.</b> Michroma for the wordmark, M PLUS 1 for everything you read or tap, Departure Mono for tracked micro-labels, DSEG7 only for headline totals. Pick <b>02</b> for a quieter version with one less family, or keep <b>03</b> if the warm serif matters more than the Japanese-watch thread.</p>
    </div>
  </section>

  <footer class="foot">
    <span>WhichWatch · type lab · sample data, illustrated placeholder watches</span>
    <span>All typefaces SIL Open Font License 1.1 · files local in docs/concepts/fonts</span>
  </footer>
</div>
</body>
</html>`;

await writeFile(out, html);
console.log('wrote type-lab.html');
