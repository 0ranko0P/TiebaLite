package com.huanchengfly.tieba.post.core.data.repository.user

import android.util.Log
import com.huanchengfly.tieba.post.core.data.model.NotificationsType
import com.huanchengfly.tieba.post.core.network.exception.TiebaNotLoggedInException
import com.huanchengfly.tieba.post.core.network.model.MessageListBean.FeedItem
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeItem
import com.huanchengfly.tieba.post.core.network.session.CredentialProvider
import com.huanchengfly.tieba.post.core.network.source.ReplyNetworkDataSource
import javax.inject.Inject
import javax.inject.Singleton

/** The replies to the user, the posts that mention them and the likes on theirs, a page at a time. */
@Singleton
class NotificationRepository @Inject constructor(
    private val credentialProvider: CredentialProvider,
    private val remote: ReplyNetworkDataSource,
) {

    /**
     * A page of the likes on the user's posts, newest first; [after] is the last like's id from the
     * page before, 0 for the first page.
     *
     * @return Has more, list of likes
     */
    suspend fun likes(after: Long): Pair<Boolean, List<AgreeItem>> {
        val start = System.currentTimeMillis()
        if (!credentialProvider.isLoggedIn()) {
            throw TiebaNotLoggedInException()
        }
        val response = remote.agreeMe(after)
        val hasMore = response.has_more == 1
        val list = response.agree_list
        val cost = System.currentTimeMillis() - start
        Log.w(TAG, "onLikes: Done, after: $after, size: ${list.size}, cost: ${cost}ms")
        return hasMore to list
    }

    /** Page [page] (from 1) of [type]; the next page's number comes with it while there are more. */
    suspend fun page(type: NotificationsType, page: Int): Pair<Boolean, List<FeedItem>> {
        val start = System.currentTimeMillis()
        if (!credentialProvider.isLoggedIn()) {
            throw TiebaNotLoggedInException()
        }
        val response = when (type) {
            NotificationsType.ReplyMe -> remote.replyMe(page)
            NotificationsType.AtMe -> remote.atMe(page)
        }
        val items = when (type) {
            NotificationsType.ReplyMe -> response.replyList
            NotificationsType.AtMe -> response.atList
        }
        val hasMore = response.page?.hasMore == "1"

        val cost = System.currentTimeMillis() - start
        Log.w(TAG, "onPage: Done, page: $page, size: ${items.size}, cost: ${cost}ms")
        return hasMore to items
    }

    companion object {
        private const val TAG = "NotificationRepository"
    }
}
