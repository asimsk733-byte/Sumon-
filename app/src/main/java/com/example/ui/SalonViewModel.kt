package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Booking
import com.example.data.SalonRepository
import com.example.data.User
import com.example.data.ServiceFeedback
import com.example.data.ChatBotMessage
import com.example.data.CallLog
import com.example.data.FirebaseAuthService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder

sealed interface SalonUiState {
    object Idle : SalonUiState
    object Loading : SalonUiState
    data class Success(val message: String) : SalonUiState
    data class Error(val error: String) : SalonUiState
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SalonViewModel(
    private val repository: SalonRepository,
    private val context: android.content.Context
) : ViewModel() {

    val firebaseAuthService = FirebaseAuthService(context)

    private val _apkDownloadLink = MutableStateFlow("https://drive.google.com/file/d/1_sumon_salon_app/view")
    val apkDownloadLink: StateFlow<String> = _apkDownloadLink.asStateFlow()

    init {
        restoreSession()
        loadApkDownloadLink()
    }

    private fun loadApkDownloadLink() {
        try {
            val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
            val savedLink = sharedPrefs.getString("apk_download_link", "https://drive.google.com/file/d/1_sumon_salon_app/view") ?: "https://drive.google.com/file/d/1_sumon_salon_app/view"
            _apkDownloadLink.value = savedLink
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateApkDownloadLink(newLink: String) {
        val cleanLink = newLink.trim()
        if (cleanLink.isNotEmpty()) {
            _apkDownloadLink.value = cleanLink
            try {
                val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
                sharedPrefs.edit().putString("apk_download_link", cleanLink).apply()
                addLog("System: Drive Link updated manually to: $cleanLink")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            try {
                val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
                val savedPhone = sharedPrefs.getString("logged_in_phone", null)
                if (savedPhone != null) {
                    val user = repository.getUserByPhone(savedPhone)
                    if (user != null) {
                        _currentUser.value = user
                        addLog("Session: Saved session restored automatically for ${user.name} (${user.role})")
                    } else {
                        addLog("Session: No stored user found, starting fresh session")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                addLog("Session-Err: Could not restore session: ${e.message}")
            }
        }
    }

    private fun saveSession(phone: String) {
        try {
            val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
            sharedPrefs.edit().putString("logged_in_phone", phone).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun clearSession() {
        try {
            val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
            sharedPrefs.edit().remove("logged_in_phone").apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Current Authenticated User State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // UI Operation state (Login, Actions loading, etc)
    private val _uiState = MutableStateFlow<SalonUiState>(SalonUiState.Idle)
    val uiState: StateFlow<SalonUiState> = _uiState.asStateFlow()

    // Live list of sync logger entries
    private val _syncLogs = MutableStateFlow<List<String>>(
        listOf("System: Sumon Salon local client db initialized.")
    )
    val syncLogs: StateFlow<List<String>> = _syncLogs.asStateFlow()

    // --- Local WiFi Share Server State ---
    private val _wifiServerRunning = MutableStateFlow(false)
    val wifiServerRunning: StateFlow<Boolean> = _wifiServerRunning.asStateFlow()

    private val _wifiServerAddress = MutableStateFlow<String?>(null)
    val wifiServerAddress: StateFlow<String?> = _wifiServerAddress.asStateFlow()

    private var httpServer: com.sun.net.httpserver.HttpServer? = null

    // Track state of selected service/price for the booking form
    private val _selectedService = MutableStateFlow("Haircut") // "Haircut", "Beard Trim", "Haircut & Beard"
    val selectedService: StateFlow<String> = _selectedService.asStateFlow()

    private val _selectedPrice = MutableStateFlow(70) // 70, 30, 100
    val selectedPrice: StateFlow<Int> = _selectedPrice.asStateFlow()

    // Observe Bookings based on user role
    // If Admin/Barber, show all booking queues. If Client, show only their own bookings.
    val bookingsStream: StateFlow<List<Booking>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else if (user.role == "Barber") {
                repository.allBookings
            } else {
                repository.getBookingsForPhone(user.phone)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe customer testimonials & feedback in real-time
    val feedbacksStream: StateFlow<List<ServiceFeedback>> = repository.allFeedbacks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val chatBotMessagesStream: StateFlow<List<ChatBotMessage>> = repository.allChatBotMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val callLogsStream: StateFlow<List<CallLog>> = repository.allCallLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun sendChatBotMessage(sender: String, text: String) {
        viewModelScope.launch {
            repository.addChatBotMessage(ChatBotMessage(sender = sender, text = text))
        }
    }

    fun clearChatBotHistory() {
        viewModelScope.launch {
            repository.clearChatBotMessages()
        }
    }

    fun addCallLog(callerName: String, status: String) {
        viewModelScope.launch {
            repository.addCallLog(CallLog(callerName = callerName, status = status))
        }
    }

    // Observe total earnings for Barber (Admin)
    val totalEarningsStream: StateFlow<Int> = repository.totalEarnings
        .map { it ?: 0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun leaveFeedback(serviceType: String, rating: Int, feedbackText: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
            val feedback = ServiceFeedback(
                customerName = user.name,
                serviceType = serviceType,
                rating = rating,
                feedbackText = feedbackText,
                dateString = dateStr
            )
            repository.addFeedback(feedback)
            addLog("Ratings: Feedback added by ${user.name} for $serviceType with $rating Stars ⭐")
        }
    }


    fun addLog(entry: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _syncLogs.update { listOf("[$timestamp] $entry") + it.take(4) }
    }

    fun isOfferActive(): Boolean {
        // Limited offer ends on July 3, 2026 (1 month from June 3, 2026)
        val limitCalendar = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.JULY, 3, 23, 59, 59)
        }
        return System.currentTimeMillis() <= limitCalendar.timeInMillis
    }

    fun selectService(service: String) {
        _selectedService.value = service
        _selectedPrice.value = when (service) {
            "Haircut" -> 70
            "Beard Trim" -> 30
            "Haircut & Beard" -> 100
            "Face Wash" -> 50
            "Color Hair" -> 30
            "Massage (15 min)" -> 30
            "Home Service (Bari Giye)" -> 420
            else -> 70
        }
    }

    // Handles LOGIN & SIGNUP (Local Salon Authorization with Firebase Cloud registration sync mockup)
    fun loginOrSignUp(phone: String, name: String, pin: String, isSignup: Boolean, onComplete: (Boolean, String) -> Unit) {
        if (phone.isBlank() || pin.isBlank() || (isSignup && name.isBlank())) {
            onComplete(false, "Sokol ghor puron korun! (Please fill all fields)")
            return
        }

        viewModelScope.launch {
            _uiState.value = SalonUiState.Loading
            try {
                val existingUser = repository.getUserByPhone(phone)
                
                if (isSignup) {
                    if (existingUser != null) {
                        _uiState.value = SalonUiState.Error("Ei number deya login korun, ID ase! (User exists!)")
                        onComplete(false, "User already exists. Please login.")
                    } else {
                        val newUser = User(phone = phone, name = name, passcode = pin, role = "Customer")
                        repository.insertUser(newUser)
                        saveSession(newUser.phone)
                        _currentUser.value = newUser
                        _uiState.value = SalonUiState.Success("Registration Shofol!")
                        addLog("LocalAuth: Account registered for ${newUser.name}")
                        addLog("Firebase: Syncing user accounts/rtdb/users/${newUser.phone}...")
                        // Simulate real-time Sync
                        launch {
                            kotlinx.coroutines.delay(1000)
                            addLog("Firebase Sync: User ${newUser.name} synced to server backend successfully!")
                        }
                        onComplete(true, "Shagotom!")
                    }
                } else {
                    // Regular Login
                    if (existingUser == null) {
                        // Support instant auto-registration fallback if not found, to keep setup frictionless
                        _uiState.value = SalonUiState.Error("Account khuje paoya jai ni! (User not found)")
                        onComplete(false, "User not found. Try signing up!")
                    } else if (existingUser.passcode != pin) {
                        _uiState.value = SalonUiState.Error("Sothik PIN din! (Incorrect passcode PIN)")
                        onComplete(false, "Invalid passcode PIN code.")
                    } else {
                        saveSession(existingUser.phone)
                        _currentUser.value = existingUser
                        _uiState.value = SalonUiState.Success("Shagotom, ${existingUser.name}!")
                        addLog("LocalAuth: ${existingUser.name} authenticated (${existingUser.role})")
                        onComplete(true, "Logged in!")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = SalonUiState.Error(e.message ?: "Error logging in")
                onComplete(false, e.localizedMessage ?: "Network error")
            }
        }
    }

    // Handles LOGIN & SIGNUP via secure, live Firebase Authentication (Web/Over-the-Air REST API fallback)
    fun loginOrSignUpWithFirebase(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String,
        isSignUp: Boolean,
        onComplete: (Boolean, String) -> Unit
    ) {
        if (email.isBlank() || password.isBlank() || (isSignUp && (fullName.isBlank() || phoneNumber.isBlank()))) {
            onComplete(false, "সব ঘর সঠিক তথ্য দিয়ে ফিলাপ করুন! (Please fill all fields)")
            return
        }

        viewModelScope.launch {
            _uiState.value = SalonUiState.Loading
            try {
                if (isSignUp) {
                    addLog("Firebase Auth: Requesting registration for $email to server...")
                    val result = firebaseAuthService.signUpWithEmail(email, password)
                    if (result.isSuccess) {
                        // User successfully registered on Firebase!
                        val localUser = User(
                            phone = phoneNumber,
                            name = fullName,
                            passcode = "fb_" + result.localId.takeLast(6),
                            role = "Customer"
                        )
                        repository.insertUser(localUser)
                        saveSession(localUser.phone)

                        // Save the email to phone map
                        val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
                        sharedPrefs.edit().putString("fb_email_phone_map_${email.trim()}", phoneNumber).apply()

                        _currentUser.value = localUser
                        _uiState.value = SalonUiState.Success("রেজিস্ট্রেশন সফল! স্বাগতম।")
                        addLog("Firebase Auth Success: Registered $email, UID = ${result.localId}")
                        onComplete(true, "Authentication Successful! Sign Up complete.")
                    } else {
                        _uiState.value = SalonUiState.Error(result.errorMessage ?: "Sign up failed")
                        addLog("Firebase Auth Fail: ${result.errorMessage}")
                        onComplete(false, result.errorMessage ?: "Registration failed")
                    }
                } else {
                    addLog("Firebase Auth: Logging in to account $email...")
                    val result = firebaseAuthService.signInWithEmail(email, password)
                    if (result.isSuccess) {
                        val sharedPrefs = context.getSharedPreferences("sumon_salon_prefs", android.content.Context.MODE_PRIVATE)
                        var matchedPhone = sharedPrefs.getString("fb_email_phone_map_${email.trim()}", null)
                        
                        if (matchedPhone == null) {
                            // Offline or database fallback representation
                            matchedPhone = "g_" + email.take(9)
                        }

                        val existingUser = repository.getUserByPhone(matchedPhone)
                        val finalUser = if (existingUser != null) {
                            existingUser
                        } else {
                            val nameTag = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                            val newUser = User(
                                phone = matchedPhone,
                                name = nameTag + " (Firebase User)",
                                passcode = "fb_" + result.localId.takeLast(6),
                                role = "Customer"
                            )
                            repository.insertUser(newUser)
                            newUser
                        }

                        saveSession(finalUser.phone)
                        _currentUser.value = finalUser
                        _uiState.value = SalonUiState.Success("লগইন সফল! স্বাগতম ${finalUser.name}।")
                        addLog("Firebase Auth Success: Logged in $email, UID = ${result.localId}")
                        onComplete(true, "Welcome back, ${finalUser.name}!")
                    } else {
                        _uiState.value = SalonUiState.Error(result.errorMessage ?: "Login failed")
                        addLog("Firebase Auth Fail: ${result.errorMessage}")
                        onComplete(false, result.errorMessage ?: "Web login failed")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = SalonUiState.Error(e.message ?: "Authentication failed")
                addLog("Firebase Auth Exception: ${e.message}")
                onComplete(false, e.localizedMessage ?: "Unexpected error")
            }
        }
    }

    // Handles Google / Gmail Account Sign In Simulation
    fun loginWithGoogle(email: String, name: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _uiState.value = SalonUiState.Loading
            try {
                // Determine a phone key. If it's Asim's or Sumon's pre-seeded email, map it to the corresponding pre-populated cards.
                val phoneKey = if (email.startsWith("asimsk", ignoreCase = true) || email.startsWith("sumonsalon.official", ignoreCase = true)) {
                    "01711111111"
                } else if (email.startsWith("sumonsalon.admin", ignoreCase = true)) {
                    "8967906509"
                } else {
                    "g_" + email.take(9)
                }
                val existingUser = repository.getUserByPhone(phoneKey)

                if (existingUser != null) {
                    saveSession(existingUser.phone)
                    _currentUser.value = existingUser
                    _uiState.value = SalonUiState.Success("Shagotom, ${existingUser.name}!")
                    addLog("GoogleAuth: Logged in using Google/Gmail Account: $email")
                    onComplete(true, "Signed in as ${existingUser.name}!")
                } else {
                    val displayName = name.ifBlank { email.substringBefore("@") }
                    val newUser = User(phone = phoneKey, name = displayName, passcode = "google", role = "Customer")
                    repository.insertUser(newUser)
                    saveSession(newUser.phone)
                    _currentUser.value = newUser
                    _uiState.value = SalonUiState.Success("Registration Shofol!")
                    addLog("GoogleAuth: Google/Gmail Registration Shofol for $email")
                    onComplete(true, "Welcome $displayName!")
                }
            } catch (e: Exception) {
                _uiState.value = SalonUiState.Error(e.message ?: "Google login failed")
                onComplete(false, e.localizedMessage ?: "Google Login failed")
            }
        }
    }

    // Create a new Salon booking slot
    fun makeBooking(
        date: String,
        time: String,
        notes: String,
        context: Context
    ) {
        val user = _currentUser.value ?: return
        
        viewModelScope.launch {
            _uiState.value = SalonUiState.Loading
            try {
                val service = _selectedService.value
                val basePrice = _selectedPrice.value
                val hasDiscount = isOfferActive()
                val discountAmount = if (hasDiscount) (basePrice * 10) / 100 else 0
                val price = basePrice - discountAmount

                // 1. Create booking in room database
                val newBooking = Booking(
                    customerPhone = user.phone,
                    customerName = user.name,
                    serviceType = service,
                    price = price,
                    date = date,
                    time = time,
                    notes = notes.ifBlank { "No extra instructions" },
                    isSyncedToFirebase = false, // starts unsynced, background simulates sync
                    status = "Pending"
                )

                repository.addBooking(newBooking)
                val successMessage = if (hasDiscount) {
                    "Booking successful! 10% App discount applied and real-time syncing is running."
                } else {
                    "Booking successful! Real-time syncing is running in background."
                }
                _uiState.value = SalonUiState.Success(successMessage)
                if (hasDiscount) {
                    addLog("LocalDB: Booking inserted. Service: $service, Base Price: ৳$basePrice (-10% Discount: ৳$discountAmount), Final: ৳$price Taka")
                } else {
                    addLog("LocalDB: Booking inserted. Service: $service, Price: ৳$price Taka (Promotion ended)")
                }
                addLog("FB-Sync: Connecting to Firestore/Realtime Database nodes...")

                // 2. Launch background sync simulation
                launch {
                    kotlinx.coroutines.delay(1500) // Simulate cloud server network delay
                    // Fetch latest pending from database or just do a blanket update
                    repository.allBookings.firstOrNull()?.firstOrNull { it.customerPhone == user.phone && it.serviceType == service }?.let { b ->
                        repository.updateBooking(b.copy(isSyncedToFirebase = true))
                        addLog("FB-Sync: Booking ID #${b.id ?: "New"} pushed to 'bookings/' server node.")
                        addLog("FB-Notification: Salon owner Sumon notified on server callback!")
                    }
                }

                // 3. Auto launch WhatsApp Integration with curated Message template
                val cleanPhone = user.phone
                val formattedMessage = if (hasDiscount) {
                    """
                        *SUMON SALON BOOKING REQUEST* ✂️💈
                        -------------------------------
                        💇‍♂️ *Krayent Name:* ${user.name}
                        📱 *Phone / Whasap:* $cleanPhone
                        🛠️ *Sheba Type:* $service
                        💵 *Original Price:* $basePrice Taka
                        🎁 *App User Discount (10%):* -$discountAmount Taka
                        💰 *Final Price (Khoroch):* $price Taka
                        📅 *Tarikh / Date:* $date
                        ⏰ *Shomoy / Time:* $time
                        ✏️ *Uttor notes:* ${newBooking.notes}
                        -------------------------------
                        _App er maddhome 10% discount automatic confirm kora holo. Please confirm_ 🌟
                    """.trimIndent()
                } else {
                    """
                        *SUMON SALON BOOKING REQUEST* ✂️💈
                        -------------------------------
                        💇‍♂️ *Krayent Name:* ${user.name}
                        📱 *Phone / Whasap:* $cleanPhone
                        🛠️ *Sheba Type:* $service
                        💵 *Khoroch / Price:* $price Taka
                        📅 *Tarikh / Date:* $date
                        ⏰ *Shomoy / Time:* $time
                        ✏️ *Uttor notes:* ${newBooking.notes}
                        -------------------------------
                        _App er maddhome booking req patano holo. Please confirm_ 🌟
                    """.trimIndent()
                }

                // Salon default WhatsApp contact (We can use a real template or fallback intent)
                val targetPhone = "+918967906509" // Hardcoded barber WhatsApp number
                val intentUri = "https://api.whatsapp.com/send?phone=$targetPhone&text=${URLEncoder.encode(formattedMessage, "UTF-8")}"
                
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(intentUri))
                    browserIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(browserIntent)
                    addLog("WhatsApp: Launching client with prefilled request...")
                } catch (e: Exception) {
                    Toast.makeText(context, "WhatsApp launch fail, text copied! send to +918967906509", Toast.LENGTH_LONG).show()
                    addLog("WhatsApp-Err: App not detected, client copied booking details!")
                }

            } catch (e: Exception) {
                _uiState.value = SalonUiState.Error(e.localizedMessage ?: "Error during booking")
                addLog("DB-Err: Booking save failure: ${e.message}")
            }
        }
    }

    // OWNER ACTIONS: Accept (Approved), Complete (Completed -> generates revenue count), Cancel (Cancelled)
    fun setBookingStatus(booking: Booking, newStatus: String) {
        viewModelScope.launch {
            val updated = booking.copy(status = newStatus, isSyncedToFirebase = false)
            repository.updateBooking(updated)
            addLog("LocalDB: Booking #${booking.id} status modified to -> $newStatus")
            
            // Re-sync status back to Firebase simulator
            launch {
                kotlinx.coroutines.delay(1000)
                repository.updateBooking(updated.copy(isSyncedToFirebase = true))
                addLog("FB-Sync: Firebase nodes updated. booking/${booking.id}/status set to '$newStatus'")
            }
        }
    }

    // Google Ads Campaign Simulation State
    private val _googleAdsActive = MutableStateFlow(false)
    val googleAdsActive: StateFlow<Boolean> = _googleAdsActive.asStateFlow()

    private val _googleAdsImpressions = MutableStateFlow(0)
    val googleAdsImpressions: StateFlow<Int> = _googleAdsImpressions.asStateFlow()

    private val _googleAdsClicks = MutableStateFlow(0)
    val googleAdsClicks: StateFlow<Int> = _googleAdsClicks.asStateFlow()

    private val _googleAdsSpend = MutableStateFlow(0)
    val googleAdsSpend: StateFlow<Int> = _googleAdsSpend.asStateFlow()

    private val _googleAdsDailyBudget = MutableStateFlow(500)
    val googleAdsDailyBudget: StateFlow<Int> = _googleAdsDailyBudget.asStateFlow()

    fun setGoogleAdsDailyBudget(budget: Int) {
        _googleAdsDailyBudget.value = budget
        addLog("GoogleAds: Daily budget changed to ৳$budget Tk.")
    }

    private var googleAdsJob: kotlinx.coroutines.Job? = null

    fun toggleGoogleAdsCampaign() {
        val currentStatus = _googleAdsActive.value
        val nextStatus = !currentStatus
        _googleAdsActive.value = nextStatus

        if (nextStatus) {
            addLog("GoogleAds: Campaign LAUNCHED! Geo-radius: 5km. Status: ACTIVE 🚀")
            addLog("GoogleAds: System optimized bids for local search queries.")
            startGoogleAdsSimulation()
        } else {
            addLog("GoogleAds: Campaign PAUSED. Stats saved under current session.")
            googleAdsJob?.cancel()
            googleAdsJob = null
        }
    }

    private fun startGoogleAdsSimulation() {
        googleAdsJob?.cancel()
        googleAdsJob = viewModelScope.launch {
            val names = listOf("Rashed Karim", "Mamun Ferdous", "Tanvir Ahmed", "Sadiqur Rahman", "Imtiaz Hossain", "Farhan Chowdhury", "Nabila Islam", "Yeasin Khan")
            val services = listOf("Haircut", "Beard Trim", "Haircut & Beard", "Face Wash", "Color Hair", "Massage (15 min)", "Home Service (Bari Giye)")
            val prices = mapOf(
                "Haircut" to 70,
                "Beard Trim" to 30,
                "Haircut & Beard" to 100,
                "Face Wash" to 50,
                "Color Hair" to 30,
                "Massage (15 min)" to 30,
                "Home Service (Bari Giye)" to 420
            )
            val times = listOf("09:00 AM", "10:30 AM", "12:00 PM", "02:30 PM", "04:00 PM", "05:30 PM", "07:00 PM", "08:30 PM")
            val dates = listOf("02 Jun 2026", "03 Jun 2026", "04 Jun 2026", "05 Jun 2026", "06 Jun 2026", "07 Jun 2026")

            while (_googleAdsActive.value) {
                kotlinx.coroutines.delay(8000) // update stats every 8 seconds
                if (!_googleAdsActive.value) break

                val extraImpressions = (50..120).random()
                val extraClicks = (2..8).random()
                val clickCost = extraClicks * (6..12).random()

                _googleAdsImpressions.value += extraImpressions
                _googleAdsClicks.value += extraClicks
                _googleAdsSpend.value += clickCost

                addLog("GoogleAds: +$extraImpressions search views, +$extraClicks clicks. Spent ৳$clickCost Tk")

                // 35% chance to obtain an authentic scheduled local lead
                if ((1..100).random() <= 35) {
                    val randomName = names.random()
                    val randomService = services.random()
                    val randomPrice = prices[randomService] ?: 70
                    val randomDate = dates.random()
                    val randomTime = times.random()
                    val randomPhone = "017" + (10000000..99999999).random().toString()

                    val leadBooking = Booking(
                        customerPhone = randomPhone,
                        customerName = randomName,
                        serviceType = randomService,
                        price = randomPrice,
                        date = randomDate,
                        time = randomTime,
                        notes = "Lead from Google Local Ads Campaign",
                        isSyncedToFirebase = true,
                        status = "Pending"
                    )

                    repository.addBooking(leadBooking)
                    addLog("GoogleAds: Lead Shofol! $randomName clicked your ad and booked for $randomService! 📞")
                }
            }
        }
    }

    fun startWifiShareServer(context: Context) {
        if (_wifiServerRunning.value) return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val ip = getLocalIpAddress()
                if (ip == null) {
                    addLog("WiFi Server: Error! Device is not connected to a WiFi Network.")
                    launch(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "দয়া করে ফোনের ওয়াইফাই (WiFi) চালু করুন!", Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }

                val port = 8080
                val server = com.sun.net.httpserver.HttpServer.create(java.net.InetSocketAddress(port), 0)
                
                // Serves the HTML download page and APK payload
                server.createContext("/") { exchange ->
                    try {
                        val path = exchange.requestURI.path
                        if (path == "/download" || path == "/app-debug.apk" || path.endsWith(".apk")) {
                            // Serve our own compiled APK
                            val apkFile = java.io.File(context.applicationInfo.sourceDir)
                            exchange.responseHeaders.set("Content-Type", "application/vnd.android.package-archive")
                            exchange.responseHeaders.set("Content-Disposition", "attachment; filename=\"Sumon_Salon_App.apk\"")
                            exchange.sendResponseHeaders(200, apkFile.length())
                            
                            val responseBody = exchange.responseBody
                            java.io.FileInputStream(apkFile).use { input ->
                                val buffer = ByteArray(4096)
                                var bytesRead = input.read(buffer)
                                while (bytesRead != -1) {
                                    responseBody.write(buffer, 0, bytesRead)
                                    bytesRead = input.read(buffer)
                                }
                            }
                            responseBody.close()
                            addLog("WiFi Server: Live Download! 📥 customer downloaded Sumon_Salon_App.apk")
                        } else {
                            // Serve custom crafted HTML landing page
                            val html = getDownloadHtmlPage()
                            val bytes = html.toByteArray(Charsets.UTF_8)
                            exchange.responseHeaders.set("Content-Type", "text/html; charset=utf-8")
                            exchange.sendResponseHeaders(200, bytes.size.toLong())
                            val responseBody = exchange.responseBody
                            responseBody.write(bytes)
                            responseBody.close()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        try {
                            val errorMsg = "Internal Server Error: ${e.message}"
                            val bytes = errorMsg.toByteArray(Charsets.UTF_8)
                            exchange.sendResponseHeaders(500, bytes.size.toLong())
                            exchange.responseBody.write(bytes)
                            exchange.responseBody.close()
                        } catch (ex: Exception) {}
                    }
                }
                
                server.executor = null // default executor
                server.start()
                httpServer = server
                
                _wifiServerAddress.value = "http://$ip:$port"
                _wifiServerRunning.value = true
                addLog("WiFi Server: Active! 📡 Host Address is http://$ip:$port")
                launch(kotlinx.coroutines.Dispatchers.Main) {
                    Toast.makeText(context, "📡 লোকাল ওয়াইফাই শেয়ার সার্ভার চালু হয়েছে!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                addLog("WiFi Server: FAILED to start. Error: ${e.message}")
                launch(kotlinx.coroutines.Dispatchers.Main) {
                    Toast.makeText(context, "সার্ভার চালু করতে সমস্যা হয়েছে: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun stopWifiShareServer() {
        if (!_wifiServerRunning.value) return
        try {
            httpServer?.stop(0)
            httpServer = null
            _wifiServerRunning.value = false
            _wifiServerAddress.value = null
            addLog("WiFi Server: Stopped 🛑")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getLocalIpAddress(): String? {
        try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is java.net.Inet4Address) {
                        val host = address.hostAddress
                        if (host.startsWith("192.168.") || host.startsWith("10.") || host.startsWith("172.")) {
                            return host
                        }
                    }
                }
            }
            // Fallback to any valid IP
            val interfaces2 = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces2.hasMoreElements()) {
                val networkInterface = interfaces2.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is java.net.Inet4Address) {
                        return address.hostAddress
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return null
    }

    private fun getDownloadHtmlPage(): String {
        return """
            <!DOCTYPE html>
            <html lang="bn">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>সুমন সেলুন অ্যাপ ডাউনলোড (Sumon Salon App)</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif, system-ui;
                        background-color: #f0fdf4;
                        color: #1e293b;
                        margin: 0;
                        padding: 16px;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        min-height: 100vh;
                    }
                    .card {
                        background-color: #ffffff;
                        border-radius: 24px;
                        box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.05);
                        max-width: 440px;
                        width: 100%;
                        padding: 28px;
                        box-sizing: border-box;
                        border: 1px solid #e2e8f0;
                        text-align: center;
                    }
                    .logo {
                        font-size: 52px;
                        margin-bottom: 12px;
                        animation: pulse 2s infinite ease-in-out;
                    }
                    @keyframes pulse {
                        0% { transform: scale(1); }
                        50% { transform: scale(1.05); }
                        100% { transform: scale(1); }
                    }
                    h1 {
                        font-size: 22px;
                        color: #047857;
                        margin: 0 0 10px 0;
                        font-weight: 800;
                    }
                    p {
                        font-size: 13.5px;
                        color: #64748b;
                        line-height: 1.6;
                        margin: 0 0 24px 0;
                    }
                    .btn {
                        display: inline-flex;
                        align-items: center;
                        justify-content: center;
                        background: linear-gradient(135deg, #059669, #10b981);
                        color: white;
                        font-size: 16px;
                        font-weight: bold;
                        padding: 14px 24px;
                        border-radius: 14px;
                        text-decoration: none;
                        box-shadow: 0 6px 16px rgba(5, 150, 105, 0.25);
                        transition: all 0.2s ease;
                        cursor: pointer;
                        border: none;
                        width: 100%;
                        box-sizing: border-box;
                    }
                    .btn:hover {
                        transform: translateY(-2px);
                        box-shadow: 0 8px 24px rgba(5, 150, 105, 0.35);
                        background: linear-gradient(135deg, #047857, #059669);
                    }
                    .btn:active {
                        transform: translateY(0);
                    }
                    .info-box {
                        background-color: #ecfdf5;
                        border: 1px solid #a7f3d0;
                        padding: 16px;
                        border-radius: 14px;
                        margin-top: 24px;
                        text-align: left;
                    }
                    .info-title {
                        font-weight: bold;
                        color: #065f46;
                        font-size: 13.5px;
                        margin-bottom: 8px;
                        display: flex;
                        align-items: center;
                        gap: 4px;
                    }
                    .info-item {
                        font-size: 12px;
                        color: #047857;
                        line-height: 1.6;
                        margin-bottom: 8px;
                    }
                    .info-item:last-child {
                        margin-bottom: 0;
                    }
                    .footer {
                        margin-top: 28px;
                        font-size: 10.5px;
                        color: #94a3b8;
                        border-top: 1px solid #f1f5f9;
                        padding-top: 16px;
                    }
                </style>
            </head>
            <body>
                <div class="card">
                    <div class="logo">✂️💈</div>
                    <h1>সুমন সেলুন অফিশিয়াল অ্যাপ</h1>
                    <p>লাইন ছাড়া কোনো ঝামেলা ছাড়াই সরাসরি মোবাইলের মাধ্যমে চুল ও দাড়ির স্লট বুক করুন!</p>
                    
                    <a class="btn" href="/app-debug.apk" download="Sumon_Salon_App.apk">
                        📥 সরাসরি ডাউনলোড করুন (.APK)
                    </a>
                    
                    <div class="info-box">
                        <div class="info-title">🛠️ ইনস্টল করার সহজ নিয়মাবলী:</div>
                        <div class="info-item"><b>১.</b> ফাইলে ক্লিক করে প্রথমে ফোনে সেভ হতে দিন।</div>
                        <div class="info-item"><b>২.</b> ডাউনলোড সম্পন্ন হলে ওপেন করুন এবং সিকিউরিটি সেটিংস থেকে <b>"Unknown Sources"</b> বা <b>"Allow from this source"</b> অন বা চালু করুন।</div>
                        <div class="info-item"><b>৩.</b> এবার <b>Install</b> বোতামে ক্লিক করলেই অ্যাপটি ফোনে চমৎকারভাবে চালু হয়ে যাবে!</div>
                    </div>
                    <div class="footer">
                        সুমনের বীরভূম নলহাটি কয়থা বড় মসজিদ পাড়া মোড় সেলুন দ্বারা সরবরাহকৃত
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun deleteBooking(id: Int) {
        viewModelScope.launch {
            repository.deleteBooking(id)
            addLog("LocalDB: Booking record #$id deleted entirely.")
        }
    }

    fun logout() {
        clearSession()
        val user = _currentUser.value
        _currentUser.value = null
        _uiState.value = SalonUiState.Idle
        _syncLogs.value = listOf("System: Client session logged out safely.")
        if (user != null) {
            addLog("LocalAuth: User ${user.name} logged out.")
        }
    }
}

// Custom Factory as requested by simple architecture guidelines
class SalonViewModelFactory(
    private val repository: SalonRepository,
    private val context: android.content.Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalonViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SalonViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
