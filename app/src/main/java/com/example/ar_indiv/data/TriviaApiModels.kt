package com.example.ar_indiv.data

data class TriviaCategoryResponse(
    val trivia_categories: List<TriviaCategory>
)

data class TriviaCategory(
    val id: Int,
    val name: String
)

data class TriviaQuestionResponse(
    val response_code: Int,
    val results: List<TriviaQuestionDto>
)

data class TriviaQuestionDto(
    val category: String,
    val type: String,
    val difficulty: String,
    val question: String,
    val correct_answer: String,
    val incorrect_answers: List<String>
)