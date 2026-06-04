package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SalonDao {
    // User Queries
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // Booking Queries
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE customerPhone = :phone ORDER BY createdAt DESC")
    fun getBookingsByPhone(phone: String): Flow<List<Booking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Update
    suspend fun updateBooking(booking: Booking)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun deleteBookingById(id: Int)

    @Query("SELECT SUM(price) FROM bookings WHERE status = 'Completed'")
    fun getTotalEarnings(): Flow<Int?>

    // Feedback & Ratings Queries
    @Query("SELECT * FROM feedbacks ORDER BY timestamp DESC")
    fun getAllFeedbacks(): Flow<List<ServiceFeedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: ServiceFeedback)

    // Chatbot Messages Queries
    @Query("SELECT * FROM chatbot_messages ORDER BY timestamp ASC")
    fun getAllChatBotMessages(): Flow<List<ChatBotMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatBotMessage(message: ChatBotMessage)

    @Query("DELETE FROM chatbot_messages")
    suspend fun clearChatBotMessages()

    // Call Logs Queries
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLog)
}

