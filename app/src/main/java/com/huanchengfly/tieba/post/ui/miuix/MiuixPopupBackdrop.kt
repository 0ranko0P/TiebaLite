package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

/**
 * Composites the page capture and the top-bar capture into one [Backdrop] for the glass dropdowns.
 *
 * The official composition pattern (see `GlassIconDropdownMenu`'s layered backdrop in miuix-glass):
 * draw the recording layers sequentially inside [Backdrop.drawBackdrop] — each miuix
 * [LayerBackdrop] aligns itself to the consumer's coordinates, so the bar pixels land exactly
 * where the bar sits and the "transparent strip under the toolbar" blind spot of a content-only
 * capture disappears.
 */
private class CombinedPageBackdrop(
    private val page: Backdrop,
    private val bar: Backdrop,
) : Backdrop {
    override val isCoordinatesDependent = true
    override val offsetResidualX: Float get() = page.offsetResidualX
    override val offsetResidualY: Float get() = page.offsetResidualY

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Float,
    ) {
        with(page) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
        with(bar) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
    }
}

/**
 * The backdrop the glass dropdowns sample: the page capture, plus the top-bar capture when the
 * page has a bar (see [CombinedPageBackdrop] for why the bar layer is needed at all). Both inputs
 * are null when the device cannot render shader-backed blur; the glass components then fall back
 * to their opaque fill.
 */
@Composable
fun rememberMiuixPopupBackdrop(
    page: LayerBackdrop?,
    bar: LayerBackdrop?,
): Backdrop? = when {
    page != null && bar != null -> CombinedPageBackdrop(page, bar)
    page != null -> page
    else -> null
}

/** A plain miuix capture layer for the top-bar slot, gated like [rememberMiuixBarBackdrop]. */
@Composable
fun rememberMiuixBarOnlyBackdrop(): LayerBackdrop? = rememberLayerBackdrop()
