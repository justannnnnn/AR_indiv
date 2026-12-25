package com.example.ar_indiv.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import com.example.ar_indiv.data.QuizQuestion

@Composable
fun ResultScreen(
    score: Int,
    total: Int,
    questions: List<QuizQuestion>,
    userAnswers: List<Boolean>,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    val percentage = if (total > 0) score * 100 / total else 0

    val message = when {
        percentage == 100 -> "НЕВЕРОЯТНО! ТЫ ЧЕМПИОН!"
        percentage >= 80 -> "ПОТРЯСАЮЩИЙ РЕЗУЛЬТАТ!"
        percentage >= 60 -> "ОТЛИЧНАЯ РАБОТА!"
        percentage >= 40 -> "НЕПЛОХАЯ ПОПЫТКА!"
        else -> "ЕСТЬ КУДА РАСТИ!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090D20),
                        Color(0xFF1B1941),
                        Color(0xFF302052)
                    )
                )
            )
    ) {
        FireworksEffect(
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "✦  ✧  ✦",
                color = Color(0xFFFFD66B),
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "ИГРА ЗАВЕРШЕНА!",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = Color(0xFFBCA8FF),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Карточка результата
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xAA29264F),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ТВОЙ РЕЗУЛЬТАТ",
                    color = Color(0xFFB9B5D9),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "$score / $total",
                    color = Color(0xFFFFD66B),
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "правильных ответов",
                    color = Color.White,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "$percentage%",
                    color = Color(0xFF67DCEB),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Викторина пройдена!",
                    color = Color(0xFFB9B5D9),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Заголовок истории ответов
            Text(
                text = "ТВОИ ОТВЕТЫ",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Список вопросов и ответов
            questions.forEachIndexed { index, question ->

                val userAnswer = userAnswers.getOrNull(index)

                if (userAnswer != null) {
                    AnswerReviewCard(
                        number = index + 1,
                        question = question,
                        userAnswer = userAnswer
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Играть ещё раз
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8870F5)
                )
            ) {
                Text(
                    text = "ИГРАТЬ ЕЩЁ РАЗ  ↻",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Главное меню
            Button(
                onClick = onMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF343354)
                )
            ) {
                Text(
                    text = "В ГЛАВНОЕ МЕНЮ",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AnswerReviewCard(
    number: Int,
    question: QuizQuestion,
    userAnswer: Boolean
) {
    val isCorrect = userAnswer == question.correctAnswer

    val statusColor = if (isCorrect) {
        Color(0xFF55D6A0)
    } else {
        Color(0xFFFF718D)
    }

    val userAnswerText = if (userAnswer) "True" else "False"
    val correctAnswerText = if (question.correctAnswer) "True" else "False"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xE629264F)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUESTION $number",
                    color = Color(0xFFB9B5D9),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = if (isCorrect) "✓ CORRECT" else "✕ WRONG",
                    color = statusColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = question.text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Ответ пользователя
            Text(
                text = "YOUR ANSWER",
                color = Color(0xFFB9B5D9),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = userAnswerText,
                color = statusColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Правильный ответ
            Text(
                text = "CORRECT ANSWER",
                color = Color(0xFFB9B5D9),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = correctAnswerText,
                color = Color(0xFF55D6A0),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FireworksEffect(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "fireworks")

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "fireworks_progress"
    )

    val colors = listOf(
        Color(0xFFFFD166),
        Color(0xFFFF6B9D),
        Color(0xFF68E0E8),
        Color(0xFFB69CFF),
        Color(0xFFFF914D),
        Color.White
    )

    Canvas(modifier = modifier) {
        val bursts = listOf(
            Offset(size.width * 0.18f, size.height * 0.20f),
            Offset(size.width * 0.82f, size.height * 0.25f),
            Offset(size.width * 0.50f, size.height * 0.12f),
            Offset(size.width * 0.25f, size.height * 0.68f),
            Offset(size.width * 0.78f, size.height * 0.72f)
        )

        bursts.forEachIndexed { burstIndex, center ->
            val phase = (progress + burstIndex * 0.21f) % 1f
            val radius = phase * size.minDimension * 0.19f
            val alpha = 1f - phase

            for (particle in 0 until 24) {
                val angle = (2.0 * Math.PI * particle / 24.0)
                val distance = radius * (0.65f + (particle % 4) * 0.12f)

                val x = center.x + cos(angle).toFloat() * distance
                val y = center.y + sin(angle).toFloat() * distance

                val color = colors[(particle + burstIndex) % colors.size]

                drawLine(
                    color = color.copy(alpha = alpha * 0.8f),
                    start = center,
                    end = Offset(x, y),
                    strokeWidth = 2.5f
                )

                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = 3.5f * (1f - phase) + 1f,
                    center = Offset(x, y)
                )
            }

            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.5f),
                radius = 5f * (1f - phase),
                center = center
            )
        }
    }
}