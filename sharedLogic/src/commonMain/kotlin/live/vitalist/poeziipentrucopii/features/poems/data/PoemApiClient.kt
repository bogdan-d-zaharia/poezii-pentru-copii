package live.vitalist.poeziipentrucopii.features.poems.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.readRawBytes
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class PoemApiClient(
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val httpClient: HttpClient = defaultHttpClient(),
) {
    suspend fun getSections(lang: String? = null): List<SectionDto> {
        return httpClient.get("$baseUrl/sections") {
            if (lang != null) parameter("lang", lang)
        }.body()
    }

    suspend fun getPoems(query: String? = null, lang: String? = null): List<PoemHeaderDto> {
        return httpClient.get("$baseUrl/poems") {
            if (!query.isNullOrBlank()) parameter("q", query)
            if (lang != null) parameter("lang", lang)
        }.body()
    }

    suspend fun getSync(lang: String? = null): List<PoemSyncItemDto> {
        return httpClient.get("$baseUrl/poems/sync") {
            if (lang != null) parameter("lang", lang)
        }.body()
    }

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
