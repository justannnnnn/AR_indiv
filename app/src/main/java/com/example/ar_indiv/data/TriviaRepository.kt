package com.example.ar_indiv.data

import android.text.Html
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TriviaRepository {

    private val api: TriviaApi = Retrofit.Builder()
        .baseUrl("https://opentdb.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TriviaApi::class.java)

    suspend fun getCategories(): List<TriviaCategory> {
        return api.getCategories().trivia_categories
    }

    suspend fun getQuestions(categoryId: Int): List<QuizQuestion> {
        val response = api.getQuestions(
            amount = 5,
            categoryId = categoryId
        )

        if (response.response_code != 0) {
            throw Exception(
                when (response.response_code) {
                    1 -> "Not enough questions in this category."
                    2 -> "Invalid API request."
                    5 -> "Please wait a few seconds before trying again."
                    else -> "Could not load questions."
                }
            )
        }

        return response.results.map { question ->
            QuizQuestion(
                text = Html.fromHtml(
                    question.question,
                    Html.FROM_HTML_MODE_LEGACY
                ).toString(),
                correctAnswer = question.correct_answer.equals(
                    "True",
                    ignoreCase = true
                )
            )
        }
    }
}