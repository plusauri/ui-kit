package plusauri.ui

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector

// The words and the one glyph the kit's controls cannot know. The host app owns i18n and its brand,
// so it provides these once, beside its own strings, and every control under it reads them. Popups
// inherit composition locals, so a hover card opened anywhere below sees the same values.
//
// The defaults are deliberately blank rather than English: a host that forgets to provide them shows
// unnamed controls, which a test notices, instead of English in a French window, which nobody does.

/** What [FadingScrollColumn]'s page-up and page-down cues call themselves, on hover and to a screen reader. */
public class ScrollCueWords(public val down: String, public val up: String)

/** The words for [ScrollCueWords]; see the note at the top of this file. */
public val LocalScrollCueWords: ProvidableCompositionLocal<ScrollCueWords> = staticCompositionLocalOf { ScrollCueWords(down = "", up = "") }

/**
 * What [CopyIconButton] says: [copy] names the button, [copied] names the check it briefly shows after
 * a copy, and [hint] is its hover tip.
 */
public class CopyWords(public val copy: String, public val copied: String, public val hint: String)

/** The words for [CopyWords]; see the note at the top of this file. */
public val LocalCopyWords: ProvidableCompositionLocal<CopyWords> = staticCompositionLocalOf { CopyWords(copy = "", copied = "", hint = "") }

/** The glyph [CopyIconButton] draws at rest. A host may provide its own branded copy glyph. */
public val LocalCopyGlyph: ProvidableCompositionLocal<ImageVector> = staticCompositionLocalOf<ImageVector> { Icons.Default.ContentCopy }

/** What an empty [YearInput] says before anything is typed. */
public class YearInputWords(public val placeholder: String)

/** The words for [YearInputWords]; see the note at the top of this file. */
public val LocalYearInputWords: ProvidableCompositionLocal<YearInputWords> = staticCompositionLocalOf { YearInputWords(placeholder = "") }
