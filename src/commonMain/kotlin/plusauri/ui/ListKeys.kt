package plusauri.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

/**
 * The keys a list or a row of choices acts on beyond the arrows: Ctrl-[LIST_DOWN] and Ctrl-[LIST_UP]
 * step through it as ↓ and ↑ do, and [TOGGLE_ALL] is the All / Clear toggle on a bulk chip row.
 *
 * The kit owns these so a control walks without a host shortcut table. A host that lists its
 * shortcuts should read the keys from here, or test that its list agrees.
 */
public object ListKeys {
    public const val LIST_DOWN: Char = 'N'
    public const val LIST_UP: Char = 'P'
    public const val TOGGLE_ALL: Char = '!'

    /** The Compose key [LIST_DOWN] is. */
    public val ListDownKey: Key = Key.N

    /** The Compose key [LIST_UP] is. */
    public val ListUpKey: Key = Key.P
}

/**
 * A key-down with no modifier held — the guard a focused control's own keys share, so "no Ctrl,
 * Alt, Cmd or Shift" is written once rather than at every handler.
 */
public fun KeyEvent.isPlainKeyDown(): Boolean =
    type == KeyEventType.KeyDown && !isCtrlPressed && !isAltPressed && !isMetaPressed && !isShiftPressed

/** Enter, from either the main block or the keypad. */
public val KeyEvent.isEnterKey: Boolean get() = key == Key.Enter || key == Key.NumPadEnter

/**
 * This key as a list of choices reads it: plain Ctrl-N ([ListKeys.LIST_DOWN]) is Down and plain
 * Ctrl-P ([ListKeys.LIST_UP]) is Up, as in Emacs, macOS text and most pickers; every other key is
 * itself. A menu or select list matches on this rather than [key], so the two chords move through
 * every list the same way.
 *
 * A focused list consumes them, so they never reach the window. A host should therefore not bind
 * Ctrl-N or Ctrl-P to a window-level shortcut, so that each can be ↓ / ↑ wherever the arrows walk.
 */
public val KeyEvent.listKey: Key get() = when {
    !isCtrlPressed || isAltPressed || isMetaPressed || isShiftPressed -> key
    key == ListKeys.ListDownKey -> Key.DirectionDown
    key == ListKeys.ListUpKey -> Key.DirectionUp
    else -> key
}

/**
 * A step along a list on a key-down: [Key.DirectionDown] for plain ↓ or plain Ctrl-N, and
 * [Key.DirectionUp] for plain ↑ or plain Ctrl-P ([listKey]). Null for anything else, including
 * Shift-↓, so a range or a caret move is never read as a step. For a surface whose ↑ / ↓ walk
 * items rather than move a caret, where the arrows are a reach on a laptop.
 */
public val KeyEvent.listStep: Key? get() {
    if (type != KeyEventType.KeyDown) return null
    val chord = isCtrlPressed && (key == ListKeys.ListDownKey || key == ListKeys.ListUpKey)
    if (!chord && !isPlainKeyDown()) return null
    return listKey.takeIf { it == Key.DirectionDown || it == Key.DirectionUp }
}

/**
 * The key a walk reads: [listStep] when this is one, else [key]. Every handler whose ↑ / ↓ move
 * between controls matches on this, so Ctrl-N / Ctrl-P walk wherever the arrows do, because the
 * arrows are a reach on a laptop keyboard.
 */
public val KeyEvent.walkKey: Key get() = listStep ?: key

/** Ctrl, Alt or Cmd is held — but not as Ctrl-N / Ctrl-P, which a walk reads as ↓ / ↑ ([walkKey]). */
public val KeyEvent.hasChord: Boolean get() = listStep == null && (isCtrlPressed || isAltPressed || isMetaPressed)
