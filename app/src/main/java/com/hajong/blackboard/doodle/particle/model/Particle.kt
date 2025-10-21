package com.hajong.blackboard.doodle.particle.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

/**
 * 파티클 데이터 클래스
 * 각 파티클의 위치, 속도, 색상, 크기, 수명 등을 관리
 */
data class Particle(
    var position: Offset,
    var velocity: Offset,
    val color: Color,
    val size: Float,
    var alpha: Float = 1f,
    var life: Float = 1f, // 0.0 ~ 1.0 (0이 되면 소멸)
    val lifeDecay: Float = 0.01f, // 프레임당 수명 감소량
) {
    companion object {
        /**
         * 랜덤한 파티클 생성
         * @param origin 파티클이 생성될 위치
         * @param colorPalette 사용할 색상 팔레트
         */
        fun createRandom(
            origin: Offset,
            colorPalette: List<Color> = listOf(
                Color(0xFFFF6B6B),
                Color(0xFF4ECDC4),
                Color(0xFFFFE66D),
                Color(0xFF95E1D3),
                Color(0xFFF38181),
                Color(0xFFAA96DA),
            )
        ): Particle {
            val angle = Random.nextFloat() * 2 * Math.PI
            val speed = Random.nextFloat() * 5f + 2f

            return Particle(
                position = origin,
                velocity = Offset(
                    x = (Math.cos(angle) * speed).toFloat(),
                    y = (Math.sin(angle) * speed).toFloat()
                ),
                color = colorPalette.random(),
                size = Random.nextFloat() * 8f + 4f,
                lifeDecay = Random.nextFloat() * 0.015f + 0.005f
            )
        }

        /**
         * 특정 방향으로 분출되는 파티클 생성
         * @param origin 파티클이 생성될 위치
         * @param direction 분출 방향 (라디안)
         * @param spread 퍼짐 정도
         */
        fun createDirectional(
            origin: Offset,
            direction: Float,
            spread: Float = 0.5f,
            colorPalette: List<Color> = listOf(
                Color(0xFFFF6B6B),
                Color(0xFF4ECDC4),
                Color(0xFFFFE66D),
            )
        ): Particle {
            val angle = direction + (Random.nextFloat() - 0.5f) * spread
            val speed = Random.nextFloat() * 6f + 3f

            return Particle(
                position = origin,
                velocity = Offset(
                    x = (Math.cos(angle.toDouble()) * speed).toFloat(),
                    y = (Math.sin(angle.toDouble()) * speed).toFloat()
                ),
                color = colorPalette.random(),
                size = Random.nextFloat() * 10f + 5f,
                lifeDecay = Random.nextFloat() * 0.02f + 0.01f
            )
        }
    }

    /**
     * 파티클 업데이트 (물리 엔진)
     * @param gravity 중력값
     * @param friction 마찰력 (속도 감소)
     */
    fun update(gravity: Float = 0.2f, friction: Float = 0.98f) {
        // 중력 적용
        velocity = velocity.copy(y = velocity.y + gravity)

        // 마찰력 적용
        velocity = Offset(
            x = velocity.x * friction,
            y = velocity.y * friction
        )

        // 위치 업데이트
        position = Offset(
            x = position.x + velocity.x,
            y = position.y + velocity.y
        )

        // 수명 감소
        life -= lifeDecay
        alpha = life.coerceIn(0f, 1f)
    }

    /**
     * 파티클이 살아있는지 확인
     */
    fun isAlive(): Boolean = life > 0f
}
