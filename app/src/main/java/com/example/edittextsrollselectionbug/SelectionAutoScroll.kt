package com.example.edittextsrollselectionbug

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest

/**
 * Workaround for TextFields placed inside a scrollable parent (e.g. `Column.verticalScroll`):
 * when a selection handle is dragged towards the edge of the viewport, Compose does not scroll the
 * parent (only `SelectionContainer` has auto-scroll, see
 * `ComposeFoundationFlags.isSelectionAutoScrollEnabled`), so the selection can't be extended past
 * the visible text.
 *
 * This keeps the moving end of a non-collapsed selection visible (plus a margin so the handle and
 * the finger have room to keep going) by asking the parents to bring it into view each time the
 * selection changes. Because the handle popup moves with the text field, the next finger move
 * already accounts for the scroll and the selection keeps extending.
 */
@Stable
class SelectionAutoScroll internal constructor(
    private val bringIntoViewRequester: BringIntoViewRequester,
) {
    internal var layoutResult: (() -> TextLayoutResult?)? = null

    val modifier: Modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester)

    val onTextLayout: Density.(getResult: () -> TextLayoutResult?) -> Unit = { layoutResult = it }

    internal suspend fun bringIntoView(rect: Rect) = bringIntoViewRequester.bringIntoView(rect)
}

@Composable
fun rememberSelectionAutoScroll(state: TextFieldState): SelectionAutoScroll {
    val autoScroll = remember { SelectionAutoScroll(BringIntoViewRequester()) }
    val density = LocalDensity.current

    LaunchedEffect(state, autoScroll, density) {
        // Approximate offset of the inner text inside the OutlinedTextField decoration, and the
        // room we want to keep around the moving handle (handle height + some space for the finger).
        val contentPadding = with(density) { 16.dp.toPx() }
        val margin = with(density) { 72.dp.toPx() }

        var previous: TextRange = state.selection
        snapshotFlow { state.selection }.collectLatest { selection ->
            val old = previous
            previous = selection
            if (selection.collapsed || selection == old) return@collectLatest

            // Only follow the end that moved (the one being dragged).
            val movingOffset = when {
                selection.end != old.end -> selection.end
                selection.start != old.start -> selection.start
                else -> return@collectLatest
            }
            val layout = autoScroll.layoutResult?.invoke() ?: return@collectLatest
            val cursor = layout.getCursorRect(movingOffset.coerceIn(0, layout.layoutInput.text.length))
                .translate(contentPadding, contentPadding)
            autoScroll.bringIntoView(
                Rect(cursor.left, cursor.top - margin, cursor.right, cursor.bottom + margin)
            )
        }
    }
    return autoScroll
}
