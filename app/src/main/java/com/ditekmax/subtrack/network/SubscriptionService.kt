package com.ditekmax.subtrack.network

import com.ditekmax.subtrack.model.SubscriptionPage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object SubscriptionService {
    private const val SUBSCRIPTIONS_URL =
        "https://subtrack-api.wolterfoundation.workers.dev/subscriptions"

    private val client by lazy {
        HttpClient(Android) {
            expectSuccess = true

            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
            }
        }
    }

    suspend fun getSubscriptions(
        limit: Int = 5,
        offset: Int = 0,
    ): SubscriptionPage =
        client.get(SUBSCRIPTIONS_URL) {
            parameter("limit", limit)
            parameter("offset", offset)
        }.body<SubscriptionPage>()
}