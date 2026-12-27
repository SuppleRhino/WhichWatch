// Illustrated stand-in "photos" for the concept boards. Each symbol draws a
// whole watch on a 200x200 canvas so it can sit in a square crop frame.
// Colours are drawn from the coolors palette: #114B5F #7F557D #58B09C #FCBF49 #CAF7E2.

const f = (n) => Math.round(n * 100) / 100;
const P = (cx, cy, r, deg) => {
  const a = (deg * Math.PI) / 180;
  return [cx + r * Math.sin(a), cy - r * Math.cos(a)];
};
const L = (x1, y1, x2, y2, attrs) =>
  `<line x1="${f(x1)}" y1="${f(y1)}" x2="${f(x2)}" y2="${f(y2)}" ${attrs}/>`;

function tickRing({ cx, cy, r1, r2, n, color, w = 1, every = 0, everyR1, everyR2, everyW, opacity = 1 }) {
  let s = '';
  for (let i = 0; i < n; i++) {
    const deg = (360 / n) * i;
    const big = every && i % every === 0;
    const a = P(cx, cy, big && everyR1 != null ? everyR1 : r1, deg);
    const b = P(cx, cy, big && everyR2 != null ? everyR2 : r2, deg);
    s += L(a[0], a[1], b[0], b[1], `stroke="${color}" stroke-width="${big ? everyW ?? w : w}" opacity="${opacity}"`);
  }
  return s;
}

function numRing({ cx, cy, r, from, to, color, size = 11, family = 'Barlow Condensed', weight = 600, skip = [] }) {
  let s = '';
  for (let n = from; n <= to; n++) {
    if (skip.includes(n)) continue;
    const deg = ((from === 1 ? 30 : 360 / (to - from + 1)) * (n - (from === 1 ? 1 : 0)));
    const [x, y] = P(cx, cy, r, deg);
    s += `<text x="${f(x)}" y="${f(y + size * 0.34)}" text-anchor="middle" font-family="${family}" font-weight="${weight}" font-size="${size}" fill="${color}">${n}</text>`;
  }
  return s;
}

const hand = (deg, fill, d, stroke, sw = 0.6) =>
  `<path d="${d}" transform="rotate(${deg} 100 100)" fill="${fill}" stroke="${stroke}" stroke-width="${sw}" stroke-linejoin="round"/>`;

const crystal = (d) => `<path d="${d}" fill="none" stroke="#fff" stroke-opacity=".26" stroke-width="5" stroke-linecap="round"/>`;

const stitch = (x, y1, y2, color) =>
  `<path d="M${x} ${y1} V${y2}" stroke="${color}" stroke-width="1" stroke-dasharray="3 3" opacity=".65" fill="none"/>`;

/* ------------------------------------------------------------------ */

function vertex() {
  const cx = 100, cy = 100;
  return `
  <rect x="76" y="0" width="48" height="64" rx="4" fill="#114B5F"/>
  <rect x="76" y="136" width="48" height="64" rx="4" fill="#114B5F"/>
  ${stitch(81, 3, 58, '#58B09C')}${stitch(119, 3, 58, '#58B09C')}
  ${stitch(81, 142, 197, '#58B09C')}${stitch(119, 142, 197, '#58B09C')}
  <rect x="73" y="40" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="117" y="40" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="73" y="134" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="117" y="134" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="157" y="92" width="9" height="16" rx="2" fill="url(#steel)"/>
  <path d="M160 94 V106 M163 94 V106" stroke="#4E7780" stroke-width=".7" opacity=".8"/>
  <circle cx="${cx}" cy="${cy}" r="59" fill="url(#steel)"/>
  <circle cx="${cx}" cy="${cy}" r="54" fill="#0B222B"/>
  <circle cx="${cx}" cy="${cy}" r="50.5" fill="#0C2A35"/>
  ${tickRing({ cx, cy, r1: 44, r2: 48.5, n: 60, color: '#CAF7E2', w: 0.8, every: 5, everyR2: 39.5, everyW: 1.7 })}
  ${numRing({ cx, cy, r: 32.5, from: 1, to: 12, color: '#CAF7E2', size: 11.5, skip: [6] })}
  <circle cx="100" cy="121.5" r="10.5" fill="#0C2A35" stroke="#CAF7E2" stroke-width=".9"/>
  ${tickRing({ cx: 100, cy: 121.5, r1: 8.3, r2: 10.2, n: 12, color: '#CAF7E2', w: 0.6 })}
  ${L(100, 121.5, ...P(100, 121.5, 7.4, 215), 'stroke="#FCBF49" stroke-width="1.3" stroke-linecap="round"')}
  <circle cx="100" cy="121.5" r="1.3" fill="#FCBF49"/>
  ${hand(305, '#CAF7E2', 'M100 102 L97.6 79 L100 70 L102.4 79 Z', '#08161C')}
  ${hand(60, '#CAF7E2', 'M100 103 L98.1 74 L100 57 L101.9 74 Z', '#08161C')}
  <circle cx="100" cy="100" r="3.3" fill="#F1FAF8" stroke="#08161C" stroke-width=".6"/>
  <circle cx="100" cy="100" r="1.2" fill="#0C2A35"/>
  ${crystal('M62 77 A46 46 0 0 1 107 54')}`;
}

function seiko() {
  const cx = 100, cy = 100;
  let s = '';
  const bracelet = (y) => {
    let b = `<rect x="77" y="${y}" width="46" height="62" fill="url(#steel)"/>`;
    for (let i = 1; i < 5; i++) b += L(77, y + i * 12, 123, y + i * 12, 'stroke="#0B222B" stroke-opacity=".24" stroke-width="1.1"');
    b += L(100, y, 100, y + 62, 'stroke="#0B222B" stroke-opacity=".18" stroke-width="1"');
    return b;
  };
  s += bracelet(0) + bracelet(138);
  s += `<rect x="72" y="40" width="11" height="26" rx="3" fill="url(#steel)"/>
  <rect x="117" y="40" width="11" height="26" rx="3" fill="url(#steel)"/>
  <rect x="72" y="134" width="11" height="26" rx="3" fill="url(#steel)"/>
  <rect x="117" y="134" width="11" height="26" rx="3" fill="url(#steel)"/>
  <rect x="157" y="89" width="11" height="22" rx="2.5" fill="url(#steel)"/>
  <path d="M160 91 V109 M164 91 V109" stroke="#4E7780" stroke-width=".7" opacity=".8"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="60" fill="url(#steel)"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="56.5" fill="#0B222B"/>`;
  s += tickRing({ cx, cy, r1: 50.5, r2: 55.5, n: 60, color: '#58B09C', w: 0.7, every: 5, everyW: 1.6, opacity: 0.85 });
  s += `<circle cx="100" cy="47.6" r="2.2" fill="#FCBF49"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="45" fill="#114B5F"/>`;
  s += tickRing({ cx, cy, r1: 41.5, r2: 45, n: 60, color: '#CAF7E2', w: 0.6, opacity: 0.6 });
  for (let h = 1; h <= 12; h++) {
    if (h === 3) continue;
    const deg = h * 30;
    if (h === 12) {
      s += `<rect x="-3.4" y="-41" width="2.7" height="8" rx="1.2" transform="translate(100 100) rotate(${deg})" fill="#CAF7E2"/>`;
      s += `<rect x="0.7" y="-41" width="2.7" height="8" rx="1.2" transform="translate(100 100) rotate(${deg})" fill="#CAF7E2"/>`;
    } else {
      s += `<rect x="-1.8" y="-41" width="3.6" height="7.5" rx="1.5" transform="translate(100 100) rotate(${deg})" fill="#CAF7E2"/>`;
    }
  }
  s += `<rect x="121.5" y="95.4" width="11.5" height="9.2" rx="1.2" fill="#F4FBFA" stroke="#58B09C" stroke-width=".5"/>
  <text x="127.2" y="102.4" text-anchor="middle" font-family="Barlow" font-weight="600" font-size="7" fill="#114B5F">27</text>`;
  s += `${hand(305, '#CAF7E2', 'M100 102 L97.4 81 L97.4 79 L102.6 79 L102.6 81 Z', '#08161C', 0.7)}`;
  s += `${hand(60, '#CAF7E2', 'M100 103 L98.1 78 L98.1 64 L101.9 64 L101.9 78 Z', '#08161C', 0.7)}`;
  s += `<g transform="rotate(134 100 100)"><line x1="100" y1="118" x2="100" y2="61" stroke="#FCBF49" stroke-width="1.3"/><rect x="96.6" y="113" width="6.8" height="4.2" rx="1" fill="#FCBF49"/></g>`;
  s += `<circle cx="100" cy="100" r="3.5" fill="#F1FAF8" stroke="#08161C" stroke-width=".6"/><circle cx="100" cy="100" r="1.3" fill="#114B5F"/>`;
  s += crystal('M61 78 A47 47 0 0 1 106 53');
  return s;
}

function autavia() {
  const cx = 100, cy = 100;
  let s = '';
  s += `<rect x="76" y="0" width="48" height="64" rx="4" fill="#7F557D"/>
  <rect x="76" y="136" width="48" height="64" rx="4" fill="#7F557D"/>
  ${stitch(81, 3, 58, '#CAF7E2')}${stitch(119, 3, 58, '#CAF7E2')}
  ${stitch(81, 142, 197, '#CAF7E2')}${stitch(119, 142, 197, '#CAF7E2')}`;
  s += `<rect x="153" y="79" width="9" height="11" rx="2" fill="url(#steel)"/>
  <rect x="153" y="110" width="9" height="11" rx="2" fill="url(#steel)"/>
  <rect x="154" y="93" width="11" height="14" rx="2.5" fill="url(#steel)"/>`;
  s += `<rect x="45" y="45" width="110" height="110" rx="34" fill="url(#steel)"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="56.5" fill="#0B222B"/>`;
  s += tickRing({ cx, cy, r1: 49.5, r2: 55.5, n: 60, color: '#CAF7E2', w: 0.8, every: 5, everyR2: 46.5, everyW: 1.5 });
  s += `<circle cx="${cx}" cy="${cy}" r="46.5" fill="#F4FCF9"/>`;
  s += tickRing({ cx, cy, r1: 44, r2: 46.5, n: 60, color: '#114B5F', w: 0.6, every: 5, everyW: 1.1 });
  for (let h = 1; h <= 12; h++) {
    if ([3, 6, 9].includes(h)) continue;
    const deg = h * 30;
    if (h === 12) {
      s += `<rect x="-2.4" y="-43" width="1.7" height="5.5" transform="translate(100 100) rotate(${deg})" fill="#114B5F"/>`;
      s += `<rect x="0.7" y="-43" width="1.7" height="5.5" transform="translate(100 100) rotate(${deg})" fill="#114B5F"/>`;
    } else {
      s += `<rect x="-1" y="-43" width="2" height="5" transform="translate(100 100) rotate(${deg})" fill="#114B5F"/>`;
    }
  }
  const regs = [
    [74.5, 100, 290],
    [125.5, 100, 70],
    [100, 126, 200],
  ];
  for (const [rx, ry, deg] of regs) {
    s += `<circle cx="${rx}" cy="${ry}" r="13.4" fill="#114B5F"/>`;
    s += tickRing({ cx: rx, cy: ry, r1: 10.4, r2: 13, n: 12, color: '#CAF7E2', w: 0.6 });
    const [hx, hy] = P(rx, ry, 8.6, deg);
    s += L(rx, ry, hx, hy, 'stroke="#FCBF49" stroke-width="1.2" stroke-linecap="round"');
    s += `<circle cx="${rx}" cy="${ry}" r="1.6" fill="#FCBF49"/>`;
  }
  s += hand(305, '#114B5F', 'M100 102 L97.5 80 L100 71 L102.5 80 Z', '#08161C');
  s += hand(60, '#114B5F', 'M100 103 L98.2 75 L100 55 L101.8 75 Z', '#08161C');
  s += `<g transform="rotate(128 100 100)"><line x1="100" y1="119" x2="100" y2="53" stroke="#7F557D" stroke-width="1.4"/><rect x="96.8" y="112" width="6.4" height="5" rx="1" fill="#7F557D"/></g>`;
  s += `<circle cx="100" cy="100" r="3.4" fill="#FCBF49" stroke="#0B222B" stroke-width=".6"/><circle cx="100" cy="100" r="1.2" fill="#114B5F"/>`;
  s += crystal('M63 80 A45 45 0 0 1 104 56');
  return s;
}

function snowflake() {
  const cx = 100, cy = 100;
  let s = '';
  s += `<rect x="77" y="0" width="46" height="64" rx="4" fill="#114B5F"/>
  <rect x="77" y="136" width="46" height="64" rx="4" fill="#114B5F"/>
  ${stitch(82, 3, 58, '#58B09C')}${stitch(118, 3, 58, '#58B09C')}
  ${stitch(82, 142, 197, '#58B09C')}${stitch(118, 142, 197, '#58B09C')}`;
  s += `<rect x="73" y="42" width="10" height="24" rx="3" fill="url(#steel2)"/>
  <rect x="117" y="42" width="10" height="24" rx="3" fill="url(#steel2)"/>
  <rect x="73" y="134" width="10" height="24" rx="3" fill="url(#steel2)"/>
  <rect x="117" y="134" width="10" height="24" rx="3" fill="url(#steel2)"/>
  <rect x="157" y="94" width="8" height="12" rx="2" fill="url(#steel2)"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="59" fill="url(#steel2)"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="54" fill="#B9D6D8"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="50" fill="#F5FCFA"/>`;
  for (const r of [18, 27, 36, 44]) s += `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="#CFE8E6" stroke-width=".6" opacity=".7"/>`;
  s += tickRing({ cx, cy, r1: 20, r2: 48, n: 96, color: '#CFE8E6', w: 0.4, opacity: 0.6 });
  s += tickRing({ cx, cy, r1: 45.5, r2: 49, n: 60, color: '#114B5F', w: 0.6, every: 5, everyW: 1.2 });
  for (let h = 1; h <= 12; h++) {
    if (h === 3) continue;
    const deg = h * 30;
    if (h === 12) {
      s += `<rect x="-2.9" y="-44.5" width="1.8" height="7" transform="translate(100 100) rotate(${deg})" fill="#114B5F"/>`;
      s += `<rect x="1.1" y="-44.5" width="1.8" height="7" transform="translate(100 100) rotate(${deg})" fill="#114B5F"/>`;
    } else {
      s += `<rect x="-0.9" y="-44.5" width="1.8" height="6.5" transform="translate(100 100) rotate(${deg})" fill="#114B5F"/>`;
    }
  }
  s += `<rect x="122.5" y="95.8" width="10.5" height="8.8" rx="1" fill="#FFFFFF" stroke="#7FA6AC" stroke-width=".5"/>
  <text x="127.7" y="102.5" text-anchor="middle" font-family="Barlow" font-weight="600" font-size="6.6" fill="#114B5F">27</text>`;
  s += hand(305, '#114B5F', 'M100 102 L96.8 81 L100 71 L103.2 81 Z', '#114B5F', 0.4);
  s += hand(60, '#114B5F', 'M100 103 L97.7 75 L100 56 L102.3 75 Z', '#114B5F', 0.4);
  s += `<g transform="rotate(205 100 100)"><line x1="100" y1="116" x2="100" y2="53" stroke="#FCBF49" stroke-width="1.3"/></g>`;
  s += `<circle cx="100" cy="100" r="3" fill="#E6F3F2" stroke="#7FA6AC" stroke-width=".5"/><circle cx="100" cy="100" r="1.1" fill="#114B5F"/>`;
  s += `<path d="M58 97 L99 53 L112 53 L66 107 Z" fill="#fff" opacity=".5"/>`;
  s += crystal('M61 79 A47 47 0 0 1 106 53');
  return s;
}

function promaster() {
  const cx = 100, cy = 100;
  let s = '';
  const rib = (y) => {
    let b = `<rect x="77" y="${y}" width="46" height="62" fill="#0B2630"/>`;
    for (let i = 1; i < 8; i++) b += L(77, y + i * 8, 123, y + i * 8, 'stroke="#1C4B5A" stroke-width="2.2"');
    return b;
  };
  s += rib(0) + rib(138);
  s += `<rect x="73" y="40" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="117" y="40" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="73" y="134" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="117" y="134" width="10" height="26" rx="3" fill="url(#steel)"/>
  <rect x="157" y="91" width="10" height="18" rx="2.5" fill="url(#steel)"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="60" fill="url(#steel)"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="55.5" fill="#0B222B"/>`;
  s += tickRing({ cx, cy, r1: 49.5, r2: 55, n: 60, color: '#CAF7E2', w: 0.7, every: 5, everyR2: 47, everyW: 1.5, opacity: 0.9 });
  s += `<path d="M100 45.8 L95.6 54.6 L104.4 54.6 Z" fill="#FCBF49"/>`;
  s += `<circle cx="${cx}" cy="${cy}" r="45.5" fill="#114B5F"/>`;
  s += tickRing({ cx, cy, r1: 42.5, r2: 45.5, n: 60, color: '#58B09C', w: 0.5, opacity: 0.85 });
  for (let h = 1; h <= 12; h++) {
    if (h === 3) continue;
    const deg = h * 30;
    const wide = h === 12 ? 2.6 : 2.2;
    if (h === 12) {
      s += `<rect x="${-wide * 1.5}" y="-41" width="${wide}" height="8" rx="1.2" transform="translate(100 100) rotate(${deg})" fill="#CAF7E2"/>`;
      s += `<rect x="${wide * 0.5}" y="-41" width="${wide}" height="8" rx="1.2" transform="translate(100 100) rotate(${deg})" fill="#CAF7E2"/>`;
    } else {
      s += `<rect x="${-wide * 0.5}" y="-41" width="${wide}" height="8" rx="1.2" transform="translate(100 100) rotate(${deg})" fill="#CAF7E2"/>`;
    }
  }
  s += `<rect x="121" y="95.6" width="11.5" height="9.2" rx="1.2" fill="#F4FBFA" stroke="#58B09C" stroke-width=".5"/>
  <text x="126.75" y="102.6" text-anchor="middle" font-family="Barlow" font-weight="600" font-size="7" fill="#114B5F">27</text>`;
  s += hand(305, '#CAF7E2', 'M100 102 L97 82 L97 79 L103 79 L103 82 Z', '#08161C', 0.7);
  s += hand(60, '#CAF7E2', 'M100 103 L97.7 79 L97.7 62 L102.3 62 L102.3 79 Z', '#08161C', 0.7);
  s += `<g transform="rotate(158 100 100)"><line x1="100" y1="118" x2="100" y2="58" stroke="#FCBF49" stroke-width="1.3"/><rect x="96.6" y="112" width="6.8" height="4.4" rx="1" fill="#FCBF49"/></g>`;
  s += `<circle cx="100" cy="100" r="3.4" fill="#F1FAF8" stroke="#08161C" stroke-width=".5"/><circle cx="100" cy="100" r="1.2" fill="#114B5F"/>`;
  s += crystal('M61 78 A47 47 0 0 1 106 53');
  return s;
}

function casio() {
  let s = '';
  const band = (y) => {
    let b = `<rect x="70" y="${y}" width="60" height="60" fill="url(#steel)"/>`;
    for (const x of [82, 100, 118]) b += L(x, y, x, y + 60, 'stroke="#0B222B" stroke-opacity=".22" stroke-width="1"');
    for (let i = 1; i < 5; i++) b += L(70, y + i * 12, 130, y + i * 12, 'stroke="#0B222B" stroke-opacity=".2" stroke-width="1"');
    return b;
  };
  s += band(0) + band(140);
  s += `<rect x="42" y="76" width="6" height="10" rx="1.6" fill="#8FB3B8"/>
  <rect x="42" y="106" width="6" height="10" rx="1.6" fill="#8FB3B8"/>
  <rect x="152" y="76" width="6" height="10" rx="1.6" fill="#8FB3B8"/>
  <rect x="152" y="106" width="6" height="10" rx="1.6" fill="#8FB3B8"/>`;
  s += `<rect x="46" y="48" width="108" height="104" rx="20" fill="url(#steel)" stroke="#4E7780" stroke-width=".8"/>`;
  s += `<rect x="54" y="56" width="92" height="88" rx="13" fill="#0B222B"/>`;
  s += `<rect x="61" y="69" width="78" height="40" rx="4" fill="#CAF7E2" stroke="#114B5F" stroke-width=".7"/>`;
  s += `<text x="100" y="80.5" text-anchor="middle" font-family="JetBrains Mono" font-weight="600" font-size="6" fill="#114B5F" letter-spacing=".4">SUN 12-27</text>`;
  s += `<text x="100" y="99.5" text-anchor="middle" font-family="JetBrains Mono" font-weight="700" font-size="17.5" fill="#114B5F" letter-spacing="-.4">10:38</text>`;
  s += `<rect x="86" y="134" width="28" height="2.4" rx="1.2" fill="#FCBF49"/>`;
  s += `<path d="M68 106 L94 71 L106 71 L80 106 Z" fill="#fff" opacity=".28"/>`;
  return s;
}

export const watchSprite = `<svg aria-hidden="true" style="position:absolute;width:0;height:0;overflow:hidden">
  <defs>
    <linearGradient id="steel" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#F2FBFA"/><stop offset=".3" stop-color="#A6C4C7"/><stop offset=".55" stop-color="#DDEFEF"/><stop offset=".8" stop-color="#7C9EA3"/><stop offset="1" stop-color="#B9D3D5"/>
    </linearGradient>
    <linearGradient id="steel2" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#F8FEFD"/><stop offset=".35" stop-color="#C2DADB"/><stop offset=".6" stop-color="#EAF6F5"/><stop offset=".85" stop-color="#93B3B8"/><stop offset="1" stop-color="#CFE3E4"/>
    </linearGradient>
  </defs>
  <symbol id="w-vertex" viewBox="0 0 200 200">${vertex()}</symbol>
  <symbol id="w-seiko" viewBox="0 0 200 200">${seiko()}</symbol>
  <symbol id="w-autavia" viewBox="0 0 200 200">${autavia()}</symbol>
  <symbol id="w-snowflake" viewBox="0 0 200 200">${snowflake()}</symbol>
  <symbol id="w-promaster" viewBox="0 0 200 200">${promaster()}</symbol>
  <symbol id="w-casio" viewBox="0 0 200 200">${casio()}</symbol>
</svg>`;

export const watchData = {
  seiko: { sym: 'w-seiko', name: 'Seiko 5 Sports', type: 'Automatic', ph: '#58B09C', last: '2d ago', wears: 7, share: 41 },
  autavia: { sym: 'w-autavia', name: 'Heuer Autavia', type: 'Automatic', ph: '#114B5F', last: '5d ago', wears: 4, share: 24 },
  vertex: { sym: 'w-vertex', name: 'Vertex WWW', type: 'Manual', ph: '#FCBF49', last: '9d ago', wears: 3, share: 18 },
  snowflake: { sym: 'w-snowflake', name: 'Grand Seiko Snowflake', type: 'Spring Drive', ph: '#7F557D', last: '12d ago', wears: 2, share: 12 },
  casio: { sym: 'w-casio', name: 'Casio A158W', type: 'Quartz', ph: '#58B09C', last: '63d ago', wears: 0, share: 0 },
  promaster: { sym: 'w-promaster', name: 'Citizen Promaster', type: 'Solar', ph: '#CAF7E2', last: '41d ago', wears: 0, share: 0 },
};
