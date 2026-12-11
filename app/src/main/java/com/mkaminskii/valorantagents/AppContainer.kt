package com.mkaminskii.valorantagents

import android.content.Context
import com.mkaminskii.valorantagents.data.AgentRepository
import com.mkaminskii.valorantagents.data.remote.ValorantApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Cria e guarda as dependências compartilhadas pelo app (injeção de dependência manual).
 * Existe uma única instância, criada em [ValorantApplication].
 */
class AppContainer(context: Context) {

    // ignoreUnknownKeys: a API devolve muitos campos que o app não usa.
    private val json = Json { ignoreUnknownKeys = true }

    // Sem interceptor de log: nenhuma requisição ou resposta é escrita no Logcat.
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val api: ValorantApi = Retrofit.Builder()
        .baseUrl(ValorantApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ValorantApi::class.java)

    val agentRepository = AgentRepository(
        api = api,
        json = json,
        cacheFile = File(context.filesDir, "agents-cache.json"),
    )
}
