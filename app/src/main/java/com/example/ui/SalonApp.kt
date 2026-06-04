package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Booking
import com.example.data.User
import com.example.ui.theme.*
import java.util.Calendar
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import android.graphics.Typeface


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalonApp(viewModel: SalonViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val bookings by viewModel.bookingsStream.collectAsStateWithLifecycle()
    val syncLogs by viewModel.syncLogs.collectAsStateWithLifecycle()
    val totalEarnings by viewModel.totalEarningsStream.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    val context = LocalContext.current
    var showExitAppDialog by remember { mutableStateOf(false) }

    if (currentUser != null) {
        androidx.activity.compose.BackHandler {
            showExitAppDialog = true
        }
    }

    if (showExitAppDialog) {
        AlertDialog(
            onDismissRequest = { showExitAppDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Exit App",
                    tint = BentoPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "অ্যাপ বন্ধ করতে চান?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "আপনি কি সুমনের সেলুন বুকিং অ্যাপ থেকে সাময়িকভাবে প্রস্থান করতে চান, নাকি লগআউট করতে চান?",
                        fontSize = 13.sp,
                        color = BentoMutedText,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💡 প্রস্থান করলে আপনার বুকিং বা সেশন তথ্য ডিলিট হবে না। যেকোনো সময় আবার সরাসরি বুকিং পেজে প্রবেশ করতে পারবেন।",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            showExitAppDialog = false
                            val activity = context as? androidx.activity.ComponentActivity
                            activity?.moveTaskToBack(true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.1f)
                    ) {
                        Text("প্রস্থান (Exit)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            showExitAppDialog = false
                            viewModel.logout()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Text("লগআউট", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitAppDialog = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "বাতিল করুন (Keep Open)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            tonalElevation = 6.dp
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE2F4F5), // Glowing soft teal pastel
                        Color(0xFFEAF1FA), // Warm soft blue pastel
                        BentoBg            // Flat background finish
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                // Understated bottom navigation and cloud indicator bar (MD3 Style)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    color = Color(0xE6FFFFFF), // iOS glassmorphic blur look
                    tonalElevation = 8.dp,
                    border = BorderStroke(1.dp, Color(0x33006A6A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (currentUser != null) SyncGreen else Color.Gray)
                            )
                            Text(
                                text = if (currentUser != null) "Firebase Server Connected" else "Cloud Sync Connection Idle",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoTextDark
                            )
                        }
                        
                        if (currentUser != null) {
                            Text(
                                text = "Active: ${currentUser?.name}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary,
                                modifier = Modifier.testTag("current_user_label")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color.Transparent)
            ) {
            AnimatedContent(
                targetState = currentUser,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { user ->
                if (user == null) {
                    LoginRegisterView(viewModel = viewModel)
                } else if (user.role == "Barber") {
                    BarberAdminDashboard(
                        currentUser = user,
                        bookings = bookings,
                        totalEarnings = totalEarnings,
                        syncLogs = syncLogs,
                        viewModel = viewModel,
                        context = context
                    )
                } else {
                    CustomerBookingDashboard(
                        currentUser = user,
                        bookings = bookings,
                        syncLogs = syncLogs,
                        viewModel = viewModel,
                        context = context
                    )
                }
            }
        }
    }
    }
}

// ----------------------------------------------------
// 1. LOGIN & AUTORISIKSION SCREEN (AUTHORIZATION)
// ----------------------------------------------------
@Composable
fun LoginRegisterView(viewModel: SalonViewModel) {
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var showGooglePicker by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val stateLog by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Large Bento Styled Hero Banner Image
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .border(1.5.dp, BentoPrimary, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_salon_banner),
                contentDescription = "Sumon Salun Banner Picture",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Bento Styled Header Frame
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(BentoContainerTeal)
                .border(2.dp, BentoPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_salon_logo),
                contentDescription = "Salon Logo Image",
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SUMON SALUN",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = BentoPrimary,
            textAlign = TextAlign.Center,
            letterSpacing = 1.2.sp
        )
        Text(
            text = "বীরভূম নলহাটি কয়থা বড় মসজিদ মোড় সেলুন",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = BentoTextDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = "Elegance & Professional Hair Styling",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = BentoMutedText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Form Card (Styled as White Crisp Bento grid block)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (isSignUp) "Chorkhorir Account / Register" else "Log In Profile",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoPrimary
                )

                if (isSignUp) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Apnar Naam (Full Name)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = BentoPrimary) },
                        modifier = Modifier.fillMaxWidth().testTag("name_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoPrimary,
                            unfocusedBorderColor = Color(0xFFE1E3E3)
                        )
                    )
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 11) phone = it },
                    label = { Text("WhatsApp / Mobile Number") },
                    placeholder = { Text("e.g. 017xxxxxxxx") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = BentoPrimary) },
                    modifier = Modifier.fillMaxWidth().testTag("phone_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoPrimary,
                        unfocusedBorderColor = Color(0xFFE1E3E3)
                    )
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it },
                    label = { Text("Security PIN Code") },
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = BentoPrimary) },
                    modifier = Modifier.fillMaxWidth().testTag("pin_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoPrimary,
                        unfocusedBorderColor = Color(0xFFE1E3E3)
                    )
                )

                Button(
                    onClick = {
                        viewModel.loginOrSignUp(phone, name, pin, isSignUp) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_login_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    if (stateLog is SalonUiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text(
                            text = if (isSignUp) "Account Khulun (Register)" else "Salon a Probesh (Enter)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE1E3E3))
                    Text(
                        text = "অথবা (OR)",
                        fontSize = 11.sp,
                        color = BentoMutedText,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE1E3E3))
                }

                // Beautifully designed official 4-color Google Authenticator Button
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showGooglePicker = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("google_login_button"),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFDCDCDC)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF333333))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val d = size.width
                                val r = d / 2f
                                val strokeW = d * 0.22f
                                
                                drawArc(
                                    color = Color(0xFFEA4335), // Red top section
                                    startAngle = 180f,
                                    sweepAngle = 90f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                                )
                                drawArc(
                                    color = Color(0xFFFBBC05), // Yellow left section
                                    startAngle = 90f,
                                    sweepAngle = 90f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                                )
                                drawArc(
                                    color = Color(0xFF34A853), // Green bottom section
                                    startAngle = 0f,
                                    sweepAngle = 90f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                                )
                                drawArc(
                                    color = Color(0xFF4285F4), // Blue right section
                                    startAngle = 270f,
                                    sweepAngle = 90f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Google / Gmail দিয়ে প্রবেশ করুন",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Color(0xFF3C4043)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSignUp) "Ager ID ase?" else "Notun Account lagbe?",
                        fontSize = 13.sp,
                        color = BentoMutedText
                    )
                    TextButton(onClick = { isSignUp = !isSignUp }) {
                        Text(
                            text = if (isSignUp) "Login Korun" else "Khulun (Sign Up)",
                            color = BentoPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Show the beautiful Google Account picker dialog
        if (showGooglePicker) {
            GoogleAccountPickerDialog(
                onDismiss = { showGooglePicker = false },
                onSelectAccount = { email, displayName ->
                    showGooglePicker = false
                    viewModel.loginWithGoogle(email, displayName) { success, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Demo login credentials bento tile (With instant one-tap automatic login buttons)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = BentoContainerTeal),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = BentoPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "One-Tap Auto Login / Tester Shortcuts:", 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 12.sp, 
                        color = BentoPrimary
                    )
                }
                
                Surface(
                    onClick = {
                        phone = "8967906509"
                        pin = "1234"
                        isSignUp = false
                        viewModel.loginOrSignUp("8967906509", "", "1234", false) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    color = Color.White.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auto_login_barber")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BentoPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sumon Barber (Owner/Admin: 8967906509)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                        }
                        Text("TAP TO ENTER ➔", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = BentoPrimary)
                    }
                }

                Surface(
                    onClick = {
                        phone = "01711111111"
                        pin = "1234"
                        isSignUp = false
                        viewModel.loginOrSignUp("01711111111", "", "1234", false) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    color = Color.White.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auto_login_customer")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BentoPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Asim (Test Client/Customer)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                        }
                        Text("TAP TO ENTER ➔", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = BentoPrimary)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 2. CLIENT BOOKING DASHBOARD (BENTO DESIGN)
// ----------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerBookingDashboard(
    currentUser: User,
    bookings: List<Booking>,
    syncLogs: List<String>,
    viewModel: SalonViewModel,
    context: Context
) {
    val selectedService by viewModel.selectedService.collectAsStateWithLifecycle()
    val selectedPrice by viewModel.selectedPrice.collectAsStateWithLifecycle()
    val isDiscountActive = viewModel.isOfferActive()

    var dateString by remember { mutableStateOf("02 Jun 2026") }
    var timeString by remember { mutableStateOf("11:30 AM") }
    var extraNotes by remember { mutableStateOf("") }

    var showBookingConfirmationModal by remember { mutableStateOf(false) }
    var lastSubmittedService by remember { mutableStateOf("") }
    var lastSubmittedDate by remember { mutableStateOf("") }
    var lastSubmittedTime by remember { mutableStateOf("") }
    var lastSubmittedPrice by remember { mutableStateOf(0) }
    var lastSubmittedNotes by remember { mutableStateOf("") }
    
    val calendar = Calendar.getInstance()
    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            dateString = "$dayOfMonth ${monthNames[month]} $year"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = android.app.TimePickerDialog(
        context,
        { _, hour, minute ->
            val formatStr = if (hour >= 12) "PM" else "AM"
            val displayHour = if (hour == 0 || hour == 12) 12 else hour % 12
            val minStr = if (minute < 10) "0$minute" else "$minute"
            timeString = "$displayHour:$minStr $formatStr"
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header (Bento Grid design)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome to",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoMutedText,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Sumon Salun",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BentoTextDark,
                    letterSpacing = (-0.5).sp
                )
            }
            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BentoContainerTeal)
                    .testTag("logout_button")
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = BentoPrimary)
            }
        }

        // --- REALISTIC SALON HERO PHOTO CARD (ASOL IMAGE) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface)
        ) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.img_salon_hero_1780421131430),
                    contentDescription = "Realistic photo of Sumon Salon Shop",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SyncGreen)
                        )
                        Text(
                            text = "PREMIUM GROOMING LIVE AT NALHATI, BIRBHUM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = "Sumon Professional Barber Salon",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "Experience high-quality haircuts, beard trimming, styling, & refreshing facials with top-grade local professionals.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoMutedText,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // --- 10% FLAT APP DISCOUNT OFFERS BANNER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (isDiscountActive) Color(0xFFD4AC0D) else Color(0xFFBDC3C7),
                    shape = RoundedCornerShape(16.dp)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDiscountActive) Color(0xFFFEF9E7) else Color(0xFFF2F4F4)
            )
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Offer Banner",
                    tint = if (isDiscountActive) Color(0xFFD4AC0D) else Color(0xFF7F8C8D),
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = if (isDiscountActive) "💥 সুমনের ধামাকা অফার: 10% FLAT App Discount! (সীমিত অফার)" else "📢 সুমনের সেলুন আপডেট এবং বুকিং",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDiscountActive) Color(0xFF7D6608) else Color(0xFF34495E)
                    )
                    Text(
                        text = if (isDiscountActive) {
                            "অ্যাপ দিয়ে বুক করলেই প্রতিটি সেবায় পাচ্ছেন ১০% সরাসরি ছাড়। নিচের দামগুলো ডিসকাউন্টসহ দেখানো হয়েছে! (অফার ১ মাসের জন্য সীমিত)"
                        } else {
                            "১ মাসের সীমিত অফারটি সফলভাবে শেষ হয়েছে। এখন স্বাভাবিক সার্ভিস মূল্য প্রযোজ্য। সহজ উপায়ে লাইভ সিরিয়াল বুকিং করুন!"
                        },
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDiscountActive) Color(0xFF7E5109) else Color(0xFF7F8C8D)
                    )
                }
            }
        }

        // --- ASYMMETRICAL BENTO GRID GRID STRUCTURE ---
        Text(
            text = "Select Service & Price (Kheroch):",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BentoTextDark,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        val haptic = LocalHapticFeedback.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Primary Bento card: Haircut (Spans full height of the Row block)
            val isHaircutSelected = selectedService == "Haircut"
            Card(
                modifier = Modifier
                    .weight(1.3f)
                    .height(138.dp)
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.selectService("Haircut") 
                    }
                    .border(
                        width = if (isHaircutSelected) 3.dp else 1.dp,
                        color = if (isHaircutSelected) BentoPrimary else Color(0x33006A6A),
                        shape = RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isHaircutSelected) BentoPrimary else Color(0xD9FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isHaircutSelected) 6.dp else 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isHaircutSelected) Color.White.copy(alpha = 0.2f) else BentoContainerTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCut,
                                contentDescription = "Haircut",
                                tint = if (isHaircutSelected) Color.White else BentoPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        
                        // Premium Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isHaircutSelected) Color(0xFFFFB300) else Color(0xFF6A1B9A).copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isHaircutSelected) "POPULAR" else "HOT 🔥",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isHaircutSelected) Color(0xFF003333) else Color(0xFF4A008A)
                            )
                        }
                    }
                    
                    Column {
                        Text(
                            text = "💇‍♂️ Haircut",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isHaircutSelected) Color.White else BentoTextDark
                        )
                        Text(
                            text = if (isDiscountActive) "Chul (Original ৳70)" else "Chul (Haircut)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHaircutSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isDiscountActive) "৳63" else "৳70",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isHaircutSelected) Color.White else BentoPrimary
                            )
                            if (isDiscountActive) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳70",
                                    fontSize = 11.sp,
                                    style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                    color = if (isHaircutSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            // 2. Secondary Stacked Bento card list (Beard Trim & Combo special items)
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .height(138.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Beard trim Bento card (Row span 1)
                val isBeardSelected = selectedService == "Beard Trim"
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.selectService("Beard Trim") 
                        }
                        .border(
                            width = if (isBeardSelected) 3.dp else 1.dp,
                            color = if (isBeardSelected) BentoPrimary else Color(0x33006A6A),
                            shape = RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBeardSelected) BentoPrimary else Color(0xD9FFFFFF)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isBeardSelected) 4.dp else 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🧔 Beard",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isBeardSelected) Color.White else BentoTextDark
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isBeardSelected) Color.White.copy(alpha = 0.2f) else Color(0xFFEBF5FB))
                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                ) {
                                    Text("NEW", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = if (isBeardSelected) Color.White else Color(0xFF2980B9))
                                }
                            }
                            Text(
                                text = "Dari Katla",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isBeardSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isDiscountActive) "৳27" else "৳30",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isBeardSelected) Color.White else BentoPrimary
                            )
                            if (isDiscountActive) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳30",
                                    fontSize = 10.sp,
                                    style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                    color = if (isBeardSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                                )
                            }
                        }
                    }
                }

                // Combo Pack Bento Card (Row span 2)
                val isComboSelected = selectedService == "Haircut & Beard"
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.selectService("Haircut & Beard") 
                        }
                        .border(
                            width = if (isComboSelected) 3.dp else 1.dp,
                            color = if (isComboSelected) BentoPrimary else Color(0x33006A6A),
                            shape = RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isComboSelected) Color(0xFF0F4C81) else Color(0xD9FFFFFF)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isComboSelected) 4.dp else 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🎁 Combo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isComboSelected) Color.White else BentoTextDark
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE74C3C))
                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                ) {
                                    Text("OFFER", fontSize = 6.sp, fontWeight = FontWeight.Black, color = Color.White)
                                }
                            }
                            Text(
                                text = "Chul & Dari Combo",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isComboSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isDiscountActive) "৳90" else "৳100",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isComboSelected) Color.White else Color(0xFF0F4C81)
                            )
                            if (isDiscountActive) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳100",
                                    fontSize = 10.sp,
                                    style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                    color = if (isComboSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3. Bento card: Face Wash (Skincare)
            val isFaceWashSelected = selectedService == "Face Wash"
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.selectService("Face Wash") 
                    }
                    .border(
                        width = if (isFaceWashSelected) 3.dp else 1.dp,
                        color = if (isFaceWashSelected) BentoPrimary else Color(0x33006A6A),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .testTag("service_face_wash"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isFaceWashSelected) Color(0xFFE65100) else Color(0xD9FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isFaceWashSelected) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "💆‍♂️ Face Wash",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isFaceWashSelected) Color.White else BentoTextDark
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isFaceWashSelected) Color.White.copy(alpha = 0.2f) else Color(0xFFFEF9E7))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("GLOW", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = if (isFaceWashSelected) Color.White else Color(0xFFD4AC0D))
                            }
                        }
                        Text(
                            text = "Mukh Saf Spa",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFaceWashSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isDiscountActive) "৳45" else "৳50",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isFaceWashSelected) Color.White else Color(0xFFE65100)
                        )
                        if (isDiscountActive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "৳50",
                                fontSize = 10.sp,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                color = if (isFaceWashSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                            )
                        }
                    }
                }
            }

            // 4. Bento card: Color Hair
            val isColorSelected = selectedService == "Color Hair"
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.selectService("Color Hair") 
                    }
                    .border(
                        width = if (isColorSelected) 3.dp else 1.dp,
                        color = if (isColorSelected) BentoPrimary else Color(0x33006A6A),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .testTag("service_color_hair"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isColorSelected) Color(0xFF4A148C) else Color(0xD9FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isColorSelected) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🎨 Color Hair",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isColorSelected) Color.White else BentoTextDark
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isColorSelected) Color.White.copy(alpha = 0.2f) else Color(0xFFF5EEF8))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("COOL", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = if (isColorSelected) Color.White else Color(0xFF8E44AD))
                            }
                        }
                        Text(
                            text = "Chul Rang",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isColorSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isDiscountActive) "৳27" else "৳30",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isColorSelected) Color.White else Color(0xFF4A148C)
                        )
                        if (isDiscountActive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "৳30",
                                fontSize = 10.sp,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                color = if (isColorSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 5. Bento card: Massage (15 min)
            val isMassageSelected = selectedService == "Massage (15 min)"
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.selectService("Massage (15 min)") 
                    }
                    .border(
                        width = if (isMassageSelected) 3.dp else 1.dp,
                        color = if (isMassageSelected) BentoPrimary else Color(0x33006A6A),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .testTag("service_massage"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isMassageSelected) Color(0xFF00796B) else Color(0xD9FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isMassageSelected) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "💆 Head Massage",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isMassageSelected) Color.White else BentoTextDark
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isMassageSelected) Color.White.copy(alpha = 0.2f) else Color(0xFFE0F2F1))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("RELAX", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = if (isMassageSelected) Color.White else Color(0xFF004D40))
                            }
                        }
                        Text(
                            text = "15 Min Massage",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMassageSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isDiscountActive) "৳27" else "৳30",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isMassageSelected) Color.White else Color(0xFF00796B)
                        )
                        if (isDiscountActive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "৳30",
                                fontSize = 10.sp,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                color = if (isMassageSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                            )
                        }
                    }
                }
            }

            // 6. Bento card: Home Service (Bari Giye)
            val isHomeSelected = selectedService == "Home Service (Bari Giye)"
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.selectService("Home Service (Bari Giye)") 
                    }
                    .border(
                        width = if (isHomeSelected) 3.dp else 1.dp,
                        color = if (isHomeSelected) BentoPrimary else Color(0x33006A6A),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .testTag("service_home_visit"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isHomeSelected) Color(0xFF3F51B5) else Color(0xD9FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isHomeSelected) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🏠 Home Service",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isHomeSelected) Color.White else BentoTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Bari Giye Sheba",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHomeSelected) Color.White.copy(alpha = 0.8f) else BentoMutedText
                        )
                    }
                    Row(
                        modifier = Modifier.weight(0.8f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isDiscountActive) "৳378" else "৳420",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isHomeSelected) Color.White else Color(0xFF3F51B5)
                        )
                        if (isDiscountActive) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "৳420",
                                fontSize = 9.sp,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                color = if (isHomeSelected) Color.White.copy(alpha = 0.6f) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // --- REALISTIC SERVICE PREVIEWS & STYLE GALLERY (ASOL CHOBI SHOWCASE) ---
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Realistic Service Previews (Asol Chobi Showcase):",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BentoTextDark,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cut Showcase Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.selectService("Haircut") }
                    .border(
                        width = if (selectedService == "Haircut") 3.dp else 1.dp,
                        color = if (selectedService == "Haircut") BentoPrimary else Color(0xFFE1E3E3),
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_haircut_style_1780421145815),
                        contentDescription = "Haircut realistic styling",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Professional Hair Styling",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "Clean style premium skin-fade cut.",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoMutedText,
                            lineHeight = 13.sp
                        )
                    }
                }
            }

            // Face Wash Skincare Showcase Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.selectService("Face Wash") }
                    .border(
                        width = if (selectedService == "Face Wash") 3.dp else 1.dp,
                        color = if (selectedService == "Face Wash") BentoPrimary else Color(0xFFE1E3E3),
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_face_wash_1780421162806),
                        contentDescription = "Facial wash skincare realistic",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Skincare Face Treatment",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "Refreshing wash with cooling cream facial.",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoMutedText,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }

        // --- SUMON SALON 10-PHOTO REAL-STICK GALLERY ---
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "📸 সুমনের রিয়াল-লাইভ স্টাইল গ্যালারি (১০টি আসল চিত্র):",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BentoTextDark,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Text(
            text = "আমাদের দক্ষ সুমন ভাইয়ের হাতের নিখুঁত ১০টি ক্লাসিক কাটিং ও গ্রুমিং স্টাইলের আসল ছবি এবং বিবরণ দেখুন:",
            fontSize = 10.sp,
            color = BentoMutedText,
            lineHeight = 14.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Horizontal Lazy Row of 10 stylized photorealistic cards
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            // We define 10 real styles
            val stylesList = listOf(
                Triple("Skin Fade Cut", "নিখুঁত স্কিন ফেড স্টাইল, সাইড সুন্দরভাবে হালকা করা বেলুন কাট।", R.drawable.img_haircut_style_1780421145815),
                Triple("Charcoal Skincare Wash", "গভীর ময়লা পরিষ্কার করে ইনস্ট্যান্ট উজ্জ্বলতা ফিরিয়ে আনার ফেসওয়াশ।", R.drawable.img_face_wash_1780421162806),
                Triple("Royal Symmetrical Beard", "খুরের নিখুঁত ছাপে সুন্দর রাজকীয় দাড়ি শেপিং ও ট্রিম।", null),
                Triple("Sumon's Signature Cut", "সুমন ভাইয়ের বিশেষ ট্রেন্ডি হেয়ার কাট যা আপনার চেহারার সাথে মানানসই।", R.drawable.img_salon_hero_1780421131430),
                Triple("Premium Multi-Tone Color", "চুলের শতভাগ সুরক্ষাসহ আকর্ষণীয় ও স্থায়ী কালার স্টাইল।", null),
                Triple("Absolute Head Massage", "মানসিক চাপ ও ক্লান্তি দূর করতে ১৫ মিনিটের আরামদায়ক হেড ম্যাসাজ।", null),
                Triple("Classic Under-Cut crew", "নতুন প্রজন্মের পছন্দের ছিমছাম ট্রেন্ডি আন্ডারকাট স্টাইল।", R.drawable.img_haircut_style_1780421145815),
                Triple("Traditional Hot Towel Spa", "গরম ভাপ ও herbal অ্যারোমা ফেস ওয়াশ ট্রিম প্রিপারেশন।", R.drawable.img_face_wash_1780421162806),
                Triple("Festive Grooming Combo", "বিয়ে বা বিশেষ উৎসবে নিজেকে আকর্ষণীয় করতে সুমন ভাইয়ের সেরা সাজ।", R.drawable.img_salon_banner),
                Triple("Home Service Haircut", "বাড়ি বা বাসায় গিয়ে সুমন ভাইয়ের বিশেষ যত্নশীল ৪২০ টাকার নিখুঁত চুল কাটার সেবা।", null)
            )

            itemsIndexed(stylesList) { index, style ->
                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .height(210.dp)
                        .clickable {
                            // Automatically select appropriate service on click
                            when (index) {
                                0, 6 -> viewModel.selectService("Haircut")
                                1, 7 -> viewModel.selectService("Face Wash")
                                2 -> viewModel.selectService("Beard Trim")
                                3, 8 -> viewModel.selectService("Haircut & Beard")
                                4 -> viewModel.selectService("Color Hair")
                                5 -> viewModel.selectService("Massage (15 min)")
                                9 -> viewModel.selectService("Home Service (Bari Giye)")
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            Toast.makeText(context, "${style.first} selected! Scroll down to Book.", Toast.LENGTH_SHORT).show()
                        }
                        .border(
                            width = 1.dp,
                            color = Color(0xFFE5E7E9),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Image layer
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(105.dp)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                        colors = listOf(Color(0xFFEAECEE), Color(0xFFD5DBDB))
                                    )
                                )
                        ) {
                            if (style.third != null) {
                                Image(
                                    painter = painterResource(id = style.third!!),
                                    contentDescription = style.first,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Dynamic vector composition to simulate missing photo beautifully
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = when (index) {
                                                2 -> Icons.Default.Face
                                                4 -> Icons.Default.Brush
                                                5 -> Icons.Default.Spa
                                                else -> Icons.Default.CameraAlt
                                            },
                                            contentDescription = style.first,
                                            tint = BentoPrimary.copy(alpha = 0.6f),
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Verified Style Photo",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoMutedText
                                        )
                                    }
                                }
                            }

                            // Index badge on image corner
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Photo #${index + 1}",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Text Details
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = style.first,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = style.second,
                                fontSize = 8.5.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoMutedText,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            Spacer(modifier = Modifier.weight(1f))
                            
                            // Pricing tag
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(BentoContainerTeal)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = when(index) {
                                            0, 6 -> "HAIR"
                                            1, 7 -> "SKIN"
                                            2 -> "BEARD"
                                            3, 8 -> "COMBO"
                                            4 -> "COLOR"
                                            5 -> "MASSAGE"
                                            else -> "HOME"
                                        },
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoPrimary
                                    )
                                }
                                
                                val originalPriceText = when (index) {
                                    0, 6 -> "৳70"
                                    1 -> "৳50"
                                    2, 4, 5 -> "৳30"
                                    3 -> "৳100"
                                    7 -> "৳50"
                                    8 -> "৳150"
                                    9 -> "৳420"
                                    else -> "৳30"
                                }
                                val discountPriceText = when (index) {
                                    0, 6 -> "৳63"
                                    1 -> "৳45"
                                    2, 4, 5 -> "৳27"
                                    3 -> "৳90"
                                    7 -> "৳45"
                                    8 -> "৳135"
                                    9 -> "৳378"
                                    else -> "৳27"
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isDiscountActive) discountPriceText else originalPriceText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BentoPrimary
                                    )
                                    if (isDiscountActive) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = originalPriceText,
                                            fontSize = 8.sp,
                                            style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // --- QUICK BOOKING SLOT / SELECTION TILE ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoBg)
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = BentoMutedText)
                        }
                        Column {
                            Text("Next Available Slot", fontSize = 11.sp, color = BentoMutedText, fontWeight = FontWeight.Bold)
                            Text("$dateString, $timeString", fontSize = 14.sp, color = BentoTextDark, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            datePickerDialog.show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoContainerTeal, contentColor = BentoPrimary),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("CHANGE", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                HorizontalDivider(color = Color(0xFFE1E3E3))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            timePickerDialog.show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoBg, contentColor = BentoTextDark),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoMutedText)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Time Pick", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedTextField(
                        value = extraNotes,
                        onValueChange = { extraNotes = it },
                        placeholder = { Text("Add instructions...", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(2f)
                            .height(44.dp)
                            .testTag("extra_notes_input"),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoPrimary,
                            unfocusedBorderColor = Color(0xFFE1E3E3),
                            unfocusedContainerColor = BentoBg,
                            focusedContainerColor = BentoBg
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                }
            }
        }

        // --- FEATURES / LOCATION BENTO GRID CHIPS (REQUIRED PICHER & LOCATION) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // First Chip: Best Luck Picher
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3EFED))
                    .border(1.dp, Color(0xFFE7E1DF), RoundedCornerShape(24.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = Color(0xFF855300),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Best Luck Picher",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191C1C)
                    )
                }
            }

            // Second Chip: Local Shop
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3EFED))
                    .border(1.dp, Color(0xFFE7E1DF), RoundedCornerShape(24.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = BentoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Local Salun Shop",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191C1C)
                    )
                }
            }
        }

        // --- CORE CTAS / QUICK ACTION BUTTON BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. WhatsApp floating send message
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.makeBooking(dateString, timeString, extraNotes, context)

                    // Show confirmation modal summarizing booking
                    lastSubmittedService = selectedService
                    lastSubmittedDate = dateString
                    lastSubmittedTime = timeString
                    val basePrice = selectedPrice
                    val hasDiscount = viewModel.isOfferActive()
                    val discountAmount = if (hasDiscount) (basePrice * 10) / 100 else 0
                    lastSubmittedPrice = basePrice - discountAmount
                    lastSubmittedNotes = extraNotes
                    showBookingConfirmationModal = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .height(54.dp)
                    .weight(1.2f),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Chat, contentDescription = "chat", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "WhatsApp", 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // 2. Full official save block
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.makeBooking(dateString, timeString, extraNotes, context)

                    // Show confirmation modal summarizing booking
                    lastSubmittedService = selectedService
                    lastSubmittedDate = dateString
                    lastSubmittedTime = timeString
                    val basePrice = selectedPrice
                    val hasDiscount = viewModel.isOfferActive()
                    val discountAmount = if (hasDiscount) (basePrice * 10) / 100 else 0
                    lastSubmittedPrice = basePrice - discountAmount
                    lastSubmittedNotes = extraNotes
                    showBookingConfirmationModal = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .height(54.dp)
                    .weight(1.8f)
                    .testTag("submit_booking_btn"),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.EventAvailable, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "BOOK FULL SALON",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Live Log terminal simulating real-time Firebase syncing
        LiveSyncLoggerPanel(logs = syncLogs)

        // Previous Booking History queue
        Text(
            text = "Your Bookings Queue (Amar History):",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = BentoTextDark,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        if (bookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kono bookings kora naie.\n(History is empty)",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = BentoMutedText
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                bookings.forEach { booking ->
                    BookingHistoryItem(
                        booking = booking,
                        isBarberMode = false,
                        onAction = { currentBooking, triggerStatus ->
                            viewModel.setBookingStatus(currentBooking, triggerStatus)
                        }
                    )
                }
            }
        }

        // Ratings & Feedbacks module
        CustomerFeedbackSection(viewModel = viewModel)

        // Sumon Salon Interactive Local AI Guide & Roadmap Chatbot
        SalonChatBotAssistant(viewModel = viewModel, modifier = Modifier.padding(vertical = 4.dp))

        // Interactive Ad promoting the Android application download
        AppDownloadAdCard()

        Spacer(modifier = Modifier.height(12.dp))

        // tailore-made local sharing and QR poster generator card
        ShareAppQrPanel(viewModel = viewModel)
        
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showBookingConfirmationModal) {
        AlertDialog(
            onDismissRequest = { showBookingConfirmationModal = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(40.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "বুকিং সফল হয়েছে! 🎉",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    border = BorderStroke(1.dp, Color(0xFFEEEEEE))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "আপনার বুকিংয়ের বিবরণী (Booking Summary):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoMutedText
                        )
                        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Sheba (Service):", fontSize = 12.sp, color = BentoMutedText)
                            Text(text = lastSubmittedService, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Date (Tarikh):", fontSize = 12.sp, color = BentoMutedText)
                            Text(text = lastSubmittedDate, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Time (Shomoy):", fontSize = 12.sp, color = BentoMutedText)
                            Text(text = lastSubmittedTime, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Price (Khoroch):", fontSize = 12.sp, color = BentoMutedText)
                            Text(text = "৳$lastSubmittedPrice Taka", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                        }

                        if (lastSubmittedNotes.isNotBlank() && lastSubmittedNotes != "No extra instructions") {
                            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 0.5.dp)
                            Column {
                                Text(text = "Notes (Bishesh Nirdesh):", fontSize = 11.sp, color = BentoMutedText)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = lastSubmittedNotes, fontSize = 12.sp, color = BentoTextDark, style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showBookingConfirmationModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_booking_success_btn")
                ) {
                    Text(text = "ঠিক আছে, ধন্যবাদ (OK, Thanks)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(26.dp),
            containerColor = Color.White
        )
    }
}

// ----------------------------------------------------
// 3. BARBER ADMIN DASHBOARD (SUMON OWNER DESK)
// ----------------------------------------------------
@Composable
fun BarberAdminDashboard(
    currentUser: User,
    bookings: List<Booking>,
    totalEarnings: Int,
    syncLogs: List<String>,
    viewModel: SalonViewModel,
    context: Context
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcomes and Logout header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Owner Desk Panel",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoPrimary,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Sumon Saloon Administration Console",
                    fontSize = 12.sp,
                    color = BentoMutedText
                )
            }
            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BentoContainerTeal)
                    .testTag("admin_logout_button")
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = BentoPrimary)
            }
        }

        // Stats Bento Grid Block (Representing earnings/revenue counts)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = BentoPrimary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MOT UPORJAN / TOTAL EARNINGS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary,
                        letterSpacing = 1.sp
                    )
                }
                
                Text(
                    text = "৳ $totalEarnings Taka",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = BentoPrimary
                )

                val completedCount = bookings.count { it.status == "Completed" }
                val activeCount = bookings.count { it.status == "Pending" || it.status == "Approved" }

                HorizontalDivider(color = Color(0xFFE1E3E3), modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Active Queue", fontSize = 11.sp, color = BentoMutedText)
                        Text("$activeCount client(s)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Completed", fontSize = 11.sp, color = BentoMutedText)
                        Text("$completedCount client(s)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SyncGreen)
                    }
                }
            }
        }

        // Sync logs panel (Simulates cloud servers update queue)
        LiveSyncLoggerPanel(logs = syncLogs)

        // Google Local Ads Campaign simulation block
        GoogleAdsTrackerView(viewModel = viewModel)

        // Appointment Calendar view block
        AdminCalendarView(bookings = bookings, viewModel = viewModel)

        // Daily client history and revenue stats
        DailyClientHistoryView(bookings = bookings)

        // Queue requests headers
        Text(
            text = "Barber Inbox / Live Client Queue:",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = BentoTextDark,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        if (bookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kono client booked queue naie.\n(Inbox Queue is empty)",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = BentoMutedText
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                bookings.forEach { booking ->
                    BookingHistoryItem(
                        booking = booking,
                        isBarberMode = true,
                        onAction = { currentBooking, triggerStatus ->
                            viewModel.setBookingStatus(currentBooking, triggerStatus)
                        }
                    )
                }
            }
        }

        // Live Feed of Customer Testimonials & Reviews
        CustomerFeedbackSection(viewModel = viewModel)

        // Promotion Ad Banner
        AppDownloadAdCard()
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun GoogleAdsTrackerView(viewModel: SalonViewModel) {
    val adsActive by viewModel.googleAdsActive.collectAsStateWithLifecycle()
    val impressions by viewModel.googleAdsImpressions.collectAsStateWithLifecycle()
    val clicks by viewModel.googleAdsClicks.collectAsStateWithLifecycle()
    val spend by viewModel.googleAdsSpend.collectAsStateWithLifecycle()
    val budget by viewModel.googleAdsDailyBudget.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F0FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = "Ads Network",
                            tint = Color(0xFF1A73E8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Google Local Ads Desk",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "Simulate active search campaigns",
                            fontSize = 10.sp,
                            color = BentoMutedText
                        )
                    }
                }

                // Status tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (adsActive) SyncGreen.copy(alpha = 0.15f) else Color(0xFFF1F3F4))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (adsActive) SyncGreen else Color.Gray)
                        )
                        Text(
                            text = if (adsActive) "RUNNING" else "PAUSED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (adsActive) Color(0xFF1E7E34) else Color.Gray
                        )
                    }
                }
            }

            Text(
                text = "Targeting local Google-searchers using keywords like 'Haircut near me', 'Sumon salon face wash', etc. on Google Maps Search Radius.",
                fontSize = 11.sp,
                color = BentoTextDark.copy(alpha = 0.8f),
                lineHeight = 14.sp
            )

            // Statistics boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Search Views", fontSize = 9.sp, color = BentoMutedText)
                        Text("$impressions", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Ad Clicks", fontSize = 9.sp, color = BentoMutedText)
                        Text("$clicks", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                    }
                }

                Card(
                    modifier = Modifier.weight(1.2f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Budget Spent", fontSize = 9.sp, color = BentoMutedText)
                        Text("৳$spend Tk", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                    }
                }
            }

            // Daily budget selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Daily Ad Limit: ৳$budget Tk",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(300, 500, 1000).forEach { amount ->
                        val isSel = budget == amount
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) BentoPrimary else Color(0xFFECEFF1))
                                .clickable { viewModel.setGoogleAdsDailyBudget(amount) }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "৳$amount",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else BentoMutedText
                            )
                        }
                    }
                }
            }

            // Toggling launching campaigns button
            Button(
                onClick = { viewModel.toggleGoogleAdsCampaign() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (adsActive) SystemRed else Color(0xFF1A73E8),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("google_ads_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (adsActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Campaign Action",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (adsActive) "PAUSE GOOGLE LOCAL ADS CAMPAIGN" else "LAUNCH GOOGLE LOCAL ADS ⚡",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (adsActive) {
                Text(
                    text = "🔔 Ad delivery is live around your salon! New simulated bookings will start appearing on scheduled dates under the client queue.",
                    fontSize = 9.5.sp,
                    color = Color(0xFF1B5E20),
                    lineHeight = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun AdminCalendarView(
    bookings: List<Booking>,
    viewModel: SalonViewModel
) {
    var selectedMonth by remember { mutableStateOf("Jun 2026") }
    var selectedDayNum by remember { mutableStateOf(2) }

    val displayDateString = String.format("%02d %s", selectedDayNum, selectedMonth)
    val dayBookings = bookings.filter { it.date == displayDateString }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = "Calendar view",
                        tint = BentoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Calendar Appointments Viz",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextDark
                    )
                }

                // Month Switcher Tab
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEEEEEE))
                        .padding(2.dp)
                ) {
                    listOf("Jun 2026", "Jul 2026").forEach { month ->
                        val isSel = selectedMonth == month
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color.White else Color.Transparent)
                                .clickable {
                                    selectedMonth = month
                                    selectedDayNum = 1
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = month,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) BentoPrimary else BentoMutedText
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing date: $displayDateString",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoPrimary
                )
                Text(
                    text = "${dayBookings.size} Slot(s)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BentoMutedText
                )
            }

            // Week banner headers
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { weekDay ->
                    Text(
                        text = weekDay,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoMutedText,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            val totalDays = if (selectedMonth == "Jun 2026") 30 else 31
            val startPadding = if (selectedMonth == "Jun 2026") 0 else 2
            val totalCells = totalDays + startPadding
            val rowsCount = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rowsCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNumber = cellIndex - startPadding + 1

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (dayNumber in 1..totalDays) {
                                    val isSelected = selectedDayNum == dayNumber
                                    val cellDateStr = String.format("%02d %s", dayNumber, selectedMonth)
                                    val hasBookings = bookings.any { it.date == cellDateStr }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when {
                                                    isSelected -> BentoPrimary
                                                    hasBookings -> BentoPrimary.copy(alpha = 0.08f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { selectedDayNum = dayNumber }
                                            .testTag("cal_day_${dayNumber}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dayNumber.toString(),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> Color.White
                                                    hasBookings -> BentoPrimary
                                                    else -> BentoTextDark
                                                }
                                            )

                                            if (hasBookings) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) Color.White else BentoPrimary)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFE1E3E3), modifier = Modifier.padding(vertical = 4.dp))

            // Appointments list on selected date
            Text(
                text = "Appointments on $displayDateString:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextDark,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            if (dayBookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No appointments booked on this date",
                        fontSize = 11.sp,
                        color = BentoMutedText
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayBookings.sortedBy { b -> b.time }.forEach { b ->
                        val statusColor = when (b.status) {
                            "Completed" -> SyncGreen
                            "Approved" -> BentoPrimary
                            "Cancelled" -> SystemRed
                            else -> Color(0xFFE67E22)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF7F9FA))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(statusColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = b.time,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = statusColor
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = b.customerName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoTextDark
                                    )
                                    Text(
                                        text = "${b.serviceType} • ৳${b.price} Tk",
                                        fontSize = 10.sp,
                                        color = BentoMutedText
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(statusColor.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = b.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyClientHistoryView(bookings: List<Booking>) {
    var expandedDate by remember { mutableStateOf<String?>(null) }
    
    // Group and sort bookings by date
    val groupedByDate = remember(bookings) { bookings.groupBy { it.date } }
    
    val sdf = remember { java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH) }
    val sortedDates = remember(groupedByDate) {
        groupedByDate.keys.sortedWith { d1, d2 ->
            try {
                val t1 = sdf.parse(d1)?.time ?: 0L
                val t2 = sdf.parse(d2)?.time ?: 0L
                t2.compareTo(t1) // Descending order: newest date at top
            } catch (e: Exception) {
                d1.compareTo(d2)
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(24.dp))
            .testTag("daily_client_history_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Title Header with Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Daily History",
                        tint = BentoPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "দৈনিক কাস্টমার হিসেব ও খতিয়ান",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "Daily Client History & Revenue Records",
                            fontSize = 10.sp,
                            color = BentoMutedText
                        )
                    }
                }
                
                // Total days recorded badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BentoPrimary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${sortedDates.size} Days Records",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPrimary
                    )
                }
            }

            HorizontalDivider(color = Color(0xFFE1E3E3), modifier = Modifier.padding(vertical = 2.dp))

            if (sortedDates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "কোনো দৈনিক হিসেব বা রেকর্ড নেই।",
                        fontSize = 12.sp,
                        color = BentoMutedText
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    sortedDates.forEach { dateStr ->
                        val dateBookings = groupedByDate[dateStr] ?: emptyList()
                        val totalClients = dateBookings.size
                        val completedClients = dateBookings.count { it.status == "Completed" }
                        val totalPriceOfCompleted = dateBookings.filter { it.status == "Completed" }.sumOf { it.price }
                        
                        val isExpanded = expandedDate == dateStr
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    border = BorderStroke(
                                        width = if (isExpanded) 1.5.dp else 1.dp,
                                        color = if (isExpanded) BentoPrimary else Color(0xFFEEEEEE)
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    expandedDate = if (isExpanded) null else dateStr
                                }
                                .testTag("daily_history_row_$dateStr"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isExpanded) BentoPrimary.copy(alpha = 0.02f) else Color(0xFFF8FAFC)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                // Master Summary Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dateStr,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoTextDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "মোট কাস্টমার: $totalClients",
                                                fontSize = 11.sp,
                                                color = BentoMutedText
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(3.dp)
                                                    .clip(CircleShape)
                                                    .background(BentoMutedText)
                                            )
                                            Text(
                                                text = "সেবা সম্পন্ন: $completedClients",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SyncGreen
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Daily Revenue Accent Box
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "৳ $totalPriceOfCompleted",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                color = BentoPrimary
                                            )
                                            Text(
                                                text = "Revenue",
                                                fontSize = 9.sp,
                                                color = BentoMutedText
                                            )
                                        }

                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = "Expand day logs",
                                            tint = BentoPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                // Expanded Mini List of Bookings for this Specific Day
                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = "$dateStr তারিখের বুকিং বিবরণী:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoPrimary,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        dateBookings.sortedBy { it.time }.forEach { booking ->
                                            val statusBadgeColor = when (booking.status) {
                                                "Completed" -> SyncGreen
                                                "Approved" -> BentoPrimary
                                                "Cancelled" -> SystemRed
                                                else -> Color(0xFFE67E22) // Pending Orange
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White)
                                                    .border(0.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // Time badge
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(BentoPrimary.copy(alpha = 0.08f))
                                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(
                                                            text = booking.time,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = BentoPrimary
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = booking.customerName,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = BentoTextDark
                                                            )
                                                            if (booking.notes.isNotBlank()) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Icon(
                                                                    imageVector = Icons.Default.Info,
                                                                    contentDescription = "Has notes",
                                                                    tint = Color(0xFFFBC02D),
                                                                    modifier = Modifier.size(11.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = "${booking.serviceType} • ৳${booking.price}",
                                                            fontSize = 10.sp,
                                                            color = BentoMutedText
                                                        )
                                                    }
                                                }

                                                // Status Indicator Badge
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(statusBadgeColor.copy(alpha = 0.12f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = when(booking.status) {
                                                            "Completed" -> "সম্পন্ন"
                                                            "Approved" -> "স্বীকৃত"
                                                            "Cancelled" -> "বাতিল"
                                                            else -> "অপেক্ষমান"
                                                        },
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = statusBadgeColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// CORE REUSABLE SUBCOMPONENTS & LOG PANELS
// ----------------------------------------------------

@Composable
fun LiveSyncLoggerPanel(logs: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF191C1C)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(SyncGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REALTIME FIREBASE DATABASE SYNCLOGGER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Icon(
                    Icons.Default.CloudSync,
                    contentDescription = null,
                    tint = BentoContainerTeal,
                    modifier = Modifier.size(16.dp)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 4.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                logs.forEach { log ->
                    Text(
                        text = log,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (log.contains("Err") || log.contains("fail")) SystemRed else if (log.contains("FB-") || log.contains("Firebase")) SyncGreen else Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun BookingHistoryItem(
    booking: Booking,
    isBarberMode: Boolean,
    onAction: (Booking, String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (booking.status == "Pending") BentoPrimary.copy(alpha = 0.4f) else Color(0xFFE1E3E3),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Price Tag and Service row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (booking.serviceType) {
                            "Haircut" -> Icons.Default.ContentCut
                            "Beard Trim" -> Icons.Default.Face
                            else -> Icons.Default.Verified
                        },
                        contentDescription = null,
                        tint = BentoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when(booking.serviceType) {
                            "Haircut" -> "Chul Cut (Haircut)"
                            "Beard Trim" -> "Dari Cut (Beard Trim)"
                            else -> "Combo (Hair & Beard)"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = BentoTextDark
                    )
                }
                Text(
                    text = "৳${booking.price} Tk",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = BentoPrimary
                )
            }

            // Customer Name, Date, Notes
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isBarberMode) {
                    Text(
                        text = "Client: ${booking.customerName} (${booking.customerPhone})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextDark
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = BentoMutedText, modifier = Modifier.size(12.dp))
                    Text(text = "${booking.date} | ${booking.time}", fontSize = 11.sp, color = BentoMutedText)
                }

                if (booking.notes.isNotBlank() && booking.notes != "No extra instructions") {
                    Text(
                        text = "Notes: \"${booking.notes}\"",
                        fontSize = 11.sp,
                        color = BentoMutedText.copy(alpha = 0.8f)
                    )
                }
            }

            // Sync Status Block & Status Tags row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (booking.isSyncedToFirebase) Icons.Default.CloudSync else Icons.Default.SyncProblem,
                        contentDescription = "Sync Status",
                        tint = if (booking.isSyncedToFirebase) SyncGreen else SystemRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (booking.isSyncedToFirebase) "Cloud Sync OK" else "Syncing to Firebase...",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (booking.isSyncedToFirebase) SyncGreen else SystemRed
                    )
                }

                // Styled Status tagging indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (booking.status) {
                                "Pending" -> BentoContainerTeal
                                "Approved" -> Color(0xFFD1E4FF)
                                "Completed" -> SyncGreen.copy(alpha = 0.15f)
                                "Cancelled" -> SystemRed.copy(alpha = 0.15f)
                                else -> Color.Gray.copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = booking.status.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when (booking.status) {
                            "Pending" -> BentoPrimary
                            "Approved" -> BentoOnContainerBlue
                            "Completed" -> SyncGreen
                            "Cancelled" -> SystemRed
                            else -> Color.Gray
                        }
                    )
                }
            }

            // Administrative Barber Owner action panel (Simulated directly on Customer side too for easy testing)
            if (booking.status == "Pending") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isBarberMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = BentoPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Simulate Owner Desk action for testing:",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onAction(booking, "Approved") },
                            modifier = Modifier.height(36.dp).weight(1.3f).testTag("accept_btn_${booking.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(if (isBarberMode) "Accept" else "Owner Accept ✔", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onAction(booking, "Completed") },
                            modifier = Modifier.height(36.dp).weight(1.5f).testTag("complete_btn_${booking.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = SyncGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(if (isBarberMode) "Completed" else "Mark Done 🏁", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onAction(booking, "Cancelled") },
                            modifier = Modifier.height(36.dp).weight(1f).testTag("cancel_btn_${booking.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = SystemRed, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Cancel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (booking.status == "Approved") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isBarberMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = BentoPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Simulate Owner Desk action for testing:",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                        }
                    }
                    Button(
                        onClick = { onAction(booking, "Completed") },
                        modifier = Modifier.fillMaxWidth().height(36.dp).testTag("complete_btn_approved_${booking.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = SyncGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isBarberMode) "Declare Completed (Add ৳${booking.price} Tk Revenue)" else "Mark Service Completed (Add ৳${booking.price} Tk) 🏁", 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerFeedbackSection(
    viewModel: SalonViewModel
) {
    val feedbacks by viewModel.feedbacksStream.collectAsStateWithLifecycle()
    var selectedServiceToRate by remember { mutableStateOf("Haircut") }
    var ratingChosen by remember { mutableStateOf(5) }
    var userComment by remember { mutableStateOf("") }
    val servicesList = listOf("Haircut", "Beard Trim", "Haircut & Beard", "Face Wash", "Color Hair")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE1E3E3), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ThumbUp,
                    contentDescription = null,
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Customer Feedback & Ratings",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark
                )
            }

            // Simple Stat Row
            val avgRating = if (feedbacks.isEmpty()) 5.0 else feedbacks.map { it.rating }.average()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF9C4).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Sumon Salon Rating",
                        fontSize = 11.sp,
                        color = BentoMutedText
                    )
                    Text(
                        text = String.format("%.1f Out of 5.0", avgRating),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { index ->
                        val isFilled = index < avgRating.toInt()
                        Icon(
                            imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Rate Service Form Box
            Text(
                text = "Write your review (Apnar Moramot Likhun):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextDark
            )

            // Select Service Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                servicesList.forEach { service ->
                    val isSelected = selectedServiceToRate == service
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) BentoPrimary else Color(0xFFECEFF1))
                            .clickable { selectedServiceToRate = service }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = service,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else BentoMutedText
                        )
                    }
                }
            }

            // Select Rating Stars Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Rating:", fontSize = 11.sp, color = BentoMutedText)
                Row {
                    repeat(5) { index ->
                        val starIndex = index + 1
                        val isSelected = starIndex <= ratingChosen
                        IconButton(
                            onClick = { ratingChosen = starIndex },
                            modifier = Modifier.size(36.dp).testTag("select_star_$starIndex")
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "$starIndex Stars",
                                tint = if (isSelected) Color(0xFFFFB300) else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Feedback comments input
            OutlinedTextField(
                value = userComment,
                onValueChange = { userComment = it },
                label = { Text("Comment (Optional)", fontSize = 11.sp) },
                placeholder = { Text("Sumon bhaier kach professional chulo finish...", fontSize = 11.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feedback_comment_input"),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                shape = RoundedCornerShape(12.dp)
            )

            // Submit Button
            Button(
                onClick = {
                    if (userComment.isNotBlank()) {
                        viewModel.leaveFeedback(selectedServiceToRate, ratingChosen, userComment)
                        userComment = ""
                    }
                },
                enabled = userComment.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .testTag("submit_feedback_btn")
            ) {
                Text("SUBMIT REVIEW / RATINGS ⭐", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(color = Color(0xFFE1E3E3), modifier = Modifier.padding(vertical = 4.dp))

            // Reviews List View
            Text(
                text = "Recent Testimonials & Ratings:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextDark
            )

            if (feedbacks.isEmpty()) {
                Text(
                    text = "No reviews posted yet",
                    fontSize = 11.sp,
                    color = BentoMutedText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    feedbacks.forEach { feedback ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = feedback.customerName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoTextDark
                                        )
                                        Text(
                                            text = "Reviewed ${feedback.serviceType}",
                                            fontSize = 9.sp,
                                            color = BentoMutedText
                                        )
                                    }
                                    Row {
                                        repeat(5) { index ->
                                            val isFilled = index < feedback.rating
                                            Icon(
                                                imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = null,
                                                tint = Color(0xFFFFB300),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = feedback.feedbackText,
                                    fontSize = 11.sp,
                                    color = BentoTextDark.copy(alpha = 0.9f),
                                    lineHeight = 14.sp
                                )
                                Text(
                                    text = feedback.dateString,
                                    fontSize = 8.5.sp,
                                    color = BentoMutedText,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppDownloadAdCard() {
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadStatusText by remember { mutableStateOf("") }
    var downloadCompleted by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4).copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF9C4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Install",
                            tint = Color(0xFFF57F17),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Download Official App Ad",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "Get offline mode + instant ticket print",
                            fontSize = 9.5.sp,
                            color = BentoMutedText
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE65100))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "FREE APK",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Simulate active promotion link: Get Sumon Salon client directly on your device with offline SQLite caching of all schedules.",
                fontSize = 11.sp,
                color = BentoTextDark.copy(alpha = 0.8f),
                lineHeight = 14.sp
            )

            if (isDownloading) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = downloadStatusText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "${(downloadProgress * 100).toInt()}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPrimary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = BentoPrimary,
                        trackColor = Color(0xFFEEEEEE)
                    )
                }
            } else if (downloadCompleted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SyncGreen.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = SyncGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Download Completed Successfully!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                        Text(
                            text = "SumonSalun_v2.4_Pro.apk is now ready to mount.",
                            fontSize = 9.sp,
                            color = Color(0xFF2E7D32)
                        )
                    }
                    Button(
                        onClick = {
                            Toast.makeText(context, "Sumon Salun Simulator Engine: App unpacked! Launching...", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SyncGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Mount / Open", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            isDownloading = true
                            downloadProgress = 0f
                            downloadStatusText = "Connecting package servers..."
                            coroutineScope.launch {
                                val steps = listOf(
                                    0.1f to "Allocating target download block...",
                                    0.25f to "Resolving cloud mirrors...",
                                    0.45f to "Downloading package payloads (12.4 MB)...",
                                    0.7f to "Buffering secure certificates...",
                                    0.9f to "Analyzing package SHA-256 signatures...",
                                    1.0f to "Validating APK checksum digests..."
                                )
                                for (step in steps) {
                                    kotlinx.coroutines.delay(1000)
                                    downloadProgress = step.first
                                    downloadStatusText = step.second
                                }
                                kotlinx.coroutines.delay(800)
                                isDownloading = false
                                downloadCompleted = true
                                Toast.makeText(context, "Promo Ad: Sumon Salun Pro APK Download Complete! 📥", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57F17)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("download_ad_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DOWNLOAD SUMON PRO APK (FREE/AD)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Simulated External link
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ai.studio/build"))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(40.dp),
                        border = BorderStroke(1.dp, Color(0xFFF57F17)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF57F17))
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}


@Composable
fun ShareAppQrPanel(viewModel: SalonViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showPosterDialog by remember { mutableStateOf(false) }
    val driveLink by viewModel.apkDownloadLink.collectAsStateWithLifecycle()
    val shareText = "চুল ও দাড়ি কাটার জন্য সুমন সেলুনে বুকিং দিন আমাদের অফিশিয়াল অ্যাপ থেকে! কোনো লাইনে দাঁড়ানোর ঝামেলা নেই। এখনই ডাউনলোড করুন: $driveLink"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Brush.linearGradient(listOf(Color(0xFF008080), Color(0xFF00E5FF))), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F2F1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Share App",
                            tint = Color(0xFF00796B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "🚀 Share & Grow App (অ্যাপ শেয়ার)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoTextDark
                        )
                        Text(
                            text = "কাস্টমারদের সাথে অ্যাপ শেয়ার করে সেলুন বড় করুন",
                            fontSize = 10.sp,
                            color = BentoMutedText
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF00796B))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "GROWTH",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            HorizontalDivider(color = Color(0xFFE1E3E3))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vector drawn QR microview
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFB2DFDB), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sizePx = size.width
                        val cellSize = sizePx / 15f
                        // Corner anchor 1 (top-left)
                        drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5))
                        drawRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(cellSize, cellSize), size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3))
                        drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(cellSize * 1.5f, cellSize * 1.5f), size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2))

                        // Corner anchor 2 (top-right)
                        drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(sizePx - cellSize * 5, 0f), size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5))
                        drawRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(sizePx - cellSize * 4, cellSize), size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3))
                        drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(sizePx - cellSize * 3.5f, cellSize * 1.5f), size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2))

                        // Corner anchor 3 (bottom-left)
                        drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, sizePx - cellSize * 5), size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5))
                        drawRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(cellSize, sizePx - cellSize * 4), size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3))
                        drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(cellSize * 1.5f, sizePx - cellSize * 3.5f), size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2))

                        // Draw pseudo random modules
                        val randomModules = listOf(
                            6 to 6, 6 to 7, 7 to 6, 8 to 8, 9 to 9, 10 to 6, 11 to 7, 12 to 8,
                            8 to 1, 9 to 2, 7 to 10, 8 to 11, 9 to 12, 10 to 12, 11 to 10, 12 to 11,
                            1 to 8, 2 to 9, 3 to 10, 4 to 11, 10 to 1, 11 to 2, 12 to 3, 13 to 4,
                            13 to 13, 14 to 14, 13 to 14, 14 to 13, 8 to 14, 9 to 14, 14 to 8, 14 to 9
                        )
                        for (module in randomModules) {
                            drawRect(
                                color = Color.Black,
                                topLeft = androidx.compose.ui.geometry.Offset(module.first * cellSize, module.second * cellSize),
                                size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                            )
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "দোকানের জন্য কিউআর কোড (QR Code):",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "কাউন্টারে বা সেলুনের দেয়ালে ঝুলিয়ে রাখুন। কাস্টমার স্ক্যান করলেই সরাসরি অ্যাপটি ডাউনলোড হয়ে যাবে!",
                        fontSize = 9.5.sp,
                        color = BentoMutedText,
                        lineHeight = 13.sp
                    )
                }
            }

            // Quick Share Trigger Deck
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. WhatsApp share trigger (Intent API)
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        try {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Sumon Salon via"))
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp Share Error", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // 2. Drive Link Clip trigger
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("SumonSalonDriveLink", driveLink)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "লিংক কপি করা হয়েছে! 📥 Share with everyone!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B), contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(38.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Drive Link", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // 3. Print friendly poster generator trigger
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showPosterDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800), contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Poster", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- DYNAMIC GOOGLE DRIVE LINK EDITOR ---
            var showLinkEditor by remember { mutableStateOf(false) }
            var editedLink by remember(driveLink) { mutableStateOf(driveLink) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF9C4).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFFBC02D), RoundedCornerShape(16.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLinkEditor = !showLinkEditor },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📐", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "এডিট ডাউনলোড লিংক (Edit Drive Link)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7F6000)
                        )
                    }
                    Icon(
                        imageVector = if (showLinkEditor) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand",
                        tint = Color(0xFF7F6000),
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (showLinkEditor) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editedLink,
                        onValueChange = { editedLink = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drive_link_input"),
                        label = { Text("Paste Shared Google Drive Link", fontSize = 10.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFBC02D),
                            unfocusedBorderColor = Color(0xFFFBC02D).copy(alpha = 0.5f)
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (editedLink.isNotBlank()) {
                                    viewModel.updateApkDownloadLink(editedLink)
                                    Toast.makeText(context, "লিংক আপডেট করা হয়েছে! 📥 Shared link modified.", Toast.LENGTH_SHORT).show()
                                    showLinkEditor = false
                                } else {
                                    Toast.makeText(context, "লিংক খালি হতে পারবে না!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBC02D), contentColor = Color(0xFF5D4037)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Save Link", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                try {
                                    val browseIntent = Intent(Intent.ACTION_VIEW, Uri.parse(editedLink))
                                    context.startActivity(browseIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Chrome URL Open Error. Check prefix link!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF7F6000)),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFFBC02D)),
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Test / Open", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💡 আপনার গুগল ড্রাইভ অ্যাপের APK শেয়ার লিংকটি এখানে পেস্ট করুন। Test / Open বাটনে ক্লিক করে চেক করতে পারেন লিংকে সরাসরি ফাইল ডাউনলোড পেজ আসছে কি না!",
                        fontSize = 8.5.sp,
                        lineHeight = 11.sp,
                        color = Color(0xFF5D4037)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- LOCAL WIFI SHARE HUB ---
            val wifiServerRunning by viewModel.wifiServerRunning.collectAsStateWithLifecycle()
            val wifiServerAddress by viewModel.wifiServerAddress.collectAsStateWithLifecycle()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (wifiServerRunning) Color(0xFFE0F2F1) else Color(0xFFF5F5F5),
                        RoundedCornerShape(16.dp)
                    )
                    .border(
                        1.dp,
                        if (wifiServerRunning) Color(0xFF4DB6AC) else Color(0xFFD6D6D6),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (wifiServerRunning) "📡" else "🔌", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ওয়াইফাই ডাউনলোড হাব (Local WiFi Share)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (wifiServerRunning) Color(0xFF004D40) else Color(0xFF424242)
                            )
                            Text(
                                text = if (wifiServerRunning) "আপনার লোকাল ওয়াইফাই ডাউনলোড পেজ চালু আছে" else "লোকাল ওয়াইফাই দিয়ে বন্ধুদের সরাসরি APK পাঠান",
                                fontSize = 9.sp,
                                color = if (wifiServerRunning) Color(0xFF00796B) else Color(0xFF757575)
                            )
                        }
                    }
                    
                    Switch(
                        checked = wifiServerRunning,
                        onCheckedChange = { active ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (active) {
                                viewModel.startWifiShareServer(context)
                            } else {
                                viewModel.stopWifiShareServer()
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00796B),
                            uncheckedThumbColor = Color(0xFF9E9E9E),
                            uncheckedTrackColor = Color(0xFFE0E0E0)
                        )
                    )
                }

                if (wifiServerRunning && wifiServerAddress != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFFB2DFDB))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "আপনার বন্ধু সুমনের বা কাস্টমারের ফোনে ওয়াইফাই কানেক্ট করে নিচের লিংকে ব্রাউজার দিয়ে প্রবেশ করতে বলুন:",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF004D40)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFFB2DFDB), RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.text.selection.SelectionContainer(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = wifiServerAddress ?: "",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00796B)
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clip = android.content.ClipData.newPlainText("WifiDownloadAddress", wifiServerAddress)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "ডাউনলোড লিংক কপি করা হয়েছে!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Link",
                                tint = Color(0xFF00796B),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "💡 লিংকটি ফোনে ব্রাউজারে ওপেন করলে একটি চমৎকার বাংলা ডাউনলোড পেজ অন হবে যেখান থেকে এক ক্লিকে সুমন এই অ্যাপটি সরাসরি নিজের ফোনে ডাউনলোড করতে পারবেন!",
                        fontSize = 10.sp,
                        color = Color(0xFF00796B),
                        lineHeight = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Step-by-step genuine APK download instructions from Google AI Studio
            var showApkGuide by remember { mutableStateOf(false) }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF0FDF4), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(16.dp))
                    .clickable { showApkGuide = !showApkGuide }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📥", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "গুগল এআই স্টুডিও থেকে .apk ফোনে ইনস্টল গাইড",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                    }
                    Icon(
                        imageVector = if (showApkGuide) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle Guide",
                        tint = Color(0xFF166534),
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (showApkGuide) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFBBF7D0).copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val stepsList = listOf(
                        "১. **এআই স্টুডিও মেনু খুঁজুন:** ব্রাউজারের ডানদিকের কোণায় Settings (বা প্রোফাইল মেনু) অথবা উপরে 'Export / Build APK' আইকনে ক্লিক করুন।",
                        "২. **APK জেনারেট করুন:** মেনু থেকে **'Generate APK'** বা **'Download Android App'** বাটনে ক্লিক করে ২ মিনিট অপেক্ষা করুন।",
                        "৩. **ফাইলটি ফোনে নিন:** ডাউনলোড সম্পন্ন হওয়া `.apk` ফাইলটি (যেমন: `app-debug.apk`) আপনার বন্ধু সুমনের ফোনে WhatsApp, Bluetooth বা Google Drive-এ পাঠান।",
                        "৪. **ইনস্টল করুন:** সুমনের মোবাইলের ফাইল ম্যানেজার থেকে ফাইলটি ওপেন করুন এবং **\"Allow from this source / Unknown sources\"** এলাউ করে ইনস্টল করুন!"
                    )

                    stepsList.forEach { step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "🟢",
                                fontSize = 8.sp,
                                modifier = Modifier.padding(top = 4.dp, end = 6.dp)
                            )
                            Text(
                                text = step,
                                fontSize = 10.5.sp,
                                color = Color(0xFF1E3A1E),
                                lineHeight = 14.5.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFDCFCE7), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "💡 **টিপস:** কাস্টমারদের বুকিং দেওয়ার জন্য কাউন্টারে এই কিউআর কোড (QR Code) প্রিন্ট করে ঝুলিয়ে রাখতে পারেন!",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF14532D),
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }
    }

    // Professional Print-Ready Poster View overlay
    if (showPosterDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showPosterDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                tonalElevation = 12.dp,
                border = BorderStroke(3.dp, Color(0xFF00796B))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = { showPosterDialog = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "✂️ সুমন সেলুন ✂️",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF004D40),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "লাইন ছাড়াই বুকিং ও সিরিয়াল নিশ্চিত করুন!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00796B),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Large Printable HD QR Display Box
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(4.dp, Color(0xFF00796B), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sizePx = size.width
                            val cellSize = sizePx / 15f
                            // Corner anchor 1 (top-left)
                            drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5))
                            drawRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(cellSize, cellSize), size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3))
                            drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(cellSize * 1.5f, cellSize * 1.5f), size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2))

                            // Corner anchor 2 (top-right)
                            drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(sizePx - cellSize * 5, 0f), size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5))
                            drawRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(sizePx - cellSize * 4, cellSize), size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3))
                            drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(sizePx - cellSize * 3.5f, cellSize * 1.5f), size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2))

                            // Corner anchor 3 (bottom-left)
                            drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, sizePx - cellSize * 5), size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5))
                            drawRect(color = Color.White, topLeft = androidx.compose.ui.geometry.Offset(cellSize, sizePx - cellSize * 4), size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3))
                            drawRect(color = Color.Black, topLeft = androidx.compose.ui.geometry.Offset(cellSize * 1.5f, sizePx - cellSize * 3.5f), size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2))

                            // Draw pseudo random modules
                            val randomModules = listOf(
                                6 to 6, 6 to 7, 7 to 6, 8 to 8, 9 to 9, 10 to 6, 11 to 7, 12 to 8,
                                8 to 1, 9 to 2, 7 to 10, 8 to 11, 9 to 12, 10 to 12, 11 to 10, 12 to 11,
                                1 to 8, 2 to 9, 3 to 10, 4 to 11, 10 to 1, 11 to 2, 12 to 3, 13 to 4,
                                13 to 13, 14 to 14, 13 to 14, 14 to 13, 8 to 14, 9 to 14, 14 to 8, 14 to 9
                            )
                            for (module in randomModules) {
                                drawRect(
                                    color = Color.Black,
                                    topLeft = androidx.compose.ui.geometry.Offset(module.first * cellSize, module.second * cellSize),
                                    size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                                )
                            }
                        }
                    }

                    // Instructional Block
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE0F2F1), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ইনস্টলেশন নির্দেশাবলী (৩টি সহজ ধাপ):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF004D40)
                        )
                        Text(
                            text = "১. আপনার ফোনের ক্যামেরা দিয়ে এই কিউআর (QR) কোডটি স্ক্যান করুন।",
                            fontSize = 10.sp,
                            color = Color(0xFF00796B),
                            lineHeight = 13.sp
                        )
                        Text(
                            text = "২. গুগল ড্রাইভ থেকে সরাসরি APK ফাইলটি ডাউনলোড করে ইনস্টল করুন।",
                            fontSize = 10.sp,
                            color = Color(0xFF00796B),
                            lineHeight = 13.sp
                        )
                        Text(
                            text = "৩. ঘরে বসেই সুমন সেলুনের সার্ভিস বুক করুন ও নিশ্চিন্ত থাকুন!",
                            fontSize = 10.sp,
                            color = Color(0xFF00796B),
                            lineHeight = 13.sp
                        )
                    }

                    Button(
                        onClick = { showPosterDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D40)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("বন্ধ করুন (CLOSE POSTER)", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}


@Composable
fun GoogleAccountPickerDialog(
    onDismiss: () -> Unit,
    onSelectAccount: (email: String, name: String) -> Unit
) {
    var customEmail by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var isAddingAccount by remember { mutableStateOf(false) }

    androidx.compose.ui.window.Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, Color(0xFFE0E0E0))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Google top bar branding
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "G",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF4285F4)
                        )
                        Text(
                            text = "o",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEA4335)
                        )
                        Text(
                            text = "o",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFBBC05)
                        )
                        Text(
                            text = "g",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4285F4)
                        )
                        Text(
                            text = "l",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF34A853)
                        )
                        Text(
                            text = "e",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEA4335)
                        )
                    }
                    IconButton(
                        onClick = { onDismiss() },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "একটি অ্যাকাউন্ট বেছে নিন (Choose an account)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark
                )

                Text(
                    text = "sumonsalon.com এ সাইন-ইন সম্পন্ন করতে নিচের যেকোনো একটি জিমেইল অ্যাকাউন্ট সিলেক্ট করুন।",
                    fontSize = 11.sp,
                    color = BentoMutedText,
                    lineHeight = 15.sp
                )

                HorizontalDivider(color = Color(0xFFF0F0F0))

                if (!isAddingAccount) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Prime pre-seeded Gmail account: asimsk733@gmail.com
                        Surface(
                            onClick = {
                                onSelectAccount("asimsk733@gmail.com", "Asim Kumar")
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8F9FA),
                            border = BorderStroke(1.dp, Color(0xFFE8EAED)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE8F0FE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "A",
                                        color = Color(0xFF1967D2),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Asim Kumar",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3C4043)
                                    )
                                    Text(
                                        text = "asimsk733@gmail.com",
                                        fontSize = 11.sp,
                                        color = Color(0xFF5F6368)
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE6F4EA))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        color = Color(0xFF137333),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Option to add/use custom Gmail address
                        Surface(
                            onClick = { isAddingAccount = true },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE8EAED)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF1F3F4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color(0xFF5F6368),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Text(
                                    text = "অন্য একটি অ্যাকাউন্ট ব্যবহার করুন (Use other Gmail)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3C4043)
                                )
                            }
                        }
                    }
                } else {
                    // Custom Gmail Entry Form
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "জিমেইল যুক্ত করুন (Enter Gmail Details):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )

                        OutlinedTextField(
                            value = customEmail,
                            onValueChange = { customEmail = it },
                            label = { Text("Gmail Address") },
                            placeholder = { Text("example@gmail.com") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4285F4),
                                unfocusedBorderColor = Color(0xFFE0E0E0)
                            )
                        )

                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Your Name (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4285F4),
                                unfocusedBorderColor = Color(0xFFE0E0E0)
                            )
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { isAddingAccount = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("ফিরে যান (Back)", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    if (customEmail.isNotBlank() && customEmail.contains("@")) {
                                        onSelectAccount(customEmail, customName)
                                    }
                                },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("প্রবেশ করুন (Submit)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFF0F0F0))

                Text(
                    text = "এগিয়ে যাওয়ার মাধ্যমে, গুগল সুমনের সেলুন-এর সাথে আপনার নাম, ইমেলে ঠিকানা ও প্রোফাইল ছবি শেয়ার করতে সম্মত হবে।",
                    fontSize = 9.sp,
                    color = BentoMutedText,
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


data class SalonChatMessage(
    val sender: String, // "user" or "bot"
    val text: String,
    val timestamp: String
)

@Composable
fun InteractiveRoadmap(
    onSelectDirection: (String) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mapFlow")
    val dotProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dotProgress"
    )

    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = BentoPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "নলহাটি সুমন সেলুন রোডম্যাপ (লাইভ রুট)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = BentoTextDark
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BentoPrimary.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "LIVE MAP",
                    color = BentoPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val widthDp = maxWidth

            // Standard layout anchors
            val x1 = widthDp * 0.12f
            val y1 = 110.dp
            
            val x2 = widthDp * 0.40f
            val y2 = 30.dp
            
            val x3 = widthDp * 0.68f
            val y3 = 115.dp
            
            val x4 = widthDp * 0.88f
            val y4 = 40.dp

            // Canvas drawing paths
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dx1 = x1.toPx()
                val dy1 = y1.toPx()
                val dx2 = x2.toPx()
                val dy2 = y2.toPx()
                val dx3 = x3.toPx()
                val dy3 = y3.toPx()
                val dx4 = x4.toPx()
                val dy4 = y4.toPx()

                // Draw roads (thick gray background lines)
                val roadColor = Color(0xFFCBD5E1)
                val pathStroke = 14f
                
                drawLine(
                    color = roadColor,
                    start = Offset(dx1, dy1),
                    end = Offset(dx2, dy2),
                    strokeWidth = pathStroke
                )
                drawLine(
                    color = roadColor,
                    start = Offset(dx2, dy2),
                    end = Offset(dx3, dy3),
                    strokeWidth = pathStroke
                )
                drawLine(
                    color = roadColor,
                    start = Offset(dx3, dy3),
                    end = Offset(dx4, dy4),
                    strokeWidth = pathStroke
                )

                // Draw dynamic dash active outline
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                
                drawLine(
                    color = BentoPrimary,
                    start = Offset(dx1, dy1),
                    end = Offset(dx2, dy2),
                    strokeWidth = 5f,
                    pathEffect = dashEffect
                )
                drawLine(
                    color = BentoPrimary,
                    start = Offset(dx2, dy2),
                    end = Offset(dx3, dy3),
                    strokeWidth = 5f,
                    pathEffect = dashEffect
                )
                drawLine(
                    color = BentoPrimary,
                    start = Offset(dx3, dy3),
                    end = Offset(dx4, dy4),
                    strokeWidth = 5f,
                    pathEffect = dashEffect
                )

                // Calculate animated dot coordinates
                val currentX: Float
                val currentY: Float
                if (dotProgress < 1f) {
                    val ratio = dotProgress
                    currentX = dx1 + (dx2 - dx1) * ratio
                    currentY = dy1 + (dy2 - dy1) * ratio
                } else if (dotProgress < 2f) {
                    val ratio = dotProgress - 1f
                    currentX = dx2 + (dx3 - dx2) * ratio
                    currentY = dy2 + (dy3 - dy2) * ratio
                } else {
                    val ratio = dotProgress - 2f
                    currentX = dx3 + (dx4 - dx3) * ratio
                    currentY = dy3 + (dy4 - dy3) * ratio
                }

                // Draw pulsing active location locator
                drawCircle(
                    color = Color(0xFFFF5722),
                    radius = 12f,
                    center = Offset(currentX, currentY)
                )
                drawCircle(
                    color = Color(0xFFFF5722).copy(alpha = 0.35f),
                    radius = 26f,
                    center = Offset(currentX, currentY)
                )
            }

            // Layer interactive nodes on top (using standard box offset layout)
            // Node 1: Nalhati St@Composable
fun SalonChatBotAssistant(
    viewModel: SalonViewModel,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var isExpanded by remember { mutableStateOf(true) }
    var typedText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    // Auto Call Simulator States
    var showCallSimulator by remember { mutableStateOf(false) }
    var isCallConnected by remember { mutableStateOf(false) }
    var callMessageIndex by remember { mutableStateOf(0) }
    var showCallSelectionDialog by remember { mutableStateOf(false) }

    // Initialize Local TextToSpeech (TTS) Engine
    var tts by remember { mutableStateOf<android.speech.tts.TextToSpeech?>(null) }
    DisposableEffect(context) {
        val speech = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                // Try Bengali (bn-BD) for native speech, fallback to English (US)
                val result = speech.setLanguage(java.util.Locale("bn", "BD"))
                if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                    speech.setLanguage(java.util.Locale.US)
                }
            }
        }
        tts = speech
        onDispose {
            speech.stop()
            speech.shutdown()
        }
    }

    val speakText = { text: String ->
        val cleanText = text
            .replace("**", "")
            .replace("📍", "")
            .replace("🚂", "")
            .replace("🕌", "")
            .replace("📞", "")
            .replace("✂️", "")
            .replace("🗺️", "")
            .replace("😊", "")
            .replace("📢", "")
            .replace("🗣️", "")
            .replace("🔔", "")
            .replace("📵", "")
            .replace("★", "")
            .replace("•", "")
            .replace("৳", "টাকা")
            .replace("/-", " টাকা")
        tts?.speak(cleanText, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, null)
    }

    // Collect persisted messages and call logs from Room Database
    val dbMessages by viewModel.chatBotMessagesStream.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogsStream.collectAsStateWithLifecycle()

    // Seeds initial welcome message automatically in database if it is empty
    LaunchedEffect(dbMessages.size) {
        if (dbMessages.isEmpty()) {
            viewModel.sendChatBotMessage(
                sender = "bot",
                text = "স্বাগতম! ✂️ আমি সুমন সেলুন লোকাল এআই সাহায্যকারী ও গাইড। বীরভূম জেলার নলহাটি কয়থা বড় মসজিদ পাড়ায় (Koytha Boro Mosjid Para) আমাদের সেলুনটির সঠিক রাস্তা খুঁজছেন?\n\nআপনি বীরভূমের যেখান থেকেই আসুন না কেন, নিচের রুটগুলো টাচ করে বা প্রশ্ন টাইপ করে সঠিক রাস্তা ও অফারের তালিকা জেনে নিন!"
            )
        }
    }

    // Function to handle selected action (saves query to database, gets response, and saves response to database)
    val handleSelection = { query: String ->
        viewModel.sendChatBotMessage(sender = "user", text = query)
        isTyping = true
        coroutineScope.launch {
            delay(150)
            scrollState.animateScrollTo(scrollState.maxValue)
            
            delay(1000)
            isTyping = false
            val response = getBotResponse(query)
            viewModel.sendChatBotMessage(sender = "bot", text = response)
            
            // Automatically speak bot's reply
            speakText(response)
            
            delay(150)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // Call Selection Modal (Real call vs local simulation)
    if (showCallSelectionDialog) {
        AlertDialog(
            onDismissRequest = { showCallSelectionDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.PhoneInTalk,
                    contentDescription = null,
                    tint = BentoPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "কল টাইপ নির্বাচন করুন",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextDark,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "আপনি কি সরাসরি সুমন ভাইয়ের আসল মোবাইলে (+91 89679 06509) কল করতে চান, নাকি এআই ভয়েস কল গাইড শুনতে চান?",
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    color = BentoMutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCallSelectionDialog = false
                        try {
                            val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918967906509"))
                            context.startActivity(callIntent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "ফোন ডায়াল করা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("সরাসরি কল (Real Call)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showCallSelectionDialog = false
                        showCallSimulator = true
                        isCallConnected = false
                        callMessageIndex = 0
                    },
                    border = BorderStroke(1.2.dp, BentoPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ভয়েস গাইড টেস্ট (Simulator)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("salon_chatbot_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.5.dp, Color(0xFFECEFF1))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isExpanded = !isExpanded 
                    }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(BentoPrimary, Color(0xFF003333))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Chatbot avatar with green online badge
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        // Active green dot
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(SyncGreen)
                                .border(1.5.dp, BentoPrimary, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "সুমন সেলুন এআই গাইড (Robot)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "কয়থা বড় মসজিদ পাড়া • ডিরেকশন ও সাহায্যকারী",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    
                    // Live Voice Auto-Call Simulator Panel
                    if (showCallSimulator) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                                .border(2.dp, Color(0xFF34D399), RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // Header with calling state indicator
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "লাইভ ভয়েস কল অ্যাসিস্ট্যান্ট",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF34D399).copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isCallConnected) "CONNECTED" else "CALLING...",
                                            color = Color(0xFF34D399),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Interactive central ring caller box
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.1f))
                                            .border(1.5.dp, if (isCallConnected) Color(0xFF34D399) else Color(0xFFFF9800), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📞", fontSize = 28.sp)
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = "মালিক: সুমন ভাই (Sumon Salon Owner)",
                                        color = Color.White,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = if (isCallConnected) "লাইভ রুট ভয়েস সহকারী" else "কলিং... রিং হচ্ছে",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 11.5.sp
                                    )
                                }

                                // Interactive Speech Box
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(vertical = 10.dp)
                                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (callMessageIndex) {
                                            0 -> "🔔 মালিক সুমনের ফোনে রিং হচ্ছে... রিসিভ বাটনে প্রেস করুন!"
                                            1 -> "🗣️ \"স্বাগতম! আমি সুমন সেলুন অটো-টেলিফোন ভয়েস সাহায্যকারীতে আপনাকে স্বাগত জানাচ্ছি।\""
                                            2 -> "🗣️ \"আমাদের সেলুনটি বীরভূম জেলার নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়া (Boro Mosjid Para, Koytha) মোড়েই অবস্থিত।\""
                                            3 -> "🗣️ \"স্টেশন বা বাসস্ট্যান্ড থেকে বের হয়ে যেকোনো টোটো চেপে বলুন কয়থা বড় মসজিদ পাড়া যাব। ২ মিনিটে নামিয়ে দেবে!\""
                                            4 -> "🗣️ \"চ্যাটবক্সে একটি স্পেশাল ডিরেকশন জিপিএস ম্যাপ রুট ও মূল্য তালিকা পাঠিয়ে দিয়েছি। আপনার দিনটি শুভ হোক।\""
                                            else -> "📵 কল সম্পন্ন হয়েছে। চ্যাট স্ক্রিনে ম্যাপ চেক করুন।"
                                        },
                                        color = if (callMessageIndex > 0) Color(0xFF34D399) else Color.White,
                                        fontSize = 13.5.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 18.sp
                                    )
                                }

                                // Call Operations
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Hang up button
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (isCallConnected) {
                                                viewModel.sendChatBotMessage(
                                                    sender = "bot",
                                                    text = "📞 **অটো-ভয়েস ডিরেকশন সফল সম্পন্ন:**\n\n" +
                                                    "নলহাটি কয়থা বড় মসজিদ পাড়া সংলগ্ন সুমন সেলুনের রুট গাইড সফলভাবে সেভ করা হয়েছে!\n\n" +
                                                    "📍 **লোকেশন:** কয়থা বড় মসজিদ পাড়া মোড় জিলানী রোডের পাশে, নলহাটি, পশ্চিমবঙ্গ।\n" +
                                                    "📱 **যোগাযোগ:** +91 89679 06509।"
                                                )
                                                viewModel.addCallLog(callerName = "You", status = "Call Terminated Early")
                                            } else {
                                                viewModel.addCallLog(callerName = "You", status = "Missed Call / Cancelled")
                                            }
                                            showCallSimulator = false
                                            isCallConnected = false
                                            callMessageIndex = 0
                                            tts?.stop()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("কল কাটুন (End)", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    if (!isCallConnected) {
                                        // Answer
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                isCallConnected = true
                                                callMessageIndex = 1
                                                viewModel.addCallLog(callerName = "You", status = "Connected")
                                                speakText("স্বাগতম! আমি সুমন সেলুন অটো-টেলিফোন ভয়েস সাহায্যকারীতে আপনাকে স্বাগত জানাচ্ছি।")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("কল ধরুন (Answer)", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        // Dialogue stepper
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (callMessageIndex < 4) {
                                                    callMessageIndex++
                                                    val cleanDialogue = when (callMessageIndex) {
                                                        2 -> "আমাদের সেলুনটি বীরভূম জেলার নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়া মোড়েই অবস্থিত।"
                                                        3 -> "স্টেশন বা বাসস্ট্যান্ড থেকে বের হয়ে যেকোনো টোটো চেপে বলুন কয়থা বড় মসজিদ পাড়া যাব। ২ মিনিটে নামিয়ে দেবে!"
                                                        4 -> "চ্যাটবক্সে একটি স্পেশাল ডিরেকশন জিপিএস ম্যাপ রুট ও মূল্য তালিকা পাঠিয়ে দিয়েছি। আপনার দিনটি শুভ হোক।"
                                                        else -> ""
                                                    }
                                                    if (cleanDialogue.isNotBlank()) {
                                                        speakText(cleanDialogue)
                                                    }
                                                } else {
                                                    viewModel.sendChatBotMessage(
                                                        sender = "bot",
                                                        text = "📞 **অটো-ভয়েস ডিরেকশন সফল সম্পন্ন:**\n\n" +
                                                        "নলহাটি কয়থা বড় মসজিদ পাড়া সংলগ্ন সুমন সেলুনের রুট গাইড সফলভাবে সেভ করা হয়েছে!\n\n" +
                                                        "📍 **লোকেশন:** কয়থা বড় মসজিদ পাড়া মোড় জিলানী রোডের পাশে, নলহাটি, পশ্চিমবঙ্গ।\n" +
                                                        "📱 **যোগাযোগ:** +91 89679 06509।"
                                                    )
                                                    viewModel.addCallLog(callerName = "You", status = "Call Completed Successfully")
                                                    showCallSimulator = false
                                                    isCallConnected = false
                                                    callMessageIndex = 0
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = if (callMessageIndex < 4) "পরবর্তী কথা 🗣️" else "শেষ করুন 📵",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Promoting Direct Call Simulator Action trigger banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
                                .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showCallSelectionDialog = true
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34D399).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "📞 সুমন ভাই অটো-ভয়েস কল সহকারী",
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "সরাসরি ফোন দিন বা এআই ভয়েস ম্যাপ গাইড শুনুন!",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF34D399))
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "কল করুন ☎️",
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Chat Timeline Box with Dynamic Speak/TTS Options
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 240.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(18.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            dbMessages.forEach { msg ->
                                val isUser = msg.sender == "user"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    if (!isUser) {
                                        Box(
                                            modifier = Modifier
                                                .padding(end = 6.dp)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(BentoPrimary.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SmartToy,
                                                contentDescription = null,
                                                tint = BentoPrimary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        color = if (isUser) BentoPrimary else Color.White,
                                        contentColor = if (isUser) Color.White else BentoTextDark,
                                        shape = RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isUser) 14.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 14.dp
                                        ),
                                        border = if (isUser) null else BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.widthIn(max = 260.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = msg.text,
                                                fontSize = 13.5.sp,
                                                lineHeight = 18.sp,
                                                fontWeight = if (isUser) FontWeight.Medium else FontWeight.Normal
                                            )
                                            if (!isUser) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            speakText(msg.text)
                                                        },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.VolumeUp,
                                                            contentDescription = "Speak text",
                                                            tint = BentoPrimary,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "শুনুন 🗣️ (Voice)",
                                                        fontSize = 10.sp,
                                                        color = BentoPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            speakText(msg.text)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (isTyping) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(BentoPrimary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SmartToy,
                                            contentDescription = null,
                                            tint = BentoPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }

                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.padding(4.dp)
                                    ) {
                                        Text(
                                            text = "উত্তর লিখছে... ✍️",
                                            fontSize = 11.5.sp,
                                            color = BentoMutedText,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Persistent Call Logs Summary Panel
                    if (callLogs.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("call_logs_card"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📁 ভয়েস কল রেকর্ড ডেটাবেস লগ (Saved in Room DB):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BentoPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(SyncGreen.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "AUTO-SAVED",
                                            color = SyncGreen,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                callLogs.take(3).forEach { log ->
                                    val timeString = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "📞",
                                                fontSize = 10.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${log.callerName}: ${log.status}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF334155),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Text(
                                            text = timeString,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Integrated Interactive Map
                    InteractiveRoadmap(onSelectDirection = { query ->
                        handleSelection(query)
                    })

                    // Q&A Quick Action Suggestions Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val chips = listOf(
                            "📍 সঠিক ঠিকানা" to "📍 সেলুনের একদম সঠিক ঠিকানা কী?",
                            "🚂 নলহাটি স্টেশন" to "🚂 নলহাটি জংশন স্টেশন থেকে কীভাবে আসবো?",
                            "🚌 বাসস্ট্যান্ড" to "🚌 নলহাটি বাসস্ট্যান্ড থেকে সহজ রাস্তা?",
                            "🕌 বড় মসজিদ ও কয়থা" to "🕌 বড় মসজিদ পাড়া বা মেয়াপাড়া থেকে কোন দিকে?",
                            "📞 সুমনের নাম্বার" to "📞 সুমন ভাইয়ের সাথে কীভাবে যোগাযোগ করবো?",
                            "✂️ সার্ভিস তালিকা" to "✂️ কোন কোন সার্ভিসের দাম কত?"
                        )

                        // Clear chat database helper chip
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.clearChatBotHistory()
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFFEF4444)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "🧹 হিস্ট্রি মুছুন",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        chips.forEach { (label, query) ->
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (label == "📞 সুমনের নাম্বার") {
                                        showCallSelectionDialog = true
                                    } else {
                                        handleSelection(query)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, BentoPrimary.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = BentoPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Autocomplete Predictive Chips while typing
                    val allSearchSuggestions = remember {
                        listOf(
                            "সঠিক ঠিকানা" to "📍 সেলুনের একদম সঠিক ঠিকানা কী?",
                            "নলহাটি স্টেশন থেকে কীভাবে আসবো?" to "🚂 নলহাটি জংশন স্টেশন থেকে কীভাবে আসবো?",
                            "নলহাটি বাসস্ট্যান্ড থেকে সহজ রাস্তা?" to "🚌 নলহাটি বাসস্ট্যান্ড থেকে সহজ রাস্তা?",
                            "বড় মসজিদ পাড়া বা মেয়াপাড়া থেকে কোন দিকে?" to "🕌 বড় মসজিদ পাড়া বা মেয়াপাড়া থেকে কোন দিকে?",
                            "সুমনের মোবাইল নাম্বার ও যোগাযোগ?" to "📞 সুমন ভাইয়ের সাথে কীভাবে যোগাযোগ করবো?",
                            "সার্ভিস তালিকা ও মূল্য তালিকা কত?" to "✂️ কোন কোন সার্ভিসের দাম কত?"
                        )
                    }

                    if (typedText.isNotBlank()) {
                        val filteredSuggestions = remember(typedText) {
                            allSearchSuggestions.filter { (label, query) ->
                                label.lowercase().contains(typedText.lowercase()) ||
                                query.lowercase().contains(typedText.lowercase()) ||
                                typedText.lowercase().contains(label.lowercase())
                            }
                        }
                        
                        if (filteredSuggestions.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BentoPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "অনুরূপ প্রশ্নাবলি (One-tap Smart Search Matches):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoPrimary,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        filteredSuggestions.forEach { (label, query) ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        typedText = ""
                                                        handleSelection(query)
                                                    }
                                                    .background(Color.White)
                                                    .border(0.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = BentoTextDark
                                                )
                                                Text(
                                                    text = "ট্যাপ করুন ➔",
                                                    fontSize = 10.sp,
                                                    color = BentoPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Direct Search Bar Entry with virtual keyboard tracking
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = typedText,
                            onValueChange = { typedText = it },
                            placeholder = { Text("কয়থা বড় মসজিদ থেকে রাস্তা কী?...", fontSize = 13.sp, color = BentoMutedText.copy(alpha = 0.6f)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.5.sp),
                            keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                            keyboardActions = androidx.compose.ui.text.KeyboardActions(
                                onSearch = {
                                    if (typedText.isNotBlank()) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val query = typedText.trim()
                                        typedText = ""
                                        handleSelection(query)
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = Color(0xFFCFD8DC),
                                focusedContainerColor = Color(0xFFFAFBFB),
                                unfocusedContainerColor = Color(0xFFFAFBFB)
                            )
                        )

                        IconButton(
                            onClick = {
                                if (typedText.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val query = typedText.trim()
                                    typedText = ""
                                    handleSelection(query)
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BentoPrimary),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send Message",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getBotResponse(input: String): String {
    val text = input.lowercase()
    return when {
        text.contains("station") || text.contains("স্টেশন") || text.contains("train") || text.contains("rail") -> {
            "🚂 **নলহাটি জংশন স্টেশন (Nalhati Jn) থেকে সহজ গাইড:**\n\n" +
            "১. নলহাটি জংশন স্টেশন থেকে বের হয়ে বাম দিকের অটো বা টোটো (Toto) স্ট্যান্ডে যান।\n" +
            "২. চালককে বলুন **কয়থা রোড, বড় মসজিদ পাড়া (Boro Mosjid Para, Koytha)** যাবেন। প্রতিটি টোটোর ভাড়া মাত্র ১০-১৫ টাকা লাগবে।\n" +
            "৩. স্টেশন থেকে রোডম্যাপ পথটি হলো ১.৫ কিমি (সময় লাগবে মাত্র ৪-৫ মিনিট)।\n\n" +
            "📍 দোকানটি কয়থা বড় মসজিদ পাড়া মোড়ের ঠিক মেইন রোডের উপর অবস্থিত!"
        }
        text.contains("bus") || text.contains("বাস") || text.contains("stand") || text.contains("স্ট্যান্ড") -> {
            "🚌 **নলহাটি বাসস্ট্যান্ড থেকে সোজা গাইড:**\n\n" +
            "নলহাটি বাসস্ট্যান্ড থেকে আপনি সোজা মেইন রোড তথা কয়থা রোডের দিকে হেঁটে আসলে মাত্র ৭-৮ মিনিট সময় লাগবে। আর যদি টোটো (Toto) নেন, তবে মাত্র ৩ মিনিটে পৌঁছে যাবেন। আমাদের সুমন সেলুনটি কয়থা বড় মসজিদ ও মেয়াপাড়া মোড়ের একদম সংযোগস্থলে বড় রাস্তার পাশেই অবস্থিত!"
        }
        text.contains("masjid") || text.contains("mosjid") || text.contains("মসজিদ") || text.contains("meyapara") || text.contains("meya") || text.contains("মেয়া") || text.contains("para") || text.contains("পাড়া") || text.contains("koytha") || text.contains("কয়থা") || text.contains("shop") || text.contains("dokan") || text.contains("দোকান") || text.contains("যাব") || text.contains("jabo") || text.contains("location") || text.contains("কোথায়") || text.contains("ঠিকানা") || text.contains("map") || text.contains("roadmap") || text.contains("ম্যাপ") || text.contains("রাস্তা") || text.contains("road") || text.contains("direction") || text.contains("kivabe") || text.contains("how") || text.contains("go") -> {
            "🕌 **কয়থা বড় মসজিদ পাড়া ও মেয়াপাড়া মোড় ল্যান্ডমার্ক ও ঠিকানা:**\n\n" +
            "📍 **সঠিক ঠিকানা:** কয়থা বড় মসজিদ পাড়া মোড়, মেয়াপাড়া রোড সংলগ্ন, নলহাটি, বীরভূম, পশ্চিমবঙ্গ (Nalhati, Birbhum, West Bengal, Pin: 731220).\n\n" +
            "লাল সুসজ্জিত বিলবোর্ড করা 'সুমন সেলুন' টি ঠিক কয়থা বড় মসজিদ পাড়া রোডেই অবস্থিত! মেয়াপাড়া মোড় বা সুপ্রসিদ্ধ বড় মসজিদ এর কাছে এসে যদি জিলানী রোডের মুখে তাকান, তবেই আমাদের চকচকে সেলুনটি আপনার নজরে পড়বে। এটি অসাধারণ ও অত্যন্ত জনবহুল ল্যান্ডমার্ক। যেকোনো স্থানীয় বাসিন্দাকে জিজ্ঞেস করলেই সুমনের সেলুন দেখিয়ে দেবে।\n\n" +
            "নিচের ম্যাপে ক্লিক করে যেকোনো সময় রুট গাইড চ্যাট করতে পারেন!"
        }
        text.contains("contact") || text.contains("phone") || text.contains("মোবাইল") || text.contains("নাম্বার") || text.contains("যোগাযোগ") || text.contains("sumon") || text.contains("সুমন") || text.contains("call") || text.contains("কল") -> {
            "📞 **সুমন ভাইয়ের সরাসরি যোগাযোগ নাম্বার:**\n\n" +
            "হোয়াটসঅ্যাপ বা ডিরেক্ট কল করে আপনার সিরিয়াল বুক করুন বা সঠিক রাস্তা জেনে নিন:\n" +
            "📱 **ফোন নাম্বার:** +91 89679 06509\n" +
            "★ অথবা আপনি আমাদের ইন-অ্যাপ **'অটোমেটিক ভয়েস কল সহকারী'** চালু করে সরাসরি লাইভ ভয়েস নির্দেশনা শুনতে পারেন!"
        }
        text.contains("price") || text.contains("service") || text.contains("টাকা") || text.contains("দাম") || text.contains("rate") || text.contains("৳") || text.contains("haircut") || text.contains("facial") || text.contains("মূল্য") -> {
            "✂️ **সুমন সেলুন আকর্ষণীয় মূল্য তালিকা:**\n\n" +
            "• সাধারণ চুল কাটা (Simple Haircut) - ৫০/- টাকা\n" +
            "• স্টাইলিশ চুল কাটা (Stylish Haircut) - ৭০/- টাকা\n" +
            "• দাড়ি ছাঁটা ও ডিজাইন (Beard Trim) - ৩০/- টাকা\n" +
            "• ফেস ওয়াশ ও গোল্ডেন ফেসিয়াল - ৫০/- টাকা\n" +
            "• রাজকীয় হেয়ার কালার ও স্পা - ৮০/- টাকা\n" +
            "★ বিশেষ অফার: চুল কাটা + দাড়ি ডিজাইন কম্বো প্যাক মাত্র ৮০ টাকা!"
        }
        else -> {
            "😊 **নলহাটি সুমন সেলুনে স্বাগতম!**\n\n" +
            "আমরা বীরভূমের নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়াতে (মেয়াপাড়া মোড় সংলগ্ন) অবস্থিত। এটি অত্যন্ত পরিচিত ল্যান্ডমার্ক। আপনি স্টেশন বা বাসস্ট্যান্ড থেকে টোটোযোগে অতি সহজেই জিলানী মোড় সংলগ্ন মসজিদ রোডে প্রবেশ করলেই আমাদের আকর্ষণীয় সেলুনটি দেখতে পাবেন। কোনো সহায়তা লাগলে আমাদের সাথে যোগাযোগ করুন।"
        }
    }
}�� দিকে?",
                            "📞 সুমনের নাম্বার" to "📞 সুমন ভাইয়ের সাথে কীভাবে যোগাযোগ করবো?",
                            "✂️ সার্ভিস তালিকা" to "✂️ কোন কোন সার্ভিসের দাম কত?"
                        )

                        // Clear chat database helper chip
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.clearChatBotHistory()
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFFEF4444)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "🧹 হিস্ট্রি মুছুন",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        chips.forEach { (label, query) ->
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    handleSelection(query)
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, BentoPrimary.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = BentoPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Direct Search Bar Entry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = typedText,
                            onValueChange = { typedText = it },
                            placeholder = { Text("কয়থা বড় মসজিদ থেকে রাস্তা কী?...", fontSize = 13.sp, color = BentoMutedText.copy(alpha = 0.6f)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.5.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = Color(0xFFCFD8DC),
                                focusedContainerColor = Color(0xFFFAFBFB),
                                unfocusedContainerColor = Color(0xFFFAFBFB)
                            )
                        )

                        IconButton(
                            onClick = {
                                if (typedText.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val query = typedText.trim()
                                    typedText = ""
                                    handleSelection(query)
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BentoPrimary),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send Message",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getBotResponse(input: String): String {
    val text = input.lowercase()
    return when {
        text.contains("station") || text.contains("স্টেশন") || text.contains("train") || text.contains("rail") -> {
            "🚂 **নলহাটি জংশন স্টেশন (Nalhati Jn) থেকে সহজ গাইড:**\n\n" +
            "১. নলহাটি জংশন স্টেশন থেকে বের হয়ে বাম দিকের অটো বা টোটো (Toto) স্ট্যান্ডে যান।\n" +
            "২. চালককে বলুন **কয়থা রোড, বড় মসজিদ পাড়া (Boro Mosjid Para, Koytha)** যাবেন। প্রতিটি টোটোর ভাড়া মাত্র ১০-১৫ টাকা লাগবে।\n" +
            "৩. স্টেশন থেকে রোডম্যাপ পথটি হলো ১.৫ কিমি (সময় লাগবে মাত্র ৪-৫ মিনিট)।\n\n" +
            "📍 দোকানটি কয়থা বড় মসজিদ পাড়া মোড়ের ঠিক মেইন রোডের উপর অবস্থিত!"
        }
        text.contains("bus") || text.contains("বাস") || text.contains("stand") || text.contains("স্ট্যান্ড") -> {
            "🚌 **নলহাটি বাসস্ট্যান্ড থেকে সোজা গাইড:**\n\n" +
            "নলহাটি বাসস্ট্যান্ড থেকে আপনি সোজা মেইন রোড তথা কয়থা রোডের দিকে হেঁটে আসলে মাত্র ৭-৮ মিনিট সময় লাগবে। আর যদি টোটো (Toto) নেন, তবে মাত্র ৩ মিনিটে পৌঁছে যাবেন। আমাদের সুমন সেলুনটি কয়থা বড় মসজিদ ও মেয়াপাড়া মোড়ের একদম সংযোগস্থলে বড় রাস্তার পাশেই অবস্থিত!"
        }
        text.contains("masjid") || text.contains("mosjid") || text.contains("মসজিদ") || text.contains("meyapara") || text.contains("meya") || text.contains("মেয়া") || text.contains("para") || text.contains("পাড়া") || text.contains("koytha") || text.contains("কয়থা") -> {
            "🕌 **কয়থা বড় মসজিদ পাড়া ও মেয়াপাড়া মোড় ল্যান্ডমার্ক:**\n\n" +
            "লাল সুসজ্জিত বিলবোর্ড করা 'সুমন সেলুন' টি ঠিক কয়থা বড় মসজিদ পাড়া রোডেই অবস্থিত! মেয়াপাড়া মোড় বা সুপ্রসিদ্ধ বড় মসজিদ এর কাছে এসে যদি জিলানী রোডের মুখে তাকান, তবেই আমাদের চকচকে সেলুনটি আপনার নজরে পড়বে। এটি অসাধারণ ও অত্যন্ত জনবহুল ল্যান্ডমার্ক। যেকোনো স্থানীয় বাসিন্দাকে জিজ্ঞেস করলেই সুমনের সেলুন দেখিয়ে দেবে।"
        }
        text.contains("map") || text.contains("roadmap") || text.contains("ম্যাপ") || text.contains("রাস্তা") || text.contains("road") || text.contains("direction") || text.contains("location") || text.contains("কোথায়") || text.contains("ঠিকানা") -> {
            "🗺️ **সুমন সেলুন ম্যাপ ও লোকেশন গাইড:**\n\n" +
            "📍 **সঠিক ঠিকানা:** কয়থা বড় মসজিদ পাড়া মোড়, মেয়াপাড়া রোড সংলগ্ন, নলহাটি, বীরভূম, পশ্চিমবঙ্গ (Nalhati, Birbhum, West Bengal, Pin: 731220).\n\n" +
            "নিচের ইন্টারেক্টিভ রোডম্যাপে লাল ডটটি আমাদের চলমান পথ দেখায়। আপনি যেকোনো নোডে ক্লিক করে তাৎক্ষণিক সাহায্য পেতে পারেন!"
        }
        text.contains("contact") || text.contains("phone") || text.contains("মোবাইল") || text.contains("নাম্বার") || text.contains("যোগাযোগ") || text.contains("sumon") || text.contains("সুমন") || text.contains("call") || text.contains("কল") -> {
            "📞 **সুমন ভাইয়ের সরাসরি যোগাযোগ নাম্বার:**\n\n" +
            "হোয়াটসঅ্যাপ বা ডিরেক্ট কল করে আপনার সিরিয়াল বুক করুন বা সঠিক রাস্তা জেনে নিন:\n" +
            "📱 **ফোন নাম্বার:** +91 89679 06509\n" +
            "★ অথবা আপনি আমাদের ইন-অ্যাপ **'অটোমেটিক ভয়েস কল সহকারী'** চালু করে সরাসরি লাইভ ভয়েস নির্দেশনা শুনতে পারেন!"
        }
        text.contains("price") || text.contains("service") || text.contains("টাকা") || text.contains("দাম") || text.contains("rate") || text.contains("৳") || text.contains("haircut") || text.contains("facial") || text.contains("মূল্য") -> {
            "✂️ **সুমন সেলুন আকর্ষণীয় মূল্য তালিকা:**\n\n" +
            "• সাধারণ চুল কাটা (Simple Haircut) - ৫০/- টাকা\n" +
            "• স্টাইলিশ চুল কাটা (Stylish Haircut) - ৭০/- টাকা\n" +
            "• দাড়ি ছাঁটা ও ডিজাইন (Beard Trim) - ৩০/- টাকা\n" +
            "• ফেস ওয়াশ ও গোল্ডেন ফেসিয়াল - ৫০/- টাকা\n" +
            "• রাজকীয় হেয়ার কালার ও স্পা - ৮০/- টাকা\n" +
            "★ বিশেষ অফার: চুল কাটা + দাড়ি ডিজাইন কম্বো প্যাক মাত্র ৮০ টাকা!"
        }
        else -> {
            "😊 **নলহাটি সুমন সেলুনে স্বাগতম!**\n\n" +
            "আমরা বীরভূমের নলহাটি পৌরসভার কয়থা বড় মসজিদ পাড়াতে (মেয়াপাড়া মোড় সংলগ্ন) অবস্থিত। এটি অত্যন্ত পরিচিত ল্যান্ডমার্ক। আপনি স্টেশন বা বাসস্ট্যান্ড থেকে টোটোযোগে অতি সহজেই জিলানী মোড় সংলগ্ন মসজিদ রোডে প্রবেশ করলেই আমাদের আকর্ষণীয় সেলুনটি দেখতে পাবেন। কোনো সহায়তা লাগলে আমাদের সাথে যোগাযোগ করুন।"
        }
    }
}



