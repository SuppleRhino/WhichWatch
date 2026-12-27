package com.supplerhino.whichwatch

import androidx.compose.ui.graphics.Color
import com.supplerhino.whichwatch.ui.theme.Brand
import com.supplerhino.whichwatch.ui.theme.DeepPetrolColors
import com.supplerhino.whichwatch.ui.theme.MintDialColors
import com.supplerhino.whichwatch.ui.theme.RallyChronoColors
import com.supplerhino.whichwatch.ui.theme.WWColors
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * Every UI foreground/background pair used by the three themes must meet WCAG AA
 * for normal text (4.5:1). Decorative-only palette combinations are listed in
 * docs/design-notes.md and are not used for text.
 */
class PaletteContrastTest {

    private fun channel(v: Float): Double {
        val c = v.toDouble()
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(colour: Color): Double =
        0.2126 * channel(colour.red) + 0.7152 * channel(colour.green) + 0.0722 * channel(colour.blue)

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun assertAA(theme: String, name: String, fg: Color, bg: Color) {
        val ratio = contrast(fg, bg)
        assertTrue("$theme: $name is only ${"%.2f".format(ratio)}:1 (needs 4.5:1)", ratio >= 4.5)
    }

    private fun assertNonText(theme: String, name: String, fg: Color, bg: Color) {
        val ratio = contrast(fg, bg)
        assertTrue("$theme: $name is only ${"%.2f".format(ratio)}:1 (needs 3:1)", ratio >= 3.0)
    }

    private fun assertPairs(theme: String, c: WWColors) {
        assertAA(theme, "ink on screen", c.ink, c.screen)
        assertAA(theme, "body on screen", c.body, c.screen)
        assertAA(theme, "meta on screen", c.meta, c.screen)
        assertAA(theme, "date on screen", c.date, c.screen)
        assertAA(theme, "ink on panel", c.ink, c.panel)
        assertAA(theme, "body on panel", c.body, c.panel)
        assertAA(theme, "meta on panel", c.meta, c.panel)
        assertAA(theme, "cta text on cta", c.ctaText, c.ctaBg)
        assertAA(theme, "selected title", c.selectedInk, c.selected)
        assertAA(theme, "selected sub-label", c.selectedSub, c.selected)
        assertAA(theme, "ink on control", c.ink, c.control)
        assertAA(theme, "heading on plum panel", c.onPlum, c.plumPanel)
        assertAA(theme, "meta on plum panel", c.onPlumMeta, c.plumPanel)
        assertAA(theme, "badge text", c.badgeInk, c.badgeBg)
        assertAA(theme, "link on screen", c.link, c.screen)
        assertAA(theme, "ink on tile", c.ink, c.tileBg)
        assertAA(theme, "lcd ink", c.lcdInk, c.lcdBg)
        assertAA(theme, "selected lcd ink", c.lcdSelectedInk, c.lcdSelectedBg)
        assertAA(theme, "register ink", c.registerInk, c.registerBg)
        assertAA(theme, "stats number", c.statsInk, c.statsBg)
        assertAA(theme, "stats label", c.statsMeta, c.statsBg)
        assertAA(theme, "danger on screen", c.danger, c.screen)
        assertAA(theme, "danger on panel", c.danger, c.panel)

        // Non-text UI boundaries (WCAG 2.1 SC 1.4.11): tile/card/panel edges
        // and the selected-tile outline must stay visible against both sides.
        assertNonText(theme, "card edge on screen", c.cardEdge, c.screen)
        assertNonText(theme, "card edge on tile", c.cardEdge, c.tileBg)
        assertNonText(theme, "card edge on panel", c.cardEdge, c.panel)
        assertNonText(theme, "panel border on panel", c.panelBorder, c.panel)
        assertNonText(theme, "selected edge on screen", c.selectedEdge, c.screen)

        // Bezel marker keyline is mandatory and must carry >=3:1 on every
        // surface where the marker appears (never rely on fill colour alone).
        assertNonText(theme, "marker keyline on screen", c.markEdge, c.screen)
        assertNonText(theme, "marker keyline on tile", c.markEdge, c.tileBg)
        assertNonText(theme, "marker keyline on panel", c.markEdge, c.panel)
        assertNonText(theme, "marker keyline on selected tile", c.markEdgeOnSelected, c.selected)
        assertNonText(theme, "marker keyline on sell panel", c.markEdgeOnPlumPanel, c.plumPanel)
    }

    @Test
    fun mintDialMeetsAA() = assertPairs("Mint Dial", MintDialColors)

    @Test
    fun deepPetrolMeetsAA() = assertPairs("Deep Petrol", DeepPetrolColors)

    @Test
    fun rallyChronoMeetsAA() = assertPairs("Rally Chrono", RallyChronoColors)

    @Test
    fun markerColoursShareTheSameMeaningInEveryTheme() {
        val themes = listOf(
            "Mint Dial" to MintDialColors,
            "Deep Petrol" to DeepPetrolColors,
            "Rally Chrono" to RallyChronoColors,
        )
        themes.forEach { (theme, c) ->
            assertTrue("$theme: top marker must be Sea Green", c.markTop == Brand.SeaGreen)
            assertTrue("$theme: left marker must be Gold", c.markLeft == Brand.Gold)
            assertTrue("$theme: bottom marker must be Plum", c.markBottom == Brand.Plum)
            assertTrue("$theme: right marker must be Ink (black)", c.markRight == Brand.Ink)
        }
    }

    @Test
    fun paletteBrandPairsMeetAA() {
        // The combinations the boards rely on beyond the semantic tokens.
        assertAA("Brand", "mint on petrol", Brand.PaleMint, Brand.DeepPetrol)
        assertAA("Brand", "gold on petrol", Brand.Gold, Brand.DeepPetrol)
        assertAA("Brand", "mint on plum", Brand.PaleMint, Brand.Plum)
        assertAA("Brand", "ink on gold", Brand.Ink, Brand.Gold)
        assertAA("Brand", "ink on sea green", Brand.Ink, Brand.SeaGreen)
        assertAA("Brand", "petrol on mint", Brand.DeepPetrol, Brand.PaleMint)
        assertAA("Brand", "petrol on gold", Brand.DeepPetrol, Brand.Gold)
        assertAA("Brand", "plum on mint", Brand.Plum, Brand.PaleMint)
        assertAA("Brand", "plum on white", Brand.Plum, Brand.DialWhite)
        assertAA("Brand", "muted petrol on mint", Brand.MutedPetrol, Brand.PaleMint)
        assertAA("Brand", "petrol text on card mint", Brand.DeepPetrolText, Brand.CardMint)
    }
}
