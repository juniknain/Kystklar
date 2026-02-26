package no.uio.ifi.in2000.team11.kystklar.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.gson.gson

object APIClient {
    val client = HttpClient(Android) {
        install(HttpCache)
        install(ContentNegotiation) {
            gson()
        }
        engine {
            connectTimeout = 30_000
            socketTimeout = 30_000
        }
    }
}