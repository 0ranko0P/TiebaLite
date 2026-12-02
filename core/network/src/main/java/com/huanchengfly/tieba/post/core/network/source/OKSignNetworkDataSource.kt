package com.huanchengfly.tieba.post.core.network.source

import com.huanchengfly.tieba.post.core.network.exception.TiebaException
import com.huanchengfly.tieba.post.core.network.exception.TiebaMSignException
import com.huanchengfly.tieba.post.core.network.model.ForumGuideBean
import com.huanchengfly.tieba.post.core.network.model.GetForumListBean
import com.huanchengfly.tieba.post.core.network.model.MSignBean.Info
import com.huanchengfly.tieba.post.core.network.model.MSignFailed
import com.huanchengfly.tieba.post.core.network.model.MSignSuccess
import com.huanchengfly.tieba.post.core.network.model.SignResultBean.UserInfo
import com.huanchengfly.tieba.post.core.network.retrofit.ITiebaApi
import com.huanchengfly.tieba.post.core.network.source.OKSignNetworkDataSource.Companion.ForumSignParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface OKSignNetworkDataSource {

    /**
     * 获取吧列表
     */
    suspend fun getForumList(): GetForumListBean

    /**
     * 官方一键签到（实验性）
     * */
    suspend fun requestOfficialSign(forums: List<ForumSignParam>, tbs: String): List<Info>

    suspend fun requestSign(forumId: Long, forumName: String, tbs: String): UserInfo

    companion object {
        data class ForumSignParam(val name: String, val forumId: Long, val signed: Boolean) {

            constructor(forum: ForumGuideBean.LikeForum): this(
                name = forum.forumName,
                forumId = forum.forumId,
                signed = forum.isSign == 1
            )
        }
    }
}

internal class OKSignNetworkDataSourceImpl @Inject constructor(
    private val tiebaApi: ITiebaApi,
) : OKSignNetworkDataSource {

    override suspend fun getForumList(): GetForumListBean = tiebaApi.getForumList()

    override suspend fun requestOfficialSign(forums: List<ForumSignParam>, tbs: String): List<Info> {
        require(forums.isNotEmpty())

        val forumIds = withContext(Dispatchers.Default) {
            forums.joinToString(",") { it.forumId.toString() }
        }
        val result = tiebaApi.mSign(forumIds, tbs)
        when (result) {
            is MSignSuccess -> return result.info

            is MSignFailed -> throw TiebaMSignException(result.error, result.signNotice)

            else -> throw RuntimeException("Unknow type: ${result::class.simpleName}")
        }
    }

    override suspend fun requestSign(forumId: Long, forumName: String, tbs: String): UserInfo {
        return tiebaApi.sign(forumId.toString(), forumName, tbs)
            .userInfo ?: throw TiebaException("User info is null")
    }
}