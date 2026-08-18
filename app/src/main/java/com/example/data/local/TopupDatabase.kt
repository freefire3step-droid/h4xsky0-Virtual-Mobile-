package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppSettingEntity
import com.example.data.model.DiamondPackageEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.TopupOrderEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DiamondPackageEntity::class,
        PaymentMethodEntity::class,
        TopupOrderEntity::class,
        UserEntity::class,
        NoticeEntity::class,
        AppSettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TopupDatabase : RoomDatabase() {
    abstract fun topupDao(): TopupDao

    companion object {
        @Volatile
        private var INSTANCE: TopupDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): TopupDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TopupDatabase::class.java,
                    "topup_hunt_database"
                )
                .fallbackToDestructiveMigration(true)
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.topupDao())
                    }
                }
            }

            suspend fun populateInitialData(dao: TopupDao) {
                dao.insertPackages(DefaultData.initialPackages)
                dao.insertPaymentMethods(DefaultData.initialPaymentMethods)
                dao.setSettings(DefaultData.initialSettings)
                dao.insertNotices(DefaultData.initialNotices)
                DefaultData.initialSampleOrders.forEach { dao.insertOrder(it) }
                DefaultData.initialUsers.forEach { dao.insertOrUpdateUser(it) }
            }
        }
    }
}
