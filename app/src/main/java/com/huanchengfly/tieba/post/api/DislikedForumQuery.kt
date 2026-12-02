package com.huanchengfly.tieba.post.api

import android.os.Build
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.toMD5
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.ClientUtils
import com.huanchengfly.tieba.post.utils.MobileInfoUtil
import com.huanchengfly.tieba.post.utils.UIDUtil

/**
 * 「不感兴趣的吧」web 接口的签名参数（Oolong CommonParams.signedWebQuery 同款）：
 * 客户端 form 公共参数 + tbs + client_type=8 + subapp_type=client_fe，
 * sign 为按 key 排序的参数串拼上密钥后的 MD5 大写。
 *
 * 与 [HotRankingQuery] 的区别：榜单用 `subapp_type=tieba`，这组接口用 `client_fe`，
 * 且额外要求业务参数 `client_type=8`（注意与公共参数 `_client_type=2` 是两个字段）。
 */
object DislikedForumQuery {
    fun signed(params: List<Pair<String, String>>): Map<String, String> {
        val account = AccountUtil.getLoginInfo()
        val all = buildList {
            add("_client_type" to "2")
            add("_client_version" to "12.52.1.0")
            add("_client_id" to ClientUtils.clientId)
            add("from" to "1020031h")
            add("net_type" to "1")
            add("cuid" to UIDUtil.finalCUID)
            add("cuid_galaxy2" to UIDUtil.finalCUID)
            add("c3_aid" to UIDUtil.getAid())
            add("cuid_gid" to "")
            add("cmode" to "1")
            add("is_teenager" to "0")
            add("start_type" to "1")
            add("start_scheme" to "")
            add("_phone_imei" to MobileInfoUtil.getIMEI(App.INSTANCE))
            add("model" to Build.MODEL)
            add("brand" to Build.BRAND)
            add("mac" to "02:00:00:00:00:00")
            add("need_decrypt" to "0")
            add("timestamp" to System.currentTimeMillis().toString())
            if (account != null) {
                add("BDUSS" to account.bduss)
                add("tbs" to account.tbs)
                AccountUtil.getSToken()?.let { add("stoken" to it) }
            }
            addAll(params)
            add("client_type" to "8")
            add("subapp_type" to "client_fe")
        }
        val signString = all.sortedBy { it.first }.joinToString("") { (name, value) -> "$name=$value" }
        val sign = (signString + "tiebaclient!!!").toMD5().uppercase()
        return (all + ("sign" to sign))
            .mapNotNull { (name, value) -> value?.let { name to it } }
            .sortedBy { it.first }
            .toMap()
    }
}
