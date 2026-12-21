package plusauri.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Paragraph
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The span helper marks only the flag pairs, so the rest of a label keeps the surrounding font, and
 * a spanned flag ligates to one glyph inside a label.
 *
 * Windows is why the span exists: Segoe UI Emoji has the two regional indicators and no ligature,
 * and it wins any fallback that runs after a face has claimed the code points. This test does not
 * ask the OS emoji font to draw the flag.
 */
class FlagEmojiSpanTest {

    @Test
    fun spanCoversOnlyTheFlagPair() {
        val family = FontFamily(Font(FLAG_EMOJI_FONT_IDENTITY, flagEmojiFontBytes()))
        val text = "🛡 🇺🇸 Checking"
        val ranges = flagEmojiRanges(text)
        assertEquals(listOf(text.indexOf("🇺🇸") to text.indexOf("🇺🇸") + 4), ranges)
        val annotated = text.withFlagEmojiFont(family)
        val flagAt = annotated.text.indexOf("🇺🇸")
        val flagSpans = annotated.spanStyles.filter { it.item.fontFamily == family }
        assertEquals(1, flagSpans.size)
        assertEquals(flagAt, flagSpans.single().start)
        // The run continues through the word joiner that keeps the ligature.
        assertEquals(flagAt + 4 + 1, flagSpans.single().end)
        assertEquals('\u2060', annotated.text[flagSpans.single().end - 1])
        assertEquals(AnnotatedString(text), text.withFlagEmojiFont(null))
        assertTrue(flagEmojiRanges("Checking").isEmpty())
    }

    @Test
    fun spannedFlagLigatesInsideALabel() {
        val resolver = createFontFamilyResolver()
        val family = FontFamily(Font(FLAG_EMOJI_FONT_IDENTITY, flagEmojiFontBytes()))
        // The paragraph-font path is the one Linux already ligates. The span must come out
        // the same width. A real fallback pair is about twice one flags-font advance.
        val reference = flagLineWidth(resolver, family, "🇺🇸")
        val bare = "🇺🇸".withFlagEmojiFont(family)
        val bareParagraph = Paragraph(
            text = bare.text,
            style = TextStyle(fontSize = 32.sp),
            constraints = Constraints(maxWidth = 400),
            density = Density(1f),
            fontFamilyResolver = resolver,
            spanStyles = bare.spanStyles,
        )
        assertEquals(reference, bareParagraph.getLineWidth(0), 1.5f, "bare span is one flag wide")
        assertFlagCluster(bareParagraph, 0, reference, "bare span")

        val label = "X🇺🇸Y"
        val annotated = label.withFlagEmojiFont(family)
        val paragraph = Paragraph(
            text = annotated.text,
            style = TextStyle(fontSize = 32.sp),
            constraints = Constraints(maxWidth = 400),
            density = Density(1f),
            fontFamilyResolver = resolver,
            spanStyles = annotated.spanStyles,
        )
        val start = annotated.text.indexOf("🇺🇸")
        assertFlagCluster(paragraph, start, reference, "inside label")
        val flag = paragraph.getBoundingBox(start)
        assertTrue(paragraph.getBoundingBox(0).right <= flag.left + 0.5f, "X overlaps the flag")
    }

    private fun flagLineWidth(
        resolver: FontFamily.Resolver,
        family: FontFamily,
        flag: String,
    ): Float {
        val paragraph = Paragraph(
            text = flag,
            style = TextStyle(fontFamily = family, fontSize = 32.sp),
            constraints = Constraints(maxWidth = 400),
            density = Density(1f),
            fontFamilyResolver = resolver,
        )
        return paragraph.getLineWidth(0)
    }

    private fun assertFlagCluster(paragraph: Paragraph, start: Int, referenceWidth: Float, message: String) {
        val first = paragraph.getBoundingBox(start)
        val second = paragraph.getBoundingBox(start + 2)
        val union = second.right - first.left
        val sameBox = kotlin.math.abs(first.left - second.left) < 0.5f &&
            kotlin.math.abs(first.right - second.right) < 0.5f
        // A ligature sometimes reports the second code point as a zero-width caret
        // at the glyph's right edge instead of repeating the glyph box.
        val consumed = second.width < 0.5f && kotlin.math.abs(second.left - first.right) < 0.5f
        // Linux Skia reports one flags-font ligature as two abutting boxes. Their widths
        // add up to one glyph advance (about 40px at 32px), not two.
        val oneAdvance = kotlin.math.abs(union - referenceWidth) < 1.5f &&
            second.left + 0.5f >= first.left &&
            kotlin.math.abs(second.left - first.right) < 0.5f
        assertTrue(
            sameBox || consumed || oneAdvance,
            "$message first=$first second=$second union=$union reference=$referenceWidth",
        )
        assertTrue(union > 16f, "$message flag box $first")
    }
}
