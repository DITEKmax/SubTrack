package com.ditekmax.subtrack.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ditekmax.subtrack.model.Subscription

@Database(
    entities = [Subscription::class],
    version = 1,
    exportSchema = false,
)
abstract class SubscriptionDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao

    companion object {
        @Volatile
        private var instance: SubscriptionDatabase? = null

        fun getInstance(context: Context): SubscriptionDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SubscriptionDatabase::class.java,
                    "subtrack.db",
                ).build().also {
                    instance = it
                }
            }
    }
}