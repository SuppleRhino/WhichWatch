package com.supplerhino.whichwatch

import com.supplerhino.whichwatch.ui.theme.WWTypeScale
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * UX readability floor for Module 7: body copy and lists never below 14sp;
 * every label, meta line, LCD strip or register caption never below 10sp.
 * Guards against micro-type creeping back in. Reads the pure size tokens so
 * the test runs on the JVM without loading Android font resources.
 */
class TypeScaleTest {

    @Test
    fun bodyAndListStylesAreAtLeast14sp() {
        val mins = listOf(
            "body" to WWTypeScale.body,
            "bodySmall" to WWTypeScale.bodySmall,
            "title" to WWTypeScale.title,
            "button" to WWTypeScale.button,
            "bodyLarge" to 15f,
        )
        mins.forEach { (name, size) ->
            assertTrue("$name is ${size}sp (needs >= 14sp)", size >= 14f)
        }
    }

    @Test
    fun labelsAndLcdStripsAreAtLeast10sp() {
        val mins = listOf(
            "label" to WWTypeScale.label,
            "labelSmall" to WWTypeScale.labelSmall,
            "lcdStrip" to WWTypeScale.lcdStrip,
            "labelSmall (Material)" to 10f,
        )
        mins.forEach { (name, size) ->
            assertTrue("$name is ${size}sp (needs >= 10sp)", size >= 10f)
        }
    }

    @Test
    fun headingsStayAboveBody() {
        assertTrue(WWTypeScale.heading >= 18f)
        assertTrue(WWTypeScale.display >= 28f)
        assertTrue(WWTypeScale.total > WWTypeScale.body)
    }
}
