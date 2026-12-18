package org.example.project.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import io.ktor.http.isSuccess
import io.ktor.http.takeFrom
import kotlinx.coroutines.CancellationException
import org.example.project.data.model.ClearEmergencyConversationDto
import org.example.project.data.model.EmergencyConversationDto
import org.example.project.data.model.EmergencyQuickPromptsDto
import org.example.project.data.model.EmergencyTurnDto
import org.example.project.data.model.SendEmergencyMessageRequest
import org.example.project.network.ApiEndpoints
import org.example.project.network.BASE_URL
import org.example.project.network.NetworkResult
import org.example.project.network.safeApiCall

class EmergencyApiServiceImpl(
    private val httpClient: HttpClient,
    private val photoClient: HttpClient
) : EmergencyApiService {
    override suspend fun getConversation(vehicleId: Int): NetworkResult<EmergencyConversationDto> = safeApiCall {
        httpClient.get(ApiEndpoints.EMERGENCY_CONVERSATION) {
            parameter("vehicle_id", vehicleId)
        }
    }

    override suspend fun getQuickPrompts(vehicleId: Int?): NetworkResult<EmergencyQuickPromptsDto> = safeApiCall {
        httpClient.get(ApiEndpoints.EMERGENCY_QUICK_PROMPTS) {
            vehicleId?.let { parameter("vehicle_id", it) }
        }
    }

    override suspend fun sendMessage(request: SendEmergencyMessageRequest): NetworkResult<EmergencyTurnDto> = safeApiCall {
        httpClient.post(ApiEndpoints.EMERGENCY_MESSAGES) {
            header("Idempotency-Key", request.requestId)
            setBody(MultiPartFormDataContent(formData {
                append("vehicle_id", request.vehicleId.toString())
                if (request.message.isNotBlank()) append("message", request.message)
                request.photo?.let {
                    append("photo", it, Headers.build {
                        append(HttpHeaders.ContentType, ContentType.Image.JPEG.toString())
                        append(HttpHeaders.ContentDisposition, "filename=\"emergency-photo.jpg\"")
                    })
                }
            }))
        }
    }

    override suspend fun clearConversation(vehicleId: Int): NetworkResult<ClearEmergencyConversationDto> = safeApiCall {
        httpClient.delete(ApiEndpoints.EMERGENCY_CONVERSATION) {
            parameter("vehicle_id", vehicleId)
        }
    }

    override suspend fun getPhoto(url: String): ByteArray? {
        return try {
            val attachmentUrl = resolveAttachmentUrl(url, Url(BASE_URL)) ?: return null
            println("EmergencyApiServiceImpl.getPhoto: requesting $attachmentUrl")
            val response = photoClient.get(attachmentUrl)
            if (response.status.isSuccess()) {
                response.body<ByteArray>()
            } else {
                println("EmergencyApiServiceImpl.getPhoto: failed status=${response.status} url=$attachmentUrl")
                null
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            println("EmergencyApiServiceImpl.getPhoto: error=${error.message} url=$url")
            null
        }
    }
}

private fun resolveAttachmentUrl(attachment: String, backend: Url): Url? {
    val reference = attachment.trim().replace("\\/", "/")
    if (reference.isEmpty()) return null

    // Storage paths resolve against the server origin, outside the API prefix.
    val url = URLBuilder(protocol = backend.protocol, host = backend.host, port = backend.specifiedPort)
        .takeFrom(reference)
        .build()
    if (url.protocol != URLProtocol.HTTP && url.protocol != URLProtocol.HTTPS) return null
    if (url.user != null || url.password != null) return null

    return when (url.host.lowercase()) {
        "localhost", "127.0.0.1", "[::1]", "::1" -> URLBuilder().takeFrom(url).apply {
            protocol = backend.protocol
            host = backend.host
            port = backend.specifiedPort
        }.build()
        else -> url.takeIf {
            it.protocol == URLProtocol.HTTPS ||
                (it.protocol == backend.protocol && it.host.equals(backend.host, ignoreCase = true) && it.port == backend.port)
        }
    }
}
