package com.ditekmax.subtrack.storage

import com.ditekmax.subtrack.model.Subscription
import com.ditekmax.subtrack.network.SubscriptionService
import kotlinx.coroutines.flow.Flow

class SubscriptionRepository(
    private val dao: SubscriptionDao,
) {
    val subscriptions: Flow<List<Subscription>> = dao.observeAll()

    suspend fun loadPage(offset: Int = 0): Int? {
        val page = SubscriptionService.getSubscriptions(
            offset = offset,
        )

        if (offset == 0) {
            dao.replaceAll(page.items)
        } else {
            dao.upsertAll(page.items)
        }

        return page.nextOffset
    }

    suspend fun saveAll(subscriptions: List<Subscription>) {
        dao.upsertAll(subscriptions)
    }

    suspend fun update(subscription: Subscription): Int =
        dao.update(subscription)

    suspend fun delete(subscription: Subscription): Int =
        dao.delete(subscription)
}