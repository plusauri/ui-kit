package plusauri.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import plusauri.ui.CompactButton
import plusauri.ui.CopyableTooltipBody
import plusauri.ui.FocusBeacon
import plusauri.ui.HoverDetailPopup
import plusauri.ui.HoverTipDepth
import plusauri.ui.InfoChip
import plusauri.ui.InfoChipCardOptions
import plusauri.ui.OpenLists
import plusauri.ui.TipDepth
import plusauri.ui.TwoOptionToggle
import plusauri.ui.keyboardFocusRing

internal const val HostHooksBlurb =
    "A few kit behaviors need one line from the host, because they hang off keys the kit does not " +
        "listen for or settings it does not own. This gallery wires them the way a host would: see " +
        "GalleryApp and the desktop Main."

/**
 * The process-wide hooks a host wires: [LatchedTipEscape][plusauri.ui.LatchedTipEscape],
 * [FocusBeacon], [OpenLists] and [HoverTipDepth]. The key wiring itself lives in [GalleryApp] and
 * the desktop `main`, where a host's would.
 */
@Composable
fun HostHooksPage() = PageColumn {
    ExampleCard("HoverTipDepth: one setting for every hover card") {
        TwoOptionToggle(
            first = "Raised",
            second = "Flat",
            secondSelected = HoverTipDepth == TipDepth.Flat,
            onSelect = { flat -> HoverTipDepth = if (flat) TipDepth.Flat else TipDepth.Raised },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            HoverDetailPopup(detail = { CopyableTooltipBody("Depth", "This card draws at the depth chosen above, as every open card does.") }) {
                InfoChip(AnnotatedString("Hover for a card"))
            }
        }
        Hint("A host binds its settings toggle to HoverTipDepth directly. It is snapshot state, so every open card repaints.")
    }

    ExampleCard("LatchedTipEscape: Esc drops a latched card") {
        HoverDetailPopup(
            detail = { CopyableTooltipBody("Latched", "Move onto this card until it tints, then press Esc.") },
            options = InfoChipCardOptions,
        ) {
            InfoChip(AnnotatedString("Hover, then go to the card"))
        }
        Hint(
            "The host's window key handler calls LatchedTipEscape.escape() on Esc and consumes the key " +
                "only when it returns true, so Esc keeps its other meanings when no card is up.",
        )
    }

    ExampleCard("FocusBeacon: ? shows where focus is") {
        var text by remember { mutableStateOf("") }
        OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("A text field types its ?") })
        CompactButton(onClick = {}, modifier = Modifier.keyboardFocusRing()) { Text("Tab here, then press ?") }
        Readout("pings = ${FocusBeacon.pings}   unanswered = ${FocusBeacon.unanswered}")
        Hint(
            "A ? that bubbles up from a focused control reaches GalleryApp's key handler, which calls " +
                "FocusBeacon.ping(), and the focused control's ring pulses. A ? that reaches the window " +
                "with nothing focused calls nothingFocused(); a host shows how to get focus back.",
        )
    }

    ExampleCard("OpenLists: Ctrl-Enter belongs to an open list") {
        Readout("open lists = ${OpenLists.count}")
        Hint(
            "CompactDropdownMenu registers itself while open. A host whose window binds Ctrl-Enter leaves " +
                "the key alone while OpenLists.count is above zero. The count is plain, not state, so " +
                "this line shows it as of the page's last recomposition.",
        )
    }
}
