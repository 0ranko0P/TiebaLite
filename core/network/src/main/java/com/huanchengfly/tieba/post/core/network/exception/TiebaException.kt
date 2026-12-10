package com.huanchengfly.tieba.post.core.network.exception

import java.io.IOException

open class TiebaException(message: String?) : IOException(message ?: "未知错误") {
    open val code: Int = -1

    override fun toString(): String {
        return "TiebaException(code=$code, message=$message)"
    }
}

class TiebaUnknownException(message: String? = null) : TiebaException(message ?: "未知错误") {
    override val code: Int
        get() = -1
}