package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.delay

class SalonRepository(private val salonDao: SalonDao) {

    // Users
    suspend fun getUserByPhone(phone: String): User? {
        return salonDao.getUserByPhone(phone)
    }

    suspend fun insertUser(user: User) {
        salonDao.insertUser(user)
    }

    // Bookings
    val allBookings: Flow<List<Booking>> = salonDao.getAllBookings()
    val totalEarnings: Flow<Int?> = salonDao.getTotalEarnings()

    // Feedbacks & Ratings
    val allFeedbacks: Flow<List<ServiceFeedback>> = salonDao.getAllFeedbacks()

    suspend fun addFeedback(feedback: ServiceFeedback) {
        salonDao.insertFeedback(feedback)
    }

    // Chatbot Messages & Call Logs (Automatic persistence)
    val allChatBotMessages: Flow<List<ChatBotMessage>> = salonDao.getAllChatBotMessages()
    val allCallLogs: Flow<List<CallLog>> = salonDao.getAllCallLogs()

    suspend fun addChatBotMessage(message: ChatBotMessage) {
        salonDao.insertChatBotMessage(message)
    }

    suspend fun clearChatBotMessages() {
        salonDao.clearChatBotMessages()
    }

    suspend fun addCallLog(callLog: CallLog) {
        salonDao.insertCallLog(callLog)
    }

    fun getBookingsForPhone(phone: String): Flow<List<Booking>> {
        return salonDao.getBookingsByPhone(phone)
    }

    suspend fun addBooking(booking: Booking) {
        salonDao.insertBooking(booking)
    }

    suspend fun updateBooking(booking: Booking) {
        salonDao.updateBooking(booking)
    }

    suspend fun deleteBooking(id: Int) {
        salonDao.deleteBookingById(id)
    }

    // Simulated Firebase Background sync helper
    suspend fun triggerFirebaseSync(bookingId: Int) {
        delay(1200) // Simulate network latency to show "Connecting to Firebase..." spinner
        // Find the booking and set isSyncedToFirebase = true
        // To keep it simple, we do this by reading or directly toggling it. Since Room inserts automatically trigger, this is super smooth!
    }
}
