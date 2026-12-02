package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.packInts
import androidx.compose.ui.util.unpackInt1
import androidx.compose.ui.util.unpackInt2
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent

@Composable
fun MyLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    onGlobalEvent<GlobalEvent.ScrollToTop> {
        state.animateScrollToItem(0)
    }

    LazyColumn(
        // miuix 规范：超出边界弹簧位移与回弹（官方 pageScrollModifiers 同款）
        modifier = modifier.overScrollVertical(),
        state = state,
        contentPadding = contentPadding,
        reverseLayout = reverseLayout,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        flingBehavior = flingBehavior,
        userScrollEnabled = userScrollEnabled,
        content = content
    )
}

@Composable
fun MyLazyVerticalGrid(
    columns: GridCells,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    onOverscrollOffsetChanged: ((Float) -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
) {
    onGlobalEvent<GlobalEvent.ScrollToTop> {
        state.animateScrollToItem(0)
    }

    LazyVerticalGrid(
        columns = columns,
        // Official order: overscroll outside nestedScroll so the top bar receives both the
        // damped displacement and the ordinary scroll events during drag and spring rebound.
        modifier = Modifier
            .overScrollVertical(onOffsetChanged = onOverscrollOffsetChanged)
            .then(modifier),
        state = state,
        contentPadding = contentPadding,
        reverseLayout = reverseLayout,
        verticalArrangement = verticalArrangement,
        horizontalArrangement = horizontalArrangement,
        flingBehavior = flingBehavior,
        userScrollEnabled = userScrollEnabled,
        content = content
    )
}

suspend fun LazyListState?.scrollToTop(scrollBehavior: ScrollBehavior?) {
    scrollBehavior?.state?.contentOffset = 0f
    scrollBehavior?.state?.heightOffset = 0f
    this?.scrollToItem(0, 0)
}

suspend fun LazyStaggeredGridState?.scrollToTop(scrollBehavior: ScrollBehavior?) {
    scrollBehavior?.state?.contentOffset = 0f
    scrollBehavior?.state?.heightOffset = 0f
    this?.scrollToItem(0, 0)
}

/**
 * Creates a list of [LazyListState] that is remembered across compositions.
 *
 * Changes to the provided initial values will **not** result in the state being recreated or
 * changed in any way if it has already been created.
 */
@Composable
fun rememberPagerListStates(size: Int): List<LazyListState> {
    return rememberSaveable(size, saver = Saver) {
        MutableList(size) { LazyListState() }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun rememberPagerStaggeredGridStates(size: Int): List<LazyStaggeredGridState> {
    return rememberSaveable(size, saver = StaggeredGridStatesSaver) {
        MutableList(size) { LazyStaggeredGridState() }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private val StaggeredGridStatesSaver: Saver<List<LazyStaggeredGridState>, *> = listSaver(
    save = {
        it.map { state ->
            packInts(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset)
        }
    },
    restore = { packedStates ->
        packedStates.map { packed ->
            LazyStaggeredGridState(unpackInt1(packed), unpackInt2(packed))
        }
    }
)

private val Saver: Saver<List<LazyListState>, *> = listSaver(
    save = {
        it.map { state ->
            packInts(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset)
        }
    },
    restore = { packedStates ->
        packedStates.mapIndexed { i, it ->
            LazyListState(
                firstVisibleItemIndex = unpackInt1(it),
                firstVisibleItemScrollOffset = unpackInt2(it)
            )
        }
    }
)
