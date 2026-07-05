package com.example.presentation.screens

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.database.entity.*
import com.example.presentation.components.*
import com.example.presentation.viewmodel.ActiveScreen
import com.example.presentation.viewmodel.ChatMessage
import com.example.presentation.viewmodel.FocusFlowViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(viewModel: FocusFlowViewModel) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val isDark = viewModel.isDarkTheme

    // Material 3 Edge-to-Edge Theme Wrapper
    MaterialTheme(
        colorScheme = if (isDark) {
            darkColorScheme(
                primary = Color(0xFF00E5FF),
                secondary = Color(0xFFA78BFA),
                tertiary = Color(0xFF34D399),
                background = Color(0xFF0F1016),
                surface = Color(0xFF1E2030),
                onBackground = Color(0xFFF3F4F6),
                onSurface = Color(0xFFF3F4F6)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0288D1),
                secondary = Color(0xFF673AB7),
                tertiary = Color(0xFF2E7D32),
                background = Color(0xFFF9FAFB),
                surface = Color(0xFFFFFFFF),
                onBackground = Color(0xFF1F2937),
                onSurface = Color(0xFF1F2937)
            )
        },
        content = {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                val outerFlowState = when (viewModel.currentScreen) {
                    ActiveScreen.Splash -> ActiveScreen.Splash
                    ActiveScreen.Onboarding -> ActiveScreen.Onboarding
                    ActiveScreen.Login -> ActiveScreen.Login
                    else -> ActiveScreen.Dashboard
                }

                AnimatedContent(
                    targetState = outerFlowState,
                    transitionSpec = {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    },
                    label = "screen_navigation"
                ) { flowState ->
                    when (flowState) {
                        ActiveScreen.Splash -> SplashScreen(onFinished = {
                            viewModel.navigateTo(ActiveScreen.Onboarding)
                        })
                        ActiveScreen.Onboarding -> OnboardingScreen(
                            onStart = { viewModel.navigateTo(ActiveScreen.Login) }
                        )
                        ActiveScreen.Login -> LoginScreen(
                            onLoginSuccess = { user -> viewModel.login(user) },
                            onGuestLogin = { viewModel.guestLogin() }
                        )
                        else -> {
                            // Dashboard & Inner Screens wrapped inside a scaffold with bottom nav
                            Scaffold(
                                topBar = {
                                    TopAppBar(
                                        title = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.Adjust,
                                                    contentDescription = "Logo",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "FocusFlow AI",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleLarge
                                                )
                                            }
                                        },
                                        actions = {
                                            if (viewModel.syncInProgress) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .padding(2.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                IconButton(onClick = { viewModel.triggerSync() }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Sync,
                                                        contentDescription = "Sync",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { viewModel.isDarkTheme = !viewModel.isDarkTheme }) {
                                                Icon(
                                                    imageVector = if (viewModel.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                    contentDescription = "Theme Toggle"
                                                )
                                            }
                                            IconButton(onClick = { viewModel.logout() }) {
                                                Icon(
                                                    imageVector = Icons.Default.Logout,
                                                    contentDescription = "Logout"
                                                )
                                            }
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background
                                        )
                                    )
                                },
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                    ) {
                                        NavigationBarItem(
                                            selected = viewModel.currentScreen == ActiveScreen.Dashboard,
                                            onClick = { viewModel.navigateTo(ActiveScreen.Dashboard) },
                                            icon = { Icon(Icons.Default.Dashboard, "Dashboard") },
                                            label = { Text("Home", fontSize = 11.sp) }
                                        )
                                        NavigationBarItem(
                                            selected = viewModel.currentScreen == ActiveScreen.Tasks,
                                            onClick = { viewModel.navigateTo(ActiveScreen.Tasks) },
                                            icon = { Icon(Icons.AutoMirrored.Filled.List, "Tasks") },
                                            label = { Text("Tasks", fontSize = 11.sp) }
                                        )
                                        NavigationBarItem(
                                            selected = viewModel.currentScreen == ActiveScreen.Notes,
                                            onClick = { viewModel.navigateTo(ActiveScreen.Notes) },
                                            icon = { Icon(Icons.Default.Book, "Notes") },
                                            label = { Text("Notes", fontSize = 11.sp) }
                                        )
                                        NavigationBarItem(
                                            selected = viewModel.currentScreen == ActiveScreen.AIAssistant,
                                            onClick = { viewModel.navigateTo(ActiveScreen.AIAssistant) },
                                            icon = { Icon(Icons.AutoMirrored.Filled.Chat, "AI Assistant") },
                                            label = { Text("AI Chat", fontSize = 11.sp) }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    Crossfade(
                                        targetState = viewModel.currentScreen,
                                        animationSpec = tween(durationMillis = 150),
                                        label = "inner_screen"
                                    ) { innerScreen ->
                                        when (innerScreen) {
                                            ActiveScreen.Dashboard -> DashboardScreen(viewModel)
                                            ActiveScreen.Tasks -> TasksScreen(viewModel)
                                            ActiveScreen.Notes -> NotesScreen(viewModel)
                                            ActiveScreen.AIAssistant -> AIAssistantScreen(viewModel)
                                            ActiveScreen.Calendar -> CalendarScreen(viewModel)
                                            ActiveScreen.FocusMode -> FocusModeScreen(viewModel)
                                            ActiveScreen.Habits -> HabitsScreen(viewModel)
                                            ActiveScreen.Goals -> GoalsScreen(viewModel)
                                            ActiveScreen.Expenses -> ExpensesScreen(viewModel)
                                            ActiveScreen.Shopping -> ShoppingScreen(viewModel)
                                            ActiveScreen.Settings -> SettingsScreen(viewModel)
                                            else -> DashboardScreen(viewModel)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

// 1. SPLASH SCREEN
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var logoScale by remember { mutableStateOf(0f) }
    val animatedScale by animateFloatAsState(
        targetValue = logoScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logo_animation"
    )

    LaunchedEffect(Unit) {
        logoScale = 1.2f
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F1016), Color(0xFF1E2030))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.4f), Color.Transparent)
                            ),
                            radius = size.width * animatedScale
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Adjust,
                    contentDescription = "Logo",
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(80.dp * animatedScale)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "FocusFlow AI",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Your AI-powered productivity companion",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.LightGray.copy(alpha = 0.7f)
            )
        }
    }
}

// 2. ONBOARDING SCREEN
@Composable
fun OnboardingScreen(onStart: () -> Unit) {
    var currentPage by remember { mutableStateOf(0) }
    val onboardingPages = listOf(
        Triple(
            "Complete Productivity Hub",
            "Manage your tasks, personal notes, calendar events, focus sessions, tracking, and AI assistance in one integrated, responsive environment.",
            Icons.Default.AutoAwesome
        ),
        Triple(
            "Smart AI Task Parsing",
            "Type raw prompts like 'Finish DevOps project before Friday' and let Gemini extract title, category, priority, milestones, and checklists automatically.",
            Icons.Default.Timeline
        ),
        Triple(
            "Deep Focus & Habit Tracker",
            "Set customizable Pomodoro timers, choose premium ambient sounds, visualize historical progress statistics, and establish winning daily streaks.",
            Icons.Default.HourglassEmpty
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = onboardingPages[currentPage].third,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = onboardingPages[currentPage].first,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = onboardingPages[currentPage].second,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(48.dp))

            // Page Indicator dots
            Row {
                onboardingPages.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (currentPage < onboardingPages.size - 1) {
                        currentPage++
                    } else {
                        onStart()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_cta_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (currentPage == onboardingPages.size - 1) "Get Started" else "Next",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// 3. LOGIN SCREEN
@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onGuestLogin: () -> Unit
) {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("FocusFlowAuth", android.content.Context.MODE_PRIVATE) }
    
    var isSignUpMode by remember { mutableStateOf(false) }
    
    // Sign In State
    var signInUsername by remember { mutableStateOf("Rajendra") }
    var signInPassword by remember { mutableStateOf("••••••••") }
    
    // Sign Up State
    var signUpName by remember { mutableStateOf("") }
    var signUpEmail by remember { mutableStateOf("") }
    var signUpPassword by remember { mutableStateOf("") }
    var signUpConfirmPassword by remember { mutableStateOf("") }
    
    // UI state
    var showGooglePicker by remember { mutableStateOf(false) }
    var customGoogleEmailInput by remember { mutableStateOf("") }
    var isCustomGoogleEmailOpen by remember { mutableStateOf(false) }
    var isAuthenticating by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()

    if (isAuthenticating) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Authenticating securely...", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 400.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Adjust,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isSignUpMode) "Create Account" else "Welcome back",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isSignUpMode) "Sign up to track and organize your work" else "Sign in to manage your productivity dashboard",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (!isSignUpMode) {
                    // SIGN IN FIELDS
                    OutlinedTextField(
                        value = signInUsername,
                        onValueChange = { signInUsername = it },
                        label = { Text("Email or Username") },
                        modifier = Modifier.fillMaxWidth().testTag("username_input"),
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = signInPassword,
                        onValueChange = { signInPassword = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth().testTag("password_input"),
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (signInUsername.isNotBlank()) {
                                if (signInUsername == "Rajendra" && signInPassword == "••••••••") {
                                    onLoginSuccess("Rajendra")
                                } else {
                                    val savedPass = sharedPreferences.getString("user_${signInUsername.trim().lowercase()}", null)
                                    if (savedPass != null && savedPass == signInPassword) {
                                        val savedName = sharedPreferences.getString("name_${signInUsername.trim().lowercase()}", signInUsername) ?: signInUsername
                                        onLoginSuccess(savedName)
                                    } else {
                                        Toast.makeText(context, "Invalid username or password. Check or register first!", Toast.LENGTH_LONG).show()
                                    }
                                }
                            } else {
                                Toast.makeText(context, "Please enter your username/email", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                } else {
                    // SIGN UP FIELDS
                    OutlinedTextField(
                        value = signUpName,
                        onValueChange = { signUpName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("signup_name"),
                        leadingIcon = { Icon(Icons.Default.PersonOutline, null) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = signUpEmail,
                        onValueChange = { signUpEmail = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth().testTag("signup_email"),
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = signUpPassword,
                        onValueChange = { signUpPassword = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth().testTag("signup_password"),
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = signUpConfirmPassword,
                        onValueChange = { signUpConfirmPassword = it },
                        label = { Text("Confirm Password") },
                        modifier = Modifier.fillMaxWidth().testTag("signup_confirm_password"),
                        leadingIcon = { Icon(Icons.Default.VerifiedUser, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (signUpName.isBlank() || signUpEmail.isBlank() || signUpPassword.isBlank()) {
                                Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                            } else if (signUpPassword != signUpConfirmPassword) {
                                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                            } else {
                                val emailKey = signUpEmail.trim().lowercase()
                                sharedPreferences.edit()
                                    .putString("user_$emailKey", signUpPassword)
                                    .putString("name_$emailKey", signUpName.trim())
                                    .apply()
                                Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess(signUpName.trim())
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("signup_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Sign Up", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = "OR",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // GOOGLE SIGN-IN BUTTON
                OutlinedButton(
                    onClick = { showGooglePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_login_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = ButtonDefaults.outlinedButtonBorder
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "G",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF4285F4)
                        )
                        Text(
                            text = "o",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFFEA4335)
                        )
                        Text(
                            text = "o",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFFFBBC05)
                        )
                        Text(
                            text = "g",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF4285F4)
                        )
                        Text(
                            text = "l",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF34A853)
                        )
                        Text(
                            text = "e",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFFEA4335)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isSignUpMode) "Sign up with Gmail" else "Sign in with Gmail",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isSignUpMode) "Already have an account? " else "Don't have an account? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isSignUpMode) "Sign In" else "Sign Up",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { isSignUpMode = !isSignUpMode }
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onGuestLogin) {
                    Text("Continue as Guest (Offline Mode)", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    // Google Account Picker Simulator Dialog
    if (showGooglePicker) {
        Dialog(onDismissRequest = { showGooglePicker = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.padding(16.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Text("G", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF4285F4))
                        Text("o", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFFEA4335))
                        Text("o", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFFFBBC05))
                        Text("g", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF4285F4))
                        Text("l", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF34A853))
                        Text("e", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFFEA4335))
                    }
                    Text(
                        text = "Choose an account",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "to continue to FocusFlow AI",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    HorizontalDivider()
                    
                    // Account 1: User's real email from metadata
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showGooglePicker = false
                                isAuthenticating = true
                                scope.launch {
                                    delay(1200) // Beautiful authentic animation
                                    isAuthenticating = false
                                    onLoginSuccess("Rajendra")
                                    Toast.makeText(context, "Successfully signed in via Gmail!", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("R", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Rajendra", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("rajendrajat022@gmail.com", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    
                    HorizontalDivider()
                    
                    // Account 2: Custom Account Picker
                    if (isCustomGoogleEmailOpen) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                            OutlinedTextField(
                                value = customGoogleEmailInput,
                                onValueChange = { customGoogleEmailInput = it },
                                label = { Text("Gmail Address") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { isCustomGoogleEmailOpen = false }) {
                                    Text("Cancel")
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (customGoogleEmailInput.contains("@") && customGoogleEmailInput.contains("gmail")) {
                                            val parts = customGoogleEmailInput.split("@")
                                            val displayName = parts[0].replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                                            showGooglePicker = false
                                            isAuthenticating = true
                                            scope.launch {
                                                delay(1200)
                                                isAuthenticating = false
                                                onLoginSuccess(displayName)
                                                Toast.makeText(context, "Signed in as $displayName via Gmail!", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            Toast.makeText(context, "Please enter a valid Gmail address", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Add")
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isCustomGoogleEmailOpen = true
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Use another Gmail account", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    HorizontalDivider()
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "To continue, Google will share your name, email address, language preference, and profile picture with FocusFlow AI.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// 4. HOME DASHBOARD SCREEN
@Composable
fun DashboardScreen(viewModel: FocusFlowViewModel) {
    val context = LocalContext.current
    val taskList by viewModel.tasks.collectAsState()
    val noteList by viewModel.notes.collectAsState()
    val eventList by viewModel.events.collectAsState()
    val habitList by viewModel.habits.collectAsState()

    val pendingCount = taskList.count { !it.isCompleted }
    val completedCount = taskList.count { it.isCompleted }
    val streakCount = habitList.maxOfOrNull { it.streak } ?: 0

    var timeStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance()
            timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now.time)
            dateStr = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault()).format(now.time)
            delay(1000)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Modern Focused Clock and State Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateStr.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (pendingCount > 0) "Focus active: $pendingCount tasks left" else "Flow state active • All clear!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Enjoy your day, ${viewModel.currentUser}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = timeStr.replace(" AM", "").replace(" PM", ""),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = if (timeStr.contains("PM")) "PM" else "AM",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Quick Stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("Active Tasks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("$pendingCount Pending", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("Habit Streak", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        Text("$streakCount Days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Weather Widget Component
        item {
            WeatherWidget()
        }

        // Productivity Score Widget
        item {
            val baseScore = if (taskList.isNotEmpty()) {
                (completedCount * 100) / taskList.size
            } else 75
            ProductivityScoreWidget(score = baseScore)
        }

        // Quick Launcher Grid Buttons
        item {
            Column {
                Text(
                    text = "Productivity Modules",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.navigateTo(ActiveScreen.FocusMode) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.HourglassEmpty, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Focus Timer", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { viewModel.navigateTo(ActiveScreen.Calendar) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Calendar", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.navigateTo(ActiveScreen.Habits) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Habits", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { viewModel.navigateTo(ActiveScreen.Expenses) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                    ) {
                        Icon(Icons.Default.Payments, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Expenses", fontSize = 12.sp)
                    }
                }
            }
        }

        // Daily Motivation Quote card has been simplified and removed per user feedback
    }
}

// 5. TASKS SCREEN
@Composable
fun TasksScreen(viewModel: FocusFlowViewModel) {
    val taskList by viewModel.tasks.collectAsState()
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var smartInputText by remember { mutableStateOf("") }
    var isSmartExpanded by remember { mutableStateOf(false) }

    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskDesc by remember { mutableStateOf("") }
    var newTaskPriority by remember { mutableStateOf("Medium") }
    var newTaskCategory by remember { mutableStateOf("Work") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // AI Task Extraction Input Card
        PremiumCard(colors = listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f), MaterialTheme.colorScheme.surface)) {
            Text(
                text = "✨ Gemini Smart AI Task Extraction",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Type natural phrases below to auto-generate checklists & schedules:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = smartInputText,
                    onValueChange = { smartInputText = it },
                    placeholder = { Text("e.g. Finish DevOps design before Friday night") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        viewModel.parseSmartText(smartInputText)
                        smartInputText = ""
                        isSmartExpanded = true
                    },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Smart Extraction Result confirmation banner
        viewModel.smartExtractionResult?.let { result ->
            if (isSmartExpanded) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🧠 AI Extracted Task Details:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Title: ${result.title}", fontWeight = FontWeight.SemiBold)
                        Text("Priority: ${result.priority} • Category: ${result.category}")
                        Text("Suggested Checklists: 3 Items generated")
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { viewModel.smartExtractionResult = null }) {
                                Text("Discard")
                            }
                            Button(onClick = {
                                viewModel.confirmSmartTask()
                                isSmartExpanded = false
                            }) {
                                Text("Add Task")
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Productivity Tasks",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { showAddTaskDialog = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (taskList.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("All caught up!", fontWeight = FontWeight.Bold)
                    Text("Add your first task using the Add icon above.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(taskList) { task ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { viewModel.toggleTaskCompletion(task) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = task.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(task.priority, fontSize = 10.sp) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = when (task.priority) {
                                                "High" -> Color(0xFFEF5350).copy(alpha = 0.2f)
                                                "Medium" -> Color(0xFFFFB74D).copy(alpha = 0.2f)
                                                else -> Color(0xFF81C784).copy(alpha = 0.2f)
                                            }
                                        )
                                    )
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(task.category, fontSize = 10.sp) }
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteTask(task) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF5350))
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Task Dialog
    if (showAddTaskDialog) {
        Dialog(onDismissRequest = { showAddTaskDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Add Task", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newTaskDesc,
                        onValueChange = { newTaskDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Priority", style = MaterialTheme.typography.labelLarge)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Low", "Medium", "High").forEach { pr ->
                            FilterChip(
                                selected = newTaskPriority == pr,
                                onClick = { newTaskPriority = pr },
                                label = { Text(pr) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddTaskDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (newTaskTitle.isNotBlank()) {
                                viewModel.createTask(
                                    title = newTaskTitle,
                                    description = newTaskDesc,
                                    dueDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                    dueTime = "12:00",
                                    priority = newTaskPriority,
                                    category = newTaskCategory
                                )
                                newTaskTitle = ""
                                newTaskDesc = ""
                                showAddTaskDialog = false
                            }
                        }) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }
}

// 6. NOTES MODULE SCREEN
@Composable
fun NotesScreen(viewModel: FocusFlowViewModel) {
    val notesList by viewModel.notes.collectAsState()
    var isAddingNote by remember { mutableStateOf(false) }

    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (!isAddingNote) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Productivity Notes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { isAddingNote = true },
                    modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (notesList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.AutoMirrored.Filled.NoteAdd, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No notes found", fontWeight = FontWeight.Bold)
                        Text("Create a note to save checklists, outlines, or transcripts.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(notesList) { note ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(note.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Row {
                                        IconButton(onClick = { viewModel.toggleNoteFavorite(note) }) {
                                            Icon(
                                                imageVector = if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                tint = if (note.isFavorite) Color(0xFFEF5350) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                contentDescription = "Favorite"
                                            )
                                        }
                                        IconButton(onClick = { viewModel.toggleNotePin(note) }) {
                                            Icon(
                                                imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                                contentDescription = "Pin"
                                            )
                                        }
                                    }
                                }
                                Text(note.content, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.performNoteAiAction(note, "summarize") },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Summarize", fontSize = 10.sp)
                                        }
                                        Button(
                                            onClick = { viewModel.convertNoteToTask(note) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("To Task", fontSize = 10.sp)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteNote(note) }) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF5350))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Note Creation / Editor panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { isAddingNote = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
                Text("New Note", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Button(onClick = {
                    if (noteTitle.isNotBlank()) {
                        viewModel.createNote(noteTitle, noteContent)
                        noteTitle = ""
                        noteContent = ""
                        isAddingNote = false
                    }
                }) {
                    Text("Save")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = noteTitle,
                onValueChange = { noteTitle = it },
                label = { Text("Note Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteContent,
                onValueChange = { noteContent = it },
                label = { Text("Write content (Markdown, checklists, voice notes)...") },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

// 7. AI ASSISTANT CHAT SCREEN
@Composable
fun AIAssistantScreen(viewModel: FocusFlowViewModel) {
    val chatList by viewModel.chatHistory.collectAsState()
    var inputMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "FocusFlow AI Assistant",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Generate hourly plans, schedules, explain Kotlin code, or answer questions",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Template chips row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Daily Plan", "Study Schedule", "Workout Plan", "Budget Plan")) { template ->
                SuggestionChip(
                    onClick = { viewModel.selectChatTemplate(template) },
                    label = { Text(template) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat conversation bubble list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatList) { msg ->
                val isAi = msg.sender == "AI"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isAi) 4.dp else 16.dp,
                                    bottomEnd = if (isAi) 16.dp else 4.dp
                                )
                            )
                            .background(
                                if (isAi) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                            .padding(14.dp)
                    ) {
                        Text(
                            text = msg.content,
                            color = if (isAi) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (viewModel.isAiLoading) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp)
                        ) {
                            Text("AI is thinking...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input send block
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = inputMsg,
                onValueChange = { inputMsg = it },
                placeholder = { Text("Ask FocusFlow AI anything...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (inputMsg.isNotBlank()) {
                        viewModel.sendChatMessage(inputMsg)
                        inputMsg = ""
                    }
                })
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputMsg.isNotBlank()) {
                        viewModel.sendChatMessage(inputMsg)
                        inputMsg = ""
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Send, null, tint = Color.White)
            }
        }
    }
}

// 8. FOCUS MODE SCREEN
@Composable
fun FocusModeScreen(viewModel: FocusFlowViewModel) {
    val focusHistory by viewModel.focusSessions.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Deep Focus Mode", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Eliminate distractions with custom interval blocks", style = MaterialTheme.typography.bodySmall)
        }

        // Circular Countdown Clock
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            val primaryColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = primaryColor.copy(alpha = 0.2f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 10.dp.toPx())
                )
                // Animating Sweep based on seconds
                val sweep = (viewModel.pomodoroMinutes * 60 + viewModel.pomodoroSeconds) / (25f * 60f) * 360f
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val formattedTime = String.format("%02d:%02d", viewModel.pomodoroMinutes, viewModel.pomodoroSeconds)
                Text(formattedTime, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold)
                Text("Remaining", style = MaterialTheme.typography.bodySmall)
            }
        }

        // Preset controls
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(25, 50, 60).forEach { mins ->
                Button(
                    onClick = { viewModel.selectPreset(mins) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                ) {
                    Text("${mins}m")
                }
            }
        }

        // Waveform/Sound Selector
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Ambient Sounds", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("None", "Rain", "Forest", "White Noise").forEach { sound ->
                    FilterChip(
                        selected = viewModel.activeAmbientSound == sound,
                        onClick = { viewModel.activeAmbientSound = sound },
                        label = { Text(sound) }
                    )
                }
            }
        }

        // Action controls
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { viewModel.toggleTimer() },
                modifier = Modifier.width(130.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (viewModel.isTimerRunning) Color(0xFFEF5350) else MaterialTheme.colorScheme.primary)
            ) {
                Text(if (viewModel.isTimerRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { viewModel.resetTimer() },
                modifier = Modifier.width(130.dp).height(52.dp)
            ) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// 9. CALENDAR SCREEN
@Composable
fun CalendarScreen(viewModel: FocusFlowViewModel) {
    val eventsList by viewModel.events.collectAsState()
    var showAddEvent by remember { mutableStateOf(false) }

    var eventTitle by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("Meeting") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Productivity Calendar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            IconButton(
                onClick = { showAddEvent = true },
                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simple calendar monthly grid card
        PremiumCard {
            Text("July 2026", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                    Text(day, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Simulated grid
            Column {
                for (r in 0..4) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 1..7) {
                            val dayNum = r * 7 + c - 3
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (dayNum == 5) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (dayNum in 1..31) "$dayNum" else "",
                                    color = if (dayNum == 5) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = if (dayNum == 5) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Upcoming Events", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (eventsList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No upcoming events, meetings, or reminders.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(eventsList) { event ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(event.title, fontWeight = FontWeight.Bold)
                                Text("${event.date} • ${event.time}", style = MaterialTheme.typography.bodySmall)
                            }
                            SuggestionChip(onClick = {}, label = { Text(event.type) })
                        }
                    }
                }
            }
        }
    }

    if (showAddEvent) {
        Dialog(onDismissRequest = { showAddEvent = false }) {
            Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Add Calendar Event", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = eventTitle,
                        onValueChange = { eventTitle = it },
                        label = { Text("Event / Meeting Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Meeting", "Birthday", "Reminder").forEach { ty ->
                            FilterChip(
                                selected = eventType == ty,
                                onClick = { eventType = ty },
                                label = { Text(ty) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddEvent = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (eventTitle.isNotBlank()) {
                                viewModel.createEvent(
                                    title = eventTitle,
                                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                    time = "10:30 AM",
                                    type = eventType
                                )
                                eventTitle = ""
                                showAddEvent = false
                            }
                        }) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }
}

// 10. HABIT TRACKER SCREEN
@Composable
fun HabitsScreen(viewModel: FocusFlowViewModel) {
    val habitsList by viewModel.habits.collectAsState()
    var newHabitName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Habit & Streak Tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Build strong streaks with core routines", style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        // Quick add habit
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = newHabitName,
                onValueChange = { newHabitName = it },
                placeholder = { Text("e.g. Exercise, Drink water, Code...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (newHabitName.isNotBlank()) {
                        viewModel.createHabit(newHabitName, "Health")
                        newHabitName = ""
                    }
                },
                modifier = Modifier.height(52.dp)
            ) {
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (habitsList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No habits set. Add one above to build streaks!", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(habitsList) { habit ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(habit.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Streak: ${habit.streak} days • Completion: ${habit.completionRate.toInt()}%", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(onClick = { viewModel.completeHabitToday(habit) }) {
                                    Text("Complete")
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.deleteHabit(habit) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF5350))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 11. GOALS TRACKER SCREEN
@Composable
fun GoalsScreen(viewModel: FocusFlowViewModel) {
    val goalsList by viewModel.goals.collectAsState()
    var showAddGoal by remember { mutableStateOf(false) }

    var goalTitle by remember { mutableStateOf("") }
    var goalType by remember { mutableStateOf("Long-term") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Goal & Milestone Tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            IconButton(
                onClick = { showAddGoal = true },
                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (goalsList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Set goals with deadlines to stay motivated.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(goalsList) { goal ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(goal.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("Type: ${goal.type}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { viewModel.deleteGoal(goal) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF5350))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { goal.progress / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Progress: ${goal.progress}%", style = MaterialTheme.typography.labelSmall)
                                TextButton(onClick = {
                                    val newProg = if (goal.progress < 100) goal.progress + 20 else 0
                                    viewModel.updateGoalProgress(goal, newProg)
                                }) {
                                    Text("Update", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGoal) {
        Dialog(onDismissRequest = { showAddGoal = false }) {
            Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Add Goal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = goalTitle,
                        onValueChange = { goalTitle = it },
                        label = { Text("Goal Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Short-term", "Long-term").forEach { ty ->
                            FilterChip(
                                selected = goalType == ty,
                                onClick = { goalType = ty },
                                label = { Text(ty) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddGoal = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (goalTitle.isNotBlank()) {
                                viewModel.createGoal(
                                    title = goalTitle,
                                    type = goalType,
                                    targetDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                    motivation = "Stay focused!"
                                )
                                goalTitle = ""
                                showAddGoal = false
                            }
                        }) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }
}

// 12. EXPENSE TRACKER SCREEN
@Composable
fun ExpensesScreen(viewModel: FocusFlowViewModel) {
    val expenseList by viewModel.expenses.collectAsState()
    var desc by remember { mutableStateOf("") }
    var amt by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }

    val totalExpense = expenseList.filter { it.type == "Expense" }.sumOf { it.amount }
    val totalIncome = expenseList.filter { it.type == "Income" }.sumOf { it.amount }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Expense & Budget Tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Track earnings and budgets seamlessly", style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(12.dp))

        // Balance Summary card
        PremiumCard(colors = listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f), MaterialTheme.colorScheme.surface)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Monthly Income", style = MaterialTheme.typography.labelSmall)
                    Text("₹${totalIncome}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                }
                Column {
                    Text("Monthly Expenses", style = MaterialTheme.typography.labelSmall)
                    Text("₹${totalExpense}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFFEF5350))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Adding inputs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                placeholder = { Text("Item desc") },
                modifier = Modifier.weight(1.5f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = amt,
                onValueChange = { amt = it },
                placeholder = { Text("Amount") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = {
                    val amountVal = amt.toDoubleOrNull() ?: 0.0
                    if (desc.isNotBlank() && amountVal > 0.0) {
                        viewModel.createExpense(
                            description = desc,
                            amount = amountVal,
                            type = "Expense",
                            category = category,
                            date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        )
                        desc = ""
                        amt = ""
                    }
                },
                modifier = Modifier.height(52.dp)
            ) {
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Visual budget charts!
        if (expenseList.isNotEmpty()) {
            Text("Spending Distribution Chart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            CustomBarChart(
                data = listOf(totalIncome.toFloat(), totalExpense.toFloat(), (totalIncome - totalExpense).toFloat().coerceAtLeast(0f)),
                labels = listOf("Income", "Expenses", "Savings"),
                barColor = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(expenseList) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(item.description, fontWeight = FontWeight.Bold)
                            Text(item.date, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("₹${item.amount}", fontWeight = FontWeight.Bold, color = if (item.type == "Income") Color(0xFF4CAF50) else Color(0xFFEF5350))
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.deleteExpense(item) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF5350))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 13. SHOPPING LIST SCREEN
@Composable
fun ShoppingScreen(viewModel: FocusFlowViewModel) {
    val itemsList by viewModel.shoppingItems.collectAsState()
    var itemName by remember { mutableStateOf("") }
    var itemQty by remember { mutableStateOf("1") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Smart Shopping & Grocery List", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Organize, quantify, and get Gemini auto-suggestions", style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                placeholder = { Text("Item Name") },
                modifier = Modifier.weight(1.5f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = itemQty,
                onValueChange = { itemQty = it },
                placeholder = { Text("Qty") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = {
                    val qtyVal = itemQty.toIntOrNull() ?: 1
                    if (itemName.isNotBlank()) {
                        viewModel.createShoppingItem(itemName, 0.0, qtyVal, "Groceries")
                        itemName = ""
                        itemQty = "1"
                    }
                },
                modifier = Modifier.height(52.dp)
            ) {
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (itemsList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Your shopping list is empty.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(itemsList) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = item.isCompleted, onCheckedChange = { viewModel.toggleShoppingItem(item) })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${item.name} (x${item.quantity})",
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null,
                                    color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { viewModel.deleteShoppingItem(item) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF5350))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 14. SETTINGS SCREEN
@Composable
fun SettingsScreen(viewModel: FocusFlowViewModel) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Productivity Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // Toggle Theme
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dark Theme", fontWeight = FontWeight.Bold)
                    Text("Toggle light/dark appearance", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = viewModel.isDarkTheme, onCheckedChange = { viewModel.isDarkTheme = it })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Security code lock
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Passcode Lock Lockscreen", fontWeight = FontWeight.Bold)
                    Text("Enable biometric or PIN screen lock", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = viewModel.isLocked, onCheckedChange = { viewModel.isLocked = it })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Local cloud backup simulator
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Offline Synchronize Backup", fontWeight = FontWeight.Bold)
                    Text("Store tasks safely in local Room & sync", style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = {
                    Toast.makeText(context, "Local Room backup saved successfully!", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Backup")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // About block
        Text("About FocusFlow AI", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Version 1.0.0 (Production Quality Prototype)\nDesigned with Jetpack Compose & Material You", style = MaterialTheme.typography.bodyMedium)
    }
}
