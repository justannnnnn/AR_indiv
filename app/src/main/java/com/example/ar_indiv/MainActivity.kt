package com.example.ar_indiv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ar_indiv.ui.CategoryScreen
import com.example.ar_indiv.ui.MainMenuScreen
import com.example.ar_indiv.ui.QuizScreen
import com.example.ar_indiv.ui.ResultScreen
import com.example.ar_indiv.viewmodel.QuizViewModel

private enum class AppScreen {
    MENU,
    CATEGORIES,
    QUIZ,
    RESULT
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ARQuizApp()
        }
    }
}

@Composable
fun ARQuizApp() {
    val viewModel: QuizViewModel = viewModel()

    var currentScreen by remember {
        mutableStateOf(AppScreen.MENU)
    }

    LaunchedEffect(viewModel.isFinished) {
        if (viewModel.isFinished) {
            currentScreen = AppScreen.RESULT
        }
    }

    when (currentScreen) {

        AppScreen.MENU -> {
            MainMenuScreen(
                onStart = {
                    currentScreen = AppScreen.CATEGORIES
                    viewModel.loadCategories()
                }
            )
        }

        AppScreen.CATEGORIES -> {
            CategoryScreen(
                categories = viewModel.categories,
                isLoading = viewModel.isLoadingCategories,
                error = viewModel.categoriesError,
                isLoadingQuestions = viewModel.isLoadingQuestions,
                questionsError = viewModel.questionsError,

                onCategorySelected = { category ->
                    viewModel.loadQuestions(category) {
                        currentScreen = AppScreen.QUIZ
                    }
                },

                onRetryCategories = {
                    viewModel.retryLoadCategories()
                },

                onRetryQuestions = {
                    viewModel.retryLoadQuestions {
                        currentScreen = AppScreen.QUIZ
                    }
                },

                onBack = {
                    currentScreen = AppScreen.MENU
                }
            )
        }

        AppScreen.QUIZ -> {
            QuizScreen(
                viewModel = viewModel
            )
        }

        AppScreen.RESULT -> {
            ResultScreen(
                score = viewModel.score,
                total = viewModel.questions.size,
                questions = viewModel.questions,
                userAnswers = viewModel.userAnswers,
                onRestart = {
                    viewModel.restart()
                    currentScreen = AppScreen.QUIZ
                },
                onMenu = {
                    viewModel.restart()
                    currentScreen = AppScreen.MENU
                }
            )
        }
    }
}