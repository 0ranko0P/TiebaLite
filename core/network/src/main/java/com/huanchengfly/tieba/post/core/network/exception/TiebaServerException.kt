package com.huanchengfly.tieba.post.core.network.exception

import com.huanchengfly.tieba.post.core.network.model.protos.Error

/**
 * The server answered with a non-zero error code.
 *
 * @property response the decoded response, which can still carry data the caller needs, such as
 * verification challenges or a new `tbs`
 */
class TiebaServerException(
    override val code: Int,
    message: String,
    val response: Any? = null,
) : TiebaException(message.ifEmpty { "未知错误" }) {

    constructor(error: Error?, response: Any? = null) : this(
        error?.error_code ?: -1,
        error?.error_msg ?: "",
        response
    )

    override fun toString(): String = "TiebaServerException(code=$code, message=$message)"
}
