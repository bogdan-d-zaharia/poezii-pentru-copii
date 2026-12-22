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
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.ByteReadChannel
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
        return httpClient.get("$baseUrl/poems/$poemKey") { expectSuccess = true }.body()
    }

    internal suspend fun download(url: String, consume: suspend (ByteReadChannel) -> Unit) {
        httpClient.prepareGet(url) { expectSuccess = true }.execute { consume(it.bodyAsChannel()) }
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
