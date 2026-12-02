package com.huanchengfly.tieba.post.core.network.source

import com.huanchengfly.tieba.post.core.network.exception.NoConnectivityException
import com.huanchengfly.tieba.post.core.network.exception.TiebaException
import com.huanchengfly.tieba.post.core.network.model.ForumGuideBean.LikeForum
import com.huanchengfly.tieba.post.core.network.model.MsgBean.MessageBean
import com.huanchengfly.tieba.post.core.network.retrofit.ITiebaApi
import com.huanchengfly.tieba.post.core.network.retrofit.interceptors.ConnectivityInterceptor
import com.huanchengfly.tieba.post.core.network.util.NetworkMonitor
import javax.inject.Inject

/**
 * Main entry point for accessing liked forums and new message data from the network.
 */
interface HomeNetworkDataSource {

    suspend fun getLikedForums(): List<LikeForum>

    suspend fun fetchNewMessage(): MessageBean
}

internal class HomeNetworkDataSourceImpl @Inject constructor(
    private val tiebaApi: ITiebaApi,
    private val networkMonitor: NetworkMonitor,
) : HomeNetworkDataSource {

    @Throws(NoConnectivityException::class, TiebaException::class)
    override suspend fun getLikedForums(): List<LikeForum> {
        return try {
            var currentPage = 1
            var hasMore: Boolean
            val allLikeForums = mutableListOf<LikeForum>()
            do {
                val response = tiebaApi.forumGuide(
                    pageNo = currentPage,
                    resNum = 50,
                    topForumNum = 0
                )
                allLikeForums.addAll(response.likeForum)
                hasMore = response.likeForumHasMore
                currentPage++
            } while (hasMore)
            allLikeForums
        } catch (e: Throwable) {
            throw ConnectivityInterceptor.wrapException(networkMonitor, e)
        }
    }

    @Throws(NoConnectivityException::class, TiebaException::class)
    override suspend fun fetchNewMessage(): MessageBean {
        val response = try {
            tiebaApi.msg()
        } catch (e: Throwable) {
            throw ConnectivityInterceptor.wrapException(networkMonitor, e)
        }
        return response.message ?: throw TiebaException("Null message")
    }
}