package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class User(
    @PrimaryKey val phone: String, // Acts as Username / WhatsApp Number
    val name: String,
    val passcode: String, // Simple pin/password for security
    val role: String = "Customer" // "Customer" or "Barber"
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerPhone: String,
    val customerName: String,
    val serviceType: String, // "Haircut", "Beard Trim", "Hair & Beard Pair"
    val price: Int, // 70, 30, or 100 Taka
    val date: String, // e.g., "02 Jun 2026"
    val time: String, // e.g., "11:00 AM"
    val status: String = "Pending", // "Pending", "Approved", "Completed", "Cancelled"
    val notes: String = "",
    val isSyncedToFirebase: Boolean = false, // Simulates real-time Firebase syncing
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "feedbacks")
data class ServiceFeedback(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val serviceType: String,
    val rating: Int, // 1 to 5 stars
    val feedbackText: String,
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chatbot_messages")
data class ChatBotMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "bot"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val callerName: String,
    val status: String, // e.g., "Connected", "Completed", "Ended"
    val timestamp: Long = System.currentTimeMillis()
)
