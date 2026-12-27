// Builds the three WhichWatch concept-board HTML files.
import { writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { watchSprite, watchData } from './watch-art.mjs';

const here = dirname(fileURLToPath(import.meta.url));
const outDir = join(here, '..');
const f = (n) => Math.round(n * 100) / 100;
const P = (cx, cy, r, deg) => {
  const a = (deg * Math.PI) / 180;
  return [cx + r * Math.sin(a), cy - r * Math.cos(a)];
};

/* ---------------------------------------------------------------- icons */

const ic = {
  sliders: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M4 7h16M4 12h16M4 17h16"/><circle cx="9" cy="7" r="2.1" fill="currentColor" stroke="none"/><circle cx="15" cy="12" r="2.1" fill="currentColor" stroke="none"/><circle cx="8" cy="17" r="2.1" fill="currentColor" stroke="none"/></svg>`,
  search: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"><circle cx="11" cy="11" r="6.2"/><path d="M15.6 15.6 20 20"/></svg>`,
  plus: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.8" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>`,
  check: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5 10 17.5 19 7"/></svg>`,
};

const sbIcons = `<span class="sb-r">
  <svg viewBox="0 0 18 12" width="16" height="11" fill="currentColor"><rect x="0" y="8" width="3" height="4" rx=".6"/><rect x="5" y="6" width="3" height="6" rx=".6"/><rect x="10" y="3" width="3" height="9" rx=".6"/><rect x="15" y="0" width="3" height="12" rx="1.5"/></svg>
  <svg viewBox="0 0 16 12" width="15" height="11" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M1.5 4.2a9.5 9.5 0 0 1 13 0M4 6.8a6 6 0 0 1 8 0"/><circle cx="8" cy="10" r="1.2" fill="currentColor" stroke="none"/></svg>
  <svg viewBox="0 0 24 12" width="22" height="11" fill="none" stroke="currentColor" stroke-width="1.4"><rect x="1" y="1.5" width="19" height="9" rx="2.4"/><rect x="3" y="3.5" width="13" height="5" rx="1" fill="currentColor" stroke="none"/><path d="M21.5 4.5v3" stroke-linecap="round"/></svg>
</span>`;

/* -------------------------------------------------------------- emblems */

function emblemA(size = 96, inverse = false) {
  const bg = inverse ? '#FCBF49' : '#114B5F';
  const ring = inverse ? '#114B5F' : '#58B09C';
  const tick = inverse ? '#114B5F' : '#CAF7E2';
  const pip = inverse ? '#7F557D' : '#FCBF49';
  const w = inverse ? '#114B5F' : '#CAF7E2';
  let ticks = '';
  for (let i = 1; i < 60; i++) {
    const deg = i * 6;
    const big = i % 5 === 0;
    const a = P(48, 48, big ? 37.4 : 41.2, deg);
    const b = P(48, 48, 44.4, deg);
    ticks += `<line x1="${f(a[0])}" y1="${f(a[1])}" x2="${f(b[0])}" y2="${f(b[1])}" stroke="${tick}" stroke-width="${big ? 1.7 : 0.8}" opacity="${big ? 1 : 0.7}"/>`;
  }
  return `<svg viewBox="0 0 96 96" width="${size}" height="${size}" aria-hidden="true">
    <circle cx="48" cy="48" r="46" fill="${bg}"/>
    <circle cx="48" cy="48" r="45" fill="none" stroke="${ring}" stroke-width="1.8"/>
    ${ticks}
    <path d="M48 7.6 L43.4 16.6 L52.6 16.6 Z" fill="${pip}"/>
    <path d="M27.5 37 L34.5 61 L48 45 L61.5 61 L68.5 37" fill="none" stroke="${w}" stroke-width="5" stroke-linejoin="miter" stroke-linecap="butt"/>
  </svg>`;
}

function emblemB(size = 96, inverse = false) {
  const bg = inverse ? '#114B5F' : '#F7FFFB';
  const ink = inverse ? '#CAF7E2' : '#114B5F';
  const gold = '#FCBF49';
  const accent = inverse ? '#FCBF49' : '#7F557D';
  let ticks = '';
  for (let i = 0; i < 60; i++) {
    if ([0, 1, 2, 58, 59].includes(i)) continue;
    const deg = i * 6;
    const big = i % 5 === 0;
    const a = P(48, 48, big ? 35.8 : 40.6, deg);
    const b = P(48, 48, 43.4, deg);
    ticks += `<line x1="${f(a[0])}" y1="${f(a[1])}" x2="${f(b[0])}" y2="${f(b[1])}" stroke="${ink}" stroke-width="${big ? 1.8 : 0.7}" opacity="${big ? 1 : 0.55}"/>`;
  }
  return `<svg viewBox="0 0 96 96" width="${size}" height="${size}" aria-hidden="true">
    <circle cx="48" cy="48" r="45" fill="${bg}"/>
    <circle cx="48" cy="48" r="44" fill="none" stroke="${ink}" stroke-width="2"/>
    ${ticks}
    <rect x="43.4" y="8.2" width="9.2" height="6.6" rx="3" fill="${gold}"/>
    <circle cx="48" cy="63.6" r="6" fill="none" stroke="${ink}" stroke-width="1.1"/>
    <g transform="rotate(38 48 63.6)"><line x1="48" y1="63.6" x2="48" y2="59" stroke="${accent}" stroke-width="1.5" stroke-linecap="round"/></g>
    <circle cx="48" cy="63.6" r="1.1" fill="${accent}"/>
    <g transform="rotate(304 48 48)"><line x1="48" y1="48" x2="48" y2="32.5" stroke="${ink}" stroke-width="3.2" stroke-linecap="round"/></g>
    <g transform="rotate(60 48 48)"><line x1="48" y1="48" x2="48" y2="22.5" stroke="${ink}" stroke-width="2.4" stroke-linecap="round"/></g>
    <circle cx="48" cy="48" r="2.6" fill="${ink}"/>
    <circle cx="48" cy="48" r=".9" fill="${bg}"/>
  </svg>`;
}

function emblemC(size = 96, inverse = false) {
  const bg = inverse ? '#FCBF49' : '#114B5F';
  const dial = inverse ? '#114B5F' : '#FCBF49';
  const tick = inverse ? '#114B5F' : '#CAF7E2';
  const reg = inverse ? '#FCBF49' : '#114B5F';
  const handC = inverse ? '#CAF7E2' : '#114B5F';
  const sweep = inverse ? '#FCBF49' : '#7F557D';
  let ticks = '';
  for (let i = 0; i < 12; i++) {
    const deg = i * 30;
    const a = P(48, 48, 40.6, deg);
    const b = P(48, 48, 44.6, deg);
    ticks += `<line x1="${f(a[0])}" y1="${f(a[1])}" x2="${f(b[0])}" y2="${f(b[1])}" stroke="${tick}" stroke-width="1.7"/>`;
  }
  return `<svg viewBox="0 0 96 96" width="${size}" height="${size}" aria-hidden="true">
    <rect x="2" y="2" width="92" height="92" rx="22" fill="${bg}"/>
    ${ticks}
    <circle cx="48" cy="48" r="37" fill="${dial}"/>
    <circle cx="30.6" cy="46.4" r="9.4" fill="${reg}"/>
    <circle cx="65.4" cy="46.4" r="9.4" fill="${reg}"/>
    <circle cx="48" cy="65.4" r="9.4" fill="${reg}"/>
    <g transform="rotate(200 48 48)"><line x1="48" y1="63" x2="48" y2="18.5" stroke="${sweep}" stroke-width="1.6" stroke-linecap="round"/></g>
    <g transform="rotate(304 48 48)"><line x1="48" y1="48" x2="48" y2="33" stroke="${handC}" stroke-width="3.6" stroke-linecap="round"/></g>
    <g transform="rotate(58 48 48)"><line x1="48" y1="48" x2="48" y2="24.5" stroke="${handC}" stroke-width="2.8" stroke-linecap="round"/></g>
    <circle cx="48" cy="48" r="2.9" fill="${sweep}"/>
  </svg>`;
}

/* ---------------------------------------------------------- screen parts */

const ph = (k, cls = '') => {
  const w = watchData[k];
  return `<div class="ph ${cls}" style="background:${w.ph}"><svg viewBox="0 0 200 200" preserveAspectRatio="xMidYMid slice" aria-hidden="true"><use href="#${w.sym}"/></svg></div>`;
};

// Bezel markers encode a watch's status by position AND colour, like the
// triangle on a Tudor Black Bay bezel: top = worn recently (Sea Green),
// left = collecting dust (Gold), bottom = sell prompt (Plum), right = never
// worn (black). The triangle always points at the dial. Each watch's status
// drives the marker everywhere it appears (tile, card, ranking, dust list,
// sell list). Precedence: never worn > sell > dust > worn recently.
const MARK_ROT = { top: 0, right: 90, bottom: 180, left: -90 };
const MARK_LABEL = { top: 'Worn recently', left: 'Collecting dust', bottom: 'Sell prompt', right: 'Never worn' };
const watchMark = { seiko: 'top', autavia: 'top', vertex: 'top', snowflake: 'top', casio: 'left', promaster: 'left', junghans: 'bottom', prx: 'right' };
const markLabel = (pos) => `${MARK_LABEL[pos] || MARK_LABEL.top}`;

// Full round chapter-ring bezel for tiles and cards: double rim, hour ticks
// and the status triangle sitting inside the ring band (never past the rim).
function bezelSvg(pos = 'top') {
  let ticks = '';
  for (let i = 1; i < 12; i++) {
    const deg = i * 30;
    const a = P(48, 48, 38.4, deg);
    const b = P(48, 48, 42.2, deg);
    ticks += `<line x1="${f(a[0])}" y1="${f(a[1])}" x2="${f(b[0])}" y2="${f(b[1])}" stroke-width="1.8"/>`;
  }
  return `<svg class="bez" viewBox="0 0 96 96" aria-hidden="true">
    <circle class="ring" cx="48" cy="48" r="45.5" stroke-width="1.4"/>
    <circle class="ring" cx="48" cy="48" r="34.5" stroke-width="1.6"/>
    <g class="ticks" stroke="currentColor">${ticks}</g>
    <path class="mark mark-${pos}" d="M41.6 4.8 H54.4 L48 13.4 Z" transform="rotate(${MARK_ROT[pos]} 48 48)"/>
  </svg>`;
}

// Compact version for ranking, dust/sell lists and the board
// legend: thicker rim, marker inside the bezel bounds.
function miniSvg(pos = 'top') {
  return `<svg class="bez" viewBox="0 0 96 96" aria-hidden="true">
    <circle class="ring" cx="48" cy="48" r="45" stroke-width="4.5"/>
    <path class="mark mark-${pos}" d="M40 5.8 H56 L48 18.6 Z" transform="rotate(${MARK_ROT[pos]} 48 48)"/>
  </svg>`;
}

const bezel = (k, pos = 'top', badge = '') =>
  `<span class="bezel" data-mark="${pos}" role="img" aria-label="Status: ${markLabel(pos)}">${ph(k)}${bezelSvg(pos)}${badge}</span>`;

// Monogram disc for a watch with no illustration yet (e.g. never-worn catalog entry).
const bezelDisc = (letter, pos = 'top', badge = '') =>
  `<span class="bezel" data-mark="${pos}" role="img" aria-label="Status: ${markLabel(pos)}"><span class="disc">${letter}</span>${bezelSvg(pos)}${badge}</span>`;

const miniBezel = (k, pos = 'top', inner = '') =>
  `<span class="bezel mini" data-mark="${pos}" role="img" aria-label="Status: ${markLabel(pos)}">${k ? ph(k) : inner}${miniSvg(pos)}</span>`;

const statusbar = () => `<div class="statusbar"><span class="sb-time">9:00</span>${sbIcons}</div>`;

const appbar = (D) => `<header class="appbar">
  <div class="brand"><span class="brand-mark">${D.emblem(32)}</span><span class="brand-word">${D.brandWord}</span></div>
  <span class="icon-btn">${ic.sliders}</span>
</header>`;

function todayScreen(D) {
  const order = ['seiko', 'autavia', 'vertex', 'snowflake', 'promaster', 'casio'];
  const tiles = order.map((k) => {
    const w = watchData[k];
    const sel = k === 'seiko';
    const badge = sel ? `<span class="badge">${D.badge}</span>` : '';
    return `<div class="tile${sel ? ' sel' : ''}"><div class="tile-in">
      <div class="tile-top">${bezel(k, watchMark[k] || 'top', badge)}<span class="tile-t">${w.name}</span></div>
      <div class="tile-lcd"><span>${w.type}</span><span>${w.last}</span></div>
    </div></div>`;
  }).join('');
  return `${statusbar()}
  ${appbar(D)}
  <main class="content">
    <p class="date-line">${D.date}</p>
    <h2 class="h1">${D.todayHeadline}</h2>
    <p class="lede">Tap a watch to log it. Pick more than one if you swap later.</p>
    <div class="tiles">${tiles}</div>
  </main>
  <footer class="foot">
    <span class="cta">Log 1 watch</span>
    <span class="skip">Not today</span>
  </footer>`;
}

function collectionScreen(D) {
  const order = ['seiko', 'autavia', 'prx', 'snowflake', 'promaster', 'casio'];
  const cards = order.map((k) => {
    if (k === 'prx') {
      return `<div class="card"><div class="card-in">${bezelDisc('T', 'right')}<div class="card-name">Tissot PRX</div><div class="card-meta">Quartz · never worn</div></div></div>`;
    }
    const w = watchData[k];
    return `<div class="card"><div class="card-in">${bezel(k, watchMark[k] || 'top')}<div class="card-name">${w.name}</div><div class="card-meta">${w.type} · ${w.last}</div></div></div>`;
  }).join('');
  const chips = [['All 14', true], ['Automatic', false], ['Manual', false], ['Spring Drive', false], ['Quartz', false], ['Solar', false], ['Kinetic', false], ['Other', false]];
  return `${statusbar()}${appbar(D)}
  <main class="content">
    <div class="page-head">
      <div class="ph-titles"><h2 class="h1">Collection</h2><span class="count">14 watches in your catalog</span></div>
      <span class="add-btn">${ic.plus}<span>Add watch</span></span>
    </div>
    <div class="search">${ic.search}<span>Search your catalog</span></div>
    <div class="chips">${chips.map(([t, a]) => `<span class="chip-f${a ? ' on' : ''}">${t}</span>`).join('')}</div>
    <div class="cards">${cards}</div>
  </main>`;
}

function summaryScreen(D) {
  const rows = ['seiko', 'autavia', 'vertex', 'snowflake'];
  const rank = rows.map((k, i) => {
    const w = watchData[k];
    const lit = Math.round((w.wears / 7) * 14);
    const segs = Array.from({ length: 14 }, (_, j) => `<i class="${j < lit ? 'on' : ''}"></i>`).join('');
    return `<div class="rank-row"><span class="rank-i">${i + 1}</span>${miniBezel(k, 'top')}<div class="rank-main"><div class="rank-top"><span class="rank-name">${w.name}</span><span class="rank-type">${w.type}</span></div><div class="bar">${segs}</div></div><span class="rank-n">${w.wears}</span></div>`;
  }).join('');
  const periods = ['Week', 'Month', 'Quarter', 'Year'].map((p) => `<span class="period${p === 'Month' ? ' on' : ''}">${p}</span>`).join('');
  const regDays = [['M', true], ['T', true], ['W', true], ['T', false], ['F', true], ['S', true], ['S', false]];
  const register = `<div class="register">
    <div class="reg-head"><span>Wear register</span><span>This week · 5 worn</span></div>
    <div class="reg-cells">${regDays.map(([d, on]) => `<span class="reg-day"><i class="${on ? 'on' : ''}"></i><b>${d}</b></span>`).join('')}</div>
  </div>`;
  return `${statusbar()}${appbar(D)}
  <main class="content">
    <div class="page-head"><h2 class="h1">Summary</h2><span class="range">December 2026</span></div>
    <div class="periods">${periods}</div>
    ${D.stats}
    ${register}
    <div class="sect-head"><h3>Most worn</h3><span class="sect-meta">16 wears · 4 of 14 watches</span></div>
    <div class="rank">${rank}</div>
    <div class="sect dust">
      <div class="sect-head"><h3>Collecting dust</h3><span class="sect-meta">Over 30 days</span></div>
      <div class="list-row">${miniBezel('promaster', 'left')}<span class="lr-name">Citizen Promaster</span><span class="lr-days"><b>41</b> days</span></div>
      <div class="list-row">${miniBezel('casio', 'left')}<span class="lr-name">Casio A158W</span><span class="lr-days"><b>63</b> days</span></div>
    </div>
    <div class="sect sell">
      <div class="sect-head"><h3>Should these be sold?</h3><span class="sect-meta">Over 6 months</span></div>
      <div class="list-row">${miniBezel(null, 'bottom', '<span class="lr-mono">J</span>')}<span class="lr-name">Junghans Max Bill</span><span class="lr-days"><b>214</b> days</span></div>
    </div>
    <p class="insight">${D.insight}</p>
  </main>`;
}

/* ---------------------------------------------------------------- asides */

function aside(D) {
  return `<aside class="side">
  <section class="panel brand-panel">
    <div class="lockup">${D.emblem(88)}<div class="lockup-text"><div class="wordmark">${D.wordmark}</div><div class="tagline">Watch rotation log</div></div></div>
    <div class="icons-row">
      <figure><span class="icon-tile">${D.emblem(70)}</span><figcaption>Launcher</figcaption></figure>
      <figure><span class="icon-tile inv">${D.emblem(70, true)}</span><figcaption>Small mark</figcaption></figure>
      <p class="rationale">${D.rationale}</p>
    </div>
    <div class="marker-key">
      <span class="mk">${miniBezel('seiko', 'top')}<span><b>Top</b> · worn recently</span></span>
      <span class="mk">${miniBezel('promaster', 'left')}<span><b>Left</b> · collecting dust</span></span>
      <span class="mk">${miniBezel(null, 'bottom', '<span class="lr-mono">J</span>')}<span><b>Bottom</b> · sell prompt</span></span>
      <span class="mk">${miniBezel(null, 'right', '<span class="lr-mono">T</span>')}<span><b>Right</b> · never worn</span></span>
    </div>
  </section>
  <section class="panel palette">
    <h2 class="panel-h">Colour roles</h2>
    <div class="swatches">${D.palette.map(([n, x]) => `<div class="sw"><span class="chip" style="background:${x}"></span><span class="sw-n">${n}</span><span class="sw-x">${x}</span></div>`).join('')}</div>
    <p class="panel-note">${D.paletteNote}</p>
  </section>
  <section class="panel type">
    ${D.type.map(([cls, sample, label]) => `<div class="spec"><div class="spec-sample ${cls}">${sample}</div><div class="spec-label">${label}</div></div>`).join('')}
  </section>
</aside>`;
}

/* ------------------------------------------------------------ directions */

const D_A = {
  css: 'dir-a.css', bodyClass: 'dir-a', slug: 'board-a-petrol', pageTitle: 'WhichWatch — Direction A — Deep Petrol',
  emblem: emblemB,
  brandWord: 'WhichWatch<span class="accent">.</span>',
  date: 'SUN 27 DEC · WEEK 52',
  todayHeadline: 'What are you wearing today?',
  badge: ic.check,
  stats: `<div class="stats">
    <div class="stat"><span class="stat-n">16</span><span class="stat-l">Wears</span></div>
    <div class="stat"><span class="stat-n">15</span><span class="stat-l">Days logged</span></div>
    <div class="stat"><span class="stat-n">4<span class="of"> / 14</span></span><span class="stat-l">Watches worn</span></div>
  </div>`,
  insight: 'Rotation: Mondays go to the Seiko 5 Sports — 6 of 9 · Automatic takes 11 of 16 wears',
  tag: 'Direction A — palette, type and three screens',
  title: 'Deep Petrol',
  note: 'A dive-watch instrument panel: deep petrol surfaces, mint lume figures, a gold action button and plum held back for the sell prompt. Dark-first, so the picker reads at a glance in low light.',
  wordmark: 'WhichWatch<span class="accent">.</span>',
  tagline: 'Watch rotation log',
  rationale: 'Same Mint Dial porcelain-dial emblem and wordmark in every theme — the mark stays constant, only the surfaces around it change. Light marks swap to gold.',
  palette: [['Deep Petrol', '#114B5F'], ['Plum', '#7F557D'], ['Sea Green', '#58B09C'], ['Gold', '#FCBF49'], ['Pale Mint', '#CAF7E2'], ['Ink', '#0B222B'], ['Screen panel', '#0C3443'], ['Board', '#071B23']],
  paletteNote: 'All five palette colours keep a clear job: Deep Petrol is the screen, Pale Mint the text, Gold the primary action, Sea Green the live marks and Plum the sell prompt. Ink and two petrol shades are neutrals.',
  type: [
    ['sp-display', 'What are you wearing today?', 'M PLUS 1 700 · headings, tile names'],
    ['sp-data', 'SUN 27 DEC · 16 WEARS · 41 DAYS', 'Departure Mono · dates, counts, labels'],
    ['sp-body', 'Tap a watch to log it, or pick more than one if you swap later.', 'M PLUS 1 400 · body, lists'],
    ['sp-label', 'COLLECTING DUST · SHOULD THESE BE SOLD?', 'Departure Mono · section labels'],
  ],
  footL: 'WhichWatch · Direction A — Deep Petrol · sample data, illustrated placeholder watches',
};

const D_B = {
  css: 'dir-b.css', bodyClass: 'dir-b', slug: 'board-b-mint', pageTitle: 'WhichWatch — Direction B — Mint Dial',
  emblem: emblemB,
  brandWord: 'WhichWatch<span class="accent">.</span>',
  date: 'Sun 27 Dec · week 52',
  todayHeadline: 'What are you wearing today?',
  badge: ic.check,
  stats: `<div class="stats">
    <div class="stat"><span class="stat-n">16</span><span class="stat-l">Wears</span></div>
    <div class="stat"><span class="stat-n">15</span><span class="stat-l">Days logged</span></div>
    <div class="stat"><span class="stat-n">4<span class="of"> / 14</span></span><span class="stat-l">Watches worn</span></div>
  </div>`,
  insight: 'Mondays belong to the Seiko 5 Sports — worn 6 of 9. Automatic takes 11 of 16 wears.',
  tag: 'Direction B — palette, type and three screens',
  title: 'Mint Dial',
  note: 'A porcelain dial turned light mode: pale mint enamel, deep petrol figures, a gold highlight on the watch you picked and plum kept for the sell prompt. Calm enough to open every morning.',
  wordmark: 'WhichWatch<span class="accent">.</span>',
  tagline: 'Watch rotation log',
  rationale: 'The Mint Dial porcelain-dial emblem: a gold 12 o’clock bar, petrol hands and a plum small-seconds hand. One mark for every theme, rounded and friendly at launcher size.',
  palette: [['Deep Petrol', '#114B5F'], ['Plum', '#7F557D'], ['Sea Green', '#58B09C'], ['Gold', '#FCBF49'], ['Pale Mint', '#CAF7E2'], ['Dial white', '#F7FFFB'], ['Muted petrol', '#3D6C78'], ['Board', '#DDF2EA']],
  paletteNote: 'Pale Mint is the screen and Deep Petrol the ink. Gold marks the selected watch and the month totals; Plum is reserved for the sell prompt and small alerts. White cards and two muted petrol tones keep the light theme readable.',
  type: [
    ['sp-display', 'What are you wearing today?', 'M PLUS 1 700 · headings and watch names'],
    ['sp-data', 'SUN 27 DEC · 16 WEARS · 41 DAYS', 'Departure Mono · dates, labels, watch meta'],
    ['sp-body', 'Tap a watch to log it, or pick more than one if you swap later.', 'M PLUS 1 400 · body, lists, buttons'],
    ['sp-label', 'AUTOMATIC · 41 DAYS UNWORN', 'Departure Mono · tracked labels; DSEG7 only on totals'],
  ],
  footL: 'WhichWatch · Direction B — Mint Dial · sample data, illustrated placeholder watches',
};

const D_C = {
  css: 'dir-c.css', bodyClass: 'dir-c', slug: 'board-c-rally', pageTitle: 'WhichWatch — Direction C — Rally Chrono',
  emblem: emblemB,
  brandWord: 'WhichWatch<span class="accent">.</span>',
  date: 'SUN 27.12',
  todayHeadline: "What's on your wrist today?",
  badge: ic.check,
  stats: `<div class="panda">
    <div class="panda-main"><span class="stat-n">16</span><span class="stat-l">Wears in December</span></div>
    <div class="panda-reg"><span class="stat-n">15</span><span class="stat-l">Days logged</span></div>
    <div class="panda-reg"><span class="stat-n">4<span class="of">/14</span></span><span class="stat-l">Worn</span></div>
  </div>`,
  insight: 'MONDAYS → SEIKO 5 SPORTS · 6 OF 9&nbsp;&nbsp;·&nbsp;&nbsp;AUTOMATIC 11 OF 16',
  tag: 'Direction C — palette, type and three screens',
  title: 'Rally Chrono',
  note: 'A 70s rally chronograph with the contrast turned up: a gold dial, petrol panda registers, mint lume and plum for the sell prompt. Bold and graphic — the most opinionated of the three.',
  wordmark: 'WhichWatch<span class="accent">.</span>',
  tagline: 'Watch rotation log',
  rationale: 'The Mint Dial porcelain-dial emblem stays the app mark in every theme; Rally Chrono just gives it a bold petrol tile and gold surround.',
  palette: [['Deep Petrol', '#114B5F'], ['Plum', '#7F557D'], ['Sea Green', '#58B09C'], ['Gold', '#FCBF49'], ['Pale Mint', '#CAF7E2'], ['Card mint', '#EAFBF3'], ['Ink', '#0B222B'], ['Board', '#7F557D']],
  paletteNote: 'Gold is the screen, Deep Petrol the ink and panels, Pale Mint the cards, Sea Green a secondary fill, and Plum both the board and the sell prompt. Every colour is a full-strength palette tone; ink is the only extra neutral.',
  type: [
    ['sp-display', "What's on your wrist today?", 'M PLUS 1 800 · headings, tile names'],
    ['sp-data', 'SUN 27.12 · 16 WEARS · 4 OF 14', 'Departure Mono · dates, counts, tickers'],
    ['sp-body', 'Tap a watch to log it, or pick more than one if you swap later.', 'M PLUS 1 400 · body, lists'],
    ['sp-label', 'COLLECTING DUST · SHOULD THESE BE SOLD?', 'Departure Mono · board and screen labels'],
  ],
  footL: 'WhichWatch · Direction C — Rally Chrono · sample data, illustrated placeholder watches',
};

/* ----------------------------------------------------------------- board */

function board(D) {
  return `<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="description" content="${D.pageTitle} — WhichWatch concept board with Today, Collection and Summary screens.">
<title>${D.pageTitle}</title>
<link rel="stylesheet" href="fonts/fonts.css">
<link rel="stylesheet" href="fonts/type-fonts.css">
<link rel="stylesheet" href="src/board.css">
<link rel="stylesheet" href="src/${D.css}">
</head>
<body class="${D.bodyClass}">
${watchSprite}
<div class="board">
  <header class="board-head">
    <div class="bh-l"><p class="bh-tag">${D.tag}</p><h1>${D.title}</h1></div>
    <p class="bh-note">${D.note}</p>
  </header>
  <div class="board-grid">
    <figure class="phone-wrap"><div class="phone"><div class="screen">${todayScreen(D)}</div></div><figcaption>Today — pick one or several watches</figcaption></figure>
    <figure class="phone-wrap"><div class="phone"><div class="screen">${collectionScreen(D)}</div></div><figcaption>Collection — your watch catalog, with Add watch</figcaption></figure>
    <figure class="phone-wrap"><div class="phone"><div class="screen">${summaryScreen(D)}</div></div><figcaption>Summary — ranking, collecting dust, sell list</figcaption></figure>
    ${aside(D)}
  </div>
  <footer class="board-foot"><span>${D.footL}</span><span>Coolors palette · #114B5F · #7F557D · #58B09C · #FCBF49 · #CAF7E2</span></footer>
</div>
</body>
</html>`;
}

for (const D of [D_A, D_B, D_C]) {
  await writeFile(join(outDir, `${D.slug}.html`), board(D));
  console.log('wrote', `${D.slug}.html`);
}
