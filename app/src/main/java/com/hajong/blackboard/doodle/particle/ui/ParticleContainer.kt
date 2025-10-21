package com.hajong.blackboard.doodle.particle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Particle System Container
 * 파티클 시스템과 컨트롤 UI를 포함하는 컨테이너
 */
@Composable
fun ParticleContainer(
    modifier: Modifier = Modifier
) {
    var particleMode by remember { mutableStateOf(ParticleMode.BURST) }
    var gravity by remember { mutableFloatStateOf(0.3f) }
    var friction by remember { mutableFloatStateOf(0.98f) }
    var maxParticles by remember { mutableIntStateOf(300) }
    var selectedTheme by remember { mutableIntStateOf(0) }

    // 색상 테마들
    val colorThemes = remember {
        listOf(
            // 기본 테마
            listOf(
                Color(0xFFFF6B6B),
                Color(0xFF4ECDC4),
                Color(0xFFFFE66D),
                Color(0xFF95E1D3),
                Color(0xFFF38181),
                Color(0xFFAA96DA),
            ),
            // 파스텔 테마
            listOf(
                Color(0xFFFFB3BA),
                Color(0xFFFFDFBA),
                Color(0xFFFFFFBA),
                Color(0xFFBAFFC9),
                Color(0xFFBAE1FF),
                Color(0xFFE0BBE4),
            ),
            // 네온 테마
            listOf(
                Color(0xFFFF006E),
                Color(0xFF8338EC),
                Color(0xFF3A86FF),
                Color(0xFFFB5607),
                Color(0xFFFFBE0B),
                Color(0xFF06FFA5),
            ),
            // 칠판 분필 테마
            listOf(
                Color(0xFFFFFFFF),
                Color(0xFFFFE66D),
                Color(0xFF95E1D3),
                Color(0xFFFF9999),
                Color(0xFFB4A7D6),
                Color(0xFF87CEEB),
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 배경
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1A2E))
        )

        // 파티클 시스템
        ParticleSystem(
            modifier = Modifier.fillMaxSize(),
            maxParticles = maxParticles,
            gravity = gravity,
            friction = friction,
            colorPalette = colorThemes[selectedTheme],
            particleMode = particleMode
        )

        // 컨트롤 패널
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xCC000000)
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 안내 텍스트
                Text(
                    text = "✨ 화면을 터치하거나 드래그해보세요!",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 모드 선택
                Text(
                    text = "파티클 모드",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { particleMode = ParticleMode.BURST },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (particleMode == ParticleMode.BURST)
                                Color(0xFF4ECDC4) else Color(0xFF3A3A5A)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("💥 버스트")
                    }
                    Button(
                        onClick = { particleMode = ParticleMode.CONTINUOUS },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (particleMode == ParticleMode.CONTINUOUS)
                                Color(0xFF4ECDC4) else Color(0xFF3A3A5A)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("✨ 연속")
                    }
                }

                // 색상 테마 선택
                Text(
                    text = "색상 테마",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("기본", "파스텔", "네온", "분필").forEachIndexed { index, name ->
                        Button(
                            onClick = { selectedTheme = index },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedTheme == index)
                                    Color(0xFFFF6B6B) else Color(0xFF3A3A5A)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = name,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // 중력 조절
                Text(
                    text = "중력: ${String.format("%.2f", gravity)}",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Slider(
                    value = gravity,
                    onValueChange = { gravity = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFFE66D),
                        activeTrackColor = Color(0xFFFFE66D)
                    )
                )

                // 마찰력 조절
                Text(
                    text = "마찰력: ${String.format("%.3f", friction)}",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Slider(
                    value = friction,
                    onValueChange = { friction = it },
                    valueRange = 0.9f..0.99f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF95E1D3),
                        activeTrackColor = Color(0xFF95E1D3)
                    )
                )
            }
        }
    }
}
