package com.shivu.kabaddiarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    private val viewModel: MatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFFF6F00),
                    secondary = Color(0xFFFFA040),
                    background = Color.Black,
                    surface = Color(0xFF121212)
                )
            ) {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppUI(viewModel)
                }
            }
        }
    }
}

@Composable
fun AppUI(viewModel: MatchViewModel) {

    var currentScreen by remember { mutableStateOf("HOME") }
    var opponent by remember { mutableStateOf("") }

    when (currentScreen) {

        "HOME" -> HomeScreen(
            onStart = { currentScreen = "MATCH" },
            onHistory = { currentScreen = "HISTORY" }
        )

        "MATCH" -> MainScreen(
            viewModel = viewModel,
            opponent = opponent,
            onOpponentChange = { opponent = it },
            onFinish = { currentScreen = "RESULT" },
            onHistoryClick = { currentScreen = "HISTORY" },
            onBack = { currentScreen = "HOME" }
        )

        "RESULT" -> ResultScreen(
            viewModel = viewModel,
            opponent = opponent,
            onBack = { currentScreen = "HOME" }
        )

        "HISTORY" -> HistoryScreen(
            onBack = { currentScreen = "HOME" }
        )
    }
}

@Composable
fun HomeScreen(
    onStart: () -> Unit,
    onHistory: () -> Unit
) {

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(R.drawable.kabaddi),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.75f))
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "🏟 Kabaddi Arena",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                color = Color(0xFFFF6F00)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Real-Time Kabaddi Performance Analytics",
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            PremiumButton(onStart) {
                Text(
                    "▶ Start Match",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PremiumButton(onHistory) {
                Text(
                    "📊 Match History",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MatchViewModel,
    opponent: String,
    onOpponentChange: (String) -> Unit,
    onFinish: () -> Unit,
    onHistoryClick: () -> Unit,
    onBack: () -> Unit
) {

    var time by remember { mutableStateOf(1200) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (time > 0) {
            delay(1000)
            time--
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(R.drawable.kabaddi),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(Color.Black.copy(alpha = 0.78f))
                .padding(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "🏟 Kabaddi Arena",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color(0xFFFF6F00)
                )

                Text(
                    text = "LIVE",
                    color = Color.Red,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${time / 60}:${String.format("%02d", time % 60)}",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = opponent,
                onValueChange = onOpponentChange,
                label = { Text("Opponent Team") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                border = BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = 0.1f)
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.08f)
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = "${viewModel.totalPoints()}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            shadow = Shadow(
                                color = Color(0xFFFF6F00),
                                offset = Offset(0f, 0f),
                                blurRadius = 25f
                            )
                        ),
                        color = Color(0xFFFF6F00)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Raid: ${viewModel.raid.value}",
                        color = Color.White
                    )

                    Text(
                        text = "Tackle: ${viewModel.tackle.value}",
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Raid Success: ${viewModel.raidSuccess()}%",
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = viewModel.raidSuccess() / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = Color(0xFFFF6F00)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Tackle Success: ${viewModel.tackleSuccess()}%",
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = viewModel.tackleSuccess() / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = Color.Red
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    val raidBadge =
                        when {
                            viewModel.raidSuccess() >= 80 ->
                                "🔥 Elite Raider"

                            viewModel.raidSuccess() >= 60 ->
                                "⚡ Strong Raider"

                            else ->
                                "🏃 Developing Raider"
                        }

                    val tackleBadge =
                        when {
                            viewModel.tackleSuccess() >= 80 ->
                                "🛡 Elite Defender"

                            viewModel.tackleSuccess() >= 60 ->
                                "💪 Strong Defender"

                            else ->
                                "🎯 Improving Defender"
                        }

                    Text(
                        text = raidBadge,
                        color = Color(0xFFFFA040),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = tackleBadge,
                        color = Color(0xFFFFA040),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Divider(
                color = Color.White.copy(alpha = 0.08f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "🔥 Raid Heat Map",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                HeatBox("L", viewModel.leftZone.value)
                HeatBox("M", viewModel.midZone.value)
                HeatBox("R", viewModel.rightZone.value)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "🛡 Tackle Heat Map",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                HeatBox("L", viewModel.tackleLeft.value)
                HeatBox("M", viewModel.tackleMid.value)
                HeatBox("R", viewModel.tackleRight.value)
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                ZoneButton("LEFT", viewModel)
                ZoneButton("MID", viewModel)
                ZoneButton("RIGHT", viewModel)
            }
                Spacer(modifier = Modifier.height(26.dp))

                PremiumButton(

                    onClick = {

                        viewModel.addRaid()

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Raid Added Successfully"
                            )
                        }
                    }

                ) {

                    Text(
                        text = "✅ Raid Success (${viewModel.selectedZone.value})",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PremiumButton(

                    onClick = {

                        viewModel.addFailedRaid()

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Raid Failed"
                            )
                        }
                    }

                ) {

                    Text(
                        text = "❌ Raid Failed",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PremiumButton(

                    onClick = {

                        viewModel.addTackle()

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Tackle Added Successfully"
                            )
                        }
                    }

                ) {

                    Text(
                        text = "✅ Tackle Success (${viewModel.selectedZone.value})",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PremiumButton(

                    onClick = {

                        viewModel.addFailedTackle()

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Tackle Failed"
                            )
                        }
                    }

                ) {

                    Text(
                        text = "❌ Tackle Failed",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PremiumButton(

                    onClick = {

                        viewModel.undo()

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Last Action Undone"
                            )
                        }
                    }

                ) {

                    Text(
                        text = "↩ Undo",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                PremiumButton(
                    onClick = onFinish
                ) {

                    Text(
                        text = "🏁 Finish Match",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PremiumButton(
                    onClick = onHistoryClick
                ) {

                    Text(
                        text = "📊 Match History",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PremiumButton(
                    onClick = onBack
                ) {

                    Text(
                        text = "⬅ Back Home",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
@Composable
fun ResultScreen(
    viewModel: MatchViewModel,
    opponent: String,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)

    val total = viewModel.totalPoints()
    val raid = viewModel.raid.value
    val tackle = viewModel.tackle.value
    val raidPer = viewModel.raidSuccess()
    val tacklePer = viewModel.tackleSuccess()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp)
    ) {

        Text(
            text = "📊 Performance Summary",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = Color(0xFFFF6F00)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(
                1.dp,
                Color.White.copy(alpha = 0.1f)
            ),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.08f)
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "Total Points: $total",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Raid Points: $raid ($raidPer%)",
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tackle Points: $tackle ($tacklePer%)",
                    color = Color.LightGray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        PremiumButton(

            onClick = {

                val currentDate =
                    SimpleDateFormat(
                        "dd MMM yyyy • hh:mm a",
                        Locale.getDefault()
                    ).format(Date())

                CoroutineScope(Dispatchers.IO).launch {

                    db.matchDao().insert(
                        Match(
                            opponent = opponent,
                            points = total,
                            raidPoints = raid,
                            tacklePoints = tackle,
                            raidSuccess = raidPer,
                            tackleSuccess = tacklePer,
                            date = currentDate
                        )
                    )

                    withContext(Dispatchers.Main) {
                        viewModel.reset()
                        onBack()
                    }
                }
            }

        ) {

            Text(
                text = "💾 Save Match",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HistoryScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)

    var matches by remember {
        mutableStateOf(listOf<Match>())
    }

    LaunchedEffect(Unit) {
        matches = db.matchDao().getAll()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp)
    ) {

        Text(
            text = "📊 Match History",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = Color(0xFFFF6F00)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            matches.forEach {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(
                        1.dp,
                        Color.White.copy(alpha = 0.1f)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.08f)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {

                        Text(
                            text = "🏆 ${it.opponent}",
                            color = Color(0xFFFF6F00),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = it.date,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Total Points: ${it.points}",
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Raid: ${it.raidPoints} (${it.raidSuccess}%)",
                            color = Color.LightGray
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Tackle: ${it.tacklePoints} (${it.tackleSuccess}%)",
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PremiumButton(onBack) {

            Text(
                text = "⬅ Back",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PremiumButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50.dp),
        border = BorderStroke(
            1.dp,
            Color.White.copy(alpha = 0.1f)
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFF6F00)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        content()
    }
}

@Composable
fun ZoneButton(
    zone: String,
    viewModel: MatchViewModel
) {

    Button(
        onClick = {
            viewModel.selectedZone.value = zone
        },
        colors = ButtonDefaults.buttonColors(
            containerColor =
                if (viewModel.selectedZone.value == zone)
                    Color(0xFFFF6F00)
                else
                    Color.DarkGray
        )
    ) {
        Text(zone)
    }
}

@Composable
fun HeatBox(
    label: String,
    value: Int
) {

    val intensity = (value.coerceAtMost(10) / 10f)

    Box(
        modifier = Modifier
            .size(90.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(18.dp)
            )
            .background(
                Color(0xFFFF6F00)
                    .copy(alpha = intensity + 0.2f)
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = "$label\n$value",
            color = Color.White
        )
    }
}