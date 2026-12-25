package com.example.ar_indiv.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ar_indiv.data.QuizQuestion
import com.example.ar_indiv.data.TriviaCategory
import com.example.ar_indiv.data.TriviaRepository
import kotlinx.coroutines.launch

class QuizViewModel : ViewModel() {

    private val repository = TriviaRepository()

    companion object {
        private const val TAG = "QuizViewModel"

        private const val CATEGORIES_ERROR =
            "Не удалось загрузить категории. Проверьте подключение к интернету и попробуйте ещё раз."

        private const val QUESTIONS_ERROR =
            "Не удалось загрузить вопросы. Проверьте подключение к интернету и попробуйте ещё раз."
    }

    // Категории
    var categories by mutableStateOf<List<TriviaCategory>>(emptyList())
        private set

    var isLoadingCategories by mutableStateOf(false)
        private set

    var categoriesError by mutableStateOf<String?>(null)
        private set

    // Загрузка вопросов
    var isLoadingQuestions by mutableStateOf(false)
        private set

    var questionsError by mutableStateOf<String?>(null)
        private set

    var selectedCategory by mutableStateOf<TriviaCategory?>(null)
        private set

    // Викторина
    var questions by mutableStateOf<List<QuizQuestion>>(emptyList())
        private set

    var currentQuestionIndex by mutableStateOf(0)
        private set

    var score by mutableStateOf(0)
        private set

    var isFinished by mutableStateOf(false)
        private set

    var lastAnswerCorrect by mutableStateOf<Boolean?>(null)
        private set

    var answeredCount by mutableStateOf(0)
        private set

    val currentQuestion: QuizQuestion
        get() = questions[currentQuestionIndex]

    val progress: Float
        get() = if (questions.isEmpty()) {
            0f
        } else {
            answeredCount.toFloat() / questions.size
        }

    var userAnswers by mutableStateOf<List<Boolean>>(emptyList())
        private set

    // Загрузка категорий
    fun loadCategories() {
        if (isLoadingCategories || categories.isNotEmpty()) return

        viewModelScope.launch {
            isLoadingCategories = true
            categoriesError = null

            try {
                categories = repository.getCategories()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load categories", e)
                categoriesError = CATEGORIES_ERROR
            } finally {
                isLoadingCategories = false
            }
        }
    }

    // Повторная загрузка категорий
    fun retryLoadCategories() {
        categories = emptyList()
        loadCategories()
    }

    // Загрузка вопросов выбранной категории
    fun loadQuestions(
        category: TriviaCategory,
        onSuccess: () -> Unit
    ) {
        if (isLoadingQuestions) return

        viewModelScope.launch {
            isLoadingQuestions = true
            questionsError = null
            selectedCategory = category

            try {
                val loadedQuestions = repository.getQuestions(category.id)

                if (loadedQuestions.isEmpty()) {
                    throw Exception("No questions available")
                }

                questions = loadedQuestions
                restart()
                onSuccess()

            } catch (e: Exception) {
                Log.e(TAG, "Failed to load questions", e)
                questionsError = QUESTIONS_ERROR
            } finally {
                isLoadingQuestions = false
            }
        }
    }

    // Повторная загрузка вопросов
    fun retryLoadQuestions(onSuccess: () -> Unit) {
        selectedCategory?.let { category ->
            loadQuestions(category, onSuccess)
        }
    }

    // Ответ на вопрос
    fun answer(userAnswer: Boolean) {
        if (isFinished || questions.isEmpty()) return

        val correct = userAnswer == currentQuestion.correctAnswer

        lastAnswerCorrect = correct
        answeredCount++

        if (correct) {
            score++
        }

        if (currentQuestionIndex == questions.lastIndex) {
            isFinished = true
        } else {
            currentQuestionIndex++
        }

        userAnswers = userAnswers + userAnswer
    }

    // Сброс результатов для новой игры
    fun restart() {
        currentQuestionIndex = 0
        score = 0
        answeredCount = 0
        isFinished = false
        lastAnswerCorrect = null
        userAnswers = emptyList()
    }
}
