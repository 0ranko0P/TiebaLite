package com.huanchengfly.tieba.post.core.network.source

import com.huanchengfly.tieba.post.core.network.model.ThreadStoreResponse.ThreadStoreInfo
import com.huanchengfly.tieba.post.core.network.retrofit.ITiebaApi
import javax.inject.Inject

/**
 * Main entry point for accessing user's thread collection from the network.
 */
interface ThreadStoreNetworkDataSource {

    suspend fun load(page: Int = 0, limit: Int): List<ThreadStoreInfo>

    suspend fun add(threadId: Long, postId: Long)

    suspend fun remove(threadId: Long, forumId: Long? = null, tbs: String)
}

internal class RetrofitThreadStoreNetworkDataSource @Inject constructor(
    private val tiebaApi: ITiebaApi,
): ThreadStoreNetworkDataSource {

    override suspend fun load(page: Int, limit: Int): List<ThreadStoreInfo> {
        return tiebaApi.threadStore(page = page, pageSize = limit)
            .storeThread
    }

    override suspend fun add(threadId: Long, postId: Long) {
        require(threadId > 0) { "Illegal Thread ID: $threadId" }

        tiebaApi.addStore(threadId, postId)
    }

    override suspend fun remove(threadId: Long, forumId: Long?, tbs: String) {
        require(threadId > 0) { "Illegal Thread ID: $threadId" }
        tiebaApi.removeStore(threadId = threadId, forumId = forumId, tbs = tbs)
    }
}