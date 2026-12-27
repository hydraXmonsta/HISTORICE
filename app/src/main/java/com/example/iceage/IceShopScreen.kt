
package com.example.iceage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class RestorationArea(
    val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val cost: Int
)

@Composable
fun IceShopScreen(
    playerProgress: PlayerProgress,
    onBack: () -> Unit,
    onRestore: (String, Int) -> Unit
) {
    val areas = listOf(
        RestorationArea("forest", "Hutan Prasejarah", "Pulihkan tumbuh-tumbuhan dan kawasan hutan.", "🌲", 50),
        RestorationArea("lake", "Tasik Purba", "Pulihkan kawasan tasik dan sumber air.", "🏞️", 100),
        RestorationArea("mammoth", "Kawasan Mamot", "Bina semula habitat haiwan Zaman Air Batu.", "🦣", 150),
        RestorationArea("settlement", "Petempatan Manusia", "Wujudkan semula kawasan petempatan manusia.", "🏕️", 200)
    )

    val restoredCount = areas.count {
        it.id in playerProgress.restoredAreas
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF9EDBFA),
                        Color(0xFFDDF3FF),
                        Color(0xFFEAF7FF)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← BACK", color = Color(0xFF123B5D), fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "🪙 ${playerProgress.coins} COINS",
                    color = Color(0xFF123B5D),
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "❄ ICE AGE RESTORATION ❄",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF123B5D),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Pulihkan dunia Zaman Air Batu dengan menggunakan Coins yang dikumpulkan!",
                fontSize = 13.sp,
                color = Color(0xFF315B78),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF164B75)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🌍", fontSize = 55.sp)

                    Text(
                        "WORLD RESTORATION",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { restoredCount / 4f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = Color(0xFF7DE3B0),
                        trackColor = Color(0xFF557B98)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "$restoredCount / 4 AREAS RESTORED",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                "RESTORE THE WORLD",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF123B5D)
            )

            Spacer(modifier = Modifier.height(12.dp))

            areas.forEach { area ->
                val isRestored = area.id in playerProgress.restoredAreas

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.96f)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(area.emoji, fontSize = 42.sp)

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    area.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF123B5D)
                                )

                                Text(
                                    area.description,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isRestored) {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = Color(0xFFB8E8CE),
                                    disabledContentColor = Color(0xFF145C36)
                                )
                            ) {
                                Text("✓ RESTORED", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    onRestore(area.id, area.cost)
                                },
                                enabled = playerProgress.coins >= area.cost,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF287CB5),
                                    disabledContainerColor = Color(0xFFB7C8D2)
                                )
                            ) {
                                Text(
                                    "RESTORE - ${area.cost} COINS",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (playerProgress.coins < area.cost) {
                                Text(
                                    "Coins tidak mencukupi.",
                                    color = Color(0xFFB54747),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (restoredCount == 4) {
                Text(
                    "🎉 CONGRATULATIONS! WORLD RESTORED!",
                    color = Color(0xFF145C36),
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
