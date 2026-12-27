# WhichWatch — local design notes (not published)

Working notes and concept files live in `docs/` and `docs/concepts/`. The public README will describe purpose, features and usage only.

Companion docs:

- `docs/functional-plan.md` — locked v1 behaviour and scope.
- `docs/build-plan.md` — the execution plan for turning these decisions into the app.
- `docs/project-status.md` — where the project is right now and what is next.

## Direction (locked)

- **Base concept:** Mint Dial, chosen from three palette concepts. The other two boards are kept as selectable in-app themes rather than discarded.
- **Themes:**
  - **Mint Dial** (default, light): pale mint `#CAF7E2` screen, white-mint cards `#F7FFFB`, Deep Petrol ink, Gold on the selected tile and month totals, Plum for the sell prompt and small alerts. Board background `#DDF2EA`.
  - **Deep Petrol** (dark): `#114B5F` screen, Pale Mint text, Gold CTA and active period, Sea Green live marks, Plum sell card.
  - **Rally Chrono** (bold): Gold `#FCBF49` screen, Deep Petrol ink and panda stats panel, mint cards `#EAFBF3`, Plum sell panel.
  - **Follow system:** Mint Dial when the system is light, Deep Petrol when dark.
- **Palette (Coolors `114b5f-7f557d-58b09c-fcbf49-caf7e2`):**

  | Name | Hex | Job |
  |---|---|---|
  | Deep Petrol | `#114B5F` | Dark screen, ink, primary buttons, panda panel |
  | Plum | `#7F557D` | Sell prompt, alerts, badges, board C background |
  | Sea Green | `#58B09C` | Live marks, secondary fills, illustration backdrop |
  | Gold | `#FCBF49` | Primary action, selected tile, month totals |
  | Pale Mint | `#CAF7E2` | Light screen, dark-theme text |

- **Contrast rules:** every text pair is WCAG AA (4.5:1) or better. Known exceptions, none used for small text: Gold on Plum 3.63:1 (large display text and graphics only), Gold on Pale Mint ~1.6:1 (decorative fills only), Sea Green on Deep Petrol 3.69:1 (graphics and live marks only). `#0B222B`-style ink is used on Gold and Sea Green when needed. Non-text boundaries (card, tile, search, chip, period, register and panel outlines) meet 3:1 against both the screen and the surface they enclose (see the UX floors below).
- **One mark in every theme:** the Mint Dial porcelain dial — ink chapter ring, Gold 12 o'clock bar, Deep Petrol hands, Plum small-seconds hand — is both the launcher icon and the in-app brand mark on all three themes. The wordmark is always Michroma `WhichWatch.` with a Plum dot (Gold dot on Deep Petrol so it reads on the dark screen). Themes change the surfaces around the mark, not the mark itself.
- **Voice:** plain and honest. Headings ask the question directly ("What are you wearing today?"), labels name the thing ("Collecting dust", "Should these be sold?"), empty and destructive states say what will happen. Sample data in mockups is always labelled as sample data.

## Readability, touch and non-text contrast floors (UX review)

Applied to both the concept boards and the Phase 0 Compose scaffold after the UX review (76/100). Kept as build rules for every later screen.

- **Type floors:** body copy, ledes and list rows are ≥14px on boards and 14–15sp in the app (body 15sp/22, bodySmall 14sp/20, title 16sp/19). Every label, meta line, LCD strip, register caption and chip is ≥10px on boards and 10–11sp in the app; legend/key captions are ≥9.5px on boards. Never below 10sp in the app. `TypeScaleTest` enforces the app floor from `WWTypeScale`.
- **Layout:** tiles, rows and phone frames use minimum heights, never fixed heights. Board phone screens grow with content (with a minimum height) and scroll their `.content` if needed; all app content sits in a `verticalScroll`, so Summary never clips. Ranking rows stack movement type under the watch name and names wrap instead of truncating. Collection filter chips wrap so all eight types are visible; period tabs stay in one row.
- **Touch targets:** ≥44px on boards (icon buttons 44px with a 26px glyph, Add watch / Log CTA 44–52px, chips, period tabs, search field and skip link ≥44px) and ≥48dp in the app (settings icon, theme options, CTAs; chips and list rows 44–48dp). Theme option labels stay ≥13sp.
- **Non-text contrast (≥3:1):** outlines are solid Deep Petrol on Mint Dial and Rally Chrono; Deep Petrol theme uses Pale Mint at 55% over the screen, stored as opaque `#77AAA7` (3.69:1 against screen, 5.10:1 against panel). Card borders are 1px on Mint/Petrol and 2px on Rally (keeping its bold look). The selected tile always keeps a ≥3:1 outline (Deep Petrol on Mint/Rally, Gold on Petrol). `PaletteContrastTest` asserts edges and keylines at 3:1.
- **Marker keyline is mandatory:** every triangle has a 3.2-unit outline drawn under the fill (`paint-order: stroke fill`, fallback Deep Petrol). Mint/Rally use Deep Petrol on light surfaces; Deep Petrol uses solid Pale Mint `#CAF7E2`; the sell panel uses Pale Mint on Mint/Petrol and Gold on Rally. Fill colour alone never carries the state — position, colour, keyline and a text label do. Board SVG bezels clip to their circle, so markers never poke outside the rim.
- **Accessible status:** each board bezel is `role="img"` with `aria-label="Status: <label>"`. The shared Compose `WatchBezel`/`WatchStatus` parts expose contentDescription (position + state, e.g. "Top bezel marker: worn recently") and watch detail repeats the state as text. A compact 2×2 key sits in each board's brand panel and in the app's Today empty state and Settings; its miniature bezels are decorative to screen readers so each state is announced once, via the visible label.
- **Headings and metadata:** each board has one `h1` (board title); phone headings are `h2.h1` and Summary section headings are `h3`; boards include viewport and description meta. The Summary wear register scope reads **"This week · N worn"** (weeks start Monday), not "Last 7 days".

## Typography (locked: Module 7)

Brief: Japanese watch brands of the 80s, especially Casio digital and Seiko. Research notes and the three stacks compared are in `docs/concepts/type-lab.png` (source `docs/concepts/src/type-lab.mjs`).

- **Chosen stack: 01 — Module 7**, shared across all three themes so the app keeps one voice; the themes differ by colour, layout and surfaces, not by typeface.
- **Roles:**
  - **Michroma 400** — wordmark only (`WhichWatch.` with the accent dot, the same on every theme) and, if needed, short caps labels. One weight only.
  - **M PLUS 1** (700/800 headings, 400/500 body, 600/700 buttons and watch names) — everything you read or tap; body never below 14px/sp.
  - **Departure Mono 400** — tracked micro-labels: dates, watch meta, chips, counters, captions. Never below 10px on boards or 10sp in the app (usually 10–11sp); not for sentences.
  - **DSEG7 Classic 700** — totals and registers only: period stat numbers, ranking counts, dust/sell day counts. Never body text or labels.
- **Sources and licences:** all SIL OFL 1.1, stored in `docs/concepts/fonts/` (licence texts included). Michroma, M PLUS 1 and Departure Mono come from Google Fonts / Helena Zhang; DSEG7 Classic from keshikan/DSEG.
- **Why it won:** Michroma's square extended caps nod to the Casio wordmark (Eurostile lineage), M PLUS 1 is a Japanese-led gothic that keeps the UI calm and legible, Departure Mono echoes printed case legends, and DSEG7 turns wear totals into the app's signature.
- **Trade-offs accepted:** four families; Michroma has a single weight, so hierarchy leans on M PLUS 1 800; DSEG7 is unreadable in sentences; M PLUS 1 should be Latin-subset for the APK.
- **Rejected:** M PLUS 1 Code (cleaner small text but less Casio), Fraunces/Karla (warm, but nothing Japanese-watch about it), DotGothic16 (16px dot matrix — novelty at UI sizes).
- **References:** Casio F-91W / A158W (seven-segment LCD, tracked case-print caps, Eurostile-lineage wordmark), Seiko 1980 DZB028 Quartz Digital (328-dot matrix display) and 1980s Seiko catalogue typography, 1980s Japanese graphic design, the M+ type project.

## Watch-native screen language (locked)

Traditional shapes with one deliberate twist each, so screens feel like watch objects without costume:

- **Case silhouette:** standard squares softened with a **small corner radius** — `12px` on board tiles and cards (concentric inner radius), `12dp` in the app's Material shapes. Used on Today tiles and Collection cards; the same radius carries through the app's cards and controls. The earlier asymmetric cut-corner silhouette (top-right corner sliced, bottom-left curved) was dropped on 27 Dec 2026 as too awkward at tile size.
- **Round watch bezel and status marker:** every watch photo is a round crop inside a clean circular chapter ring — double rim, twelve hour ticks and one triangle marker, borrowed from a Tudor Black Bay-style bezel. The marker's **position and colour** both encode the watch's status, wherever that watch appears: **top (12 o'clock, upside-down triangle) = worn recently in Sea Green `#58B09C`; left (9 o'clock) = collecting dust in Gold `#FCBF49`; bottom (6 o'clock) = sell prompt in Plum `#7F557D`; right (3 o'clock) = never worn in black (Ink `#0B222B`).** The apex always points at the dial. Precedence when a watch qualifies for more than one state: never worn > sell > dust > worn recently. The triangle sits inside the bezel rim and never overlaps the case edge: on the full tile/card bezel it lives in the chapter-ring band (inner ring r 34.5, photo inset 14%); on compact bezels it sits inside the thicker rim. Position colours are the same in every theme; a thin keyline (`--mark-edge`: theme ink on light surfaces, Pale Mint on Deep Petrol, Gold on the Rally sell panel) keeps every marker — especially black and Plum — legible on any background. The bezel ring still uses the theme's `--bezel-color`. The Mint Dial emblem keeps its Gold 12 o'clock bar; the triangle belongs to the bezel only. A watch's status drives its marker everywhere, so the same watch never shows two different states.
- **Marker legend:** each concept board's brand panel carries a compact 2×2 key: `TOP · WORN RECENTLY`, `LEFT · COLLECTING DUST`, `BOTTOM · SELL PROMPT`, `RIGHT · NEVER WORN`, each with its miniature bezel showing the position and colour. The same key, built from the shared `MarkerKey`/`WatchBezel` components, appears in the app on the Today empty state so the marker vocabulary is explained in the product, not only on the boards.
- **Tile as a watch module:** Today tile = rounded-square case, round bezel photo, watch name, then a tinted LCD strip in Departure Mono showing movement type and last worn (`AUTOMATIC · 2D AGO`). The selected tile turns Gold on Mint Dial (petrol fill / Gold edge on Deep Petrol, petrol fill on Rally Chrono), the bezel ring picks up the accent, the status triangle keeps its semantic colour with a brighter keyline on the dark fill, and a round check badge sits like a pusher on the bezel. Unselected: quiet outline, same layout.
- **Catalog first:** Collection is explicitly the watch catalog — page subtitle `14 WATCHES IN YOUR CATALOG`, a prominent `+ Add watch` button in the header on every theme (primary-button colours), search placeholder `Search your catalog`, and the first-run empty state reads "Start your watch catalog" with `Add your first watch`. Cards show the watch face on its round bezel plus name, type and last worn.
- **1980s LCD charts:** ranking bars are 14-segment skewed LCD bar graphs (ghost segments always visible, lit segments in the accent); Summary adds a 7-day **Wear register** strip (skewed LCD blocks with `M T W T F S S` under them) and totals stay in DSEG7. No smooth gradients or chart junk.
- **Rejected:** the earlier Seiko Rotocall-inspired octagonal bezel with pushers and 24-tick selector ring — too literal and busy; the asymmetric cut-corner tile silhouette — awkward at tile size, reverted to rounded squares with a small 12px/12dp radius. The circular chapter ring, the single Black Bay-style triangle marker and the rounded-square cases carry the watch feel more quietly.

## Mock data used on boards and in the type lab

Sample-only, not shipped: 14 watches, six illustrated placeholder watches (Seiko 5 Sports, Heuer Autavia, Vertex WWW, Grand Seiko Snowflake, Citizen Promaster, Casio A158W); the rest, such as Junghans Max Bill, use a monogram disc inside the same bezel. Today selects Seiko 5 Sports. Summary Month Dec 2026: 16 wears, 15 days logged, 4 of 14 worn; ranking Seiko 5 Sports 7, Heuer Autavia 4, Vertex WWW 3, Grand Seiko Snowflake 2 (sums to the headline 16); Collecting dust: Citizen Promaster 41 days, Casio A158W 63 days (last worn is also set to 63 days so its bezel marker points left); Should these be sold?: Junghans Max Bill 214 days. Bezel markers follow one status per watch across every screen: Seiko/Autavia/Vertex/Snowflake top (Sea Green), Promaster/Casio left (Gold), Junghans bottom (Plum). The Collection grid also shows one never-worn catalog entry, Tissot PRX (a "T" monogram card, `QUARTZ · NEVER WORN`), with the black triangle on the right — so all four marker states appear on every board, and the brand-panel key explains them.

## Samples

- `docs/concepts/board-a-petrol.png` — Deep Petrol concept board (theme A).
- `docs/concepts/board-b-mint.png` — Mint Dial concept board (theme B, base).
- `docs/concepts/board-c-rally.png` — Rally Chrono concept board (theme C).
- `docs/concepts/type-lab.png` — type comparison, Mint Dial base.

The three boards have been re-set in Module 7, so they show the real type system with each theme's colours and layout. HTML sources are generated from `docs/concepts/src/` (`build.mjs` → three boards, `type-lab.mjs` → type lab). Fonts are local copies; licence texts sit in `docs/concepts/fonts/`.
