package com.supplerhino.whichwatch.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.supplerhino.whichwatch.R

/**
 * Module 7: Michroma (wordmark), M PLUS 1 (headings, body, buttons),
 * Departure Mono (tracked micro-labels) and DSEG7 Classic (totals only).
 *
 * Size tokens live free of Android font resources so unit tests can enforce the
 * readability floor on the JVM: body copy and lists never below 14sp; every
 * label, meta line, LCD strip or register caption never below 10sp.
 */
object WWTypeScale {
    const val wordmark = 19f
    const val wordmarkLine = 22f
    const val display = 32f
    const val displayLine = 35f
    const val heading = 19f
    const val headingLine = 23f
    const val title = 16f
    const val titleLine = 19f
    const val body = 15f
    const val bodyLine = 22f
    const val bodySmall = 14f
    const val bodySmallLine = 20f
    const val button = 15.5f
    const val buttonLine = 21f
    const val label = 11f
    const val labelLine = 15f
    const val labelSmall = 10f
    const val labelSmallLine = 14f
    const val lcdStrip = 11f
    const val lcdStripLine = 14f
    const val total = 26f
    const val totalLine = 28f
    const val totalSmall = 20f
    const val totalSmallLine = 22f
}

val Michroma = FontFamily(Font(R.font.michroma_regular, FontWeight.Normal))

val MPlus = FontFamily(
    Font(R.font.mplus1_regular, FontWeight.Normal),
    Font(R.font.mplus1_medium, FontWeight.Medium),
    Font(R.font.mplus1_semibold, FontWeight.SemiBold),
    Font(R.font.mplus1_bold, FontWeight.Bold),
    Font(R.font.mplus1_extrabold, FontWeight.ExtraBold),
)

val DepartureMono = FontFamily(Font(R.font.departure_mono_regular, FontWeight.Normal))

/** Seven-segment LCD digits. Totals and registers only; never sentences or labels. */
val Dseg7 = FontFamily(Font(R.font.dseg7_classic_bold, FontWeight.Bold))

object WWType {
    val wordmark = TextStyle(
        fontFamily = Michroma,
        fontWeight = FontWeight.Normal,
        fontSize = WWTypeScale.wordmark.sp,
        lineHeight = WWTypeScale.wordmarkLine.sp,
        letterSpacing = 0.sp,
    )

    val display = TextStyle(
        fontFamily = MPlus,
        fontWeight = FontWeight.ExtraBold,
        fontSize = WWTypeScale.display.sp,
        lineHeight = WWTypeScale.displayLine.sp,
        letterSpacing = (-0.7).sp,
    )

    val heading = TextStyle(
        fontFamily = MPlus,
        fontWeight = FontWeight.ExtraBold,
        fontSize = WWTypeScale.heading.sp,
        lineHeight = WWTypeScale.headingLine.sp,
        letterSpacing = (-0.3).sp,
    )

    val title = TextStyle(
        fontFamily = MPlus,
        fontWeight = FontWeight.Bold,
        fontSize = WWTypeScale.title.sp,
        lineHeight = WWTypeScale.titleLine.sp,
        letterSpacing = (-0.15).sp,
    )

    val body = TextStyle(
        fontFamily = MPlus,
        fontWeight = FontWeight.Normal,
        fontSize = WWTypeScale.body.sp,
        lineHeight = WWTypeScale.bodyLine.sp,
    )

    val bodySmall = TextStyle(
        fontFamily = MPlus,
        fontWeight = FontWeight.Normal,
        fontSize = WWTypeScale.bodySmall.sp,
        lineHeight = WWTypeScale.bodySmallLine.sp,
    )

    val button = TextStyle(
        fontFamily = MPlus,
        fontWeight = FontWeight.Bold,
        fontSize = WWTypeScale.button.sp,
        lineHeight = WWTypeScale.buttonLine.sp,
        letterSpacing = 0.1.sp,
    )

    val label = TextStyle(
        fontFamily = DepartureMono,
        fontWeight = FontWeight.Normal,
        fontSize = WWTypeScale.label.sp,
        lineHeight = WWTypeScale.labelLine.sp,
        letterSpacing = 0.5.sp,
    )

    val labelSmall = TextStyle(
        fontFamily = DepartureMono,
        fontWeight = FontWeight.Normal,
        fontSize = WWTypeScale.labelSmall.sp,
        lineHeight = WWTypeScale.labelSmallLine.sp,
        letterSpacing = 0.3.sp,
    )

    val lcdStrip = TextStyle(
        fontFamily = DepartureMono,
        fontWeight = FontWeight.Normal,
        fontSize = WWTypeScale.lcdStrip.sp,
        lineHeight = WWTypeScale.lcdStripLine.sp,
        letterSpacing = 0.2.sp,
    )

    val total = TextStyle(
        fontFamily = Dseg7,
        fontWeight = FontWeight.Bold,
        fontSize = WWTypeScale.total.sp,
        lineHeight = WWTypeScale.totalLine.sp,
    )

    val totalSmall = TextStyle(
        fontFamily = Dseg7,
        fontWeight = FontWeight.Bold,
        fontSize = WWTypeScale.totalSmall.sp,
        lineHeight = WWTypeScale.totalSmallLine.sp,
    )
}

/** Material Typography wired to M PLUS 1 so unstyled Material components match. */
val WhichWatchTypography = Typography(
    displayLarge = WWType.display.copy(fontSize = 44.sp, lineHeight = 46.sp),
    displayMedium = WWType.display,
    displaySmall = WWType.display.copy(fontSize = 28.sp, lineHeight = 31.sp),
    headlineLarge = WWType.display,
    headlineMedium = WWType.display.copy(fontSize = 28.sp, lineHeight = 31.sp),
    headlineSmall = WWType.heading,
    titleLarge = WWType.heading,
    titleMedium = WWType.button,
    titleSmall = WWType.title,
    bodyLarge = WWType.body.copy(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = WWType.body,
    bodySmall = WWType.bodySmall,
    labelLarge = WWType.button,
    labelMedium = WWType.bodySmall.copy(fontWeight = FontWeight.Medium),
    labelSmall = WWType.label,
)
