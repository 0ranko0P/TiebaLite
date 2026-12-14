package com.huanchengfly.tieba.post.ui.page.photoview

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.iielse.imageviewer.adapter.ItemType
import com.github.iielse.imageviewer.core.DataProvider
import com.github.iielse.imageviewer.core.Photo
import com.huanchengfly.tieba.post.arch.TbLiteExceptionHandler
import com.huanchengfly.tieba.post.core.common.Dispatcher
import com.huanchengfly.tieba.post.core.common.TbDispatchers
import com.huanchengfly.tieba.post.core.data.model.LoadPicPageData
import com.huanchengfly.tieba.post.core.data.model.PhotoViewData
import com.huanchengfly.tieba.post.core.data.model.PicItem
import com.huanchengfly.tieba.post.core.data.repository.PhotoRepository
import com.huanchengfly.tieba.post.core.media.util.ImageDownloadUtil
import com.huanchengfly.tieba.post.core.network.exception.TiebaException
import com.huanchengfly.tieba.post.core.network.model.PicPageBean
import com.huanchengfly.tieba.post.core.network.model.bestQualitySrc
import com.huanchengfly.tieba.post.core.network.model.isGif
import com.huanchengfly.tieba.post.core.network.model.isLongPic
import com.huanchengfly.tieba.post.utils.JobQueue
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Stable
@HiltViewModel
class PhotoViewViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:Dispatcher(TbDispatchers.Default) private val dispatcher: CoroutineDispatcher,
    private val repo: PhotoRepository,
): ViewModel(), DataProvider {

    private val _state: MutableStateFlow<PhotoViewUiState> = MutableStateFlow(PhotoViewUiState())
    val state: StateFlow<PhotoViewUiState> get() = _state

    private val handler = TbLiteExceptionHandler(TAG) { _, e, _ ->
        _state.update { it.copy(error = e) }
    }

    private val queue = JobQueue()

    private var data: LoadPicPageData? = null

    private fun List<PicPageBean.PicBean>.toUniquePhotoViewItems(old: List<PhotoViewItem>): List<PhotoViewItem> {
        val oldDataIds = old.mapTo(HashSet()) { it.picId }
        return this
            .filterNot { oldDataIds.contains(it.img.original.id) }
            .map { it.toPhotoItem() }
    }

    fun initData(viewData: PhotoViewData) {
        if (this.data != null) return
        this.data = viewData.data

        if (viewData.data == null) {
            val items = viewData.picItems.mapIndexed { i, item -> PhotoViewItem(item, overallIndex = i + 1) }
            _state.update {
                it.copy(data = items, totalAmount = viewData.picItems.size, initialIndex = viewData.index)
            }
        } else {
            viewModelScope.launch(dispatcher + handler) {
                val picPageBean = repo.picturePage(viewData.data!!, prev = false)
                val stateSnapshot = _state.first()
                val picAmount = picPageBean.picAmount ?: throw TiebaException("加载列表失败, 远古坟贴?")
                val fetchedItems = picPageBean.picList.toUniquePhotoViewItems(old = stateSnapshot.data)
                val firstItemIndex = fetchedItems.first().overallIndex
                val picIndex = viewData.data!!.picIndex
                val picItems = if (picIndex <= 1) emptyList() else viewData.picItems.subList(0, picIndex - 1)
                val localItems = picItems.mapIndexed { index, item ->
                    PhotoViewItem(item, overallIndex = firstItemIndex - (picIndex - 1 - index))
                }
                val items = localItems + fetchedItems
                val hasNext = items.last().overallIndex < picAmount
                val hasPrev = items.first().overallIndex > 1
                val initialIndex: Int? = items
                    .indexOfFirst { it.picId == viewData.data!!.picId }
                    .takeIf { it != -1 }
                val newState = PhotoViewUiState(
                    data = items.toImmutableList(),
                    hasNext = hasNext,
                    hasPrev = hasPrev,
                    totalAmount = picAmount,
                    initialIndex = initialIndex ?: (picIndex - 1),
                )

                withContext(Dispatchers.Main.immediate) {
                    data = viewData.data
                    _state.update { newState }
                }
            }
        }
    }

    override fun loadInitial(): List<Photo> {
        val stateSnapshot = _state.value
        require(data != null || stateSnapshot.data.isNotEmpty()) {
            "ViewModel is uninitialized!, call initData before load"
        }

        val items = stateSnapshot.data
        val initIndex = stateSnapshot.initialIndex
        return if (initIndex != 0) {
            // Trim out items before initial index
            // Basically the same with [ViewPager.setCurrentItem()]
            items.subList(initIndex, items.size)
        } else {
            stateSnapshot.data
        }
    }

    override fun loadBefore(key: Long, callback: (List<Photo>) -> Unit) {
        queue.submit(dispatcher + handler) {
            val uiState = _state.first()
            val items = uiState.data
            val index = items.indexOfFirst { it.id() == key }

            if (index > 0) {
                callback(items.subList(0, index)) // Trimmed list from loadInitial()
            } else if (index == -1 || !uiState.hasPrev) {
                callback(emptyList())
            } else {
                val item: PhotoViewItem = items[index]
                val picPageBean = repo.picturePage(
                    data = data!!,
                    picId = item.picId,
                    picIndex = item.overallIndex,
                    prev = true
                )
                val hasPrev = picPageBean.picList.first().overAllIndex.toInt() > 1
                val uniqueItems = picPageBean.picList.toUniquePhotoViewItems(uiState.data)
                val newItems = (uniqueItems + uiState.data).toImmutableList()

                withContext(Dispatchers.Main.immediate) {
                    _state.update { it.copy(data = newItems, hasPrev = hasPrev) }
                    callback(uniqueItems)
                }
            }
        }
    }

    override fun loadAfter(key: Long, callback: (List<Photo>) -> Unit) {
        queue.submit(dispatcher + handler) {
            val uiState = _state.value
            val items = uiState.data
            val index = items.indexOfFirst { it.id() == key }

            if (index == -1 || !uiState.hasNext) {
                callback(emptyList())
                return@submit
            }

            val item: PhotoViewItem = items[index]
            val picPageBean = repo.picturePage(data!!, item.picId, picIndex = item.overallIndex, prev = false)
            val newData = picPageBean.picList
            val picAmount = picPageBean.picAmount ?: throw TiebaException("加载列表失败, 远古坟贴?")
            val hasNext = newData.last().overAllIndex.toInt() < picAmount
            val uniqueItems = newData.toUniquePhotoViewItems(old = uiState.data)
            val newItems = (uiState.data + uniqueItems).toImmutableList()

            withContext(Dispatchers.Main.immediate) {
                _state.update { it.copy(data = newItems, hasNext = hasNext) }
                callback(uniqueItems)
            }
        }
    }

    fun onDownloadImage(photoViewItem: PhotoViewItem) {
        viewModelScope.launch {
            ImageDownloadUtil.download(context, url = photoViewItem.originUrl)
        }
    }

    override fun onCleared() {
        queue.cancel()
    }

    companion object {
        private const val TAG = "PhotoViewViewModel"

        private fun PicPageBean.PicBean.toPhotoItem(): PhotoViewItem {
            val originSize = img.original.size.toIntOrNull() ?: 0 // Bytes

            return PhotoViewItem(
                picId = img.original.id,
                originUrl = img.bestQualitySrc,
                overallIndex = overAllIndex.toInt(),
                postId = postId?.toLongOrNull() ?: 0,
                author = userName.takeUnless { it.isNullOrEmpty() },
                text = descr.joinToString("") { part -> part.text }.trim().takeIf(String::isNotEmpty),
                type = when {
                    img.isGif -> ItemType.PHOTO

                    img.original.isLongPic() || originSize >= 1024 * 1024 * 2 -> ItemType.SUBSAMPLING

                    else -> ItemType.PHOTO
                }
            )
        }
    }
}

@Immutable
data class PhotoViewUiState(
    val data: List<PhotoViewItem> = persistentListOf(),
    val totalAmount: Int = 0,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false,
    val initialIndex: Int = 0,
    val error: Throwable? = null,
)

data class PhotoViewItem(
    val picId: String,
    val originUrl: String,
    val overallIndex: Int,
    val postId: Long = 0,
    val author: String? = null,
    val text: String? = null,
    val type: Int,
): Photo {

    constructor(item: PicItem, overallIndex: Int): this(
        picId = item.picId,
        originUrl = item.originUrl,
        overallIndex = overallIndex,
        postId = item.postId ?: 0,
        type = ItemType.PHOTO,
    )

    override fun id(): Long = picId.hashCode().toLong()

    override fun itemType(): Int = type
}