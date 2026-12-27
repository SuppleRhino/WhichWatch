package com.supplerhino.whichwatch.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The Coolors palette (coolors.co/114b5f-7f557d-58b09c-fcbf49-caf7e2) plus the
 * supporting neutrals used on the concept boards. Contrast pairs are asserted in
 * PaletteContrastTest.
 */
object Brand {
    val DeepPetrol = Color(0xFF114B5F)
    val Plum = Color(0xFF7F557D)
    val SeaGreen = Color(0xFF58B09C)
    val Gold = Color(0xFFFCBF49)
    val PaleMint = Color(0xFFCAF7E2)

    // Supporting tones taken from the Mint Dial board.
    val Ink = Color(0xFF0B222B)
    val DialWhite = Color(0xFFF7FFFB)
    val CardMint = Color(0xFFEAFBF3)
    val BoardMint = Color(0xFFDDF2EA)
    val MutedPetrol = Color(0xFF3D6C78)
    val BodyPetrol = Color(0xFF2F5F6C)
    val DeepPetrolText = Color(0xFF1C4B58)
    val PanelPetrol = Color(0xFF0C3443)
    val SelectedPetrol = Color(0xFF0B2B38)
}

/**
 * Semantic colours for one WhichWatch theme. Screens read these through
 * LocalWWColors rather than hard-coding hex values, so every theme stays
 * complete and testable.
 */
@Immutable
data class WWColors(
    val dark: Boolean,
    val screen: Color,
    /** Cards, tiles and panels sitting on the screen. */
    val panel: Color,
    /** Headings and primary text on the screen. */
    val ink: Color,
    /** Body copy on the screen. */
    val body: Color,
    /** Micro-labels on the screen and on panels. */
    val meta: Color,
    /** Date line above the page heading. */
    val date: Color,
    val gold: Color,
    val plum: Color,
    val ctaBg: Color,
    val ctaText: Color,
    /** Selected tile background and the text/type sitting on it. */
    val selected: Color,
    val selectedInk: Color,
    val selectedSub: Color,
    /** Decorative hairline on the screen. */
    val border: Color,
    /** Panel outline (non-text boundary; at least 3:1 against screen and panel). */
    val panelBorder: Color,
    /** Card, tile and panel outlines (WCAG 2.1 non-text contrast, >=3:1). */
    val cardEdge: Color,
    /** Outline of the selected tile (>=3:1 against the screen). */
    val selectedEdge: Color,
    /** Sell prompt panel: background, heading and body text. */
    val plumPanel: Color,
    val onPlum: Color,
    val onPlumMeta: Color,
    /** Text links on the screen background (AA on every theme). */
    val link: Color,
    /** Unselected chip / button background. Opaque so ink stays testable. */
    val control: Color,
    val badgeBg: Color,
    val badgeInk: Color,
    // Bezel status marker: position AND colour both encode the state.
    val markTop: Color,
    val markLeft: Color,
    val markBottom: Color,
    val markRight: Color,
    /** Mandatory keyline around the triangle; >=3:1 against its surface. */
    val markEdge: Color,
    /** Keyline when the triangle sits on the selected tile. */
    val markEdgeOnSelected: Color,
    /** Keyline when the triangle sits on the plum/petrol sell panel. */
    val markEdgeOnPlumPanel: Color,
    /** Chapter-ring colour for the round watch bezel. */
    val bezelRing: Color,
    val bezelRingOnPlumPanel: Color,
    /** Tile/card surface (same as [panel], named for readability at call sites). */
    val tileBg: Color,
    /** LCD strip on an unselected tile. */
    val lcdBg: Color,
    val lcdInk: Color,
    /** LCD strip on the selected tile. */
    val lcdSelectedBg: Color,
    val lcdSelectedInk: Color,
    /** 14-segment ranking bar. */
    val barOff: Color,
    val barOn: Color,
    /** 7-day wear register strip. */
    val registerBg: Color,
    val registerInk: Color,
    val registerOff: Color,
    val registerOn: Color,
    /** Headline stats panel on Summary. */
    val statsBg: Color,
    val statsInk: Color,
    val statsMeta: Color,
    /** Destructive actions and error text (AA on screen and panel). */
    val danger: Color,
)

/** Mint Dial: pale mint enamel, petrol ink, gold highlight, plum sell prompt. */
val MintDialColors = WWColors(
    dark = false,
    screen = Brand.PaleMint,
    panel = Brand.DialWhite,
    ink = Brand.DeepPetrol,
    body = Brand.BodyPetrol,
    meta = Brand.MutedPetrol,
    date = Brand.MutedPetrol,
    gold = Brand.Gold,
    plum = Brand.Plum,
    ctaBg = Brand.DeepPetrol,
    ctaText = Brand.PaleMint,
    selected = Brand.Gold,
    selectedInk = Brand.DeepPetrol,
    selectedSub = Brand.DeepPetrol,
    border = Brand.DeepPetrol.copy(alpha = 0.18f),
    panelBorder = Brand.DeepPetrol,
    cardEdge = Brand.DeepPetrol,
    selectedEdge = Brand.DeepPetrol,
    plumPanel = Brand.DeepPetrol,
    onPlum = Color(0xFFF4FFFB),
    onPlumMeta = Color(0xFFA9D6CE),
    link = Brand.Plum,
    control = Brand.CardMint,
    badgeBg = Brand.Plum,
    badgeInk = Brand.PaleMint,
    markTop = Brand.SeaGreen,
    markLeft = Brand.Gold,
    markBottom = Brand.Plum,
    markRight = Brand.Ink,
    markEdge = Brand.DeepPetrol,
    markEdgeOnSelected = Brand.DeepPetrol,
    markEdgeOnPlumPanel = Brand.PaleMint,
    bezelRing = Brand.DeepPetrol.copy(alpha = 0.55f),
    bezelRingOnPlumPanel = Brand.PaleMint.copy(alpha = 0.70f),
    tileBg = Brand.DialWhite,
    lcdBg = Brand.BoardMint,
    lcdInk = Brand.DeepPetrol,
    lcdSelectedBg = Brand.DeepPetrol,
    lcdSelectedInk = Brand.Gold,
    barOff = Color(0xFFD7E5E2),
    barOn = Brand.DeepPetrol,
    registerBg = Brand.DialWhite,
    registerInk = Brand.DeepPetrol,
    registerOff = Color(0xFFD7E5E2),
    registerOn = Brand.DeepPetrol,
    statsBg = Brand.Gold,
    statsInk = Brand.DeepPetrol,
    statsMeta = Brand.DeepPetrol,
    danger = Brand.Plum,
)

/** Deep Petrol: dive instrument panel, mint lume, gold action, plum sell prompt. */
val DeepPetrolColors = WWColors(
    dark = true,
    screen = Brand.DeepPetrol,
    panel = Brand.PanelPetrol,
    ink = Color(0xFFF1FFFA),
    body = Color(0xFFBFE8DE),
    meta = Color(0xFF8FC2BA),
    date = Brand.Gold,
    gold = Brand.Gold,
    plum = Brand.Plum,
    ctaBg = Brand.Gold,
    ctaText = Brand.Ink,
    selected = Brand.SelectedPetrol,
    selectedInk = Color(0xFFFFFFFF),
    selectedSub = Brand.Gold,
    border = Brand.PaleMint.copy(alpha = 0.20f),
    // Pale Mint at 55% over the Deep Petrol screen; opaque so tests can measure it.
    panelBorder = Color(0xFF77AAA7),
    cardEdge = Color(0xFF77AAA7),
    selectedEdge = Brand.Gold,
    plumPanel = Brand.Plum,
    onPlum = Color(0xFFFFFFFF),
    onPlumMeta = Color(0xFFF0E2F2),
    link = Brand.Gold,
    control = Brand.PanelPetrol,
    badgeBg = Brand.Gold,
    badgeInk = Brand.DeepPetrol,
    markTop = Brand.SeaGreen,
    markLeft = Brand.Gold,
    markBottom = Brand.Plum,
    markRight = Brand.Ink,
    markEdge = Brand.PaleMint,
    markEdgeOnSelected = Brand.PaleMint,
    markEdgeOnPlumPanel = Brand.PaleMint,
    bezelRing = Brand.PaleMint.copy(alpha = 0.55f),
    bezelRingOnPlumPanel = Brand.PaleMint.copy(alpha = 0.55f),
    tileBg = Brand.PanelPetrol,
    lcdBg = Color(0xFF082630),
    lcdInk = Brand.Gold,
    lcdSelectedBg = Brand.Gold,
    lcdSelectedInk = Brand.DeepPetrol,
    barOff = Brand.PanelPetrol,
    barOn = Brand.Gold,
    registerBg = Brand.PanelPetrol,
    registerInk = Brand.PaleMint,
    registerOff = Color(0xFF27515B),
    registerOn = Brand.Gold,
    statsBg = Brand.PanelPetrol,
    statsInk = Color(0xFFF1FFFA),
    statsMeta = Color(0xFFA9D6CE),
    danger = Color(0xFFE8B4E4),
)

/** Rally Chrono: gold dial, petrol ink and panda panels, mint cards, plum sell prompt. */
val RallyChronoColors = WWColors(
    dark = false,
    screen = Brand.Gold,
    panel = Brand.CardMint,
    ink = Brand.DeepPetrol,
    body = Brand.DeepPetrol,
    meta = Brand.DeepPetrolText,
    date = Brand.DeepPetrol,
    gold = Brand.Gold,
    plum = Brand.Plum,
    ctaBg = Brand.DeepPetrol,
    ctaText = Brand.Gold,
    selected = Brand.DeepPetrol,
    selectedInk = Brand.Gold,
    selectedSub = Brand.PaleMint,
    border = Brand.DeepPetrol.copy(alpha = 0.30f),
    panelBorder = Brand.DeepPetrol,
    cardEdge = Brand.DeepPetrol,
    selectedEdge = Brand.DeepPetrol,
    plumPanel = Brand.Plum,
    onPlum = Color(0xFFF5FFFB),
    onPlumMeta = Color(0xFFF0E2F2),
    link = Brand.DeepPetrol,
    control = Brand.CardMint,
    badgeBg = Brand.Gold,
    badgeInk = Brand.DeepPetrol,
    markTop = Brand.SeaGreen,
    markLeft = Brand.Gold,
    markBottom = Brand.Plum,
    markRight = Brand.Ink,
    markEdge = Brand.DeepPetrol,
    markEdgeOnSelected = Brand.PaleMint,
    markEdgeOnPlumPanel = Brand.Gold,
    bezelRing = Brand.DeepPetrol,
    bezelRingOnPlumPanel = Brand.Gold,
    tileBg = Brand.CardMint,
    lcdBg = Brand.DeepPetrol,
    lcdInk = Brand.PaleMint,
    lcdSelectedBg = Brand.Gold,
    lcdSelectedInk = Brand.DeepPetrol,
    barOff = Color(0xFFBED8D5),
    barOn = Brand.DeepPetrol,
    registerBg = Brand.DeepPetrol,
    registerInk = Brand.PaleMint,
    registerOff = Color(0xFF366D79),
    registerOn = Brand.Gold,
    statsBg = Brand.DeepPetrol,
    statsInk = Brand.Gold,
    statsMeta = Brand.PaleMint,
    danger = Color(0xFF7A2D4A),
)
