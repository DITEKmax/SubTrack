package com.ditekmax.subtrack.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "subscriptions")
@Serializable
data class Subscription(

    @PrimaryKey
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