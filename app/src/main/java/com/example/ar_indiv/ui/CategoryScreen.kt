package com.example.ar_indiv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.ar_indiv.data.TriviaCategory

private val BackgroundTop = Color(0xFF17132F)
private val BackgroundBottom = Color(0xFF080B1B)
private val Purple = Color(0xFF8B5CF6)
private val Cyan = Color(0xFF22D3EE)

@Composable
fun CategoryScreen(
    categories: List<TriviaCategory>,
    isLoading: Boolean,
    error: String?,
    isLoadingQuestions: Boolean,
    questionsError: String?,
    onCategorySelected: (TriviaCategory) -> Unit,
    onRetryCategories: () -> Unit,
    onRetryQuestions: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BackgroundTop, BackgroundBottom)
                )
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "← Back",
                color = Cyan,
                fontSize = 16.sp,
                modifier = Modifier.clickable { onBack() }
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "CHOOSE YOUR",
                color = Color.LightGray,
                fontSize = 14.sp,
                letterSpacing = 3.sp
            )

            Text(
                text = "CATEGORY",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Choose a topic and test your knowledge!",
                color = Color(0xFFB8B5D0),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading || isLoadingQuestions) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Cyan)

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (isLoadingQuestions) {
                                "Loading questions..."
                            } else {
                                "Loading categories..."
                            },
                            color = Color.White
                        )
                    }
                }
            } else if (error != null) {
                ErrorContent(
                    message = error,
                    buttonText = "Try again",
                    onRetry = onRetryCategories
                )
            } else {
                if (questionsError != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = questionsError,
                            color = Color(0xFFFF8A9B),
                            textAlign = TextAlign.Center
                        )

                        TextButton(onClick = onRetryQuestions) {
                            Text(
                                text = "Try again",
                                color = Cyan
                            )
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories) { category ->
                        CategoryCard(
                            category = category,
                            onClick = {
                                onCategorySelected(category)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: TriviaCategory,
    onClick: () -> Unit
) {
    val icon = when {
        category.name.contains("General", ignoreCase = true) -> "🌍"
        category.name.contains("Books", ignoreCase = true) -> "📚"
        category.name.contains("Film", ignoreCase = true) -> "🎬"
        category.name.contains("Music", ignoreCase = true) -> "🎵"
        category.name.contains("Science", ignoreCase = true) -> "🔬"
        category.name.contains("Computer", ignoreCase = true) -> "💻"
        category.name.contains("Math", ignoreCase = true) -> "➗"
        category.name.contains("Sport", ignoreCase = true) -> "⚽"
        category.name.contains("Geography", ignoreCase = true) -> "🗺️"
        category.name.contains("History", ignoreCase = true) -> "🏛️"
        category.name.contains("Art", ignoreCase = true) -> "🎨"
        category.name.contains("Animal", ignoreCase = true) -> "🐾"
        category.name.contains("Vehicle", ignoreCase = true) -> "🚗"
        else -> "✨"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF242044)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = icon,
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = category.name,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    buttonText: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⚠️",
            fontSize = 42.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Purple
            )
        ) {
            Text(buttonText)
        }
    }
}