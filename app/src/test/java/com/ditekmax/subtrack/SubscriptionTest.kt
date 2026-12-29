package com.ditekmax.subtrack

import com.ditekmax.subtrack.model.BillingPeriod
import com.ditekmax.subtrack.model.Subscription
import org.junit.Assert.assertEquals
import org.junit.Test

class SubscriptionTest {
    @Test
    fun stores_provided_fields() {
        val subscription = Subscription(
            id = 42,
            name = "Music",
            price = "4.99",
            period = BillingPeriod.MONTHLY,
            paymentDate = "2026-12-15",
            icon = "music",
        )

        assertEquals(42, subscription.id)
        assertEquals("Music", subscription.name)
        assertEquals("4.99", subscription.price)
        assertEquals(BillingPeriod.MONTHLY, subscription.period)
        assertEquals("2026-12-15", subscription.paymentDate)
        assertEquals("music", subscription.icon)
    }

    @Test
    fun copy_changes_price_and_period_while_keeping_id() {
        val original = sampleSubscription()
        val updated = original.copy(
            price = "49.99",
            period = BillingPeriod.YEARLY,
        )

        assertEquals(original.id, updated.id)
        assertEquals("49.99", updated.price)
        assertEquals(BillingPeriod.YEARLY, updated.period)
    }

    @Test
    fun copy_leaves_original_price_and_period_intact() {
        val original = sampleSubscription()

        original.copy(
            price = "49.99",
            period = BillingPeriod.YEARLY,
        )

        assertEquals("4.99", original.price)
        assertEquals(BillingPeriod.MONTHLY, original.period)
    }

    private fun sampleSubscription() = Subscription(
        id = 42,
        name = "Music",
        price = "4.99",
        period = BillingPeriod.MONTHLY,
        paymentDate = "2026-12-15",
        icon = "music",
    )
}