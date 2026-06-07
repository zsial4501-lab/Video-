package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.theme.*
import com.example.ui.model.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                VibeStreamMainApp()
            }
        }
    }
}

// Global UI Translation Dictionary
object TranslationEngine {
    var isUrdu = false

    @Composable
    fun get(en: String, ur: String): String {
        return if (isUrdu) ur else en
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VibeStreamMainApp() {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Localization and Theme Options
    var isUrduMode by remember { mutableStateOf(false) }
    var isDarkTheme by remember { mutableStateOf(true) }
    TranslationEngine.isUrdu = isUrduMode

    // Navigation and Session State
    var currentScreen by remember { mutableStateOf("splash") } // splash, auth, main
    var currentTab by remember { mutableStateOf("home") } // home, search, create, inbox, profile
    var showAdminDashboard by remember { mutableStateOf(false) }

    // Dummy Session User
    var loggedInUser by remember {
        mutableStateOf(
            UserProfile(
                id = "me",
                name = "Zead Sial",
                username = "zsial4501",
                avatarUrl = "ZS",
                bio = "AI Dev & Digital Creator | Customizing VibeStream applet.",
                followersCount = 14200,
                followingCount = 485,
                isVerified = false,
                verificationType = "None",
                creatorEarnings = 1250.75,
                coinBalance = 780,
                isPremium = false
            )
        )
    }

    // Auth screen inputs
    var authEmail by remember { mutableStateOf("") }
    var authPhone by remember { mutableStateOf("") }
    var authPassword by remember { mutableStateOf("") }
    var isRegisterState by remember { mutableStateOf(false) }

    // Live state lists
    val videoList = remember { mutableStateListOf<VideoItem>() }
    val commentsList = remember { mutableStateListOf<CommentItem>() }
    val chatRooms = remember { mutableStateListOf<ChatItem>() }
    val currentChatMessages = remember { mutableStateListOf<ChatMessage>() }
    val moderationReports = remember { mutableStateListOf<ModerationReport>() }

    // Active States in Views
    var selectedVideoId by remember { mutableStateOf("vid_1") }
    var activeChatPartner by remember { mutableStateOf<ChatItem?>(null) }
    var activeGiftEffect by remember { mutableStateOf<VirtualGift?>(null) }
    var giftAnimationTimer by remember { mutableStateOf(0) }

    // Dialog Toggles
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showGiftingDialog by remember { mutableStateOf(false) }
    var showVerificationDialog by remember { mutableStateOf(false) }

    // Initialize Mock Data
    LaunchedEffect(Unit) {
        // Videos
        videoList.addAll(
            listOf(
                VideoItem(
                    id = "vid_1",
                    creatorName = "Ayesha Khan",
                    creatorUsername = "ayesha_tech",
                    creatorAvatarUrl = "AK",
                    description = "Exploring AI Models on edge devices. Is it possible? Coding in Kotlin!",
                    descriptionUr = "موبائل پر مصنوعی ذہانت کے ماڈلز کا جائزہ۔ کیا یہ ممکن ہے؟ کوٹلن میں پروگرامنگ!",
                    videoSimColorHex = "FF00E5FF",
                    patternType = 1,
                    likes = 4820,
                    comments = 241,
                    shares = 890,
                    saves = 1320,
                    reposts = 412,
                    soundName = "Future Electronic Beats (Original Sound)",
                    isVerified = true,
                    activeFilter = "Neon cyber",
                    EnglishCaptions = listOf("We are initializing the edge models...", "Loading tensor coordinates...", "Compilation success! Runs 90fps"),
                    UrduCaptions = listOf("ہم ایج ماڈلز کو لوڈ کر رہے ہیں...", "ٹانسر کوآرڈینیٹس لوڈ ہو رہے ہیں...", "کمپائل کامیاب! 90 فریم فی سیکنڈ")
                ),
                VideoItem(
                    id = "vid_2",
                    creatorName = "Bilal Siddiqui",
                    creatorUsername = "bilal_vlogs",
                    creatorAvatarUrl = "BS",
                    description = "Chasing clouds in Northern Pakistan. Visuals graded with cinematic blue filters! 🌲🏔️",
                    descriptionUr = "شمالی پاکستان میں بادلوں کا تعاقب۔ خوبصورت سینماٹک نیلے رنگ کے فلٹرز کا کمال!",
                    videoSimColorHex = "FF29B6F6",
                    patternType = 2,
                    likes = 9810,
                    comments = 743,
                    shares = 1980,
                    saves = 3400,
                    reposts = 1020,
                    soundName = "Peaceful Acoustic Chords",
                    isVerified = false,
                    activeFilter = "Cinematic Blue",
                    EnglishCaptions = listOf("Reaching Naran Valley...", "The mist covers the lake.", "Peace is found in calm peaks."),
                    UrduCaptions = listOf("ناران وادی کی بلندیوں پر...", "بادلوں کی چادر جھیل پر پھیلی ہے۔", "سکون پہاڑوں میں چھپا ہے۔")
                ),
                VideoItem(
                    id = "vid_3",
                    creatorName = "VibeStream Live AI",
                    creatorUsername = "ai_stream_official",
                    creatorAvatarUrl = "AI",
                    description = "🔴 LIVE: AI Bot generating interactive music and replying to audience gifts in real-time!",
                    descriptionUr = "🔴 براہ راست: مصنوعی ذہانت کا بوٹ جو موسیقی بنا رہا ہے اور لائیو تحفوں کا جواب دے رہا ہے!",
                    videoSimColorHex = "FFAB47BC",
                    patternType = 3,
                    likes = 12500,
                    comments = 980,
                    shares = 4500,
                    saves = 1200,
                    reposts = 780,
                    soundName = "Dynamic AI Synthesizer",
                    isVerified = true,
                    isLive = true,
                    liveViewers = 3105,
                    activeFilter = "Glow Pulse"
                )
            )
        )

        // Comments mockup
        commentsList.addAll(
            listOf(
                CommentItem("c1", "Amna Shah", "AS", "This AI integration is absolutely pristine!", "یہ اے آئی انٹیگریشن واقعی کمال کی ہے!", 245, "2h ago"),
                CommentItem("c2", "Kamran Gilani", "KG", "Urdu translations are solid. Keep it up!", "اردو ترجمہ بہت بہترین ہے۔ شاباش!", 112, "3h ago"),
                CommentItem("c3", "Sophia Reed", "SR", "Can you share the compile script path for this app?", "کیا آپ اس ایپ کا کمپائل پاتھ شیئر کر سکتے ہیں؟", 24, "5h ago")
            )
        )

        // Chat Rooms Mock
        chatRooms.addAll(
            listOf(
                ChatItem("ch1", "AI-Vibe-Bot", "🤖", "How can I help you customize your video filters today?", "آج ویڈیو فلٹرز کو تبدیل کرنے میں، میں آپ کی کیا مدد کروں؟", isAI = true, unreadCount = 1),
                ChatItem("ch2", "Hassan Shah", "HS", "Check out the design concept for our social engine.", "ہمارے سوشل انجن کا نیا ڈیزائن کاپی دیکھیں۔", isAI = false, unreadCount = 0),
                ChatItem("ch3", "Urdu Poetry Daily", "🇵🇰", "New trending viral hashtags are populated.", "نئے ٹرینڈنگ ہیش ٹیگز شامل کر دیے گئے ہیں۔", isAI = false, unreadCount = 2)
            )
        )

        // Prepopulate chat logs
        currentChatMessages.addAll(
            listOf(
                ChatMessage("m1", "them", "Hello there! I am AI-Vibe-Bot, your smart assistant here. Send me ideas to design video captions or text reviews!", timestamp = "05:30"),
                ChatMessage("m2", "me", "Hi, can you suggest trending tags for my next tech video on Jetpack Compose?", timestamp = "05:31"),
                ChatMessage("m3", "them", "Absolutely! AI suggests: #JetpackCompose #AIStudio #VibeStream #KotlinVibes #CreativeCoding. High views guaranteed!", timestamp = "05:31")
            )
        )

        // Prepopulate moderation
        moderationReports.addAll(
            listOf(
                ModerationReport("rep1", "Comment", "Spammer99", "Earn $5000 a day easily click here malicious.url", "Spam Advertising", "High", "04:10"),
                ModerationReport("rep2", "Video", "Rogue_Clips", "Aggressive screaming and dangerous motorcycle stunts without helmet", "Harmful Content / Safety", "Medium", "05:00")
            )
        )
    }

    // Simulated background timer for Active GIF particles and live viewer updates
    LaunchedEffect(giftAnimationTimer) {
        if (giftAnimationTimer > 0) {
            delay(100)
            giftAnimationTimer -= 10
            if (giftAnimationTimer <= 0) {
                activeGiftEffect = null
            }
        }
    }

    // Dynamic UI styling layout frame
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (isDarkTheme) Color(0xFF070B13) else Color(0xFFF5F8FC),
        contentColor = if (isDarkTheme) Color(0xFFF2F5FA) else Color(0xFF1A2238)
    ) {
        when (currentScreen) {
            "splash" -> {
                // High-End Splendid Launch Screen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF070B13), Color(0xFF101726), Color(0xFF030509))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    var animateLogo by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        animateLogo = true
                        delay(2500)
                        currentScreen = "auth"
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Glossy Electric Blue Ring
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFF00E5FF), Color(0xFF3F51B5).copy(alpha = 0.2f))
                                    ),
                                    shape = CircleShape
                                )
                                .border(
                                    2.dp,
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF29B6F6), Color(0xFFAB47BC))
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF070B13),
                                modifier = Modifier
                                    .size(60.dp)
                                    .offset(x = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "VIBESTREAM AI",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF2F5FA),
                            letterSpacing = 4.sp
                        )

                        Text(
                            text = if (isUrduMode) "مستقبل کا لائیو سوشل پلیٹ فارم" else "The Future Intelligent Social Engine",
                            fontSize = 14.sp,
                            color = Color(0xFF29B6F6),
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        CircularProgressIndicator(
                            color = Color(0xFF29B6F6),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            "auth" -> {
                // Interactive Onboarding Login Screen supporting Credentials, Google, & Phone
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDarkTheme) listOf(Color(0xFF070B13), Color(0xFF101726))
                                else listOf(Color(0xFFE8EEF8), Color(0xFFF5F8FC))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(24.dp)
                            .background(
                                if (isDarkTheme) Color(0xFF101726).copy(alpha = 0.85f) else Color.White,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .border(
                                1.dp,
                                if (isDarkTheme) Color(0xFF29B6F6).copy(alpha = 0.2f) else Color(0xFFE8EEF8),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Theme & Language switch headers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { isDarkTheme = !isDarkTheme }) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = "Theme Toggle",
                                    tint = if (isDarkTheme) Color(0xFFF2F5FA) else Color(0xFF1A2238)
                                )
                            }
                            TextButton(onClick = { isUrduMode = !isUrduMode }) {
                                Text(
                                    text = if (isUrduMode) "English" else "اردو",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF29B6F6)
                                )
                            }
                        }

                        Text(
                            text = if (isRegisterState) {
                                TranslationEngine.get("Create Account", "اکاؤنٹ بنائیں")
                            } else {
                                TranslationEngine.get("Welcome to VibeStream", "وائب اسٹریم پر خوش آمدید")
                            },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF2F5FA) else Color(0xFF1A2238)
                        )

                        Text(
                            text = if (isRegisterState) {
                                TranslationEngine.get("Join the dynamic AI social media era", "مصنوعی ذہانت کے اس نئے سوشل دور میں شامل ہوں")
                            } else {
                                TranslationEngine.get("Connect with verified AI creators globally", "دنیا بھر کے مصدقہ تخلیق کاروں سے جڑیں")
                            },
                            fontSize = 12.sp,
                            color = if (isDarkTheme) Color(0xFF8A9BB4) else Color(0xFF1A2238).copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Credentials Entry
                        OutlinedTextField(
                            value = authEmail,
                            onValueChange = { authEmail = it },
                            label = { Text(TranslationEngine.get("Email Address", "ای میل ایڈریس")) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = authPhone,
                            onValueChange = { authPhone = it },
                            label = { Text(TranslationEngine.get("Phone Number (Optional)", "فون نمبر (اختیاری)")) },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = authPassword,
                            onValueChange = { authPassword = it },
                            label = { Text(TranslationEngine.get("Password", "پاس ورڈ")) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Primary Login/Register Button
                        Button(
                            onClick = {
                                if (authEmail.isNotEmpty() && authPassword.isNotEmpty()) {
                                    Toast.makeText(context, "Welcome, $authEmail!", Toast.LENGTH_SHORT).show()
                                    currentScreen = "main"
                                } else {
                                    // Fallback onboarding bypass for convenient AI Studio testing
                                    Toast.makeText(context, "Welcome as Virtual Guest!", Toast.LENGTH_SHORT).show()
                                    currentScreen = "main"
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF29B6F6),
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = if (isRegisterState) {
                                    TranslationEngine.get("Register Now", "رجسٹر کریں")
                                } else {
                                    TranslationEngine.get("Secure Login", "محفوظ لاگ ان")
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Alternative Google or Phone integration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    Toast.makeText(context, "Google Auth Success!", Toast.LENGTH_SHORT).show()
                                    currentScreen = "main"
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF29B6F6)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Google", fontSize = 12.sp)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    Toast.makeText(context, "OTP Sent to Phone!", Toast.LENGTH_SHORT).show()
                                    currentScreen = "main"
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = Color(0xFF29B6F6)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SMS OTP", fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Registration Flip toggle
                        TextButton(onClick = { isRegisterState = !isRegisterState }) {
                            Text(
                                text = if (isRegisterState) {
                                    TranslationEngine.get("Already have an account? Sign In", "پہلے سے اکاؤنٹ موجود ہے؟ سائن ان")
                                } else {
                                    TranslationEngine.get("New Creator? Create an Account", "نئے صارف ہیں؟ اکاؤنٹ بنائیں")
                                },
                                color = Color(0xFF8A9BB4),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            "main" -> {
                // Main Application Hub Scaffold
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFF00E5FF),
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                    Text(
                                        text = "VibeStream AI",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        letterSpacing = 2.sp,
                                        color = if (isDarkTheme) Color(0xFFF2F5FA) else Color(0xFF1A2238)
                                    )
                                }
                            },
                            actions = {
                                // Admin Link if allowed
                                Button(
                                    onClick = { showAdminDashboard = !showAdminDashboard },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (showAdminDashboard) Color(0xFFFF5252) else Color(0xFF101726),
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showAdminDashboard) Icons.Default.Close else Icons.Default.Security,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (showAdminDashboard) {
                                            TranslationEngine.get("Exit Admin", "ایڈمن بند کریں")
                                        } else {
                                            TranslationEngine.get("Admin Console", "ایڈمن پینل")
                                        },
                                        fontSize = 11.sp
                                    )
                                }

                                // Interactive Global Switches (Language, Light/Dark theme)
                                IconButton(onClick = { isDarkTheme = !isDarkTheme }) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Theme",
                                        tint = if (isDarkTheme) Color(0xFFF2F5FA) else Color(0xFF1A2238)
                                    )
                                }

                                TextButton(onClick = { isUrduMode = !isUrduMode }) {
                                    Text(
                                        text = if (isUrduMode) "EN" else "اردو",
                                        color = Color(0xFF00E5FF),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = if (isDarkTheme) Color(0xFF070B13) else Color(0xFFF5F8FC)
                            )
                        )
                    },
                    bottomBar = {
                        // Standard Interactive Social Media Bottom Navigation Buttons
                        NavigationBar(
                            containerColor = if (isDarkTheme) Color(0xFF030509) else Color(0xFFE8EEF8),
                            tonalElevation = 8.dp
                        ) {
                            val tabs = listOf(
                                Triple("home", Icons.Default.Home, TranslationEngine.get("Home", "ہوم")),
                                Triple("search", Icons.Default.Search, TranslationEngine.get("Explore", "سرچ")),
                                Triple("create", Icons.Default.AddCircle, TranslationEngine.get("Studio", "تخلیق")),
                                Triple("inbox", Icons.Default.Mail, TranslationEngine.get("Chat", "چیٹ")),
                                Triple("profile", Icons.Default.Person, TranslationEngine.get("Profile", "پروفائل"))
                            )
                            tabs.forEach { (tabId, icon, label) ->
                                NavigationBarItem(
                                    selected = currentTab == tabId && !showAdminDashboard,
                                    onClick = {
                                        currentTab = tabId
                                        showAdminDashboard = false
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            modifier = if (tabId == "create") Modifier.size(36.dp) else Modifier
                                        )
                                    },
                                    label = { Text(label, fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (tabId == "create") Color(0xFFFF5252) else Color(0xFF29B6F6),
                                        unselectedIconColor = if (isDarkTheme) Color(0xFF8A9BB4) else Color(0xFF6E7B92),
                                        selectedTextColor = Color(0xFF29B6F6),
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (showAdminDashboard) {
                            AdminDashboardScreen(
                                isDarkTheme = isDarkTheme,
                                reports = moderationReports,
                                onApproveReport = { rep ->
                                    moderationReports.remove(rep)
                                    Toast.makeText(context, "Content Cleared & Re-instated!", Toast.LENGTH_SHORT).show()
                                },
                                onDeleteViolator = { rep ->
                                    moderationReports.remove(rep)
                                    Toast.makeText(context, "Violating Content deleted successfully!", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            // Render user tabs
                            when (currentTab) {
                                "home" -> {
                                    ShortVideoFeedView(
                                        isDarkTheme = isDarkTheme,
                                        videos = videoList,
                                        selectedVideoId = selectedVideoId,
                                        onVideoSelect = { selectedVideoId = it },
                                        onLikeClick = { id ->
                                            val index = videoList.indexOfFirst { it.id == id }
                                            if (index >= 0) {
                                                val v = videoList[index]
                                                videoList[index] = v.copy(likes = v.likes + 1)
                                            }
                                        },
                                        onCommentClick = { id ->
                                            selectedVideoId = id
                                            showCommentsSheet = true
                                        },
                                        onGiftClick = { id ->
                                            selectedVideoId = id
                                            showGiftingDialog = true
                                        },
                                        onShareClick = {
                                            Toast.makeText(context, "Share Link Copied!", Toast.LENGTH_SHORT).show()
                                        },
                                        onRepostClick = { id ->
                                            val index = videoList.indexOfFirst { it.id == id }
                                            if (index >= 0) {
                                                val v = videoList[index]
                                                videoList[index] = v.copy(reposts = v.reposts + 1)
                                                Toast.makeText(context, "Video Reposted to your timeline!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onSaveClick = {
                                            Toast.makeText(context, "Video Saved to Favorites!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }

                                "search" -> {
                                    SearchAndExploreView(
                                        isDarkTheme = isDarkTheme,
                                        videos = videoList,
                                        onSelectVideo = {
                                            selectedVideoId = it
                                            currentTab = "home"
                                        }
                                    )
                                }

                                "create" -> {
                                    VideoCreatorStudioView(
                                        isDarkTheme = isDarkTheme,
                                        onExportFinished = { videoItem ->
                                            videoList.add(0, videoItem)
                                            selectedVideoId = videoItem.id
                                            currentTab = "home"
                                        }
                                    )
                                }

                                "inbox" -> {
                                    InboxAndAIChatRoom(
                                        isDarkTheme = isDarkTheme,
                                        chatRooms = chatRooms,
                                        currentMessages = currentChatMessages,
                                        activeChatPartner = activeChatPartner,
                                        onSelectRoom = { activeChatPartner = it },
                                        onBackToRooms = { activeChatPartner = null },
                                        onSendMessage = { text ->
                                            // Handle SPAM Content Moderator Triggered by Input
                                            val blockedKeywords = listOf("spam", "hack", "scam", "abuse", "hate")
                                            val isBlocked = blockedKeywords.any { text.lowercase().contains(it) }

                                            val myMsg = ChatMessage(
                                                id = "msg_${System.currentTimeMillis()}",
                                                senderId = "me",
                                                text = text,
                                                timestamp = "05:45",
                                                isModerationFailed = isBlocked
                                            )
                                            currentChatMessages.add(myMsg)

                                            if (isBlocked) {
                                                // Log the infraction automatically inside the Admin Moderation Console!
                                                moderationReports.add(
                                                    ModerationReport(
                                                        id = "rep_${System.currentTimeMillis()}",
                                                        type = "Chat",
                                                        violatorName = loggedInUser.username,
                                                        contentExcerpt = text,
                                                        violationReason = "AI Keyword Filter: Profanity/Spam Triggered",
                                                        severity = "High",
                                                        timestamp = "Just Now"
                                                    )
                                                )
                                                Toast.makeText(context, "Message Blocked by AI Moderation!", Toast.LENGTH_LONG).show()
                                            } else {
                                                // Trigger Interactive Auto AI Response system if chat is with chatbot
                                                if (activeChatPartner?.isAI == true) {
                                                    coroutineScope.launch {
                                                        delay(1200)
                                                        val aiRepText = generateSimulatedAIAnswer(text, isUrduMode)
                                                        currentChatMessages.add(
                                                            ChatMessage(
                                                                id = "msg_ai_${System.currentTimeMillis()}",
                                                                senderId = "them",
                                                                text = aiRepText,
                                                                timestamp = "05:46"
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }

                                "profile" -> {
                                    UserProfileScreen(
                                        isDarkTheme = isDarkTheme,
                                        user = loggedInUser,
                                        onTriggerApplyVerified = { showVerificationDialog = true },
                                        onBuyPremium = {
                                            loggedInUser = loggedInUser.copy(isPremium = true, isVerified = true, verificationType = "Celebrity")
                                            Toast.makeText(context, "Upgraded to Premium VIP successfully!", Toast.LENGTH_LONG).show()
                                        },
                                        onAddCoins = { amount ->
                                            loggedInUser = loggedInUser.copy(coinBalance = loggedInUser.coinBalance + amount)
                                        }
                                    )
                                }
                            }
                        }

                        // Premium Visual Overlay Ads (Disappears if premium purchased!)
                        if (!loggedInUser.isPremium && (currentTab == "home" || currentTab == "profile") && !showAdminDashboard) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .background(Color(0xFFAB47BC))
                                    .padding(vertical = 4.dp, horizontal = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = TranslationEngine.get(
                                            "AD: Grab 50% off Premium VIP to remove Ads! Click Profile.",
                                            "اشتہار: اشتہارات ہٹانے کے لیے پریمیم 50 فیصد چھوٹ حاصل کریں!"
                                        ),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color.Yellow,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        // Particle Gifting Floating Animation Effects Rendered directly over the UI
                        activeGiftEffect?.let { gift ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = gift.iconEmoji,
                                        fontSize = 90.sp,
                                        modifier = Modifier.animateContentSize()
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = TranslationEngine.get(
                                            "Gifting Event: ${gift.name} Launched! 🚀",
                                            "تحفہ بھیجا گیا: ${gift.nameUr} 🚀"
                                        ),
                                        fontSize = 18.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // BOTTOM SHEETS & INTERACTIVE OVERLAY DIALOGS

    // 1. Comments list sheet
    if (showCommentsSheet) {
        val activeVideo = videoList.find { it.id == selectedVideoId }
        Dialog(onDismissRequest = { showCommentsSheet = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = if (isDarkTheme) Color(0xFF101726) else Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = TranslationEngine.get("Comments (${activeVideo?.comments ?: 0})", "تبصرے (${activeVideo?.comments ?: 0})"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (isDarkTheme) Color.White else Color(0xFF1A2238)
                        )
                        IconButton(onClick = { showCommentsSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(commentsList) { comment ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF29B6F6), shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = comment.commenterAvatarUrl,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(comment.commenterName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        text = TranslationEngine.get(comment.textEn, comment.textUr),
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Row(
                                        modifier = Modifier.padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(comment.timeAgo, fontSize = 11.sp, color = Color.Gray)
                                        Text("❤️ ${comment.likesCount}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }

                    // Add custom comment text bar
                    var newCommentText by remember { mutableStateOf("") }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCommentText,
                            onValueChange = { newCommentText = it },
                            placeholder = { Text(TranslationEngine.get("Add comment...", "تبصرہ شامل کریں...")) },
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            shape = RoundedCornerShape(20.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                        IconButton(
                            onClick = {
                                if (newCommentText.isNotEmpty()) {
                                    commentsList.add(
                                        0,
                                        CommentItem(
                                            id = "c_${System.currentTimeMillis()}",
                                            commenterName = loggedInUser.name,
                                            commenterAvatarUrl = loggedInUser.avatarUrl,
                                            textEn = newCommentText,
                                            textUr = newCommentText,
                                            likesCount = 0,
                                            timeAgo = "1s ago"
                                        )
                                    )
                                    // Update video comment stats counter
                                    val idx = videoList.indexOfFirst { it.id == selectedVideoId }
                                    if (idx >= 0) {
                                        videoList[idx] = videoList[idx].copy(comments = videoList[idx].comments + 1)
                                    }
                                    newCommentText = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF29B6F6))
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                        }
                    }
                }
            }
        }
    }

    // 2. Premium Virtual Gifting Selector Dialog
    if (showGiftingDialog) {
        val activeVideo = videoList.find { it.id == selectedVideoId }
        val gifts = listOf(
            VirtualGift("g1", "Rose", "گلاب", 5, "🌹", "#FF29B6F6"),
            VirtualGift("g2", "Super Heart", "سپر دل", 20, "💖", "#FFAB47BC"),
            VirtualGift("g3", "Vibe Diamond", "ہیرا", 100, "💎", "#00E5FF"),
            VirtualGift("g4", "Golden Rocket", "راکٹ", 500, "🚀", "#FFB300")
        )

        Dialog(onDismissRequest = { showGiftingDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                color = if (isDarkTheme) Color(0xFF101726) else Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = TranslationEngine.get("Virtual Gifts Store", "لائیو ورچوئل تحائف ورثہ"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF29B6F6)
                    )
                    Text(
                        text = TranslationEngine.get(
                            "Support creators and unleash interactive particle animations!",
                            "پبلشر کی مدد کریں اور متحرک اینیمیشن اسپارکس شروع کریں!"
                        ),
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Coins header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isDarkTheme) Color(0xFF070B13) else Color(0xFFE8EEF8),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(TranslationEngine.get("Your Coin Balance:", "آپ کے کوائنز کی تعداد:"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            text = "🪙 ${loggedInUser.coinBalance}",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFB300),
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Gifts grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gifts.forEach { gift ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        Color(0xFF29B6F6).copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (loggedInUser.coinBalance >= gift.coinCost) {
                                            // Deduct coin balance
                                            loggedInUser = loggedInUser.copy(coinBalance = loggedInUser.coinBalance - gift.coinCost)
                                            // Trigger floating gift animation overlay states
                                            activeGiftEffect = gift
                                            giftAnimationTimer = 180
                                            showGiftingDialog = false

                                            // Increase analytics rewards of the active video
                                            Toast
                                                .makeText(
                                                    context,
                                                    "Sent ${gift.name} to ${activeVideo?.creatorName}!",
                                                    Toast.LENGTH_LONG
                                                )
                                                .show()
                                        } else {
                                            Toast
                                                .makeText(
                                                    context,
                                                    "Insufficient coins! Upgrade in Profile screen.",
                                                    Toast.LENGTH_LONG
                                                )
                                                .show()
                                        }
                                    }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(gift.iconEmoji, fontSize = 28.sp)
                                Text(
                                    text = TranslationEngine.get(gift.name, gift.nameUr),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text("🪙 ${gift.coinCost}", fontSize = 11.sp, color = Color(0xFFFFB300))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { showGiftingDialog = false }) {
                        Text(TranslationEngine.get("Cancel", "منسوخ کریں"), color = Color.Gray)
                    }
                }
            }
        }
    }

    // 3. Request Profile Verification Badge Dialog Form
    if (showVerificationDialog) {
        var verifyBioDocumentType by remember { mutableStateOf("CNIC/Passport") }
        var verifyCategory by remember { mutableStateOf("Content Creator") }
        var verifyDocumentNo by remember { mutableStateOf("") }
        var isSubmitting by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showVerificationDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                color = if (isDarkTheme) Color(0xFF101726) else Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = Color(0xFF29B6F6),
                        modifier = Modifier.size(50.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = TranslationEngine.get("Apply for Verification Badge", "تصدیق شدہ بیج کی درخواست"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = TranslationEngine.get(
                            "Get verified as Creator (Gold), Celebrity (Blue) or Autonomous AI (Green)",
                            "تصدیق حاصل کریں: کریئٹر (سونے کا)، مشہور شخصیت (نیلا) یا خودکار اے آئی (سبز)"
                        ),
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Form Fields
                    OutlinedTextField(
                        value = verifyDocumentNo,
                        onValueChange = { verifyDocumentNo = it },
                        label = { Text(TranslationEngine.get("ID / Document Number", "شناختی کارڈ نمبر")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = TranslationEngine.get("Verification target type:", "درخواست کا زمرہ:"),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Creator", "Celebrity", "AI Partner").forEach { cat ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (verifyCategory == cat) Color(0xFF29B6F6) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(1.dp, Color(0xFF29B6F6), shape = RoundedCornerShape(8.dp))
                                    .clickable { verifyCategory = cat }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (verifyCategory == cat) Color.Black else if (isDarkTheme) Color.White else Color.Black
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color(0xFF29B6F6), modifier = Modifier.size(24.dp))
                    } else {
                        Button(
                            onClick = {
                                if (verifyDocumentNo.isNotEmpty()) {
                                    isSubmitting = true
                                    coroutineScope.launch {
                                        delay(1500)
                                        // Update logged in user badge stats
                                        loggedInUser = loggedInUser.copy(
                                            isVerified = true,
                                            verificationType = verifyCategory
                                        )
                                        isSubmitting = false
                                        showVerificationDialog = false
                                        Toast.makeText(context, "Verification Approved! Badge Unlocked.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Please enter your ID number!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(TranslationEngine.get("Submit Application", "درخواست جمع کروائیں"))
                        }
                    }
                }
            }
        }
    }
}

// SIMULATED DIGITAL SHORT VIDEO FEED (Vertical scroll with standard HUD Overlays)
@Composable
fun ShortVideoFeedView(
    isDarkTheme: Boolean,
    videos: List<VideoItem>,
    selectedVideoId: String,
    onVideoSelect: (String) -> Unit,
    onLikeClick: (String) -> Unit,
    onCommentClick: (String) -> Unit,
    onGiftClick: (String) -> Unit,
    onShareClick: () -> Unit,
    onRepostClick: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    val listState = rememberLazyListState()

    // Detect active video currently centered on screen
    var activeVideo = videos.find { it.id == selectedVideoId } ?: videos.firstOrNull()

    LaunchedEffect(listState.firstVisibleItemIndex) {
        if (listState.firstVisibleItemIndex in videos.indices) {
            onVideoSelect(videos[listState.firstVisibleItemIndex].id)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        items(videos) { video ->
            Box(
                modifier = Modifier
                    .fillParentMaxSize()
                    .border(1.dp, Color(0xFF101726))
            ) {
                // Interactive dynamic Canvas-based Creative Video Simulator
                VideoArtFlowCanvas(
                    colorHex = video.videoSimColorHex,
                    patternType = video.patternType,
                    activeFilter = video.activeFilter
                )

                // Bottom Gradient Shade for Overlay Text legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                startY = 400f
                            )
                        )
                )

                // Top-Left Filter Badge
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .align(Alignment.TopStart)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FilterFrames,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = video.activeFilter,
                            color = Color(0xFF00E5FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Center Live stream tag indicator
                if (video.isLive) {
                    Box(
                        modifier = Modifier
                            .offset(y = 16.dp)
                            .background(Color(0xFFFF1744), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        Text(
                            text = TranslationEngine.get("LIVE • ${video.liveViewers} watching", "براہ راست • ${video.liveViewers} ناظرین"),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bottom Left Info Overlay: Creator profile, verification, dynamic auto generated AI captions
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.78f)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF29B6F6), Color(0xFFAB47BC))
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(video.creatorAvatarUrl, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = video.creatorName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                if (video.isVerified) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Creator",
                                        tint = Color(0xFF29B6F6),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "@${video.creatorUsername}",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                        }

                        // Follow button indicator
                        Box(
                            modifier = Modifier
                                .border(1.dp, Color(0xFF29B6F6), shape = RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(TranslationEngine.get("Follow", "فالو کریں"), color = Color(0xFF29B6F6), fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = TranslationEngine.get(video.description, video.descriptionUr),
                        color = Color.White,
                        fontSize = 13.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(13.dp))
                        Text(
                            text = video.soundName,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // DYNAMIC AI AUTOCAPTIONS TRANSCRIPTION FEED BAR
                    if (video.EnglishCaptions.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF29B6F6).copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp))
                                .padding(10.dp)
                                .fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF29B6F6), shape = RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("AI CAPTION", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))

                                // Loop simulated captions dynamically
                                val textIndex = (System.currentTimeMillis() / 4000 % video.EnglishCaptions.size).toInt()
                                val labelText = if (TranslationEngine.isUrdu) {
                                    video.UrduCaptions.getOrNull(textIndex) ?: ""
                                } else {
                                    video.EnglishCaptions.getOrNull(textIndex) ?: ""
                                }

                                Text(
                                    text = "\" $labelText \"",
                                    color = GlowBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Right HUD Action bar side buttons (Like, comment, save, share, gifts, repost)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 32.dp, end = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Like button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { onLikeClick(video.id) },
                            modifier = Modifier
                                .background(Color.DarkGray.copy(alpha = 0.6f), shape = CircleShape)
                                .size(46.dp)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Color.Red)
                        }
                        Text(formatShorthand(video.likes), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Comment button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { onCommentClick(video.id) },
                            modifier = Modifier
                                .background(Color.DarkGray.copy(alpha = 0.6f), shape = CircleShape)
                                .size(46.dp)
                        ) {
                            Icon(Icons.Default.Comment, contentDescription = "Comment", tint = Color.White)
                        }
                        Text(formatShorthand(video.comments), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Repost button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { onRepostClick(video.id) },
                            modifier = Modifier
                                .background(Color.DarkGray.copy(alpha = 0.6f), shape = CircleShape)
                                .size(46.dp)
                        ) {
                            Icon(Icons.Default.Repeat, contentDescription = "Repost", tint = Color.White)
                        }
                        Text(formatShorthand(video.reposts), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Save Bookmark button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { onSaveClick() },
                            modifier = Modifier
                                .background(Color.DarkGray.copy(alpha = 0.6f), shape = CircleShape)
                                .size(46.dp)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = "Save", tint = Color.White)
                        }
                        Text(formatShorthand(video.saves), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Virtual Gifting Event Button (Rose, rocket popup particles)
                    IconButton(
                        onClick = { onGiftClick(video.id) },
                        modifier = Modifier
                            .background(
                                color = Color(0xFFFFB300),
                                shape = CircleShape
                            )
                            .size(50.dp)
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = "Gift Store", tint = Color.Black)
                    }

                    // Share button
                    IconButton(
                        onClick = { onShareClick() },
                        modifier = Modifier
                            .background(Color.DarkGray.copy(alpha = 0.6f), shape = CircleShape)
                            .size(46.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                }
            }
        }
    }
}

// Interactive dynamic generative artwork representing the video stream
@Composable
fun VideoArtFlowCanvas(
    colorHex: String,
    patternType: Int,
    activeFilter: String
) {
    val transition = rememberInfiniteTransition()

    // Speed adjustments according to user preferences or speed select state
    val phaseAnimate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val scaleAnimate by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.width.coerceAtLeast(size.height)
        val parsedColor = Color(android.graphics.Color.parseColor("#$colorHex"))

        // Render black base canvas
        drawRect(Color(0xFF030509))

        // Draw multiple circles or waves reacting to current custom patterns
        when (patternType) {
            1 -> {
                // Expanding circle waves
                for (i in 1..4) {
                    val radius = (maxRadius / 4f) * i * scaleAnimate
                    drawCircle(
                        color = parsedColor.copy(alpha = 0.15f / i),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 8f)
                    )
                }
                // Core pulse emitting lines
                drawCircle(
                    color = parsedColor,
                    radius = 80f * scaleAnimate,
                    center = center
                )
            }
            2 -> {
                // Moving rotating grid lines
                val strokeWidth = 6f
                val count = 12
                val spacing = size.width / count
                for (i in 0..count) {
                    val startX = i * spacing + (phaseAnimate % spacing)
                    drawLine(
                        color = parsedColor.copy(alpha = 0.25f),
                        start = Offset(startX, 0f),
                        end = Offset(startX + size.width / 2, size.height),
                        strokeWidth = strokeWidth
                    )
                }
                // Center Neon ring
                drawCircle(
                    color = Color.White,
                    radius = 120f,
                    center = center,
                    style = Stroke(width = 4f)
                )
            }
            3 -> {
                // Concentric square arrays
                val sizeVal = 300f * scaleAnimate
                drawRect(
                    color = parsedColor.copy(alpha = 0.3f),
                    topLeft = Offset(center.x - sizeVal / 2f, center.y - sizeVal / 2f),
                    size = androidx.compose.ui.geometry.Size(sizeVal, sizeVal),
                    style = Stroke(width = 12f)
                )
                drawRect(
                    color = parsedColor.copy(alpha = 0.15f),
                    topLeft = Offset(center.x - sizeVal, center.y - sizeVal),
                    size = androidx.compose.ui.geometry.Size(sizeVal * 2, sizeVal * 2),
                    style = Stroke(width = 6f)
                )
            }
        }

        // Apply customized color filters overlay effect
        when (activeFilter) {
            "Cinematic Blue" -> {
                drawRect(
                    color = Color(0xFF00153F).copy(alpha = 0.35f),
                    size = size
                )
            }
            "Neon cyber" -> {
                drawRect(
                    color = Color(0xFFFF007F).copy(alpha = 0.2f),
                    size = size
                )
            }
            "Glow Pulse" -> {
                drawRect(
                    color = parsedColor.copy(alpha = 0.12f),
                    size = size
                )
            }
        }
    }
}

// SEARCH & EXPLORE TAB VIEW
@Composable
fun SearchAndExploreView(
    isDarkTheme: Boolean,
    videos: List<VideoItem>,
    onSelectVideo: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val trendingTags = listOf("#AIStudio", "#JetpackCompose", "#KotlinVibes", "#VibeStream", "#UrduPoetry", "#TechTutorials")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search text interface
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(TranslationEngine.get("Search creators, tags, or sounds...", "کریئٹرز یا ہیش ٹیگز تلاش کریں...")) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                unfocusedContainerColor = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tags listing
        Text(TranslationEngine.get("Trending Hashtags", "مشہور ہیش ٹیگز"), fontWeight = FontWeight.Bold, fontSize = 16.sp)

        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(trendingTags) { tag ->
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { searchQuery = tag }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(text = tag, color = Color(0xFF29B6F6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid contents search result list of videos
        Text(TranslationEngine.get("Popular Streams", "مقبول پبلشنگ"), fontWeight = FontWeight.Bold, fontSize = 16.sp)

        val filteredVideos = if (searchQuery.isEmpty()) {
            videos
        } else {
            videos.filter {
                it.description.lowercase().contains(searchQuery.lowercase()) ||
                        it.creatorName.lowercase().contains(searchQuery.lowercase())
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredVideos) { v ->
                Box(
                    modifier = Modifier
                        .height(200.dp)
                        .border(
                            1.dp,
                            Color(0xFF29B6F6).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectVideo(v.id) }
                ) {
                    VideoArtFlowCanvas(v.videoSimColorHex, v.patternType, v.activeFilter)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                                    startY = 100f
                                )
                            )
                    )

                    // Text stats
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(v.creatorName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            text = TranslationEngine.get(v.description, v.descriptionUr),
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("❤️ ${formatShorthand(v.likes)}", color = Color(0xFF00E5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// CREATOR STUDIO VIEW (WITH VIDEO EDITING TOOLS, SPEED CONTROLS, MUSIC, AI PRESETS, AND HD EXPORT PROGRESS STATUS)
@Composable
fun VideoCreatorStudioView(
    isDarkTheme: Boolean,
    onExportFinished: (VideoItem) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Parameters editing
    var videoLabel by remember { mutableStateOf("") }
    var videoLabelUr by remember { mutableStateOf("") }
    var selectedSpeed by remember { mutableStateOf("1.0x") }
    var trimLeft by remember { mutableStateOf(0f) }
    var trimRight by remember { mutableStateOf(30f) }

    // AI switches
    var isBackgroundRemoved by remember { mutableStateOf(false) }
    var isFaceEnhanced by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("Cinematic Blue") }
    var isAiCaptionsEnabled by remember { mutableStateOf(true) }

    // HD export states
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }

    val musicTracks = listOf(
        MusicTrack("m1", "Chill Synth Wave Beats", "Cyber AI", "2:45", "LoFi"),
        MusicTrack("m2", "High Voltage Progressive", "Electron Club", "3:10", "Techno"),
        MusicTrack("m3", "Classic Strings Orchestra", "Sial Symphony", "1:55", "Traditional")
    )
    var selectedMusic by remember { mutableStateOf(musicTracks[0]) }

    if (isExporting) {
        // High fidelity compilation overlay progress bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    progress = { exportProgress },
                    color = Color(0xFF00E5FF),
                    strokeWidth = 6.dp,
                    modifier = Modifier.size(80.dp),
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = TranslationEngine.get(
                        "AI Rendering & HD Export: ${(exportProgress * 100).toInt()}%",
                        "مصنوعی ذہانت اور ایچ ڈی فائل کی تیاری: ${(exportProgress * 100).toInt()}%"
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = if (isBackgroundRemoved) {
                        TranslationEngine.get("• Removing Background with AI Chrome key...", "• مصنوعی ذہانت سے پس منظر ہٹایا جا رہا ہے...")
                    } else {
                        TranslationEngine.get("• Compiling video tracks...", "• ویڈیوز کو اکٹھا کیا جا رہا ہے...")
                    },
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                if (isAiCaptionsEnabled) {
                    Text(
                        text = TranslationEngine.get("• Auto generating English/Urdu subtitles...", "• انگریزی اور اردو کیپشنز بنائے جا رہے ہیں..."),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = TranslationEngine.get("VibeStream Creator Studio", "وائب اسٹریم کریئٹر اسٹوڈیو"),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF29B6F6)
            )

            // Simulator Camera window
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        2.dp,
                        Color(0xFF29B6F6),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                // Interactive Art displaying current visual speed modifiers representation
                VideoArtFlowCanvas(
                    colorHex = if (isBackgroundRemoved) "FF030509" else "FF625b71",
                    patternType = 1,
                    activeFilter = selectedFilter
                )

                // Face enhancement mesh simulation overlays
                if (isFaceEnhanced) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = 1.dp,
                                color = Color(0xFF00E5FF).copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Text(
                            text = "[ AI BEAUTY ENHANCEMENT: ACTIVE ]",
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        )
                    }
                }

                // Title info in camera window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Camera Active • Speed: $selectedSpeed • Music: ${selectedMusic.title}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Input Title text fields
            Column {
                Text(TranslationEngine.get("Video Caption (English):", "ویڈیو کا عنوان (انگریزی):"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(
                    value = videoLabel,
                    onValueChange = { videoLabel = it },
                    placeholder = { Text("E.g., Creative coding on cloud containers with AI Studio!") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(TranslationEngine.get("Video Caption (Urdu):", "ویڈیو کا عنوان (اردو):"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(
                    value = videoLabelUr,
                    onValueChange = { videoLabelUr = it },
                    placeholder = { Text("مثال کے طور پر: کلاؤڈ کنٹینرز پر اے آئی اسٹوڈیو کے ساتھ تخلیقی پبلشنگ!") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }

            // 1. Videography Speed control toggles
            Column {
                Text(TranslationEngine.get("Recording Speed Selector:", "ریکارڈنگ کی رفتار کو تبدیل کریں:"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("0.5x", "1.0x", "2.0x", "3.0x").forEach { speed ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (selectedSpeed == speed) Color(0xFF29B6F6) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(1.dp, Color(0xFF29B6F6), shape = RoundedCornerShape(10.dp))
                                .clickable { selectedSpeed = speed }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                speed,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedSpeed == speed) Color.Black else if (isDarkTheme) Color.White else Color.Black
                            )
                        }
                    }
                }
            }

            // 2. Video Trim slider mechanics
            Column {
                Text(
                    text = "Trim Range: ${trimLeft.toInt()}s to ${trimRight.toInt()}s (Max: 30s)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                RangeSlider(
                    value = trimLeft..trimRight,
                    onValueChange = { range ->
                        trimLeft = range.start
                        trimRight = range.endInclusive
                    },
                    valueRange = 0f..30f,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color(0xFF29B6F6),
                        inactiveTrackColor = Color.Gray
                    )
                )
            }

            // 3. Music collection chooser
            Column {
                Text(TranslationEngine.get("Select Backing Music:", "پس منظر کی موسیقی منتخب کریں:"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                musicTracks.forEach { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (selectedMusic.id == track.id) Color(0xFF29B6F6).copy(alpha = 0.2f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                if (selectedMusic.id == track.id) Color(0xFF29B6F6) else Color.Gray.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedMusic = track }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(track.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${track.artist} | ${track.category}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text(track.duration, fontSize = 12.sp, color = Color(0xFF29B6F6))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            // 4. Video Filters dropdown style
            Column {
                Text(TranslationEngine.get("Active Cinematic Aesthetics:", "سینماٹک فلٹر منتخب کریں:"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Cinematic Blue", "Neon cyber", "Glow Pulse").forEach { filter ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (selectedFilter == filter) Color(0xFF29B6F6) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(1.dp, Color(0xFF29B6F6), shape = RoundedCornerShape(10.dp))
                                .clickable { selectedFilter = filter }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFilter == filter) Color.Black else if (isDarkTheme) Color.White else Color.Black
                            )
                        }
                    }
                }
            }

            // 5. Advanced AI Features Toggles
            Column(
                modifier = Modifier
                    .background(
                        color = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = TranslationEngine.get("AI Assistant Features Suite", "مصنوعی ذہانت معاون فیچرز"),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E5FF),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Toggle AI Captions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(TranslationEngine.get("AI Generated Dual Subtitles", "مصنوعی ذہانت سے بنائ جانے والے کیپشنز"), fontSize = 12.sp)
                    Switch(
                        checked = isAiCaptionsEnabled,
                        onCheckedChange = { isAiCaptionsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF29B6F6))
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 6.dp))

                // Toggle Background Removed
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(TranslationEngine.get("AI Instant Background Removal", "خودکار طور پر پس منظر ہٹائیں"), fontSize = 12.sp)
                    Switch(
                        checked = isBackgroundRemoved,
                        onCheckedChange = { isBackgroundRemoved = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF29B6F6))
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 6.dp))

                // Toggle Portrait Face Enhancer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(TranslationEngine.get("HD Portrait Beauty Enhancer", "چہرے کے خدوخال کی خوبصورتی کو بڑھائیں"), fontSize = 12.sp)
                    Switch(
                        checked = isFaceEnhanced,
                        onCheckedChange = { isFaceEnhanced = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF29B6F6))
                    )
                }
            }

            // Primary HD Export Trigger Button
            Button(
                onClick = {
                    if (videoLabel.isEmpty()) {
                        Toast.makeText(context, "Please write a video caption!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Launch progress rendering thread
                        isExporting = true
                        exportProgress = 0f
                        coroutineScope.launch {
                            for (p in 1..20) {
                                delay(150)
                                exportProgress = p / 20f
                            }
                            isExporting = false

                            // Insert compiled video to listings
                            val newVid = VideoItem(
                                id = "vid_${System.currentTimeMillis()}",
                                creatorName = "Zead Sial",
                                creatorUsername = "zsial4501",
                                creatorAvatarUrl = "ZS",
                                description = videoLabel,
                                descriptionUr = if (videoLabelUr.isNotEmpty()) videoLabelUr else videoLabel,
                                videoSimColorHex = "FFDEB13F",
                                patternType = 1,
                                likes = 1,
                                comments = 0,
                                shares = 0,
                                saves = 0,
                                reposts = 0,
                                soundName = selectedMusic.title,
                                isVerified = true,
                                activeFilter = selectedFilter,
                                EnglishCaptions = if (isAiCaptionsEnabled) listOf("AI Captions generated in English successful!", "Uploaded to cloud runtime safely!") else emptyList(),
                                UrduCaptions = if (isAiCaptionsEnabled) listOf("انگریزی کیپشنز کامیابی کے ساتھ تیار ہیں!", "کلاؤڈ پر محفوظ اپ لوڈ کر دیا گیا ہے!") else emptyList()
                            )

                            Toast.makeText(context, "HD Video Exported and Published!", Toast.LENGTH_LONG).show()
                            onExportFinished(newVid)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
            ) {
                Icon(Icons.Default.Publish, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = TranslationEngine.get("Produce & Export in 1080p HD", "ایچ ڈی ویڈیو تیار اور شائع کریں"),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// INBOX TAB & REAL-TIME INTERACTIVE DIRECT CHAT MODULE (WITH voice snippet wave mockups, photo uploads, AI BOT replies, AND SPAM MODERATION LOGGING)
@Composable
fun InboxAndAIChatRoom(
    isDarkTheme: Boolean,
    chatRooms: List<ChatItem>,
    currentMessages: List<ChatMessage>,
    activeChatPartner: ChatItem?,
    onSelectRoom: (ChatItem) -> Unit,
    onBackToRooms: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    if (activeChatPartner == null) {
        // Direct Messages lists
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = TranslationEngine.get("Inbox Direct Chats", "ان بکس براہ راست گفتگو"),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF29B6F6)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatRooms) { room ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectRoom(room) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // User avatar / bubble
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (room.isAI) Color(0xFF00E5FF) else Color(0xFFAB47BC).copy(alpha = 0.4f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = room.contactName[0].toString(),
                                fontWeight = FontWeight.Bold,
                                color = if (room.isAI) Color.Black else Color.White,
                                fontSize = 16.sp
                            )
                        }

                        // Text details
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(room.contactName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (room.isAI) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF00E5FF), shape = RoundedCornerShape(6.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("AI ASSISTANT", fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (room.unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(Color.Red, shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(room.unreadCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(
                                text = TranslationEngine.get(room.latestMessage, room.latestMessageUr),
                                fontSize = 13.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Chat Box Dialogue View
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToRooms) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (activeChatPartner.isAI) Color(0xFF00E5FF) else Color(0xFFAB47BC).copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = activeChatPartner.contactName[0].toString(),
                        fontWeight = FontWeight.Bold,
                        color = if (activeChatPartner.isAI) Color.Black else Color.White
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(activeChatPartner.contactName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = if (activeChatPartner.isAI) TranslationEngine.get("Online • AI Engine v2", "آن لائن • مصنوعی ذہانت")
                        else TranslationEngine.get("Active now", "ابھی لائیو"),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            // Messages Log screen
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(currentMessages) { message ->
                    val isMe = message.senderId == "me"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                    ) {
                        if (message.isModerationFailed) {
                            // High Visibility AI Moderation Spam Tag Indicator
                            Box(
                                modifier = Modifier
                                    .background(Color.Red.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, Color.Red, shape = RoundedCornerShape(12.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = TranslationEngine.get(
                                        "⚠️ [Blocked by Spam Moderation Filter]",
                                        "⚠️ [تبصرہ بلاک کر دیا گیا ہے - فحش الفاظ پائے گئے]"
                                    ),
                                    color = Color.Red,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            // Standard Message Content bubbles
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (isMe) Color(0xFF29B6F6) else if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                                        shape = RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isMe) 16.dp else 0.dp,
                                            bottomEnd = if (isMe) 0.dp else 16.dp
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = message.text,
                                    color = if (isMe) Color.Black else if (isDarkTheme) Color.White else Color.Black,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = message.timestamp,
                                fontSize = 10.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Keyboard/Action Input Panel
            var draftText by remember { mutableStateOf("") }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Mock Attachment Action Button (Image, voice, video files sharing simulations)
                IconButton(
                    onClick = {
                        onSendMessage("📸 [Simulated Image Sharing: screenshot_mock.jpg]")
                    },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8))
                ) {
                    Icon(Icons.Default.Photo, contentDescription = "Add image", tint = Color(0xFF29B6F6))
                }

                IconButton(
                    onClick = {
                        onSendMessage("🎤 [Simulated Voice Snippet: waveforms_3s.ogg]")
                    },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8))
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Add Voice", tint = Color(0xFF29B6F6))
                }

                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    placeholder = { Text(TranslationEngine.get("Message...", "پیغام لکھیں...")) },
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    shape = RoundedCornerShape(20.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                IconButton(
                    onClick = {
                        if (draftText.isNotEmpty()) {
                            onSendMessage(draftText)
                            draftText = ""
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF29B6F6))
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send Message", tint = Color.Black)
                }
            }
        }
    }
}

// PROFILE TAB VIEW (WITH VERIFICATION BADGES, THEME SELECTS, ANALYTICS AND creator monetization Fund balance widget)
@Composable
fun UserProfileScreen(
    isDarkTheme: Boolean,
    user: UserProfile,
    onTriggerApplyVerified: () -> Unit,
    onBuyPremium: () -> Unit,
    onAddCoins: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Profile details card
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF29B6F6), Color(0xFFAB47BC))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(user.avatarUrl, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))

                // Verified classification badge indicators
                if (user.isVerified) {
                    val iconTint = when (user.verificationType) {
                        "Creator" -> Color(0xFFFFD700) // Gold
                        "Celebrity" -> Color(0xFF1D9BF0) // Blue Check
                        "AI Partner" -> Color(0xFF00E676) // Green
                        else -> Color(0xFF29B6F6)
                    }
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified Status Badge",
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text("@${user.username}", color = Color.Gray, fontSize = 13.sp)

            Text(
                text = user.bio,
                color = Color.Gray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Stats totals Row (Followers, Following, Likes)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatShorthand(user.followersCount), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(TranslationEngine.get("Followers", "فالورز"), fontSize = 11.sp, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(user.followingCount.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(TranslationEngine.get("Following", "فالونگ"), fontSize = 11.sp, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("453K", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(TranslationEngine.get("Likes", "لائیکس"), fontSize = 11.sp, color = Color.Gray)
            }
        }

        Divider()

        // Creators Verification Request Banner
        if (!user.isVerified) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.15f), Color(0xFF3F51B5).copy(alpha = 0.15f))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f), shape = RoundedCornerShape(16.dp))
                    .clickable { onTriggerApplyVerified() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = TranslationEngine.get("Unlock VIP Verification Badge", "مخصوص تصدیق شدہ بیج حاصل کریں"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = TranslationEngine.get("Submit verification documents to verify content safety.", "صداقت اور اکاؤنٹ کی حفاظت کے لیے فائل جمع کروائیں۔"),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(24.dp))
                }
            }
        }

        // Ads monetization & wallet virtual coins store
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = TranslationEngine.get("Creator Monetization & Earnings", "مونیٹائزیشن اور کمائی کے اعدادوشمار"),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF29B6F6)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(TranslationEngine.get("Monthly Earnings Fund:", "ماہانہ آمدنی ورثہ:"), fontSize = 12.sp, color = Color.Gray)
                    Text("$${user.creatorEarnings}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF00E676))
                }

                Button(
                    onClick = { /* Simulated payout request */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                ) {
                    Text(TranslationEngine.get("Withdraw Payout", "رقم نکالیں"), fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(TranslationEngine.get("My Token Wallet:", "میرا ٹوکن بٹوا:"), fontSize = 12.sp, color = Color.Gray)
                    Text("🪙 ${user.coinBalance} Keys", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFFFD700))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { onAddCoins(100) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("+100 Coins", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Premium subscription card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFAB47BC).copy(alpha = 0.5f), Color(0xFF070B13))
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .border(2.dp, Color(0xFFAB47BC), shape = RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (user.isPremium) "VIP PREMUM STATUS: ACTIVE" else "GET VIBESTREAM PREMIUM",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
                Text(
                    text = "No Ads Banner • Access Global Translations • Special Gold Verification check mark badge!",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                if (!user.isPremium) {
                    Button(
                        onClick = onBuyPremium,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
                    ) {
                        Text("Upgrade to VIP ($4.99/mo)", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ADMIN CONSOLE / DASHBOARD SCREEN (FOR MODERATING CONTENT FLAGS AND VIEWING ANALYTICS)
@Composable
fun AdminDashboardScreen(
    isDarkTheme: Boolean,
    reports: List<ModerationReport>,
    onApproveReport: (ModerationReport) -> Unit,
    onDeleteViolator: (ModerationReport) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = TranslationEngine.get("Administrative Dashboard", "ایڈمنسٹریٹر ڈیش بورڈ پینل"),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFFFF5252)
            )
        }

        // Live analytical stats metrics cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Pair("Daily Users Active", "42.5K"),
                Pair("Suspicious Spam Flags", reports.size.toString()),
                Pair("Platform Earnings", "$4,250")
            ).forEach { (label, value) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(label, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF00E5FF))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Reports listings list
        Text(
            text = TranslationEngine.get("Pending Content Moderation Flags (AI Moderation)", "مصنوعی ذہانت کے ذریعے موصول شدہ رپورٹس اور شکایات"),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFFFF5252)
        )

        if (reports.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = TranslationEngine.get("✅ All clean! No pending reports detected.", "✅ سب ٹھیک ہے! کوئی بھی شکایت باقی نہیں ہے۔"),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        } else {
            reports.forEach { report ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (isDarkTheme) Color(0xFF101726) else Color(0xFFE8EEF8),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(1.dp, ColorxFFFF5252.copy(alpha = 0.3f), shape = RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFF5252), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(report.type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Text(
                            text = "Severity: ${report.severity}",
                            color = if (report.severity == "High") Color.Red else Color.Yellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = "Reported Creator: @${report.violatorName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Excerps: \"${report.contentExcerpt}\"",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                    Text(
                        text = "Reason: ${report.violationReason}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Moderation controllers action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApproveReport(report) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(TranslationEngine.get("Approve / Dismiss Flag", "تائید کریں"), color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onDeleteViolator(report) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(TranslationEngine.get("Remove Content / Ban", "مواد حذف کریں"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// HELPER LOGICAL METHODS

fun formatShorthand(number: Int): String {
    return when {
        number >= 1_000_000 -> String.format("%.1fM", number / 1_000_000f)
        number >= 1_000 -> String.format("%.1fK", number / 1_000f)
        else -> number.toString()
    }
}

val ColorxFFFF5252 = Color(0xFFFF5252)

// SIMULATED INTERACTIVE AI bot response engine
fun generateSimulatedAIAnswer(userQuery: String, isUrdu: Boolean): String {
    val clean = userQuery.lowercase()
    return if (isUrdu) {
        when {
            clean.contains("فلٹر") || clean.contains("خوبصورتی") ->
                "مصنوعی ذہانت: آپ کو پورٹریٹ بیوٹی اور سینماٹک نیلے رنگ کا فلٹر منتخب کرنا چاہیے۔ یہ زیادہ وائرل ہوتا ہے!"
            clean.contains("کیپشن") || clean.contains("سب ٹائٹل") ->
                "مصنوعی ذہانت: میں نے آپ کی ویڈیو کے لیے موزوں دوشاخہ اردو/انگریزی سب ٹائٹلز کامیابی کے ساتھ تیار تیار کر دیے ہیں!"
            clean.contains("کمائی") || clean.contains("کوائن") ->
                "مصنوعی ذہانت: کریئٹرز اسٹوڈیو میں راکٹ 🚀 تحائف وصول کرنے سے کوائنز بڑھتے ہیں اور براہ راست منافع ہوتا ہے!"
            else ->
                "مصنوعی ذہانت: وائب اسٹریم اسسٹنٹ سے رجوع کرنے کا شکریہ۔ میں آپ کی ویڈیو ایڈیٹنگ پائلٹ کو مزید خوبصورت بنانے کے لیے تیار ہوں!"
        }
    } else {
        when {
            clean.contains("filter") || clean.contains("lens") ->
                "AI-Assistant: Based on neural network facial mapping, applying the 'Cinematic Blue' or 'Neon Cyber' filters yields 45% higher video views!"
            clean.contains("caption") || clean.contains("subtitles") ->
                "AI-Assistant: I have translated and formatted Urdu transcripts for your video feed successfully. Double captions ready!"
            clean.contains("earnings") || clean.contains("monetization") || clean.contains("gift") ->
                "AI-Assistant: Fans send virtual rockets 🚀 yielding +500 coins to your profile vault instantly. Cash out option is live!"
            else ->
                "AI-Assistant: Thanks for texting VibeStream Helper! Tell me what sound waveforms or backgrounds you need me to adjust."
        }
    }
}
