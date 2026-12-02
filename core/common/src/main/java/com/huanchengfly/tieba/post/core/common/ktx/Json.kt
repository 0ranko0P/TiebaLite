package com.huanchengfly.tieba.post.core.common.ktx

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.BufferedInputStream
import java.io.File

inline fun <reified T> T.toJson(): String = Json.encodeToString(this)

inline fun <reified Data> File.fromJson(): Data {
    return BufferedInputStream(inputStream()).use {
        Json.decodeFromStream(it)
    }
}

inline fun <reified Data> String.fromJson(): Data {
    return Json.decodeFromString(this)
}
