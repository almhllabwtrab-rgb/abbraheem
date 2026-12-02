package com.lawfirm.manager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lawfirm.manager.data.dao.*
import com.lawfirm.manager.data.entity.*

@Database(
    entities = [LegalCase::class, CourtSession::class, FeePayment::class, CaseDocument::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun caseDao(): CaseDao
    abstract fun sessionDao(): SessionDao
    abstract fun paymentDao(): PaymentDao
    abstract fun documentDao(): DocumentDao

    companion object {
        const val DB_NAME = "law_firm_judicial.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
