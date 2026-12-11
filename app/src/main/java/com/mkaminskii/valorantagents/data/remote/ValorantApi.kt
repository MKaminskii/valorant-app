package com.mkaminskii.valorantagents.data.remote

import com.mkaminskii.valorantagents.data.remote.dto.AgentsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Valorant API (https://valorant-api.com): pública, sem autenticação e sem chave de API.
 *
 * As funções são `suspend`: o Retrofit faz a requisição fora da thread principal
 * e a coroutine que chamou fica suspensa até a resposta chegar.
 */
interface ValorantApi {

    @GET("v1/agents")
    suspend fun getAgents(
        @Query("language") language: String,
        @Query("isPlayableCharacter") playableOnly: Boolean,
    ): AgentsResponseDto

    companion object {
        const val BASE_URL = "https://valorant-api.com/"
        const val LANGUAGE_PT_BR = "pt-BR"
    }
}
