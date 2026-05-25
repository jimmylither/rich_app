package com.example

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.Keep
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.HighlightPurple
import com.example.ui.theme.DarkPurpleText
import com.example.ui.theme.CleanWhite
import com.example.ui.theme.CardGray
import com.example.ui.theme.CardLightPurple
import com.example.ui.theme.NavGray
import com.example.ui.theme.ActivePillBlue
import com.example.ui.theme.TextDark
import com.example.ui.theme.LabelDarkGray
import com.example.ui.theme.GreenEmerald
import com.example.ui.theme.RedRuby
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

// Data classes for particle physics overlay
data class WealthParticle(
    val id: Int,
    val text: String,
    val x: Float,
    val y: Float,
    val speed: Float,
    val size: Float,
    val angle: Float,
    val rSpeed: Float
)

// Viewmodel utilizing AndroidViewModel for seamless Context-bound preference synchronization
class WealthViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("rich_register_prefs", Context.MODE_PRIVATE)

    private val _isRich = MutableStateFlow(prefs.getBoolean("is_rich", false))
    val isRich = _isRich.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString("user_name", "") ?: "")
    val userName = _userName.asStateFlow()

    private val _netWorth = MutableStateFlow(prefs.getLong("net_worth", 1_000_000_000L))
    val netWorth = _netWorth.asStateFlow()

    private val _yachts = MutableStateFlow(prefs.getInt("yachts", 4))
    val yachts = _yachts.asStateFlow()

    private val _castles = MutableStateFlow(prefs.getInt("castles", 2))
    val castles = _castles.asStateFlow()

    private val _islands = MutableStateFlow(prefs.getInt("islands", 1))
    val islands = _islands.asStateFlow()

    private val _goldWeight = MutableStateFlow(prefs.getInt("gold_weight", 1500))
    val goldWeight = _goldWeight.asStateFlow()

    private val _memberId = MutableStateFlow(prefs.getString("member_id", "REGAL-779") ?: "REGAL-779")
    val memberId = _memberId.asStateFlow()

    private val _certifiedDate = MutableStateFlow(prefs.getString("cert_date", "MAY 2026") ?: "MAY 2026")
    val certifiedDate = _certifiedDate.asStateFlow()

    fun certifyUser(name: String) {
        val randomDigits = Random.nextInt(1000, 9999)
        val vipId = "VIP-${randomDigits}-COVENANT"
        val currentDate = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date()).uppercase()

        prefs.edit().apply {
            putString("user_name", name)
            putBoolean("is_rich", true)
            putString("member_id", vipId)
            putString("cert_date", currentDate)
            apply()
        }

        _userName.value = name
        _isRich.value = true
        _memberId.value = vipId
        _certifiedDate.value = currentDate
    }

    fun addNetWorth(amount: Long) {
        val nextVal = (_netWorth.value + amount).coerceAtLeast(0L)
        prefs.edit().putLong("net_worth", nextVal).apply()
        _netWorth.value = nextVal
    }

    fun buySuperyacht() {
        val nextCount = _yachts.value + 1
        prefs.edit().putInt("yachts", nextCount).apply()
        _yachts.value = nextCount
        addNetWorth(150_000_000L) // Each yacht raises net-worth!
    }

    fun acquireCastle() {
        val nextCount = _castles.value + 1
        prefs.edit().putInt("castles", nextCount).apply()
        _castles.value = nextCount
        addNetWorth(85_000_000L) // Castle raises net-worth!
    }

    fun colonizeIsland() {
        val nextCount = _islands.value + 1
        prefs.edit().putInt("islands", nextCount).apply()
        _islands.value = nextCount
        addNetWorth(450_000_000L) // Island raises net-worth!
    }

    fun refineGold() {
        val nextWeight = _goldWeight.value + 250 // Add 250 kg
        prefs.edit().putInt("gold_weight", nextWeight).apply()
        _goldWeight.value = nextWeight
        addNetWorth(18_000_000L) // Gold weight raises net worth
    }

    fun resetWealth() {
        prefs.edit().clear().apply()
        _userName.value = ""
        _isRich.value = false
        _netWorth.value = 1_000_000_000L
        _yachts.value = 4
        _castles.value = 2
        _islands.value = 1
        _goldWeight.value = 1500
        _memberId.value = "REGAL-779"
        _certifiedDate.value = "MAY 2026"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = CleanWhite
                ) { innerPadding ->
                    CertifiablyRichApplication(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CertifiablyRichApplication(
    modifier: Modifier = Modifier,
    viewModel: WealthViewModel = viewModel()
) {
    val isRich by viewModel.isRich.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val netWorth by viewModel.netWorth.collectAsStateWithLifecycle()
    val yachts by viewModel.yachts.collectAsStateWithLifecycle()
    val castles by viewModel.castles.collectAsStateWithLifecycle()
    val islands by viewModel.islands.collectAsStateWithLifecycle()
    val goldWeight by viewModel.goldWeight.collectAsStateWithLifecycle()
    val memberId by viewModel.memberId.collectAsStateWithLifecycle()
    val certifiedDate by viewModel.certifiedDate.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Local states for particles
    var particles by remember { mutableStateOf(emptyList<WealthParticle>()) }

    // Tick loop for particles
    LaunchedEffect(particles) {
        if (particles.isNotEmpty()) {
            while (true) {
                withFrameNanos { _ ->
                    particles = particles.mapNotNull { p ->
                        val nextY = p.y + p.speed
                        if (nextY > 1.1f) null
                        else p.copy(y = nextY, angle = (p.angle + p.rSpeed) % 360f)
                    }
                }
                kotlinx.coroutines.delay(16)
                if (particles.isEmpty()) break
            }
        }
    }

    fun makeItRain() {
        val items = listOf("💰", "💸", "💵", "💎", "👑", "✨", "🔑", "🦁", "🏆")
        val generated = List(35) { index ->
            WealthParticle(
                id = index + Random.nextInt(),
                text = items[Random.nextInt(items.size)],
                x = Random.nextFloat(),
                y = -0.1f - Random.nextFloat() * 0.4f,
                speed = 0.015f + Random.nextFloat() * 0.025f,
                size = 18f + Random.nextFloat() * 26f,
                angle = Random.nextFloat() * 360f,
                rSpeed = -6f + Random.nextFloat() * 12f
            )
        }
        particles = generated
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = isRich,
            transitionSpec = {
                (slideInVertically { height -> height } + fadeIn() togetherWith
                        slideOutVertically { height -> -height } + fadeOut())
                    .using(SizeTransform(clip = false))
            },
            label = "ScreenTransition"
        ) { richState ->
            if (richState) {
                // Certified wealthy state screen
                CertifiedDashboardScreen(
                    name = userName,
                    netWorth = netWorth,
                    yachts = yachts,
                    castles = castles,
                    islands = islands,
                    goldWeight = goldWeight,
                    memberId = memberId,
                    certifiedDate = certifiedDate,
                    onBuyYacht = {
                        viewModel.buySuperyacht()
                        makeItRain()
                    },
                    onBuyCastle = {
                        viewModel.acquireCastle()
                        makeItRain()
                    },
                    onBuyIsland = {
                        viewModel.colonizeIsland()
                        makeItRain()
                    },
                    onRefineGold = {
                        viewModel.refineGold()
                        makeItRain()
                    },
                    onRainClick = {
                        makeItRain()
                    },
                    onReset = {
                        viewModel.resetWealth()
                    }
                )
            } else {
                // Gate input screen
                RichesPortalScreen(
                    onCertify = { finalName ->
                        viewModel.certifyUser(finalName)
                        makeItRain()
                    }
                )
            }
        }

        // Falling Money Shower
        if (particles.isNotEmpty()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            ) {
                val boxWidth = maxWidth
                val boxHeight = maxHeight
                particles.forEach { particle ->
                    Text(
                        text = particle.text,
                        fontSize = particle.size.sp,
                        modifier = Modifier
                            .offset(
                                x = boxWidth * particle.x,
                                y = boxHeight * particle.y
                            )
                            .rotate(particle.angle)
                    )
                }
            }
        }
    }
}

@Composable
fun RichesPortalScreen(
    onCertify: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanWhite)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Crown Canvas logo updated to RoyalNavy + HighlightPurple theme
        GoldCrownIcon(
            modifier = Modifier
                .size(130.dp)
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "CERTIFIABLY RICH",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = RoyalNavy,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = (-1).sp,
            modifier = Modifier.testTag("app_headline")
        )

        Text(
            text = "ELITE STATUS REGISTRY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LabelDarkGray,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp, bottom = 20.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = NavGray),
            border = BorderStroke(1.dp, CardGray),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to the elite covenant. Type your legal handle to generate a verified, high-contrast certification verifying your massive asset portfolio.",
                    fontSize = 14.sp,
                    color = LabelDarkGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Your Registered Name", color = LabelDarkGray, fontWeight = FontWeight.Bold) },
                    placeholder = { Text("e.g. Alexander Sterling", color = Color.Gray) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalNavy,
                        unfocusedBorderColor = CardGray,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark,
                        focusedLabelColor = RoyalNavy,
                        focusedContainerColor = CleanWhite,
                        unfocusedContainerColor = CleanWhite
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_input_field")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val trimmed = nameInput.trim()
                if (trimmed.isNotEmpty()) {
                    onCertify(trimmed)
                }
            },
            enabled = nameInput.trim().isNotEmpty(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RoyalNavy,
                contentColor = CleanWhite,
                disabledContainerColor = CardGray,
                disabledContentColor = LabelDarkGray
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("claim_certificate_button")
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CleanWhite)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "CLAIM ACCREDITATION",
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CertifiedDashboardScreen(
    name: String,
    netWorth: Long,
    yachts: Int,
    castles: Int,
    islands: Int,
    goldWeight: Int,
    memberId: String,
    certifiedDate: String,
    onBuyYacht: () -> Unit,
    onBuyCastle: () -> Unit,
    onBuyIsland: () -> Unit,
    onRefineGold: () -> Unit,
    onRainClick: () -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current

    // Formatting money
    val formattedNetWorth = remember(netWorth) {
        val format = NumberFormat.getCurrencyInstance(Locale.US)
        format.maximumFractionDigits = 0
        format.format(netWorth)
    }

    // Wrap the entire screen content to enable scroll and place bottom bar properly
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanWhite)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // 1. HEADER (Styled exactly like Design HTML: "Status App" on left, profile/action on right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onRainClick() }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu icon",
                            tint = TextDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Status App",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                // Header right profile pill
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ActivePillBlue)
                        .clickable { onRainClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add shortcut",
                        tint = RoyalNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                
                // 2. IDENTITY CARD ("Your Identity" -> Rounded container showing user's name)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Your Identity",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LabelDarkGray,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardGray)
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                fontSize = 20.sp,
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = RoyalNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // 3. GIANT TYPOGRAPHIC HEADER BLOCK (Highlight text layout exactly matching Design spec)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = name.uppercase(Locale.ROOT),
                            fontSize = 58.sp,
                            lineHeight = 52.sp,
                            fontWeight = FontWeight.Black,
                            color = RoyalNavy,
                            letterSpacing = (-2).sp,
                            modifier = Modifier.testTag("certified_name_text")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "you are",
                                fontSize = 38.sp,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Light,
                                color = LabelDarkGray
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ActivePillBlue)
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "rich",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = HighlightPurple,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // 4. PORTFOLIO VALUE (Lavender background card with dynamic total value display)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardLightPurple),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wealth_certificate_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PORTFOLIO VALUE",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPurpleText,
                                    modifier = Modifier.alpha(0.7f),
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formattedNetWorth,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DarkPurpleText,
                                    modifier = Modifier.testTag("net_worth_numeric_display")
                                )
                            }
                            
                            // Glowing action trigger
                            IconButton(
                                onClick = onRainClick,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(HighlightPurple)
                                    .testTag("make_rain_action_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Make it rain",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                // 5. SOVEREIGN REGISTRY DETAILS (COVENANCE METADATA BANNER)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavGray),
                        border = BorderStroke(1.dp, CardGray),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("REGISTRY ID", fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = LabelDarkGray)
                                    Text(memberId, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("ISSUED DATE", fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = LabelDarkGray)
                                    Text(certifiedDate, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                }
                            }
                        }
                    }
                }

                // 6. ASSETS SUB-SECTION TITLE
                item {
                    Text(
                        text = "SOVEREIGN ASSETS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = RoyalNavy,
                        letterSpacing = 3.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // 7. INTERACTIVE CORES FOR THE PHYSICAL REAL ESTATE ASSETS
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AssetItemCard(
                            title = "Gold Vault Reserves",
                            value = "${String.format("%,d", goldWeight)} kg Refined Bullion",
                            actionLabel = "Refine +250kg",
                            emojiSymbol = "👑",
                            onAction = onRefineGold
                        )
                        AssetItemCard(
                            title = "Private Island Archipelagos",
                            value = "$islands Ultra-Exclusive Islands",
                            actionLabel = "Acquire Island",
                            emojiSymbol = "🌴",
                            onAction = onBuyIsland
                        )
                        AssetItemCard(
                            title = "Royal Mega-Yacht Fleets",
                            value = "$yachts Vessels Active",
                            actionLabel = "Buy Superyacht",
                            emojiSymbol = "🛥️",
                            onAction = onBuyYacht
                        )
                        AssetItemCard(
                            title = "Imperial Castles & Estates",
                            value = "$castles Medieval Estates Owned",
                            actionLabel = "Acquire Castle",
                            emojiSymbol = "🏰",
                            onAction = onBuyCastle
                        )
                    }
                }

                // 8. ACTIONS CONTROLLERS
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Button(
                            onClick = {
                                val shareText = "👑 WEALTH STATEMENT: I, $name, am certifiably super-rich! Sovereignty Code: $memberId. Net worth evaluated: $formattedNetWorth on the Elite status registry! 💸"
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Elite Status accreditation", shareText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Certificate Copied to Clipboard! 💎", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CleanWhite),
                            border = BorderStroke(2.dp, RoyalNavy),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = RoyalNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SHARE ACCREDITATION COVENANT", color = RoyalNavy, fontWeight = FontWeight.Black)
                        }

                        Button(
                            onClick = onReset,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, RedRuby),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = RedRuby)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RELINQUISH ELITE REGISTRY", color = RedRuby, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 9. BOTTOM NAVIGATION BAR (Styled exactly like the Design HTML)
            Surface(
                color = NavGray,
                border = BorderStroke(width = 1.dp, color = CardGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    
                    // Home Tab (Selected / Active)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.clickable { onRainClick() }
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(ActivePillBlue)
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home direction tab",
                                tint = RoyalNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Home",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavy,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    // Assets Tab (Secondary)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.clickable { onRainClick() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Assets direction tab",
                            tint = LabelDarkGray,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Assets",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = LabelDarkGray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Vault Tab (Secondary)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.clickable { onRainClick() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Vault direction tab",
                            tint = LabelDarkGray,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Vault",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = LabelDarkGray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AssetItemCard(
    title: String,
    value: String,
    actionLabel: String,
    emojiSymbol: String,
    onAction: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavGray),
        border = BorderStroke(1.dp, CardGray),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(ActivePillBlue, RoundedCornerShape(14.dp))
                        .border(1.dp, CardGray, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emojiSymbol, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDark,
                    )
                    Text(
                        text = value,
                        fontSize = 11.sp,
                        color = LabelDarkGray,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy, contentColor = CleanWhite),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// Gorgeous raw vector drawing of a shining custom crown styled with theme colors (RoyalNavy + HighlightPurple)
@Composable
fun GoldCrownIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.1f, h * 0.85f)
            lineTo(w * 0.9f, h * 0.85f)
            lineTo(w * 0.95f, h * 0.38f) // right corner point
            lineTo(w * 0.72f, h * 0.58f) // right dip
            lineTo(w * 0.50f, h * 0.18f) // center peak
            lineTo(w * 0.28f, h * 0.58f) // left dip
            lineTo(w * 0.05f, h * 0.38f) // left corner point
            close()
        }

        // Main crown body gradient matching Bold Typography high contrast colors
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF6750A4), Color(0xFF001453))
            )
        )

        // Crown foundation base ring
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFDDE1FF), Color(0xFF6750A4), Color(0xFF001453))
            ),
            topLeft = Offset(w * 0.08f, h * 0.82f),
            size = Size(w * 0.84f, h * 0.08f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Base jewelry studs (small precious diamonds/pearls)
        val studY = h * 0.86f
        val numStuds = 5
        for (i in 0 until numStuds) {
            val studX = w * 0.18f + i * (w * 0.64f / (numStuds - 1))
            val color = if (i % 2 == 0) Color(0xFFDDE1FF) else Color(0xFFFBFCFF)
            drawCircle(
                color = color,
                radius = w * 0.02f,
                center = Offset(studX, studY)
            )
        }

        // Jewels on the peaks
        drawCircle(color = Color(0xFFE0115F), radius = w * 0.045f, center = Offset(w * 0.05f, h * 0.38f)) // Left Ruby peak
        drawCircle(color = Color(0xFFDDE1FF), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.18f))  // Center Diamond peak
        drawCircle(color = Color(0xFF50C878), radius = w * 0.045f, center = Offset(w * 0.95f, h * 0.38f)) // Right Emerald peak
    }
}

// Officially Certified Seal of Supremacy decoration path matching theme palette
@Keep
@Composable
fun GoldSealStamp(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer wavy scalloped seal base using RoyalNavy
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFDDE1FF), Color(0xFF001453))
            ),
            radius = w * 0.46f,
            center = Offset(w / 2f, h / 2f)
        )

        // Outer starburst ridges stroke
        drawCircle(
            color = Color(0xFFFBFCFF),
            radius = w * 0.40f,
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = w * 0.04f)
        )

        // Inner seal dark backdrop utilizing HighlightPurple
        drawCircle(
            color = Color(0xFF6750A4),
            radius = w * 0.36f,
            center = Offset(w / 2f, h / 2f)
        )

        // VIP Star in center of the seal styled in pure white
        val starPath = Path().apply {
            val cx = w / 2f
            val cy = h / 2f
            val spikes = 5
            val outerRadius = w * 0.22f
            val innerRadius = w * 0.09f
            var rot = Math.PI / 2 * 3
            val step = Math.PI / spikes

            moveTo(cx, cy - outerRadius)
            for (i in 0 until spikes * 2) {
                val r = if (i % 2 == 0) outerRadius else innerRadius
                val x = cx + Math.cos(rot).toFloat() * r
                val y = cy + Math.sin(rot).toFloat() * r
                lineTo(x, y)
                rot += step
            }
            close()
        }

        drawPath(
            path = starPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFBFCFF), Color(0xFFDDE1FF))
            )
        )
    }
}
