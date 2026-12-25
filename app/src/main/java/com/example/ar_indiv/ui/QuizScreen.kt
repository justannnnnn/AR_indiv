package com.example.ar_indiv.ui

import android.os.SystemClock
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ar_indiv.viewmodel.QuizViewModel
import com.google.ar.core.AugmentedFace
import com.google.ar.core.Config
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.frontCameraConfig
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import kotlin.math.atan2

private const val TURN_THRESHOLD = 18f
private const val NEUTRAL_THRESHOLD = 7f
private const val ANSWER_COOLDOWN = 900L

@Composable
fun QuizScreen(
    viewModel: QuizViewModel
) {
    val engine = rememberEngine()
    val materialLoader = rememberMaterialLoader(engine)

    var tracking by remember { mutableStateOf(false) }
    var baselineYaw by remember { mutableStateOf<Float?>(null) }
    var canAnswer by remember { mutableStateOf(true) }
    var lastAnswerTime by remember { mutableLongStateOf(0L) }
    var feedback by remember { mutableStateOf("Расположите лицо перед камерой") }

    var currentYaw by remember { mutableFloatStateOf(0f) }
    var yawDifference by remember { mutableFloatStateOf(0f) }
    var baselineYawDisplay by remember { mutableFloatStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {

        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            materialLoader = materialLoader,
            planeRenderer = false,
            sessionFeatures = setOf(Session.Feature.FRONT_CAMERA),
            sessionCameraConfig = ::frontCameraConfig,
            augmentedFaceMode = Config.AugmentedFaceMode.MESH3D,
            planeFindingMode = Config.PlaneFindingMode.DISABLED,
            onSessionUpdated = { session, _ ->

                val face = session
                    .getAllTrackables(AugmentedFace::class.java)
                    .firstOrNull {
                        it.trackingState == TrackingState.TRACKING
                    }

                if (face == null) {
                    tracking = false
                    baselineYaw = null
                    feedback = "Ищем лицо..."
                } else {
                    tracking = true

                    val yaw = getFaceYaw(face)

                    currentYaw = yaw

                    if (baselineYaw == null) {
                        baselineYaw = yaw
                        baselineYawDisplay = yaw
                    } else {
                        val difference = normalizeAngle(yaw - baselineYaw!!)
                        yawDifference = difference
                    }

                    if (baselineYaw == null) {
                        baselineYaw = yaw
                        feedback = "Смотрите прямо на экран"
                    } else {
                        feedback = "Можно отвечать"
                        val difference = normalizeAngle(
                            yaw - baselineYaw!!
                        )

                        val now = SystemClock.elapsedRealtime()

                        if (!canAnswer) {
                            if (kotlin.math.abs(difference) < NEUTRAL_THRESHOLD &&
                                now - lastAnswerTime > ANSWER_COOLDOWN
                            ) {
                                canAnswer = true
                                feedback = "Можно отвечать"
                            }
                        } else if (difference > TURN_THRESHOLD) {
                            canAnswer = false
                            lastAnswerTime = now
                            feedback = "Ответ: НЕТ"

                            viewModel.answer(false)

                        } else if (difference < -TURN_THRESHOLD) {
                            canAnswer = false
                            lastAnswerTime = now
                            feedback = "Ответ: ДА"

                            viewModel.answer(true)
                        }
                    }
                }
            }
        ) {
            // Отслеживание лица выполняется ARCore.
            // Отдельные 3D-объекты на лице здесь не используются.
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xE610142B)
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "QUESTION ${viewModel.currentQuestionIndex + 1} / ${viewModel.questions.size}",
                        color = Color(0xFF9D8BFF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = viewModel.currentQuestion.text,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 33.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "ПОДУМАЙ И ПОВЕРНИ ГОЛОВУ",
                        color = Color(0xFF9CA3C7),
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnswerHint(
                        arrow = "←",
                        label = "NO",
                        color = Color(0xFFFF7799)
                    )

                    AnswerHint(
                        arrow = "→",
                        label = "YES",
                        color = Color(0xFF55D6E8)
                    )
                }
            }


            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xE610142B)
                )
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (tracking) "● ЛИЦО ОБНАРУЖЕНО" else "○ ПОИСК ЛИЦА",
                        color = if (tracking) Color(0xFF6CE5B1) else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = feedback,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswerHint(
    arrow: String,
    label: String,
    color: Color
) {
    val transition = rememberInfiniteTransition(
        label = "answer_hint"
    )

    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 850,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .width(76.dp)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .background(
                color = Color(0xCC10142B),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = arrow,
            color = color,
            fontSize = 42.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            text = label,
            color = color,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
    }
}

private fun getFaceYaw(face: AugmentedFace): Float {
    val q = face.centerPose.rotationQuaternion

    val x = q[0]
    val y = q[1]
    val z = q[2]
    val w = q[3]

    val yaw = atan2(
        2f * (w * y + x * z),
        1f - 2f * (y * y + z * z)
    )

    return Math.toDegrees(yaw.toDouble()).toFloat()
}

private fun normalizeAngle(angle: Float): Float {
    var result = angle

    while (result > 180f) result -= 360f
    while (result < -180f) result += 360f

    return result
}
