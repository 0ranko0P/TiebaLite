package com.huanchengfly.tieba.post.core.network.source

import android.text.TextUtils
import com.huanchengfly.tieba.post.core.network.exception.TiebaServerException
import com.huanchengfly.tieba.post.core.network.model.SearchForumBean
import com.huanchengfly.tieba.post.core.network.model.SearchThreadBean
import com.huanchengfly.tieba.post.core.network.model.SearchUserBean
import com.huanchengfly.tieba.post.core.network.model.protos.searchSug.SearchSugResponseData
import com.huanchengfly.tieba.post.core.network.retrofit.ITiebaApi
import com.huanchengfly.tieba.post.core.network.retrofit.firstOrThrow
import javax.inject.Inject

interface SearchNetworkDataSource {

    suspend fun searchForum(keyword: String): SearchForumBean.DataBean

    suspend fun searchPost(
        keyword: String,
        forumName: String,
        forumId: Long,
        sortType: Int,
        filterType: Int,
        page: Int
    ): SearchThreadBean.DataBean

    suspend fun searchThread(keyword: String, page: Int, sortType: Int): SearchThreadBean.DataBean

    suspend fun searchSuggestions(keyword: String, searchForum: Boolean): SearchSugResponseData

    suspend fun searchUser(keyword: String): SearchUserBean.SearchUserDataBean
}

internal class RetrofitSearchNetworkDataSource @Inject constructor(
    private val tiebaApi: ITiebaApi,
): SearchNetworkDataSource {

    override suspend fun searchForum(keyword: String): SearchForumBean.DataBean {
        if (TextUtils.isEmpty(keyword)) throw IllegalArgumentException("Empty keyword")

        return tiebaApi.searchForum(keyword)
            .run {
                if (data == null || errorCode > 0) throw TiebaServerException(errorCode, errorMsg)
                data
            }
    }

    override suspend fun searchPost(
        keyword: String,
        forumName: String,
        forumId: Long,
        sortType: Int,
        filterType: Int,
        page: Int
    ): SearchThreadBean.DataBean {
        if (TextUtils.isEmpty(keyword)) throw IllegalArgumentException("Empty keyword")
        if (page < 1) throw IllegalArgumentException("Invalid page number: $page")
        if (sortType !in 1..2) throw IllegalArgumentException("Invalid sort type: $sortType")
        if (filterType !in 1..2) throw IllegalArgumentException("Invalid filter type: $filterType")

        return tiebaApi.searchPost(keyword, forumName, forumId, sortType, filterType, page)
            .run {
                if (data == null || errorCode > 0) throw TiebaServerException(errorCode, errorMsg)
                data
            }
    }

    override suspend fun searchThread(keyword: String, page: Int, sortType: Int): SearchThreadBean.DataBean {
        return tiebaApi.searchThread(keyword, page, sortType)
            .run {
                if (data == null || errorCode > 0) throw TiebaServerException(errorCode, errorMsg)
                data
            }
    }

    override suspend fun searchSuggestions(keyword: String, searchForum: Boolean): SearchSugResponseData {
        return tiebaApi
            .searchSuggestionsFlow(keyword, searchForum)
            .firstOrThrow()
            .run {
                data_ ?: throw TiebaServerException(error)
            }
    }

    override suspend fun searchUser(keyword: String): SearchUserBean.SearchUserDataBean {
        return tiebaApi.searchUser(keyword)
            .run {
                if (data == null || errorCode > 0) throw TiebaServerException(errorCode, errorMsg)
                data
            }
    }
}