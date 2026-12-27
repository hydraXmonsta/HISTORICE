

package com.example.iceage
import android.os.Bundle
import android.media.MediaPlayer
import androidx.compose.runtime.DisposableEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import android.widget.VideoView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.delay
import com.example.iceage.ui.theme.ICEAGETheme
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.IconButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context


val darkBlue = Color(0xFF164B75)
val buttonBlue = Color(0xFF398BCB)
val iceBackground = Color(0xFFEAF6FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ICEAGETheme {
                AppNavigation()
            }
        }
    }
}


@Composable
fun rememberBackgroundMusic(isMusicOn: Boolean): MediaPlayer? {
    val context = LocalContext.current

    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.bgm_sound)?.apply {
            isLooping = true
            setVolume(0.35f, 0.35f)
        }
    }

    LaunchedEffect(isMusicOn, mediaPlayer) {
        mediaPlayer?.let {
            if (isMusicOn && !it.isPlaying) {
                it.start()
            } else if (!isMusicOn && it.isPlaying) {
                it.pause()
            }
        }
    }

    DisposableEffect(mediaPlayer) {
        onDispose {
            mediaPlayer?.release()
        }
    }

    return mediaPlayer
}


















@Composable
fun AppNavigation() {

    var isMusicOn by remember {
        mutableStateOf(true)
    }

    val backgroundMusic = rememberBackgroundMusic(isMusicOn)

    var currentScreen by remember {
        mutableStateOf("home")
    }

    val context = LocalContext.current

    val playerProgressState = remember {
        mutableStateOf(GameProgress.load(context))
    }

    var resultScore by remember {
        mutableIntStateOf(0)
    }

    var resultMission by remember {
        mutableIntStateOf(1)
    }

    var retryTarget by remember {
        mutableStateOf("quiz")
    }

    fun updatePlayerProgress(newProgress: PlayerProgress) {
        playerProgressState.value = newProgress
        GameProgress.save(context, newProgress)
    }

    var mission1Completed by remember {
        mutableStateOf(
            1 in playerProgressState.value.completedMissions
        )
    }

    var mission2Completed by remember {
        mutableStateOf(
            2 in playerProgressState.value.completedMissions
        )
    }

    var mission3Completed by remember {
        mutableStateOf(
            3 in playerProgressState.value.completedMissions
        )
    }

    // RESET SEMUA KEMAJUAN
    fun resetAllProgress() {
        GameProgress.resetProgress(context)

        playerProgressState.value = PlayerProgress()

        mission1Completed = false
        mission2Completed = false
        mission3Completed = false
    }

    // SELESAIKAN MISI
    fun finishMission(missionId: Int, score: Int) {

        val newProgress = GameProgress.completeMission(
            progress = playerProgressState.value,
            missionId = missionId,
            score = score
        )

        updatePlayerProgress(newProgress)

        mission1Completed = 1 in newProgress.completedMissions
        mission2Completed = 2 in newProgress.completedMissions
        mission3Completed = 3 in newProgress.completedMissions
    }

    // PAPAR KEPUTUSAN KUIZ
    fun showMissionResult(
        missionId: Int,
        score: Int,
        quizScreen: String
    ) {
        resultScore = score
        resultMission = missionId
        retryTarget = quizScreen

        finishMission(missionId, score)

        currentScreen = "stageResult"
    }

    when (currentScreen) {

        "home" -> HomeScreen(
            onMissionClick = {
                currentScreen = "mission"
            },
            onFlashcardClick = {
                currentScreen = "flashcard"
            },
            onPracticeClick = {
                currentScreen = "practice"
            },
            onIceChallengeClick = {
                currentScreen = "iceshop"
            },
            playerProgress = playerProgressState.value,
            isMusicOn = isMusicOn,
            onMusicToggle = { isOn ->
                isMusicOn = isOn
            },
            onResetProgress = {
                resetAllProgress()
            }
        )

        "iceshop" -> IceShopScreen(
            playerProgress = playerProgressState.value,
            onBack = {
                currentScreen = "home"
            },
            onRestore = { areaId, cost ->
                val newProgress = GameProgress.restoreArea(
                    progress = playerProgressState.value,
                    areaId = areaId,
                    cost = cost
                )

                updatePlayerProgress(newProgress)
            }
        )

        "practice" -> PracticeScreen(
            onBack = {
                currentScreen = "home"
            }
        )

        "flashcard" -> FlashcardScreen(
            onBack = {
                currentScreen = "home"
            }
        )

        "mission" -> MissionScreen(
            onBack = {
                currentScreen = "home"
            },
            onStartMission = {
                currentScreen = "lesson"
            },
            onStartMission2 = {
                currentScreen = "lesson2"
            },
            onStartMission3 = {
                currentScreen = "lesson3"
            },
            onStartMission4 = {
                currentScreen = "lesson4"
            },
            mission1Completed = mission1Completed,
            mission2Completed = mission2Completed,
            mission3Completed = mission3Completed
        )

        "lesson" -> LessonScreen(
            onBack = {
                currentScreen = "mission"
            },
            onFinish = {
                currentScreen = "quiz"
            }
        )

        "lesson2" -> Lesson2Screen(
            onBack = {
                currentScreen = "mission"
            },
            onFinish = {
                currentScreen = "quiz2"
            }
        )

        "lesson3" -> Lesson3Screen(
            onBack = {
                currentScreen = "mission"
            },
            onFinish = {
                currentScreen = "quiz3"
            }
        )

        "lesson4" -> Lesson4Screen(
            onBack = {
                currentScreen = "mission"
            },
            onFinish = {
                currentScreen = "quiz4"
            }
        )

        // KUIZ MISI 1
        "quiz" -> QuizScreen(
            onBack = {
                currentScreen = "lesson"
            },
            onFinish = { score ->
                showMissionResult(
                    missionId = 1,
                    score = score,
                    quizScreen = "quiz"
                )
            }
        )

        // KUIZ MISI 2
        "quiz2" -> Quiz2Screen(
            onBack = {
                currentScreen = "lesson2"
            },
            onFinish = { score ->
                showMissionResult(
                    missionId = 2,
                    score = score,
                    quizScreen = "quiz2"
                )
            }
        )

        // KUIZ MISI 3
        "quiz3" -> Quiz3Screen(
            onBack = {
                currentScreen = "lesson3"
            },
            onFinish = { score ->
                showMissionResult(
                    missionId = 3,
                    score = score,
                    quizScreen = "quiz3"
                )
            }
        )

        // KUIZ MISI 4
        "quiz4" -> Quiz4Screen(
            onBack = {
                currentScreen = "lesson4"
            },
            onFinish = { score ->
                showMissionResult(
                    missionId = 4,
                    score = score,
                    quizScreen = "quiz4"
                )
            }
        )

        // SKRIN KEPUTUSAN UNTUK SEMUA MISI
        "stageResult" -> StageResultScreen(
            score = resultScore,
            missionNumber = resultMission,
            onNext = {
                currentScreen = "mission"
            },
            onRetry = {
                currentScreen = retryTarget
            }
        )
    }
}






@Composable
fun MatchingGameScreen(
    onBack: () -> Unit
) {
    data class MatchItem(
        val id: String,
        val image: Int,
        val answer: String
    )

    val items = listOf(
        MatchItem("ice", R.drawable.ice_jpg, "Zaman Air Batu"),
        MatchItem("mammoth", R.drawable.mammoth_jpg, "Mamot"),
        MatchItem("saber", R.drawable.saber_jpg, "Harimau bertaring lengkung"),
        MatchItem("glacier", R.drawable.glacier_jpg, "Glasier"),
        MatchItem("sunda", R.drawable.sunda_land_jpg, "Pentas Sunda")
    )

    var completed by remember { mutableStateOf(setOf<String>()) }
    var shuffledAnswers by remember {
        mutableStateOf(items.shuffled())
    }
    var activeId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }
    var message by remember { mutableStateOf("Seret gambar ke jawapan yang betul!") }
    var targetBounds by remember { mutableStateOf<Map<String, Rect>>(emptyMap()) }
    var sourceBounds by remember { mutableStateOf<Map<String, Rect>>(emptyMap()) }

    val finished = completed.size == items.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7FF))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "✏️ PRACTICE MODE",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF173B63)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Padankan gambar dengan jawapan yang betul.",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Markah: ${completed.size} / ${items.size}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF167A49)
        )

        LinearProgressIndicator(
            progress = { completed.size / items.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp),
            color = Color(0xFF36A66A)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = message,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF173B63)
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (finished) {
            Text(
                text = "🏆 TAHNIAH!",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF16834A)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Anda berjaya memadankan semua gambar!",
                fontSize = 16.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    completed = emptySet()
                    shuffledAnswers = items.shuffled()
                    targetBounds = emptyMap()
                    sourceBounds = emptyMap()
                    message = "Seret gambar ke jawapan yang betul!"
                }
            ) {
                Text("MAIN SEMULA")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "GAMBAR",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF173B63)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    shuffledAnswers.forEach { item ->
                        if (item.id !in completed) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .padding(bottom = 8.dp)
                                    .onGloballyPositioned {
                                        sourceBounds = sourceBounds +
                                                (item.id to it.boundsInRoot())
                                    }
                                    .offset {
                                        if (activeId == item.id) {
                                            IntOffset(
                                                dragOffset.x.roundToInt(),
                                                dragOffset.y.roundToInt()
                                            )
                                        } else {
                                            IntOffset.Zero
                                        }
                                    }
                                    .pointerInput(item.id) {
                                        detectDragGestures(
                                            onDragStart = { position ->
                                                activeId = item.id
                                                dragOffset = Offset.Zero

                                                val bounds = sourceBounds[item.id]
                                                if (bounds != null) {
                                                    dragPointer =
                                                        bounds.topLeft + position
                                                }
                                            },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                dragOffset += amount
                                                dragPointer += amount
                                            },
                                            onDragEnd = {
                                                val target = targetBounds.entries
                                                    .firstOrNull {
                                                        it.value.contains(dragPointer)
                                                    }

                                                if (target?.key == activeId) {
                                                    completed = completed + activeId!!
                                                    message = "Betul! Syabas! ⭐"
                                                } else {
                                                    message = "Belum tepat. Cuba lagi!"
                                                }

                                                activeId = null
                                                dragOffset = Offset.Zero
                                            },
                                            onDragCancel = {
                                                activeId = null
                                                dragOffset = Offset.Zero
                                            }
                                        )
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(item.image),
                                    contentDescription = item.answer,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(5.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(104.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "JAWAPAN",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF173B63)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    items.forEach { item ->
                        if (item.id !in completed) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .padding(bottom = 8.dp)
                                    .onGloballyPositioned {
                                        targetBounds = targetBounds +
                                                (item.id to it.boundsInRoot())
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFE5F0)
                                ),
                                elevation = CardDefaults.cardElevation(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.answer,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF713B59)
                                    )
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                                    .padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFD5F5DF)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "✓ ${item.answer}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF167A49)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(onClick = onBack) {
            Text("BACK")
        }
    }
}


@Composable
fun PracticeScreen(
    onBack: () -> Unit
) {
    var selectedGame by remember { mutableStateOf("menu") }

    when (selectedGame) {
        "matching" -> MatchingGameScreen(
            onBack = { selectedGame = "menu" }
        )

        "quiz" -> PracticeQuizScreen(
            onBack = { selectedGame = "menu" }
        )

        "truefalse" -> PracticeTrueFalseScreen(
            onBack = { selectedGame = "menu" }
        )

        "timeline" -> PracticeTimelineScreen(
            onBack = { selectedGame = "menu" }
        )

        "fill" -> PracticeFillScreen(
            onBack = { selectedGame = "menu" }
        )

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFEAF7FF))
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🎮 PRACTICE MODE",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF173B63)
                )

                Text(
                    "Pilih permainan anda!",
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(22.dp))

                PracticeGameButton(
                    "🧩 ICE MATCH",
                    "Padankan gambar dengan jawapan",
                    Color(0xFFFFE5F0)
                ) { selectedGame = "matching" }

                PracticeGameButton(
                    "🎯 BRAIN FREEZE",
                    "Jawab soalan pilihan berganda",
                    Color(0xFFDDEEFF)
                ) { selectedGame = "quiz" }

                PracticeGameButton(
                    "✅ TRUE OR FROST",
                    "Uji pengetahuan anda",
                    Color(0xFFE1F5E5)
                ) { selectedGame = "truefalse" }

                PracticeGameButton(
                    "⏳ TIME FREEZE",
                    "Susun peristiwa mengikut urutan",
                    Color(0xFFFFF0D5)
                ) { selectedGame = "timeline" }

                PracticeGameButton(
                    "✏️ ICE BLANKS",
                    "Lengkapkan ayat yang diberikan",
                    Color(0xFFEDE3FF)
                ) { selectedGame = "fill" }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedButton(onClick = onBack) {
                    Text("BACK TO HOME")
                }
            }
        }
    }
}

@Composable
fun PracticeGameButton(
    title: String,
    description: String,
    cardColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(5.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                title,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF173B63)
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                description,
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}



@Composable
fun PracticeTrueFalseScreen(onBack: () -> Unit) {
    val questions = listOf(
        "Zaman Air Batu berlaku sebanyak lima kali." to true,
        "Epok Holosen berlaku sebelum Epok Pleistosen." to false,
        "Kecairan ais menyebabkan paras laut meningkat." to true,
        "Mamot masih hidup sehingga hari ini." to false,
        "Manusia bergerak ke kawasan lebih panas selepas perubahan iklim." to true,
        "Kala Kuaterner bermula kira-kira 2.5 juta tahun dahulu." to true,
        "Epok Pleistosen berlaku selepas Epok Holosen." to false,
        "Peningkatan suhu bumi menyebabkan ais mencair." to true,
        "Pentas Sunda merupakan kawasan daratan yang menghubungkan Asia Tenggara." to true,
        "Kenaikan paras laut menyebabkan kawasan tanah rendah ditenggelami air." to true
    )

    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7FF))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (result) {
            Text("🏆 SELESAI!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Markah: $score / ${questions.size}", fontSize = 22.sp)

            Button(onClick = {
                index = 0
                score = 0
                answered = false
                result = false
            }) {
                Text("MAIN SEMULA")
            }
        } else {
            Text("✅ BETUL ATAU SALAH", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Kenyataan ${index + 1} / ${questions.size}")

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                questions[index].first,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(25.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (!answered) {
                            if (questions[index].second) score++
                            answered = true
                        }
                    },
                    enabled = !answered,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF269653)
                    )
                ) {
                    Text("BETUL")
                }

                Button(
                    onClick = {
                        if (!answered) {
                            if (!questions[index].second) score++
                            answered = true
                        }
                    },
                    enabled = !answered,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD94B4B)
                    )
                ) {
                    Text("SALAH")
                }
            }

            if (answered) {
                Text(
                    if (questions[index].second) "Jawapan: BETUL" else "Jawapan: SALAH",
                    fontWeight = FontWeight.Bold
                )

                Button(onClick = {
                    if (index == questions.lastIndex) {
                        result = true
                    } else {
                        index++
                        answered = false
                    }
                }) {
                    Text(
                        if (index == questions.lastIndex)
                            "LIHAT KEPUTUSAN"
                        else
                            "SETERUSNYA"
                    )
                }
            }
        }

        TextButton(onClick = onBack) {
            Text("KEMBALI")
        }
    }
}




@Composable
fun PracticeQuizScreen(onBack: () -> Unit) {
    val questions = listOf(
        Triple("Zaman Air Batu berlaku sebanyak berapa kali?", listOf("3 kali", "5 kali", "7 kali", "10 kali"), 1),
        Triple("Zaman Air Batu Akhir berlaku pada kala apa?", listOf("Kuaterner", "Miosen", "Pliosen", "Jura"), 0),
        Triple("Apakah dua epok Zaman Air Batu Akhir?", listOf("Miosen dan Pliosen", "Pleistosen dan Holosen", "Jura dan Kapur", "Trias dan Jura"), 1),
        Triple("Apakah haiwan yang telah pupus akibat perubahan suhu?", listOf("Mamot", "Gajah", "Harimau moden", "Kuda"), 0),
        Triple("Apakah kesan kecairan air batu?", listOf("Paras laut meningkat", "Suhu semakin menurun", "Ais semakin tebal", "Paras laut menurun"), 0),
        Triple("Apakah nama kawasan daratan yang menghubungkan Asia Tenggara ketika paras laut rendah?", listOf("Pentas Sunda", "Pentas Sahul", "Laut China Selatan", "Selat Melaka"), 0),
        Triple("Apakah yang berlaku apabila suhu bumi meningkat?", listOf("Ais semakin tebal", "Ais mula mencair", "Suhu semakin sejuk", "Paras laut menurun"), 1),
        Triple("Epok manakah berlaku selepas Epok Pleistosen?", listOf("Miosen", "Pliosen", "Holosen", "Jura"), 2),
        Triple("Apakah kesan kenaikan paras laut terhadap kawasan tanah rendah?", listOf("Kawasan menjadi lebih luas", "Kawasan ditenggelami air", "Suhu menjadi beku", "Ais semakin bertambah"), 1),
        Triple("Mengapakah manusia berpindah ke kawasan yang lebih tinggi?", listOf("Mengelakkan kawasan yang ditenggelami air", "Mencari kawasan bersalji", "Mengikuti haiwan mamot", "Mengurangkan suhu bumi"), 0)
    )

    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7FF))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (finished) {
            Text("🏆 QUIZ SELESAI!", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Markah anda: $score / ${questions.size}", fontSize = 22.sp)

            Button(onClick = {
                index = 0
                score = 0
                selected = -1
                finished = false
            }) {
                Text("MAIN SEMULA")
            }
        } else {
            Text("🎯 QUIZ CHALLENGE", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Soalan ${index + 1} daripada ${questions.size}")

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                questions[index].first,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            questions[index].second.forEachIndexed { i, answer ->
                Button(
                    onClick = {
                        if (selected == -1) {
                            selected = i
                            if (i == questions[index].third) score++
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            selected == -1 -> Color(0xFF2876B8)
                            i == questions[index].third -> Color(0xFF269653)
                            i == selected -> Color(0xFFD94B4B)
                            else -> Color.Gray
                        }
                    )
                ) {
                    Text(answer)
                }
            }

            if (selected != -1) {
                Button(onClick = {
                    if (index == questions.lastIndex) {
                        finished = true
                    } else {
                        index++
                        selected = -1
                    }
                }) {
                    Text(
                        if (index == questions.lastIndex)
                            "LIHAT KEPUTUSAN"
                        else
                            "SETERUSNYA"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        TextButton(onClick = onBack) {
            Text("KEMBALI")
        }
    }
}




@Composable
fun PracticeTimelineScreen(onBack: () -> Unit) {

    val challenges = listOf(
        Pair(
            "CABARAN 1: GARIS MASA ZAMAN AIR BATU",
            listOf(
                "Kala Kuaterner",
                "Epok Pleistosen",
                "Epok Holosen"
            )
        ),
        Pair(
            "CABARAN 2: PERUBAHAN ZAMAN AIR BATU AKHIR",
            listOf(
                "Suhu bumi meningkat",
                "Ais mula mencair",
                "Air mengalir ke kawasan rendah",
                "Paras air laut meningkat"
            )
        ),
        Pair(
            "CABARAN 3: KESAN PENCAIRAN AIS",
            listOf(
                "Ais mencair",
                "Air memenuhi kawasan rendah",
                "Paras air laut meningkat",
                "Kawasan daratan ditenggelami air"
            )
        ),
        Pair(
            "CABARAN 4: PERUBAHAN ALAM SEKITAR",
            listOf(
                "Suhu bumi meningkat",
                "Kawasan berais semakin berkurangan",
                "Tasik air tawar terbentuk",
                "Aliran sungai mengalami perubahan"
            )
        ),
        Pair(
            "CABARAN 5: KEHIDUPAN MANUSIA",
            listOf(
                "Manusia hidup secara nomad",
                "Perubahan iklim berlaku",
                "Manusia berpindah ke kawasan lebih tinggi",
                "Manusia mula membina petempatan baharu"
            )
        )
    )

    var currentChallenge by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(listOf<String>()) }
    var options by remember(currentChallenge) {
        mutableStateOf(challenges[currentChallenge].second.shuffled())
    }
    var feedback by remember { mutableStateOf("") }
    var completed by remember { mutableStateOf(false) }
    var totalStars by remember { mutableIntStateOf(0) }

    val correctOrder = challenges[currentChallenge].second

    fun resetChallenge() {
        selected = emptyList()
        options = challenges[currentChallenge].second.shuffled()
        feedback = ""
        completed = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7FF))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "⏳ TIME FREEZE",
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF123B5D)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Susun peristiwa mengikut urutan yang betul.",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "CABARAN ${currentChallenge + 1} / 5",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1976A5)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { (currentChallenge + 1) / 5f },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp),
            color = Color(0xFF2196F3),
            trackColor = Color(0xFFB9DCEB)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF164B75)
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = challenges[currentChallenge].first,
                modifier = Modifier.padding(16.dp),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "GARIS MASA ANDA",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF123B5D)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (selected.isEmpty()) {
            Text(
                text = "Pilih kad di bawah mengikut urutan.",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }

        selected.forEachIndexed { index, item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFD0EEFA)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}. $item",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF123B5D)
                    )

                    if (!completed) {
                        TextButton(
                            onClick = {
                                selected = selected.filterIndexed { i, _ ->
                                    i != index
                                }
                                feedback = ""
                            }
                        ) {
                            Text("BUANG")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!completed) {

            Text(
                text = "PILIH KAD",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF123B5D)
            )

            Spacer(modifier = Modifier.height(10.dp))

            options.filter { it !in selected }.forEach { item ->

                Button(
                    onClick = {
                        selected = selected + item
                        feedback = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF287EAD)
                    )
                ) {
                    Text(item)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (selected.size != correctOrder.size) {
                        feedback = "Lengkapkan semua kad dahulu!"
                    } else if (selected == correctOrder) {
                        completed = true
                        totalStars++
                        feedback = "TAHNIAH! Susunan anda betul!"
                    } else {
                        feedback = "Susunan belum tepat. Cuba lagi!"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF164B75)
                )
            ) {
                Text("SEMAK JAWAPAN")
            }

            if (feedback.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = feedback,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB45309)
                )
            }

            TextButton(
                onClick = { resetChallenge() }
            ) {
                Text("SUSUN SEMULA")
            }

        } else {

            Text(
                text = feedback,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF16834A)
            )

            Spacer(modifier = Modifier.height(15.dp))

            if (currentChallenge < challenges.lastIndex) {
                Button(
                    onClick = {
                        currentChallenge++
                        resetChallenge()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CABARAN SETERUSNYA")
                }
            } else {
                Text(
                    text = "🏆 TAHNIAH! SEMUA CABARAN SELESAI!",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF123B5D)
                )

                Button(
                    onClick = {
                        currentChallenge = 0
                        totalStars = 0
                        resetChallenge()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("MAIN SEMULA")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(onClick = onBack) {
            Text("KEMBALI")
        }
    }
}




@Composable
fun PracticeFillScreen(onBack: () -> Unit) {
    val questions = listOf(
        "Zaman Air Batu berlaku sebanyak ____ kali." to listOf("Lima", "Dua", "Sepuluh"),
        "Epok selepas Pleistosen ialah ____." to listOf("Holosen", "Miosen", "Pliosen"),
        "Haiwan yang telah pupus ialah ____." to listOf("Mamot", "Gajah", "Kuda"),
        "Pencairan ais menyebabkan paras ____ meningkat." to listOf("Laut", "Gunung", "Awan"),
        "Dataran Pentas ____ menghubungkan kawasan Asia Tenggara." to listOf("Sunda", "Arab", "Siberia"),
        "Kala Kuaterner bermula kira-kira ____ juta tahun dahulu." to listOf("2.5", "5", "10"),
        "Epok Zaman Air Batu Akhir terdiri daripada Pleistosen dan ____." to listOf("Holosen", "Miosen", "Pliosen"),
        "Apabila suhu bumi meningkat, air batu akan ____." to listOf("Mencair", "Membeku", "Menebal"),
        "Kawasan air tawar seperti ____ terbentuk akibat perubahan alam sekitar." to listOf("Tasik", "Gurun", "Gunung"),
        "Manusia berpindah ke kawasan yang lebih ____ untuk mencari tempat tinggal yang selamat." to listOf("Tinggi", "Rendah", "Sejuk")
    )

    val answers = listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)

    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF7FF))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (finished) {
            Text("🏆 LATIHAN SELESAI!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Markah: $score / ${questions.size}", fontSize = 22.sp)

            Button(onClick = {
                index = 0
                score = 0
                selected = -1
                finished = false
            }) {
                Text("MAIN SEMULA")
            }
        } else {
            Text("✏️ ISI TEMPAT KOSONG", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Soalan ${index + 1} / ${questions.size}")

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                questions[index].first,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            questions[index].second.forEachIndexed { i, option ->
                Button(
                    onClick = {
                        if (selected == -1) {
                            selected = i
                            if (i == answers[index]) score++
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            selected == -1 -> Color(0xFF2876B8)
                            i == answers[index] -> Color(0xFF269653)
                            i == selected -> Color(0xFFD94B4B)
                            else -> Color.Gray
                        }
                    )
                ) {
                    Text(option)
                }
            }

            if (selected != -1) {
                Button(onClick = {
                    if (index == questions.lastIndex) {
                        finished = true
                    } else {
                        index++
                        selected = -1
                    }
                }) {
                    Text(
                        if (index == questions.lastIndex)
                            "KEPUTUSAN"
                        else
                            "SETERUSNYA"
                    )
                }
            }
        }

        TextButton(onClick = onBack) {
            Text("KEMBALI")
        }
    }
}

























@Composable
fun HomeScreen(
    onMissionClick: () -> Unit,
    onFlashcardClick: () -> Unit,
    onPracticeClick: () -> Unit,
    onIceChallengeClick: () -> Unit,
    playerProgress: PlayerProgress,
    onMusicToggle: (Boolean) -> Unit,
    isMusicOn: Boolean,
    onResetProgress: () -> Unit
) {
    var showResetDialog by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF9EDBFA),
                        Color(0xFFDDF3FF),
                        Color(0xFFEAF7FF)
                    )
                )
            )
    ) {

        IconButton(
            onClick = {
                onMusicToggle(!isMusicOn)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Text(
                text = if (isMusicOn) "🎵" else "🔇",
                fontSize = 26.sp
            )
        }

        SnowfallEffect(
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "❄ HISTORICE ❄",
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkBlue
            )

            Text(
                text = "PENGEMBARAAN ZAMAN AIR BATU BERMULA!",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF398BCB)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // STATUS PEMAIN
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF164B75)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⭐ TAHAP ${playerProgress.level}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )

                        Text(
                            text = "🪙 ${playerProgress.coins} SYILING",
                            color = Color(0xFFFFD76A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "MATA PENGALAMAN (XP)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "${playerProgress.currentLevelXp} / 100",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    LinearProgressIndicator(
                        progress = {
                            playerProgress.currentLevelXp / 100f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp),
                        color = Color(0xFF7DE3B0),
                        trackColor = Color(0xFF557B98)
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF164B75)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "🦣",
                        fontSize = 75.sp
                    )

                    Text(
                        text = "SELAMAT DATANG, PENGEMBARA!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Terokai misteri Zaman Air Batu. Belajar, bermain dan lengkapkan semua misi!",
                        fontSize = 14.sp,
                        color = Color(0xFFD8F0FF),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "PENGEMBARAAN ANDA",
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(14.dp))

            val menuItems = listOf(
                Triple("🧊", "MISI", "Terokai keempat-empat misi pembelajaran"),
                Triple("📚", "FLASHCARD", "Terokai fakta menarik Zaman Air Batu"),
                Triple("✏️", "LATIHAN", "Uji pengetahuan yang telah dipelajari"),
                Triple("🏔️", "ICE RESTORE", "Gunakan syiling untuk memulihkan dunia")
            )

            menuItems.forEachIndexed { index, item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.94f)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 5.dp
                    )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = item.first,
                            fontSize = 35.sp
                        )

                        Spacer(modifier = Modifier.width(15.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = item.second,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = darkBlue
                            )

                            Text(
                                text = item.third,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Button(
                            onClick = {
                                when (index) {
                                    0 -> onMissionClick()
                                    1 -> onFlashcardClick()
                                    2 -> onPracticeClick()
                                    3 -> onIceChallengeClick()
                                }
                            },
                            enabled = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = buttonBlue
                            )
                        ) {
                            Text(
                                text = "MULA",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "❄ AYUH MULAKAN PENGEMBARAAN! ❄",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(15.dp))
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    showResetDialog = true
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                )
            ) {
                Text(
                    text = "🔄 TETAPKAN SEMULA KEMAJUAN",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            title = {
                Text("Tetapkan Semula Kemajuan?")
            },
            text = {
                Text(
                    "Adakah anda pasti mahu menetapkan semula semua kemajuan permainan? " +
                            "Mata XP, syiling, misi yang telah diselesaikan, bintang dan kawasan yang dipulihkan akan dipadamkan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("YA, TETAPKAN SEMULA")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                    }
                ) {
                    Text("BATAL")
                }
            }
        )
    }
}


@Composable
fun MissionScreen(
    onBack: () -> Unit,
    onStartMission: () -> Unit,
    onStartMission2: () -> Unit,
    onStartMission3: () -> Unit,
    onStartMission4: () -> Unit,
    mission1Completed: Boolean,
    mission2Completed: Boolean,
    mission3Completed: Boolean
) {
    val iceBlue = Color(0xFFBDE7F5)
    val darkBlue = Color(0xFF123B5D)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBlue)
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Kembali", color = darkBlue)
        }

        Text(
            text = "ICE AGE ADVENTURE",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            color = darkBlue
        )

        Text(
            text = "Pilih lokasi pengembaraan kamu!",
            fontSize = 14.sp,
            color = darkBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFDBF4FA),
                            Color(0xFF91C9E2),
                            Color(0xFF5E9DBF)
                        )
                    )
                )
        ) {
            val mapWidth = maxWidth

            // Laluan pengembaraan
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.13f)
                    cubicTo(
                        size.width * 0.65f, size.height * 0.12f,
                        size.width * 0.85f, size.height * 0.24f,
                        size.width * 0.68f, size.height * 0.31f
                    )
                    cubicTo(
                        size.width * 0.45f, size.height * 0.39f,
                        size.width * 0.18f, size.height * 0.43f,
                        size.width * 0.30f, size.height * 0.55f
                    )
                    cubicTo(
                        size.width * 0.45f, size.height * 0.68f,
                        size.width * 0.85f, size.height * 0.65f,
                        size.width * 0.72f, size.height * 0.78f
                    )
                }

                drawPath(
                    path = path,
                    color = Color(0xFFEDF9FC),
                    style = Stroke(width = 24f)
                )

                drawPath(
                    path = path,
                    color = Color(0xFF4F8EAE),
                    style = Stroke(
                        width = 5f,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(12f, 12f)
                        )
                    )
                )

                // Hiasan salji
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = 35f,
                    center = androidx.compose.ui.geometry.Offset(
                        size.width * 0.85f,
                        size.height * 0.10f
                    )
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = 45f,
                    center = androidx.compose.ui.geometry.Offset(
                        size.width * 0.10f,
                        size.height * 0.85f
                    )
                )
            }

            // Misi 1
            Column(
                modifier = Modifier.offset(
                    x = mapWidth * 0.04f,
                    y = maxHeight * 0.06f
                ).width(100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD54F))
                        .clickable { onStartMission() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("1", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Text("MISI 1", color = darkBlue, fontWeight = FontWeight.Bold)
                Text("Pengenalan", color = darkBlue, fontSize = 11.sp)
            }

            // Misi 2
            Column(
                modifier = Modifier.offset(
                    x = mapWidth * 0.60f,
                    y = maxHeight * 0.24f
                ).width(100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(
                            if (mission1Completed) Color(0xFFFFD54F)
                            else Color.LightGray
                        )
                        .clickable(enabled = mission1Completed) {
                            onStartMission2()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (mission1Completed) "2" else "🔒",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text("MISI 2", color = darkBlue, fontWeight = FontWeight.Bold)
                Text("Garis Masa", color = darkBlue, fontSize = 11.sp)
            }

            // Misi 3
            Column(
                modifier = Modifier.offset(
                    x = mapWidth * 0.20f,
                    y = maxHeight * 0.48f
                ).width(100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(
                            if (mission2Completed) Color(0xFFFFD54F)
                            else Color.LightGray
                        )
                        .clickable(enabled = mission2Completed) {
                            onStartMission3()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (mission2Completed) "3" else "🔒",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text("MISI 3", color = darkBlue, fontWeight = FontWeight.Bold)
                Text("Perubahan Zaman Air Batu Akhir", color = darkBlue, fontSize = 11.sp)
            }

            // Misi 4
            Column(
                modifier = Modifier.offset(
                    x = mapWidth * 0.62f,
                    y = maxHeight * 0.70f
                ).width(110.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(
                            if (mission3Completed) Color(0xFFFFD54F)
                            else Color.LightGray
                        )
                        .clickable(enabled = mission3Completed) {
                            onStartMission4()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (mission3Completed) "4" else "🔒",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text("MISI 4", color = darkBlue, fontWeight = FontWeight.Bold)
                Text("Kesan Perubahan di Asia Tenggara", color = darkBlue, fontSize = 11.sp)
            }

            // Avatar pengembara
            Text(
                text = "🧑‍🚀",
                fontSize = 38.sp,
                modifier = Modifier.offset(
                    x = mapWidth * 0.39f,
                    y = maxHeight * 0.82f
                )
            )
        }
    }
}









@Composable
fun Lesson4Screen(
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    var currentSlide by remember { mutableIntStateOf(0) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var videoDuration by remember { mutableIntStateOf(1) }
    var volume by remember { mutableFloatStateOf(1f) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val context = LocalContext.current

    val videoView = remember {
        VideoView(context).apply {
            setVideoURI(
                Uri.parse(
                    "android.resource://${context.packageName}/${R.raw.vid_mission4}"
                )
            )

            setOnPreparedListener { player ->
                mediaPlayer = player
                player.isLooping = false
                player.setVolume(volume, volume)

                videoDuration = player.duration.coerceAtLeast(1)
                start()
                isPlaying = true
            }

            setOnCompletionListener {
                isPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoView.stopPlayback()
            mediaPlayer = null
        }
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    LaunchedEffect(videoView, isPlaying) {
        while (true) {
            if (videoView.isPlaying) {
                currentPosition = videoView.currentPosition
            }
            delay(500)
        }
    }

    val slideTitles = listOf(
        "Kesan Perubahan Zaman Air Batu Akhir di Asia Tenggara",
        "Mengenali Pentas Sunda",
        "Perubahan di Pentas Sunda",
        "Pembentukan Sungai dan Tasik",
        "Perubahan Petempatan Manusia",
        "Kehidupan Manusia",
        "Asia Tenggara sebagai Habitat Haiwan",
        "Pengajaran daripada Perubahan Zaman Air Batu Akhir"
    )

    val slideContents = listOf(
        "Perubahan yang berlaku pada Zaman Air Batu Akhir seperti pengglasieran, perubahan iklim dan bentuk muka bumi turut memberikan kesan kepada Asia Tenggara. Antara kesannya ialah kenaikan paras air laut di Pentas Sunda serta pergerakan manusia dan haiwan.",

        "Pentas Sunda ialah kawasan tanah luas di Asia Tenggara yang menghubungkan daratan dengan kepulauan. Kedudukannya mempengaruhi bentuk muka bumi di rantau Asia Tenggara.",

        "Kenaikan paras air laut telah mempengaruhi bentuk muka bumi Pentas Sunda. Kawasan daratan yang luas mula ditenggelami air apabila paras laut meningkat.",

        "Kecairan air batu menyebabkan paras air laut meningkat dan membawa kepada pembentukan sungai serta tasik di Asia Tenggara. Aliran air sungai turut menenggelamkan kawasan tanah rendah di sepanjang tepi pantai.",

        "Kecairan air batu turut memberikan kesan kepada kewujudan petempatan baharu di Asia Tenggara. Manusia bergerak ke kawasan yang lebih tinggi untuk mencari tempat tinggal.",

        "Manusia pada ketika itu hidup secara berpindah-randah sebelum akhirnya menetap di sesuatu kawasan. Perubahan persekitaran turut mempengaruhi cara hidup mereka.",

        "Kawasan Asia Tenggara juga menjadi tempat tinggal haiwan. Perubahan bentuk muka bumi telah mempengaruhi kawasan persekitaran dan habitat hidupan.",

        "Perubahan yang berlaku pada Zaman Air Batu Akhir di Asia Tenggara menyedarkan masyarakat tentang kepentingan memelihara bumi dan menyayangi alam sekitar."
    )

    fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000).coerceAtLeast(0)
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
    ) {

        if (isFullscreen) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { videoView },
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xCC000000))
                        .padding(12.dp)
                ) {
                    Slider(
                        value = currentPosition.toFloat().coerceIn(
                            0f,
                            videoDuration.toFloat()
                        ),
                        onValueChange = {
                            currentPosition = it.toInt()
                            videoView.seekTo(it.toInt())
                        },
                        valueRange = 0f..videoDuration.toFloat()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                            color = Color.White,
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition - 10000)
                                            .coerceAtLeast(0)
                                    )
                                }
                            ) {
                                Text("↶ 10", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    if (videoView.isPlaying) {
                                        videoView.pause()
                                        isPlaying = false
                                    } else {
                                        videoView.start()
                                        isPlaying = true
                                    }
                                }
                            ) {
                                Text(
                                    if (isPlaying) "Ⅱ" else "▶",
                                    color = Color.White,
                                    fontSize = 22.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition + 10000)
                                            .coerceAtMost(videoDuration)
                                    )
                                }
                            ) {
                                Text("10 ↷", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    isFullscreen = false
                                }
                            ) {
                                Text("⊙", color = Color.White, fontSize = 22.sp)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔊", color = Color.White)

                        Slider(
                            value = volume,
                            onValueChange = {
                                volume = it
                                mediaPlayer?.setVolume(it, it)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "Minimize",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                TextButton(onClick = onBack) {
                    Text(
                        "← Kembali ke Mission Mode",
                        color = darkBlue
                    )
                }

                Text(
                    text = "❄ MISSION 4",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = buttonBlue
                )

                Text(
                    text = "Kesan Perubahan Zaman Air Batu Akhir di Asia Tenggara",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = darkBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.85f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF287B50))
                ) {
                    AndroidView(
                        factory = { videoView },
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xCC000000))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Slider(
                            value = currentPosition.toFloat().coerceIn(
                                0f,
                                videoDuration.toFloat()
                            ),
                            onValueChange = {
                                currentPosition = it.toInt()
                                videoView.seekTo(it.toInt())
                            },
                            valueRange = 0f..videoDuration.toFloat()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                                color = Color.White,
                                fontSize = 10.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition - 10000)
                                                .coerceAtLeast(0)
                                        )
                                    }
                                ) {
                                    Text("↶", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        if (videoView.isPlaying) {
                                            videoView.pause()
                                            isPlaying = false
                                        } else {
                                            videoView.start()
                                            isPlaying = true
                                        }
                                    }
                                ) {
                                    Text(
                                        if (isPlaying) "Ⅱ" else "▶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition + 10000)
                                                .coerceAtMost(videoDuration)
                                        )
                                    }
                                ) {
                                    Text("↷", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        isFullscreen = true
                                    }
                                ) {
                                    Text(
                                        "⛶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.15f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE9A9C5)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Slide ${currentSlide + 1} / ${slideTitles.size}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkBlue
                        )

                        LinearProgressIndicator(
                            progress = {
                                (currentSlide + 1).toFloat() / slideTitles.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            color = buttonBlue
                        )

                        Text(
                            text = slideTitles[currentSlide],
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = darkBlue
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slideContents[currentSlide],
                            fontSize = 15.sp,
                            color = darkBlue,
                            lineHeight = 23.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentSlide > 0) currentSlide--
                        },
                        enabled = currentSlide > 0
                    ) {
                        Text("← Previous")
                    }

                    Button(
                        onClick = {
                            if (currentSlide < slideTitles.size - 1) {
                                currentSlide++
                            } else {
                                onFinish()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBlue
                        )
                    ) {
                        Text(
                            if (currentSlide < slideTitles.size - 1)
                                "Next →"
                            else
                                "Finish ✓"
                        )
                    }
                }
            }
        }
    }
}





@Composable
fun MissionCard(
    number: String,
    title: String,
    description: String,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkBlue
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = description,
                    color = darkBlue
                )
            }

            Button(
                onClick = onClick,
                enabled = unlocked
            ) {
                Text(if (unlocked) "MULA" else "LOCKED")
            }
        }
    }
}

@Composable
fun LessonScreen(
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    var currentSlide by remember { mutableIntStateOf(0) }

    var isFullscreen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var videoDuration by remember { mutableIntStateOf(1) }
    var volume by remember { mutableFloatStateOf(1f) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val context = LocalContext.current

    val videoView = remember {
        VideoView(context).apply {
            setVideoURI(
                Uri.parse(
                    "android.resource://${context.packageName}/${R.raw.vid_mission1}"
                )
            )

            setOnPreparedListener { player ->
                mediaPlayer = player
                player.isLooping = false
                player.setVolume(volume, volume)

                videoDuration = player.duration.coerceAtLeast(1)
                start()
                isPlaying = true
            }

            setOnCompletionListener {
                isPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoView.stopPlayback()
            mediaPlayer = null
        }
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    LaunchedEffect(videoView, isPlaying) {
        while (true) {
            if (videoView.isPlaying) {
                currentPosition = videoView.currentPosition
            }
            delay(500)
        }
    }


    val slideTitles = listOf(
        "Mengenali Zaman Air Batu",
        "Penurunan Suhu Bumi",
        "Pengglasieran",
        "Kecairan Air Batu",
        "Peningkatan Paras Air Laut",
        "Lima Kali Zaman Air Batu",
        "Kala Kuaterner dan Dua Epok"
    )

    val slideContents = listOf(
        """
Zaman Air Batu merupakan satu tempoh dalam sejarah bumi apabila suhu bumi menurun dengan ketara.

Keadaan ini menyebabkan sebahagian besar permukaan bumi diliputi lapisan ais yang tebal. Peristiwa ini menunjukkan bahawa bumi pernah mengalami keadaan yang jauh lebih sejuk berbanding keadaan pada masa kini.
    """.trimIndent(),

        """
Penurunan suhu bumi menyebabkan pembentukan dan perkembangan litupan ais di kawasan yang luas.

Apabila suhu semakin menurun, lebih banyak kawasan diliputi ais. Keadaan ini menyebabkan lapisan ais menjadi semakin tebal dan meluas.
    """.trimIndent(),

        """
Pengglasieran merupakan proses yang berkaitan dengan pembentukan dan perkembangan litupan ais.

Proses ini berlaku apabila suhu bumi menurun dan menyebabkan kawasan yang luas diliputi lapisan ais. Pengglasieran merupakan salah satu proses penting yang berlaku semasa Zaman Air Batu.
    """.trimIndent(),

        """
Selain mengalami pengglasieran, bumi turut mengalami proses kecairan air batu.

Apabila suhu bumi meningkat, lapisan ais mula mencair. Perubahan ini menunjukkan bahawa keadaan bumi tidak kekal sama sepanjang Zaman Air Batu.
    """.trimIndent(),

        """
Peningkatan suhu bumi menyebabkan lebih banyak air batu mencair.

Air daripada kecairan tersebut mengalir ke laut dan menyebabkan paras air laut meningkat. Perubahan paras air laut ini turut mempengaruhi keadaan permukaan bumi.
    """.trimIndent(),

        """
Sepanjang sejarah bumi, Zaman Air Batu telah berlaku sebanyak lima kali.

Peristiwa ini menunjukkan bahawa bumi pernah mengalami beberapa tempoh perubahan suhu yang besar. Setiap perubahan tersebut memberikan kesan terhadap keadaan bumi.
    """.trimIndent(),

        """
Zaman Air Batu Akhir berlaku pada Kala Kuaterner.

Kala Kuaterner dibahagikan kepada dua epok, iaitu Epok Pleistosen dan Epok Holosen.

Kedua-dua epok ini merupakan tempoh penting dalam memahami perkembangan Zaman Air Batu Akhir.
    """.trimIndent()
    )


    fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000).coerceAtLeast(0)
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }

    fun videoControls() {
        // Kawalan video dikendalikan melalui butang di bawah.
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
    ) {

        if (isFullscreen) {

            // PAPARAN VIDEO SKRIN PENUH

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { videoView },
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xCC000000))
                        .padding(12.dp)
                ) {
                    Slider(
                        value = currentPosition.toFloat().coerceIn(
                            0f,
                            videoDuration.toFloat()
                        ),
                        onValueChange = {
                            currentPosition = it.toInt()
                            videoView.seekTo(it.toInt())
                        },
                        valueRange = 0f..videoDuration.toFloat()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                            color = Color.White,
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition - 10000)
                                            .coerceAtLeast(0)
                                    )
                                }
                            ) {
                                Text("↶ 10", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    if (videoView.isPlaying) {
                                        videoView.pause()
                                        isPlaying = false
                                    } else {
                                        videoView.start()
                                        isPlaying = true
                                    }
                                }
                            ) {
                                Text(
                                    if (isPlaying) "Ⅱ" else "▶",
                                    color = Color.White,
                                    fontSize = 22.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition + 10000)
                                            .coerceAtMost(videoDuration)
                                    )
                                }
                            ) {
                                Text("10 ↷", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    isFullscreen = false
                                }
                            ) {
                                Text("⊙", color = Color.White, fontSize = 22.sp)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔊", color = Color.White)

                        Slider(
                            value = volume,
                            onValueChange = {
                                volume = it
                                mediaPlayer?.setVolume(it, it)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "Minimize",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

        } else {

            // PAPARAN ASAL MISSION 1

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                TextButton(onClick = onBack) {
                    Text(
                        "← Kembali ke Mission Mode",
                        color = darkBlue
                    )
                }

                Text(
                    text = "❄ MISSION 1",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = buttonBlue
                )

                Text(
                    text = "Kenali Zaman Air Batu",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = darkBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                // VIDEO DI BAHAGIAN ATAS

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.85f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF287B50))
                ) {
                    AndroidView(
                        factory = { videoView },
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xCC000000))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Slider(
                            value = currentPosition.toFloat().coerceIn(
                                0f,
                                videoDuration.toFloat()
                            ),
                            onValueChange = {
                                currentPosition = it.toInt()
                                videoView.seekTo(it.toInt())
                            },
                            valueRange = 0f..videoDuration.toFloat()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                                color = Color.White,
                                fontSize = 10.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition - 10000)
                                                .coerceAtLeast(0)
                                        )
                                    }
                                ) {
                                    Text("↶", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        if (videoView.isPlaying) {
                                            videoView.pause()
                                            isPlaying = false
                                        } else {
                                            videoView.start()
                                            isPlaying = true
                                        }
                                    }
                                ) {
                                    Text(
                                        if (isPlaying) "Ⅱ" else "▶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition + 10000)
                                                .coerceAtMost(videoDuration)
                                        )
                                    }
                                ) {
                                    Text("↷", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        isFullscreen = true
                                    }
                                ) {
                                    Text("⛶", color = Color.White, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // NOTA PINK

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.15f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE9A9C5)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Slide ${currentSlide + 1} / ${slideTitles.size}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkBlue
                        )

                        LinearProgressIndicator(
                            progress = {
                                (currentSlide + 1).toFloat() / slideTitles.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            color = buttonBlue
                        )

                        Text(
                            text = slideTitles[currentSlide],
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = darkBlue
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slideContents[currentSlide],
                            fontSize = 15.sp,
                            color = darkBlue,
                            lineHeight = 23.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // BUTANG NAVIGASI NOTA

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentSlide > 0) currentSlide--
                        },
                        enabled = currentSlide > 0
                    ) {
                        Text("← Previous")
                    }

                    Button(
                        onClick = {
                            if (currentSlide < slideTitles.size - 1) {
                                currentSlide++
                            } else {
                                onFinish()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBlue
                        )
                    ) {
                        Text(
                            if (currentSlide < slideTitles.size - 1)
                                "Next →"
                            else
                                "Finish ✓"
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun QuizScreen(
    onBack: () -> Unit,
    onFinish: (Int) -> Unit
) {

    val playSound = rememberSoundPlayer()


    val questions = listOf(
        "1. Apakah maksud Zaman Air Batu?" to listOf(
            "Tempoh apabila suhu bumi menurun dengan ketara",
            "Tempoh apabila bumi menjadi sangat panas",
            "Tempoh apabila semua laut menjadi kering",
            "Tempoh apabila manusia mula menggunakan teknologi"
        ),

        "2. Apakah yang menyebabkan kawasan bumi diliputi lapisan ais yang tebal?" to listOf(
            "Peningkatan suhu bumi",
            "Penurunan suhu bumi",
            "Peningkatan aktiviti manusia",
            "Pergerakan haiwan"
        ),

        "3. Apakah maksud pengglasieran?" to listOf(
            "Proses peningkatan paras air laut",
            "Proses pencairan semua air laut",
            "Proses pembentukan dan perkembangan litupan ais",
            "Proses pembentukan kawasan gurun"
        ),

        "4. Apakah yang berlaku apabila suhu bumi meningkat?" to listOf(
            "Lapisan ais mula mencair",
            "Lapisan ais semakin tebal",
            "Suhu bumi semakin menurun",
            "Litupan ais semakin meluas"
        ),

        "5. Apakah kesan kecairan air batu terhadap paras air laut?" to listOf(
            "Paras air laut menjadi tetap",
            "Paras air laut meningkat",
            "Paras air laut menurun",
            "Semua laut menjadi kering"
        ),

        "6. Berapakah kali Zaman Air Batu berlaku sepanjang sejarah bumi?" to listOf(
            "Dua kali",
            "Tiga kali",
            "Empat kali",
            "Lima kali"
        ),

        "7. Zaman Air Batu Akhir berlaku pada kala apa?" to listOf(
            "Kala Mesozoik",
            "Kala Paleozoik",
            "Kala Kuaterner",
            "Kala Jurassic"
        ),

        "8. Berapakah epok yang terdapat dalam Kala Kuaterner?" to listOf(
            "Dua epok",
            "Tiga epok",
            "Empat epok",
            "Lima epok"
        ),

        "9. Apakah dua epok dalam Kala Kuaterner?" to listOf(
            "Jurassic dan Trias",
            "Pleistosen dan Holosen",
            "Mesozoik dan Paleozoik",
            "Kuaterner dan Kretaseus"
        ),

        "10. Apakah istilah yang digunakan untuk membahagikan Kala Kuaterner kepada tempoh tertentu?" to listOf(
            "Zon",
            "Era",
            "Benua",
            "Epok"
        )
    )

    val correctAnswers = listOf(
        0, 1, 2, 0, 1,
        3, 2, 0, 1, 3
    )


    var currentQuestion by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf(-1) }
    var score by remember { mutableStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }

    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextButton(
            onClick = {
                playSound(R.raw.click_sound)
                onBack()
            }
        ) {
            Text("← Kembali")
        }

        Text(
            text = "❄ MISSION 1 QUIZ ❄",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = darkBlue
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (!showResult) {

            Text(
                text = "Soalan ${currentQuestion + 1} daripada ${questions.size}",
                fontSize = 17.sp,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = (currentQuestion + 1) / questions.size.toFloat(),
                modifier = Modifier.fillMaxWidth(),
                color = buttonBlue
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    text = questions[currentQuestion].first,
                    modifier = Modifier.padding(20.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkBlue
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            questions[currentQuestion].second.forEachIndexed { index, answer ->

                Button(
                    onClick = {
                        if (!answered) {

                            selectedAnswer = index
                            answered = true

                            if (index == correctAnswers[currentQuestion]) {
                                score++
                                playSound(R.raw.correct_answer)
                            } else {
                                playSound(R.raw.wrong_answer)

                                scope.launch {
                                    shake.snapTo(0f)

                                    shake.animateTo(
                                        targetValue = 1f,
                                        animationSpec = keyframes {
                                            durationMillis = 400
                                            0.8f at 50
                                            -0.8f at 100
                                            0.6f at 150
                                            -0.6f at 200
                                            0f at 400
                                        }
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .graphicsLayer {
                            translationX = if (
                                answered &&
                                selectedAnswer != correctAnswers[currentQuestion] &&
                                index == selectedAnswer
                            ) {
                                shake.value * 12f
                            } else {
                                0f
                            }
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            !answered -> buttonBlue
                            index == correctAnswers[currentQuestion] ->
                                Color(0xFF2E9D50)
                            index == selectedAnswer ->
                                Color(0xFFD9534F)
                            else -> buttonBlue
                        }
                    )
                ) {
                    Text(answer)
                }
            }

            if (answered) {

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (
                        selectedAnswer == correctAnswers[currentQuestion]
                    ) {
                        "✅ CORRECT! WELL DONE!"
                    } else {
                        "❌ OOPS! CUBA LAGI!\nJawapan: ${
                            questions[currentQuestion].second[
                                correctAnswers[currentQuestion]
                            ]
                        }"
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (
                        selectedAnswer == correctAnswers[currentQuestion]
                    ) {
                        Color(0xFF2E9D50)
                    } else {
                        Color(0xFFD9534F)
                    },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {

                        playSound(R.raw.click_sound)

                        if (currentQuestion < questions.size - 1) {

                            currentQuestion++
                            selectedAnswer = -1
                            answered = false

                            scope.launch {
                                shake.snapTo(0f)
                            }

                        } else {

                            showResult = true

                            if (score >= 7) {
                                playSound(R.raw.victory_sound)
                            } else {
                                playSound(R.raw.loses_sound)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (currentQuestion == questions.size - 1)
                            "LIHAT KEPUTUSAN"
                        else
                            "SOALAN SETERUSNYA"
                    )
                }
            }

        } else {

            Text(
                text = "QUIZ COMPLETED!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (score >= 4) "🏆" else "😢",
                fontSize = 65.sp
            )

            Text(
                text = "$score / ${questions.size}",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = buttonBlue
            )

            Text(
                text = if (score >= 7)
                    "Tahniah! Anda berjaya!"
                else
                    "Jangan putus asa. Cuba ulang kaji nota!",
                fontSize = 17.sp,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    playSound(R.raw.click_sound)
                    onFinish(score)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SELESAI")
            }
        }
    }
}










@Composable
fun Lesson2Screen(
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    var currentSlide by remember { mutableIntStateOf(0) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var videoDuration by remember { mutableIntStateOf(1) }
    var volume by remember { mutableFloatStateOf(1f) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val context = LocalContext.current

    val videoView = remember {
        VideoView(context).apply {
            setVideoURI(
                Uri.parse(
                    "android.resource://${context.packageName}/${R.raw.vid_mission2}"
                )
            )

            setOnPreparedListener { player ->
                mediaPlayer = player
                player.isLooping = false
                player.setVolume(volume, volume)

                videoDuration = player.duration.coerceAtLeast(1)
                start()
                isPlaying = true
            }

            setOnCompletionListener {
                isPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoView.stopPlayback()
            mediaPlayer = null
        }
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    LaunchedEffect(videoView, isPlaying) {
        while (true) {
            if (videoView.isPlaying) {
                currentPosition = videoView.currentPosition
            }
            delay(500)
        }
    }

    val slideTitles = listOf(
        "Garis Masa Zaman Air Batu Akhir",
        "Kala Kuaterner",
        "Epok Pleistosen",
        "Epok Holosen"
    )

    val slideContents = listOf(
        """
Zaman Air Batu Akhir berlaku pada Kala Kuaterner.

Kala Kuaterner merupakan tempoh penting dalam sejarah bumi yang merangkumi dua epok, iaitu Epok Pleistosen dan Epok Holosen.
        """.trimIndent(),

        """
Kala Kuaterner bermula kira-kira 2.5 juta tahun dahulu.

Tempoh Zaman Air Batu Akhir yang dipelajari dalam topik ini berlangsung sehingga kira-kira 11 700 tahun dahulu.

Kala Kuaterner dibahagikan kepada dua epok, iaitu Pleistosen dan Holosen.
        """.trimIndent(),

        """
Epok Pleistosen berlaku kira-kira 2.5 juta hingga 11 700 tahun dahulu.

Pada epok ini, suhu bumi mengalami perubahan dan keadaan persekitaran turut berubah.

Antara haiwan yang wujud pada Epok Pleistosen ialah:

• Harimau bertaring lengkung
• Mamot
• Sloth
        """.trimIndent(),

        """
Epok Holosen bermula kira-kira 11 700 tahun dahulu hingga kini.

Epok ini bermula selepas berakhirnya Epok Pleistosen.

Perubahan suhu bumi menyebabkan keadaan persekitaran berubah dan mempengaruhi kehidupan manusia serta haiwan.
        """.trimIndent()
    )

    fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000).coerceAtLeast(0)
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
    ) {

        if (isFullscreen) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { videoView },
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xCC000000))
                        .padding(12.dp)
                ) {
                    Slider(
                        value = currentPosition.toFloat().coerceIn(
                            0f,
                            videoDuration.toFloat()
                        ),
                        onValueChange = {
                            currentPosition = it.toInt()
                            videoView.seekTo(it.toInt())
                        },
                        valueRange = 0f..videoDuration.toFloat()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                            color = Color.White,
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition - 10000)
                                            .coerceAtLeast(0)
                                    )
                                }
                            ) {
                                Text("↶ 10", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    if (videoView.isPlaying) {
                                        videoView.pause()
                                        isPlaying = false
                                    } else {
                                        videoView.start()
                                        isPlaying = true
                                    }
                                }
                            ) {
                                Text(
                                    if (isPlaying) "Ⅱ" else "▶",
                                    color = Color.White,
                                    fontSize = 22.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition + 10000)
                                            .coerceAtMost(videoDuration)
                                    )
                                }
                            ) {
                                Text("10 ↷", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    isFullscreen = false
                                }
                            ) {
                                Text("⊙", color = Color.White, fontSize = 22.sp)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔊", color = Color.White)

                        Slider(
                            value = volume,
                            onValueChange = {
                                volume = it
                                mediaPlayer?.setVolume(it, it)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "Minimize",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                TextButton(onClick = onBack) {
                    Text(
                        "← Kembali ke Mission Mode",
                        color = darkBlue
                    )
                }

                Text(
                    text = "❄ MISSION 2",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = buttonBlue
                )

                Text(
                    text = "Garis Masa Zaman Air Batu Akhir",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = darkBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.85f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF287B50))
                ) {
                    AndroidView(
                        factory = { videoView },
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xCC000000))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Slider(
                            value = currentPosition.toFloat().coerceIn(
                                0f,
                                videoDuration.toFloat()
                            ),
                            onValueChange = {
                                currentPosition = it.toInt()
                                videoView.seekTo(it.toInt())
                            },
                            valueRange = 0f..videoDuration.toFloat()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                                color = Color.White,
                                fontSize = 10.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition - 10000)
                                                .coerceAtLeast(0)
                                        )
                                    }
                                ) {
                                    Text("↶", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        if (videoView.isPlaying) {
                                            videoView.pause()
                                            isPlaying = false
                                        } else {
                                            videoView.start()
                                            isPlaying = true
                                        }
                                    }
                                ) {
                                    Text(
                                        if (isPlaying) "Ⅱ" else "▶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition + 10000)
                                                .coerceAtMost(videoDuration)
                                        )
                                    }
                                ) {
                                    Text("↷", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        isFullscreen = true
                                    }
                                ) {
                                    Text(
                                        "⛶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.15f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE9A9C5)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Slide ${currentSlide + 1} / ${slideTitles.size}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkBlue
                        )

                        LinearProgressIndicator(
                            progress = {
                                (currentSlide + 1).toFloat() / slideTitles.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            color = buttonBlue
                        )

                        Text(
                            text = slideTitles[currentSlide],
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = darkBlue
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slideContents[currentSlide],
                            fontSize = 15.sp,
                            color = darkBlue,
                            lineHeight = 23.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentSlide > 0) currentSlide--
                        },
                        enabled = currentSlide > 0
                    ) {
                        Text("← Previous")
                    }

                    Button(
                        onClick = {
                            if (currentSlide < slideTitles.size - 1) {
                                currentSlide++
                            } else {
                                onFinish()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBlue
                        )
                    ) {
                        Text(
                            if (currentSlide < slideTitles.size - 1)
                                "Next →"
                            else
                                "Finish ✓"
                        )
                    }
                }
            }
        }
    }
}






@Composable
fun Quiz2Screen(
    onBack: () -> Unit,
    onFinish: (Int) -> Unit
) {

    val questions = listOf(
        "1. Zaman Air Batu Akhir berlaku pada kala apa?" to listOf(
            "Kala Mesozoik",
            "Kala Kuaterner",
            "Kala Paleozoik",
            "Kala Jurassic"
        ),

        "2. Apakah dua epok dalam Kala Kuaterner?" to listOf(
            "Miosen dan Pliosen",
            "Holosen dan Miosen",
            "Pleistosen dan Holosen",
            "Pliosen dan Jurassic"
        ),

        "3. Bilakah tempoh Kala Kuaterner bermula?" to listOf(
            "2.5 juta tahun dahulu",
            "11,700 tahun dahulu",
            "1 juta tahun dahulu",
            "5 juta tahun dahulu"
        ),

        "4. Kala Kuaterner berlangsung sehingga bila berdasarkan garis masa petikan?" to listOf(
            "2.5 juta tahun dahulu",
            "Kini",
            "100 tahun dahulu",
            "11,700 tahun dahulu"
        ),

        "5. Epok manakah yang dikaitkan dengan haiwan mamot?" to listOf(
            "Epok Holosen",
            "Epok Pleistosen",
            "Epok Miosen",
            "Epok Pliosen"
        ),

        "6. Haiwan manakah yang wujud pada Epok Pleistosen?" to listOf(
            "Harimau bertaring lengkung",
            "Gajah moden",
            "Zirafah",
            "Kanggaru"
        ),

        "7. Antara berikut, yang manakah turut wujud pada Epok Pleistosen?" to listOf(
            "Panda",
            "Kuda belang",
            "Sloth",
            "Unta"
        ),

        "8. Haiwan manakah yang berikut merupakan haiwan Epok Pleistosen?" to listOf(
            "Mamot",
            "Kucing domestik",
            "Arnab",
            "Ayam"
        ),

        "9. Epok manakah yang bermula kira-kira 11,700 tahun dahulu hingga kini?" to listOf(
            "Epok Pleistosen",
            "Epok Miosen",
            "Epok Pliosen",
            "Epok Holosen"
        ),

        "10. Apakah hubungan antara Epok Pleistosen dengan Epok Holosen?" to listOf(
            "Holosen berlaku sebelum Pleistosen",
            "Pleistosen berlaku selepas Holosen",
            "Holosen berlaku selepas Pleistosen",
            "Kedua-duanya ialah nama haiwan"
        )
    )

    val correctAnswers = listOf(
        1, 2, 0, 3, 1,
        0, 2, 0, 3, 2
    )


    AnimatedQuizScreen(
        title = "...",
        questions = questions,
        correctAnswers = correctAnswers,
        onBack = onBack,
        onFinish = onFinish
    )
}



@Composable
fun Lesson3Screen(
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    var currentSlide by remember { mutableIntStateOf(0) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var videoDuration by remember { mutableIntStateOf(1) }
    var volume by remember { mutableFloatStateOf(1f) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val context = LocalContext.current

    val videoView = remember {
        VideoView(context).apply {
            setVideoURI(
                Uri.parse(
                    "android.resource://${context.packageName}/${R.raw.vid_mission3}"
                )
            )

            setOnPreparedListener { player ->
                mediaPlayer = player
                player.isLooping = false
                player.setVolume(volume, volume)

                videoDuration = player.duration.coerceAtLeast(1)
                start()
                isPlaying = true
            }

            setOnCompletionListener {
                isPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoView.stopPlayback()
            mediaPlayer = null
        }
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    LaunchedEffect(videoView, isPlaying) {
        while (true) {
            if (videoView.isPlaying) {
                currentPosition = videoView.currentPosition
            }
            delay(500)
        }
    }

    val slideTitles = listOf(
        "Perubahan Zaman Air Batu Akhir",
        "Perubahan Bentuk Muka Bumi",
        "Proses Perubahan Bentuk Muka Bumi",
        "Perubahan Iklim",
        "Perubahan Rupa Bentuk Fizikal Bumi",
        "Kesan Peningkatan Suhu",
        "Bentuk Fizikal Bumi yang Baharu",
        "Kepupusan Haiwan",
        "Petempatan Manusia"
    )

    val slideContents = listOf(

        """
Pada Zaman Air Batu Akhir berlaku perubahan suhu.

Suhu dunia meningkat dan menyebabkan berlakunya kecairan air batu.

Perubahan ini memberikan kesan yang besar terhadap bentuk fizikal dan hidupan bumi.
    """.trimIndent(),

        """
Peningkatan suhu telah membawa perubahan kepada bentuk muka bumi.

Perubahan ini berlaku apabila suhu bumi semakin meningkat dan lapisan ais mula mencair.
    """.trimIndent(),

        """
• Suhu bumi meningkat.

• Ais mula mencair.

• Air melimpah ke kawasan rendah sehingga membentuk tasik dan laut.
    """.trimIndent(),

        """
Iklim berubah daripada terlalu sejuk kepada sederhana sejuk.

Perubahan iklim ini disebabkan oleh sinaran matahari dan pemanasan bumi.
    """.trimIndent(),

        """
Peningkatan suhu menyebabkan perubahan kepada rupa bentuk fizikal bumi.

Paras air laut meningkat sehingga 100 meter.
    """.trimIndent(),

        """
Peningkatan suhu telah memberikan kesan kepada:

• Bentuk muka bumi.

• Kehidupan manusia.

• Kehidupan haiwan.
    """.trimIndent(),

        """
Perubahan suhu menyebabkan terbentuknya bentuk fizikal bumi yang baharu.

• Berlaku pembentukan tasik air tawar.

• Aliran air sungai juga berubah.
    """.trimIndent(),

        """
Perubahan suhu menyebabkan berlakunya kepupusan haiwan.

Antara haiwan yang telah pupus ialah:

• Harimau bertaring lengkung.

• Mamot.
    """.trimIndent(),

        """
Perubahan keadaan bumi menyebabkan manusia berpindah ke kawasan lain.

• Manusia bergerak keluar ke kawasan yang lebih panas.

• Manusia mencari tempat untuk membina petempatan baharu.
    """.trimIndent()

    )

    fun formatTime(milliseconds: Int): String {
        val seconds = (milliseconds / 1000).coerceAtLeast(0)
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
    ) {

        if (isFullscreen) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { videoView },
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xCC000000))
                        .padding(12.dp)
                ) {
                    Slider(
                        value = currentPosition.toFloat().coerceIn(
                            0f,
                            videoDuration.toFloat()
                        ),
                        onValueChange = {
                            currentPosition = it.toInt()
                            videoView.seekTo(it.toInt())
                        },
                        valueRange = 0f..videoDuration.toFloat()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                            color = Color.White,
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition - 10000)
                                            .coerceAtLeast(0)
                                    )
                                }
                            ) {
                                Text("↶ 10", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    if (videoView.isPlaying) {
                                        videoView.pause()
                                        isPlaying = false
                                    } else {
                                        videoView.start()
                                        isPlaying = true
                                    }
                                }
                            ) {
                                Text(
                                    if (isPlaying) "Ⅱ" else "▶",
                                    color = Color.White,
                                    fontSize = 22.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    videoView.seekTo(
                                        (videoView.currentPosition + 10000)
                                            .coerceAtMost(videoDuration)
                                    )
                                }
                            ) {
                                Text("10 ↷", color = Color.White)
                            }

                            TextButton(
                                onClick = {
                                    isFullscreen = false
                                }
                            ) {
                                Text("⊙", color = Color.White, fontSize = 22.sp)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔊", color = Color.White)

                        Slider(
                            value = volume,
                            onValueChange = {
                                volume = it
                                mediaPlayer?.setVolume(it, it)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "Minimize",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                TextButton(onClick = onBack) {
                    Text(
                        "← Kembali ke Mission Mode",
                        color = darkBlue
                    )
                }

                Text(
                    text = "❄ MISSION 3",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = buttonBlue
                )

                Text(
                    text = "Perubahan Zaman Air Batu Akhir",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = darkBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.85f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF287B50))
                ) {
                    AndroidView(
                        factory = { videoView },
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xCC000000))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Slider(
                            value = currentPosition.toFloat().coerceIn(
                                0f,
                                videoDuration.toFloat()
                            ),
                            onValueChange = {
                                currentPosition = it.toInt()
                                videoView.seekTo(it.toInt())
                            },
                            valueRange = 0f..videoDuration.toFloat()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${formatTime(currentPosition)} / ${formatTime(videoDuration)}",
                                color = Color.White,
                                fontSize = 10.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition - 10000)
                                                .coerceAtLeast(0)
                                        )
                                    }
                                ) {
                                    Text("↶", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        if (videoView.isPlaying) {
                                            videoView.pause()
                                            isPlaying = false
                                        } else {
                                            videoView.start()
                                            isPlaying = true
                                        }
                                    }
                                ) {
                                    Text(
                                        if (isPlaying) "Ⅱ" else "▶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        videoView.seekTo(
                                            (videoView.currentPosition + 10000)
                                                .coerceAtMost(videoDuration)
                                        )
                                    }
                                ) {
                                    Text("↷", color = Color.White)
                                }

                                TextButton(
                                    onClick = {
                                        isFullscreen = true
                                    }
                                ) {
                                    Text(
                                        "⛶",
                                        color = Color.White,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.15f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE9A9C5)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Slide ${currentSlide + 1} / ${slideTitles.size}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkBlue
                        )

                        LinearProgressIndicator(
                            progress = {
                                (currentSlide + 1).toFloat() / slideTitles.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            color = buttonBlue
                        )

                        Text(
                            text = slideTitles[currentSlide],
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = darkBlue
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slideContents[currentSlide],
                            fontSize = 15.sp,
                            color = darkBlue,
                            lineHeight = 23.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentSlide > 0) currentSlide--
                        },
                        enabled = currentSlide > 0
                    ) {
                        Text("← Previous")
                    }

                    Button(
                        onClick = {
                            if (currentSlide < slideTitles.size - 1) {
                                currentSlide++
                            } else {
                                onFinish()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBlue
                        )
                    ) {
                        Text(
                            if (currentSlide < slideTitles.size - 1)
                                "Next →"
                            else
                                "Finish ✓"
                        )
                    }
                }
            }
        }
    }
}














@Composable
fun Quiz3Screen(
    onBack: () -> Unit,
    onFinish: (Int) -> Unit
) {

    val questions = listOf(

        "Bagaimanakah keadaan iklim berubah selepas suhu bumi meningkat?" to
                listOf(
                    "Daripada terlalu sejuk kepada sederhana sejuk",
                    "Daripada panas kepada terlalu sejuk",
                    "Daripada sederhana sejuk kepada bersalji",
                    "Tiada sebarang perubahan"
                ),

        "Apakah dua faktor yang menyebabkan perubahan iklim?" to
                listOf(
                    "Angin dan hujan",
                    "Sinaran matahari dan pemanasan bumi",
                    "Gempa bumi dan letusan gunung berapi",
                    "Ombak dan tiupan angin"
                ),

        "Apakah yang berlaku kepada kawasan bumi apabila ais mula mencair?" to
                listOf(
                    "Air melimpah ke kawasan yang lebih rendah",
                    "Semua kawasan menjadi gurun",
                    "Kawasan tanah semakin tinggi",
                    "Sungai berhenti mengalir"
                ),

        "Apakah bentuk muka bumi baharu yang terbentuk daripada limpahan air?" to
                listOf(
                    "Gunung berapi",
                    "Gurun pasir",
                    "Tasik air tawar",
                    "Bukit batu kapur"
                ),

        "Apakah perubahan yang berlaku kepada aliran air sungai?" to
                listOf(
                    "Aliran air sungai berubah",
                    "Semua sungai menjadi kering",
                    "Sungai berhenti mengalir",
                    "Semua sungai membeku"
                ),

        "Apakah yang menjadi salah satu kesan peningkatan suhu terhadap bumi?" to
                listOf(
                    "Bentuk fizikal bumi mengalami perubahan",
                    "Bumi tidak lagi mempunyai air",
                    "Semua kawasan menjadi gunung",
                    "Bumi berhenti mengalami perubahan"
                ),

        "Mengapakah manusia bergerak keluar ke kawasan yang lebih panas?" to
                listOf(
                    "Untuk mencari kawasan yang sesuai didiami",
                    "Untuk mencari kawasan yang lebih sejuk",
                    "Untuk tinggal di dalam laut",
                    "Untuk menjauhi semua kawasan daratan"
                ),

        "Apakah yang dilakukan manusia selepas berpindah ke kawasan baharu?" to
                listOf(
                    "Membina petempatan baharu",
                    "Membina kawasan glasier",
                    "Menutup aliran sungai",
                    "Mencairkan semua ais"
                ),

        "Perubahan iklim berlaku apabila bumi mengalami perubahan daripada keadaan terlalu sejuk kepada keadaan apa?" to
                listOf(
                    "Terlalu panas",
                    "Sederhana sejuk",
                    "Sentiasa bersalji",
                    "Membeku sepenuhnya"
                ),

        "Antara berikut, yang manakah menunjukkan perubahan bentuk fizikal bumi pada Zaman Air Batu Akhir?" to
                listOf(
                    "Pembentukan tasik air tawar dan perubahan aliran sungai",
                    "Pembentukan bangunan dan jalan raya",
                    "Pembentukan kawasan perindustrian",
                    "Pembentukan lapangan terbang"
                )
    )

    val correctAnswers = listOf(
        0, 1, 0, 2, 0,
        0, 0, 0, 1, 0
    )

    AnimatedQuizScreen(
        title = "MISSION 3 QUIZ",
        questions = questions,
        correctAnswers = correctAnswers,
        onBack = onBack,
        onFinish = onFinish
    )
}











@Composable
fun Quiz4Screen(
    onBack: () -> Unit,
    onFinish: (Int) -> Unit
) {

    val questions = listOf(

        "Apakah nama kawasan tanah luas di Asia Tenggara yang menghubungkan daratan dengan kepulauan?" to
                listOf(
                    "Pentas Sunda",
                    "Gurun Sahara",
                    "Banjaran Himalaya",
                    "Kutub Utara"
                ),

        "Di rantau manakah terletaknya Pentas Sunda?" to
                listOf(
                    "Asia Tenggara",
                    "Asia Barat",
                    "Eropah Utara",
                    "Amerika Selatan"
                ),

        "Apakah kepentingan kedudukan Pentas Sunda kepada rantau Asia Tenggara?" to
                listOf(
                    "Mempengaruhi bentuk muka bumi",
                    "Menyebabkan semua kawasan menjadi gurun",
                    "Menghalang pergerakan manusia",
                    "Menjadikan seluruh rantau dilitupi ais"
                ),

        "Apakah yang berlaku kepada kawasan tanah rendah di sepanjang tepi pantai?" to
                listOf(
                    "Ditenggelami air",
                    "Berubah menjadi kawasan pergunungan",
                    "Menjadi kawasan bersalji",
                    "Bertukar menjadi hutan tebal"
                ),

        "Apakah bentuk muka bumi yang turut terbentuk di Asia Tenggara akibat perubahan pada Zaman Air Batu Akhir?" to
                listOf(
                    "Sungai dan tasik",
                    "Gunung berapi dan kawah",
                    "Gurun dan oasis",
                    "Banjaran dan dataran tinggi"
                ),

        "Ke manakah manusia bergerak untuk mencari kawasan petempatan baharu?" to
                listOf(
                    "Kawasan yang lebih tinggi",
                    "Kawasan dasar laut",
                    "Kawasan yang dilitupi ais",
                    "Kawasan tengah lautan"
                ),

        "Bagaimanakah cara hidup manusia sebelum akhirnya menetap?" to
                listOf(
                    "Hidup secara berpindah-randah",
                    "Tinggal di satu tempat sepanjang masa",
                    "Hidup di dalam gua bawah laut",
                    "Berpindah ke kawasan bersalji sahaja"
                ),

        "Apakah yang dilakukan oleh manusia selepas melalui kehidupan berpindah-randah?" to
                listOf(
                    "Akhirnya menetap",
                    "Kembali hidup di dalam air",
                    "Berhenti mencari tempat tinggal",
                    "Berpindah ke kawasan kutub"
                ),

        "Apakah peranan Asia Tenggara kepada haiwan pada ketika itu?" to
                listOf(
                    "Menjadi tempat tinggal haiwan",
                    "Menjadi kawasan tanpa hidupan",
                    "Menjadi kawasan yang sentiasa membeku",
                    "Menjadi tempat semua haiwan pupus"
                ),

        "Apakah pengajaran yang boleh diperoleh daripada perubahan Zaman Air Batu Akhir?" to
                listOf(
                    "Kepentingan memelihara bumi dan menyayangi alam sekitar",
                    "Kepentingan menebang semua pokok",
                    "Kepentingan mengabaikan perubahan alam",
                    "Kepentingan mencemarkan sungai dan tasik"
                )
    )

    val correctAnswers = listOf(
        0, 0, 0, 0, 0,
        0, 0, 0, 0, 0
    )

    AnimatedQuizScreen(
        title = "MISSION 4 QUIZ",
        questions = questions,
        correctAnswers = correctAnswers,
        onBack = onBack,
        onFinish = onFinish
    )
}







@Composable
fun StageResultScreen(
    score: Int,
    missionNumber: Int,
    onNext: () -> Unit,
    onRetry: () -> Unit
) {
    val isPassed = score >= 7

    val infiniteTransition = rememberInfiniteTransition()

    val bounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        )
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isPassed) "⭐ ❄️ ⭐" else "❄️ 🧊 ❄️",
            fontSize = 38.sp,
            modifier = Modifier.graphicsLayer {
                translationY = -bounce
                rotationZ = rotation
            }
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "STAGE $missionNumber",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = buttonBlue
        )

        Text(
            text = if (isPassed) "COMPLETED!" else "TRY AGAIN!",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isPassed) darkBlue else Color.Red
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isPassed) "🎉" else "😢",
            fontSize = 75.sp,
            modifier = Modifier.graphicsLayer {
                scaleX = 1f + bounce / 100f
                scaleY = 1f + bounce / 100f
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Markah anda: $score/10",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = darkBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isPassed) {
                "Tahniah! Anda berjaya menamatkan Misi $missionNumber."
            } else {
                "Belum Berjaya! Anda perlu mendapat sekurang-kurangnya 7/10 untuk membuka misi seterusnya. Cuba lagi!"
            },
            fontSize = 18.sp,
            color = darkBlue,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {
                if (isPassed) onNext() else onRetry()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isPassed) "NEXT STAGE →" else "🔄 CUBA LAGI",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}








@Composable
fun AnimatedQuizScreen(
    title: String,
    questions: List<Pair<String, List<String>>>,
    correctAnswers: List<Int>,
    onBack: () -> Unit,
    onFinish: (Int) -> Unit
) {

    val playSound = rememberSoundPlayer()

    var currentQuestion by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf(-1) }
    var score by remember { mutableStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }

    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextButton(
            onClick = {
                playSound(R.raw.click_sound)
                onBack()
            }
        ) {
            Text("← Kembali")
        }

        Text(
            text = "❄ $title ❄",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = darkBlue
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (!showResult) {

            Text(
                text = "Soalan ${currentQuestion + 1} daripada ${questions.size}",
                fontSize = 17.sp,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = (currentQuestion + 1) / questions.size.toFloat(),
                modifier = Modifier.fillMaxWidth(),
                color = buttonBlue
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    text = questions[currentQuestion].first,
                    modifier = Modifier.padding(20.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkBlue
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            questions[currentQuestion].second.forEachIndexed { index, answer ->

                Button(
                    onClick = {
                        if (!answered) {

                            selectedAnswer = index
                            answered = true

                            if (index == correctAnswers[currentQuestion]) {
                                score++
                                playSound(R.raw.correct_answer)
                            } else {
                                playSound(R.raw.wrong_answer)

                                scope.launch {
                                    shake.snapTo(0f)

                                    shake.animateTo(
                                        targetValue = 1f,
                                        animationSpec = keyframes {
                                            durationMillis = 400
                                            0.8f at 50
                                            -0.8f at 100
                                            0.6f at 150
                                            -0.6f at 200
                                            0f at 400
                                        }
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .graphicsLayer {
                            translationX = if (
                                answered &&
                                selectedAnswer != correctAnswers[currentQuestion] &&
                                index == selectedAnswer
                            ) {
                                shake.value * 12f
                            } else {
                                0f
                            }
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            !answered -> buttonBlue
                            index == correctAnswers[currentQuestion] ->
                                Color(0xFF2E9D50)
                            index == selectedAnswer ->
                                Color(0xFFD9534F)
                            else -> buttonBlue
                        }
                    )
                ) {
                    Text(answer)
                }
            }

            if (answered) {

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (
                        selectedAnswer == correctAnswers[currentQuestion]
                    ) {
                        "✅ CORRECT! WELL DONE!"
                    } else {
                        "❌ OOPS! CUBA LAGI!\nJawapan: ${
                            questions[currentQuestion].second[
                                correctAnswers[currentQuestion]
                            ]
                        }"
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (
                        selectedAnswer == correctAnswers[currentQuestion]
                    ) {
                        Color(0xFF2E9D50)
                    } else {
                        Color(0xFFD9534F)
                    },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        playSound(R.raw.click_sound)

                        if (currentQuestion < questions.size - 1) {

                            currentQuestion++
                            selectedAnswer = -1
                            answered = false

                            scope.launch {
                                shake.snapTo(0f)
                            }

                        } else {

                            if (score >= 4) {
                                playSound(R.raw.victory_sound)
                            } else {
                                playSound(R.raw.loses_sound)
                            }

                            showResult = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (currentQuestion == questions.size - 1)
                            "LIHAT KEPUTUSAN"
                        else
                            "SOALAN SETERUSNYA"
                    )
                }
            }

        } else {

            Text(
                text = "QUIZ COMPLETED!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (score >= 4) "🏆" else "😢",
                fontSize = 65.sp
            )

            Text(
                text = "$score / ${questions.size}",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = buttonBlue
            )

            Text(
                text = if (score >= 4)
                    "Hebat! Anda berjaya!"
                else
                    "Jangan putus asa. Cuba ulang kaji nota!",
                fontSize = 17.sp,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    playSound(R.raw.click_sound)
                    onFinish(score)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SELESAI")
            }
        }
    }
}








@Composable
fun FlashcardScreen(
    onBack: () -> Unit
) {

    val flashcards = listOf(

        "Apakah maksud Zaman Air Batu?" to
                "Zaman apabila suhu bumi sangat sejuk dan kawasan luas diliputi ais.",

        "Apakah yang berlaku kepada suhu bumi semasa Zaman Air Batu?" to
                "Suhu bumi menjadi sangat sejuk.",

        "Namakan haiwan yang hidup semasa Zaman Air Batu." to
                "Mamot, badak berbulu dan harimau bertaring panjang.",

        "Apakah yang meliputi kawasan daratan yang luas?" to
                "Lapisan ais yang tebal.",

        "Apakah kesan pencairan ais terhadap paras air laut?" to
                "Paras air laut meningkat.",

        "Apakah peringkat awal dalam garis masa yang dipelajari?" to
                "Miosen.",

        "Apakah peringkat selepas Miosen?" to
                "Pliosen.",

        "Apakah peringkat selepas Pliosen?" to
                "Pleistosen.",

        "Apakah peringkat terkini dalam garis masa tersebut?" to
                "Holosen.",

        "Apakah maksud zaman glasier?" to
                "Tempoh apabila suhu bumi sangat sejuk dan lapisan ais berkembang luas.",

        "Apakah yang berlaku apabila suhu bumi meningkat?" to
                "Sebahagian lapisan ais mula mencair.",

        "Ke manakah air daripada pencairan ais mengalir?" to
                "Ke sungai, tasik dan laut.",

        "Apakah kesan kenaikan paras air laut?" to
                "Kawasan daratan rendah boleh ditenggelami air.",

        "Bagaimanakah pencairan ais mengubah bentuk muka bumi?" to
                "Kawasan daratan boleh terpisah dan membentuk pulau.",

        "Apakah kesan perubahan habitat terhadap haiwan?" to
                "Haiwan perlu menyesuaikan diri dengan persekitaran baharu.",

        "Apakah nama kawasan daratan luas di Asia Tenggara ketika paras laut rendah?" to
                "Pentas Sunda.",

        "Apakah kawasan yang pernah dihubungkan oleh Pentas Sunda?" to
                "Semenanjung Tanah Melayu, Sumatera, Jawa dan Borneo.",

        "Apakah yang berlaku kepada Pentas Sunda apabila paras laut meningkat?" to
                "Sebahagian kawasan daratannya ditenggelami air.",

        "Bagaimanakah kenaikan paras laut mempengaruhi pergerakan manusia?" to
                "Laluan darat antara kawasan tertentu terputus.",

        "Apakah kesan perubahan Zaman Air Batu Akhir terhadap Asia Tenggara?" to
                "Bentuk muka bumi dan kedudukan kawasan daratan berubah."
    )

    val flashcardImages = listOf(
        R.drawable.fs_1,
        R.drawable.fs_2,
        R.drawable.fs_3,
        R.drawable.fs_4,
        R.drawable.fs_5,
        R.drawable.fs_6,
        R.drawable.fs_7,
        R.drawable.fs_8,
        R.drawable.fs_9,
        R.drawable.fs_10,
        R.drawable.fs_11,
        R.drawable.fs_12,
        R.drawable.fs_13,
        R.drawable.fs_14,
        R.drawable.fs_15,
        R.drawable.fs_16,
        R.drawable.fs_17,
        R.drawable.fs_18,
        R.drawable.fs_19,
        R.drawable.fs_20
    )

    var currentCard by remember {
        mutableStateOf(0)
    }

    var showAnswer by remember {
        mutableStateOf(false)
    }

    val rotation by animateFloatAsState(
        targetValue = if (showAnswer) 180f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "cardFlip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextButton(onClick = onBack) {
            Text("← Kembali")
        }

        Text(
            text = "❄ FLASHCARD MODE ❄",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = darkBlue
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Uji ingatan anda!",
            fontSize = 16.sp,
            color = darkBlue
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "KAD ${currentCard + 1} / ${flashcards.size}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = buttonBlue
        )

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = (currentCard + 1) / flashcards.size.toFloat(),
            modifier = Modifier.fillMaxWidth(),
            color = buttonBlue
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (showAnswer) 440.dp else 270.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12 * density
                }
                .clickable {
                    showAnswer = !showAnswer
                },
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (showAnswer)
                    Color(0xFF164B75)
                else
                    Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = if (rotation > 90f) 180f else 0f
                    }
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = if (showAnswer)
                        "❄ JAWAPAN ❄"
                    else
                        "❄ SOALAN ❄",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (showAnswer)
                        Color.White
                    else
                        buttonBlue
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (showAnswer) {

                    Image(
                        painter = painterResource(
                            id = flashcardImages[currentCard]
                        ),
                        contentDescription = "Gambar Flashcard ${currentCard + 1}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(205.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                Text(
                    text = if (showAnswer)
                        flashcards[currentCard].second
                    else
                        flashcards[currentCard].first,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (showAnswer)
                        Color.White
                    else
                        darkBlue,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = if (showAnswer)
                        "Tekan untuk kembali"
                    else
                        "Tekan kad untuk lihat jawapan",
                    fontSize = 13.sp,
                    color = if (showAnswer)
                        Color.White
                    else
                        Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Button(
                onClick = {
                    if (currentCard > 0) {
                        currentCard--
                        showAnswer = false
                    }
                },
                enabled = currentCard > 0
            ) {
                Text("← Previous")
            }

            Button(
                onClick = {
                    if (currentCard < flashcards.size - 1) {
                        currentCard++
                        showAnswer = false
                    } else {
                        currentCard = 0
                        showAnswer = false
                    }
                }
            ) {
                Text(
                    if (currentCard == flashcards.size - 1)
                        "Mula Semula ↻"
                    else
                        "Next →"
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "20 kad pembelajaran Zaman Air Batu",
            fontSize = 14.sp,
            color = darkBlue
        )
    }
}




@Composable
fun SnowfallEffect(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(
        label = "snow_animation"
    )

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 9000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_progress"
    )

    val snowflakes = remember {
        List(55) { index ->
            floatArrayOf(
                (index * 37 % 100) / 100f,
                (index * 61 % 100) / 100f,
                1.5f + (index % 4) * 0.7f,
                0.5f + (index % 5) * 0.15f,
                8f + (index % 4) * 4f,
                index.toFloat()
            )
        }
    }

    androidx.compose.foundation.Canvas(
        modifier = modifier
    ) {
        snowflakes.forEach { flake ->

            val x = flake[0] * size.width +
                    kotlin.math.sin(
                        progress * 2f * Math.PI + flake[5]
                    ).toFloat() * flake[4]

            val y = (
                    (flake[1] + progress * flake[3]) % 1f
                    ) * size.height

            drawCircle(
                color = Color.White.copy(alpha = 0.75f),
                radius = flake[2],
                center = androidx.compose.ui.geometry.Offset(
                    x = x,
                    y = y
                )
            )
        }
    }
}

@Composable
fun rememberSoundPlayer(): (Int) -> Unit {
    val context = LocalContext.current

    return remember {
        { soundId ->
            val player = MediaPlayer.create(context, soundId)
            player?.setOnCompletionListener {
                it.release()
            }
            player?.start()
        }
    }
}



@Composable
fun IceChallengeScreen(onBack: () -> Unit) {

    val playSound = rememberSoundPlayer()

    val questions = listOf<Triple<Int, String, List<String>>>(
        Triple(
            R.drawable.mammoth_jpg,
            "Apakah nama haiwan dalam gambar?",
            listOf("Dinosaur", "Mamot", "Rusa", "Gajah Afrika")
        ),
        Triple(
            R.drawable.saber_jpg,
            "Apakah ciri utama haiwan ini?",
            listOf(
                "Tanduk panjang",
                "Sayap besar",
                "Gigi taring panjang",
                "Leher panjang"
            )
        ),
        Triple(
            R.drawable.ice_jpg,
            "Apakah keadaan bumi ketika Zaman Air Batu?",
            listOf(
                "Sebahagian besar bumi diliputi ais",
                "Semua kawasan menjadi gurun",
                "Bumi dipenuhi gunung berapi",
                "Suhu bumi sangat panas"
            )
        ),
        Triple(
            R.drawable.glacier_jpg,
            "Apakah maksud glasier?",
            listOf(
                "Timbunan ais yang bergerak perlahan",
                "Air laut yang panas",
                "Awan tebal",
                "Tanah kering"
            )
        ),
        Triple(
            R.drawable.sunda_land_jpg,
            "Apakah yang berlaku kepada Pentas Sunda apabila aras laut menurun?",
            listOf(
                "Kawasan daratan menjadi lebih luas",
                "Semua daratan tenggelam",
                "Gunung-ganang hilang",
                "Laut menjadi semakin dalam"
            )
        )
    )

    val correctAnswers = listOf(1, 2, 0, 0, 0)

    var currentQuestion by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }

    val darkBlue = Color(0xFF164B75)
    val buttonBlue = Color(0xFF398BCB)
    val iceBackground = Color(0xFFEAF6FF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (!showResult) {

            Text(
                text = "❄ ICE CHALLENGE ❄",
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkBlue
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Test Your Knowledge About The Ice Age!",
                fontSize = 13.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "QUESTION ${currentQuestion + 1}/5",
                    fontWeight = FontWeight.Bold,
                    color = darkBlue
                )

                Text(
                    text = "SCORE: $score",
                    fontWeight = FontWeight.Bold,
                    color = darkBlue
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = (currentQuestion + 1) / 5f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = buttonBlue,
                trackColor = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(
                            id = questions[currentQuestion].first
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(15.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = questions[currentQuestion].second,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkBlue,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            questions[currentQuestion].third.forEachIndexed { index, answer ->

                val answerColor = when {
                    answered && index == correctAnswers[currentQuestion] ->
                        Color(0xFF4CAF50)

                    answered && index == selectedAnswer ->
                        Color(0xFFE53935)

                    else -> Color.White
                }

                Button(
                    onClick = {
                        if (!answered) {
                            selectedAnswer = index
                            answered = true

                            if (index == correctAnswers[currentQuestion]) {
                                score++
                                playSound(R.raw.correct_answer)
                            } else {
                                playSound(R.raw.wrong_answer)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = answerColor,
                        contentColor = if (
                            answered &&
                            (index == correctAnswers[currentQuestion] ||
                                    index == selectedAnswer)
                        ) Color.White else darkBlue
                    )
                ) {
                    Text(
                        text = "${'A' + index}. $answer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (answered) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (
                        selectedAnswer == correctAnswers[currentQuestion]
                    ) "✓ CORRECT ANSWER!" else "✗ WRONG ANSWER!",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (
                        selectedAnswer == correctAnswers[currentQuestion]
                    ) Color(0xFF2E7D32) else Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {

                        playSound(R.raw.click_sound)

                        if (currentQuestion < 4) {
                            currentQuestion++
                            selectedAnswer = -1
                            answered = false
                        } else {
                            showResult = true

                            if (score >= 4) {
                                playSound(R.raw.victory_sound)
                            } else {
                                playSound(R.raw.loses_sound)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBlue
                    )
                ) {
                    Text(
                        text = if (currentQuestion == 4)
                            "SEE RESULTS"
                        else
                            "NEXT QUESTION",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    playSound(R.raw.click_sound)
                    onBack()
                }
            ) {
                Text(
                    text = "← BACK TO HOME",
                    color = darkBlue,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            Spacer(modifier = Modifier.height(45.dp))

            Text(
                text = if (score >= 4) "🏆" else "🧊",
                fontSize = 75.sp
            )

            Text(
                text = if (score >= 4)
                    "CHALLENGE COMPLETED!"
                else
                    "CHALLENGE FINISHED!",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "YOUR SCORE",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$score / 5",
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = buttonBlue
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = when {
                    score == 5 -> "Excellent! You are an Ice Age expert!"
                    score >= 4 -> "Great job! You passed the challenge!"
                    score >= 2 -> "Good effort! Keep learning!"
                    else -> "Keep practising and try again!"
                },
                color = darkBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    playSound(R.raw.click_sound)
                    currentQuestion = 0
                    score = 0
                    selectedAnswer = -1
                    answered = false
                    showResult = false
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonBlue
                )
            ) {
                Text("TRY AGAIN")
            }

            OutlinedButton(
                onClick = {
                    playSound(R.raw.click_sound)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "BACK TO HOME",
                    color = darkBlue
                )
            }
        }
    }
}



