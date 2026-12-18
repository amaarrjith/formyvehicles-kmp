package org.example.project.network

import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import io.ktor.http.takeFrom

/**
 * Cleans [imageUrl] (unescaping `\/`, trimming whitespace) and resolves it against [baseUrl]
 * to return a full HTTP/HTTPS image URL, or `null` if invalid/blank.
 */
fun buildFullImageUrl(imageUrl: String?, baseUrl: String = BASE_URL): String? {
    val cleaned = imageUrl?.trim()?.replace("\\/", "/")?.takeIf { it.isNotEmpty() } ?: return null
    return try {
        if (cleaned.startsWith("http://", ignoreCase = true) ||
            cleaned.startsWith("https://", ignoreCase = true)
        ) {
            println(cleaned)
            cleaned
        } else {
            val backend = Url(baseUrl)
            val resolved = URLBuilder(
                protocol = backend.protocol,
                host = backend.host,
                port = backend.specifiedPort
            ).takeFrom(cleaned).build()
            if (resolved.protocol == URLProtocol.HTTP || resolved.protocol == URLProtocol.HTTPS) {
                println(resolved.toString())
                resolved.toString()
            } else {
                null
            }
        }
    } catch (_: Exception) {
        val cleanBase = baseUrl.trimEnd('/')
        val cleanPath = cleaned.trimStart('/')
        "$cleanBase/$cleanPath"
    }
}
