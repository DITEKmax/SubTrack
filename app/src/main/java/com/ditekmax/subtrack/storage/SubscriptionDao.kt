package com.ditekmax.subtrack.storage

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.ditekmax.subtrack.model.Subscription
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions ORDER BY id ASC")
    fun observeAll(): Flow<List<Subscription>>

    @Upsert
    suspend fun upsertAll(subscriptions: List<Subscription>)

    @Update
    suspend fun update(subscription: Subscription): Int

    @Delete
    suspend fun delete(subscription: Subscription): Int

    @Query("DELETE FROM subscriptions")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(subscriptions: List<Subscription>) {
        clear()
        upsertAll(subscriptions)
    }
}