package plusauri.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * **The** small icon button: an [IconButton] that always says what it does on hover.
 *
 * A button that shows only an icon has a name for a screen reader but, without a tip, nothing for
 * a sighted reader, and a row of unexplained icons is one of the first things new users ask about.
 * Because [tip] is required, an icon button built here cannot reach the screen without one. An app
 * that wants every icon button to carry a tip can route them all through this function and add a
 * test of its own that fails on a bare `IconButton(` elsewhere in its sources.
 *
 * Pass the same string the icon carries as its `contentDescription` unless the hover has more to
 * say: one name, read aloud and shown on hover.
 *
 * @param tip      Hover text. Blank shows nothing (see [HoverTooltip]), but say something.
 * @param modifier On the outer hover anchor — the caller's layout child, so `align`/`padding` work.
 * @param buttonModifier On the button itself, after its size — clip, background, a test tag.
 * @param size     Button square. Non-null drops Material's 48 dp minimum touch target, which would
 *                 otherwise set the height of the toolbar or header it sits in; null keeps Material's
 *                 default button.
 */
@Composable
public fun TipIconButton(
    tip: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonModifier: Modifier = Modifier,
    size: Dp? = ToolbarIconButtonSize,
    enabled: Boolean = true,
    placeBelow: Boolean = false,
    content: @Composable () -> Unit,
) {
    HoverTooltip(text = tip, modifier = modifier, placeBelow = placeBelow) {
        if (size == null) {
            IconButton(onClick = onClick, enabled = enabled, modifier = buttonModifier, content = content)
        } else {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                IconButton(
                    onClick = onClick,
                    enabled = enabled,
                    modifier = Modifier.size(size).then(buttonModifier),
                    content = content,
                )
            }
        }
    }
}
