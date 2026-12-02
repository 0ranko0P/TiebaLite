package com.huanchengfly.tieba.post.core.network.util

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

internal val LenientJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    isLenient = true
}

internal inline fun <reified T> JsonElement?.entries(): List<T> {
    val elements = when (this) {
        is JsonArray -> this
        is JsonObject -> values
        else -> return emptyList()
    }
    return elements.filterIsInstance<JsonObject>().map { LenientJson.decodeFromJsonElement<T>(it) }
}
