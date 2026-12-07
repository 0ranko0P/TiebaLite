package com.huanchengfly.tieba.post.core.network.exception

class LoginExpiredException(
    override val code: Int = 1,
    override val message: String = "账号登录状态过期或失效"
) : TiebaException(message) {

    override fun toString(): String = "LoginExpiredException(code=$code, message=$message)"
}