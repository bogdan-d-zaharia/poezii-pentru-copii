package live.vitalist.poeziipentrucopii.features.poems.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.client.statement.readRawBytes
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class PoemApiClient(
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val httpClient: HttpClient = defaultHttpClient(),
) {
    internal suspend fun sync(request: SyncRequest): SyncResponse = httpClient.post("$baseUrl/sync") {
        expectSuccess = true
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()

    suspend fun getPoem(poemKey: String): PoemDetailDto {
        return httpClient.get("$baseUrl/poems/$poemKey").body()
    }

    suspend fun downloadBytes(url: String): ByteArray {
        return httpClient.get(url).readRawBytes()
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://poezii-pentru-copii.duckdns.org"

        fun defaultHttpClient(): HttpClient = HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }
        }
    }
}
