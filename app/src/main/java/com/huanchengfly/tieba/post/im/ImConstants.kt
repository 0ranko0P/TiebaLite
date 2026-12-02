package com.huanchengfly.tieba.post.im

/** 贴吧 IM 长连接（私信）协议常量。协议无公开官方文档，实现行为参考 FluxTie/aiotieba。 */
object ImConstants {
    const val WS_URL = "ws://im.tieba.baidu.com:8000"
    const val HEADER_IM_VERSION = "im_version=2.3"
    const val CLIENT_VERSION = "22.12.1.0"
    const val CUID_APP_ID = "com.baidu.tieba"

    const val CMD_UPDATE_CLIENT_INFO = 1001
    const val CMD_GET_GROUP_MSG = 202003
    const val CMD_PUSH_NOTIFY = 202006
    const val CMD_COMMIT_PERSONAL_MSG = 205001
    const val CMD_COMMIT_RECEIVED_PMSG = 205006

    const val FLAG_BASE = 0x08
    const val FLAG_COMPRESS = 0x40
    const val FLAG_ENCRYPT = 0x80

    const val MSG_TYPE_TEXT = 1
    const val MSG_TYPE_READED = 22
    const val GROUP_TYPE_PRIVATE_MSG = 6
    const val GET_TYPE_DEFAULT = 1

    val PBKDF2_SALT = byteArrayOf(
        0xA4.toByte(), 0x0B, 0xC8.toByte(), 0x34,
        0xD6.toByte(), 0x95.toByte(), 0xF3.toByte(), 0x13,
    )
    const val PBKDF2_ITERATIONS = 5
    const val AES_KEY_LENGTH = 32
    const val SEC_KEY_LENGTH = 31

    const val READ_TIMEOUT_MS = 8_000L
    const val CONNECT_TIMEOUT_MS = 15_000L
    const val PING_INTERVAL_SECONDS = 180L
    const val RECONNECT_BASE_DELAY_MS = 5_000L
    const val RECONNECT_MAX_DELAY_MS = 300_000L
}
