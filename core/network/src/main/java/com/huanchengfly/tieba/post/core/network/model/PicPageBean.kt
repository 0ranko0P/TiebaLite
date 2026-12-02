package com.huanchengfly.tieba.post.core.network.model

import android.util.Rational
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PicPageBean(
    @SerialName("error_code")
    val errorCode: Int = 0,
    @SerialName("pic_amount")
    val picAmount: Int? = null, // 远古坟贴: Null
    @SerialName("pic_list")
    val picList: List<PicBean> = emptyList(),
) {

    @Serializable
    data class PicBean(
        @SerialName("overall_index")
        val overAllIndex: String,
        @SerialName("show_original_btn")
        val showOriginalBtn: String = "0",
        val img: ImgBean,
        @SerialName("post_id")
        val postId: String?,
        @SerialName("user_id")
        val userId: String?,
        @SerialName("user_name")
        val userName: String?,
        val descr: List<Text> = emptyList(),
    )

    @Serializable
    data class Text(val type: Int = 0, val text: String = "")

    @Serializable
    data class ImgBean(val original: ImgInfoBean)

    @Serializable
    data class ImgInfoBean(
        val id: String,
        val width: Int = 0,
        val height: Int = 0,
        val size: String,
        val format: String,
        @SerialName("waterurl")
        val waterUrl: String,
        @SerialName("big_cdn_src")
        val bigCdnSrc: String,
        val url: String,
        @SerialName("original_src")
        val originalSrc: String,
    )
}

// Do not use PicBean#isLongPic, check manually here
fun PicPageBean.ImgInfoBean.isLongPic(): Boolean {
    return runCatching {
        Rational(width, height).toFloat() >= 4
    }.getOrDefault(false)
}

val PicPageBean.ImgBean.isGif: Boolean
    get() = original.format == "2"

val PicPageBean.ImgBean.bestQualitySrc: String
    get() = with(this.original) {
        val size = original.size.toLongOrNull() ?: 0
        val url = when {
            isGif -> waterUrl

            // Quality: bigCdnSrc > waterUrl = url = originalSrc
            size >= 1024 * 1024 * 2 && isLongPic() -> bigCdnSrc

            // Same file hash and url with PbContent.originSrc (OfficialProtobufTiebaApi V12)
            else -> waterUrl

            // Same file hash and url with PbContent.originSrc but id changed
            // else -> this.originalSrc
        }

        // Note: Use custom Coil disk cache key
        return if (url.startsWith("http:")) {
            url.replaceFirst("http:", "https:")
        } else {
            url
        }
    }