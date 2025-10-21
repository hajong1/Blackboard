package com.hajong.blackboard.doodle.particle.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import com.hajong.blackboard.doodle.particle.model.Particle
import kotlin.math.atan2

/**
 * 파티클 시스템 Composable
 * 터치/드래그에 반응하여 파티클을 생성하고 물리 시뮬레이션 실행
 *
 * @param modifier Modifier
 * @param maxParticles 최대 파티클 개수
 * @param gravity 중력값
 * @param friction 마찰력
 * @param colorPalette 파티클 색상 팔레트
 * @param particleMode 파티클 생성 모드 (BURST, CONTINUOUS)
 */
@Composable
fun ParticleSystem(
    modifier: Modifier = Modifier,
    maxParticles: Int = 300,
    gravity: Float = 0.3f,
    friction: Float = 0.98f,
    colorPalette: List<Color> = listOf(
        Color(0xFFFF6B6B),
        Color(0xFF4ECDC4),
        Color(0xFFFFE66D),
        Color(0xFF95E1D3),
        Color(0xFFF38181),
        Color(0xFFAA96DA),
    ),
    particleMode: ParticleMode = ParticleMode.BURST
) {
    val particles = remember { mutableStateListOf<Particle>() }
    var lastTouchPosition by remember { mutableStateOf<Offset?>(null) }
    var previousTouchPosition by remember { mutableStateOf<Offset?>(null) }

    // 애니메이션 루프
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                // 모든 파티클 업데이트
                particles.forEach { particle ->
                    particle.update(gravity, friction)
                }

                // 죽은 파티클 제거
                particles.removeAll { !it.isAlive() }

                // 최대 개수 제한
                if (particles.size > maxParticles) {
                    particles.removeRange(0, particles.size - maxParticles)
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                // 탭 제스처 - 버스트 모드
                detectTapGestures(
                    onTap = { offset ->
                        when (particleMode) {
                            ParticleMode.BURST -> {
                                // 한번에 여러 파티클 생성
                                repeat(30) {
                                    particles.add(
                                        Particle.createRandom(offset, colorPalette)
                                    )
                                }
                            }
                            ParticleMode.CONTINUOUS -> {
                                // 연속 모드에서는 적은 양 생성
                                repeat(10) {
                                    particles.add(
                                        Particle.createRandom(offset, colorPalette)
                                    )
                                }
                            }
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                // 드래그 제스처 - 연속 생성
                detectDragGestures(
                    onDragStart = { offset ->
                        lastTouchPosition = offset
                        previousTouchPosition = offset
                    },
                    onDrag = { change, _ ->
                        val currentPosition = change.position
                        lastTouchPosition = currentPosition

                        when (particleMode) {
                            ParticleMode.BURST -> {
                                // 드래그 방향으로 분출
                                previousTouchPosition?.let { prev ->
                                    val direction = atan2(
                                        (currentPosition.y - prev.y).toDouble(),
                                        (currentPosition.x - prev.x).toDouble()
                                    ).toFloat()

                                    repeat(5) {
                                        particles.add(
                                            Particle.createDirectional(
                                                origin = currentPosition,
                                                direction = direction + Math.PI.toFloat(), // 반대 방향
                                                spread = 1.0f,
                                                colorPalette = colorPalette
                                            )
                                        )
                                    }
                                }
                            }
                            ParticleMode.CONTINUOUS -> {
                                // 연속적으로 생성
                                repeat(3) {
                                    particles.add(
                                        Particle.createRandom(currentPosition, colorPalette)
                                    )
                                }
                            }
                        }

                        previousTouchPosition = currentPosition
                    },
                    onDragEnd = {
                        lastTouchPosition = null
                        previousTouchPosition = null
                    }
                )
            }
    ) {
        // 파티클 렌더링
        particles.forEach { particle ->
            drawParticle(particle)
        }
    }
}

/**
 * 파티클 그리기
 */
private fun DrawScope.drawParticle(particle: Particle) {
    drawCircle(
        color = particle.color.copy(alpha = particle.alpha),
        radius = particle.size,
        center = particle.position
    )
}

/**
 * 파티클 생성 모드
 */
enum class ParticleMode {
    BURST,      // 버스트 모드 - 탭 시 폭발적으로 생성
    CONTINUOUS  // 연속 모드 - 드래그 시 연속적으로 생성
}
