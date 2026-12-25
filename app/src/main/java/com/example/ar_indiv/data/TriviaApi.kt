package com.example.ar_indiv.data

import retrofit2.http.GET
import retrofit2.http.Query

interface TriviaApi {
    @GET("api_category.php")
    suspend fun getCategories(): TriviaCategoryResponse

    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int = 5,
        @Query("category") categoryId: Int,
        @Query("type") type: String = "boolean"
    ): TriviaQuestionResponse
}