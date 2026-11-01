package com.ditekmax.subtrack.model

import kotlinx.serialization.Serializable

@Serializable
data class Subscription(
    val id: Int,
    val name: String,
    val price: String,
    val period: BillingPeriod,
    val paymentDate: String,
    val icon: String,
)

@Serializable
enum class BillingPeriod {
    MONTHLY,
    YEARLY,
    EVERY_30_DAYS,
}

@Serializable
data class SubscriptionPage(
    val items: List<Subscription>,
    val nextOffset: Int?,
)