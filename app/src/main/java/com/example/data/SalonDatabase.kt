package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, Booking::class, ServiceFeedback::class, ChatBotMessage::class, CallLog::class], version = 3, exportSchema = false)
abstract class SalonDatabase : RoomDatabase() {
    abstract val salonDao: SalonDao

    companion object {
        @Volatile
        private var INSTANCE: SalonDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): SalonDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SalonDatabase::class.java,
                    "salon_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            db.beginTransaction()
            try {
                // Prepopulate basic salon user (Sumon the barber as Admin, and a quick test Client)
                db.execSQL("INSERT OR REPLACE INTO users (phone, name, passcode, role) VALUES ('01700000000', 'Sumon', '1234', 'Barber')")
                db.execSQL("INSERT OR REPLACE INTO users (phone, name, passcode, role) VALUES ('8967906509', 'Sumon', '1234', 'Barber')")
                db.execSQL("INSERT OR REPLACE INTO users (phone, name, passcode, role) VALUES ('01711111111', 'Asim (Test User)', '1234', 'Customer')")
                
                val currentMillis = System.currentTimeMillis()
                // Prepopulate one demo list item to avoid cold blank slate
                db.execSQL("""
                    INSERT OR REPLACE INTO bookings (customerPhone, customerName, serviceType, price, date, time, status, notes, isSyncedToFirebase, createdAt)
                    VALUES ('01711111111', 'Asim (Test User)', 'Haircut & Beard', 100, '03 Jun 2026', '10:30 AM', 'Completed', 'Prepopulated demo booking slot', 1, $currentMillis)
                """.trimIndent())

                // Prepopulate starting high-quality reviews from satisfied customers
                db.execSQL("""
                    INSERT OR REPLACE INTO feedbacks (customerName, serviceType, rating, feedbackText, dateString, timestamp)
                    VALUES ('Mamun Islam', 'Haircut', 5, 'Sumon bhai rocks! Khub darun haircut koreche, finish pure professional.', '01 Jun 2026', ${currentMillis - 86400000})
                """.trimIndent())
                db.execSQL("""
                    INSERT OR REPLACE INTO feedbacks (customerName, serviceType, rating, feedbackText, dateString, timestamp)
                    VALUES ('Farhan Chowdhury', 'Face Wash', 5, 'Face wash service at ৳50 is crazy value! Refreshing massage.', '02 Jun 2026', ${currentMillis - 36000000})
                """.trimIndent())
                db.execSQL("""
                    INSERT OR REPLACE INTO feedbacks (customerName, serviceType, rating, feedbackText, dateString, timestamp)
                    VALUES ('Yeasin Khan', 'Color Hair', 4, 'Chul ronge khub bhalo brand use koreche, value for money perfectly.', '02 Jun 2026', ${currentMillis - 10000000})
                """.trimIndent())
                
                db.setTransactionSuccessful()
            } catch (e: Exception) {
                android.util.Log.e("SalonDatabase", "Prepopulate DB error", e)
            } finally {
                db.endTransaction()
            }
        }
    }
}
