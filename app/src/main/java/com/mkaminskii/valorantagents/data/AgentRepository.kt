package com.mkaminskii.valorantagents.data

import com.mkaminskii.valorantagents.data.remote.ValorantApi
import com.mkaminskii.valorantagents.data.remote.dto.AgentsResponseDto
import com.mkaminskii.valorantagents.data.remote.toAgents
import com.mkaminskii.valorantagents.model.Agent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * @property agents agentes jogáveis, em ordem alfabética.
 * @property fromCache true quando a rede falhou e os dados vieram do arquivo salvo no último acesso.
 */
data class AgentsResult(
    val agents: List<Agent>,
    val fromCache: Boolean,
)

/**
 * Fonte única dos agentes para todas as telas.
 *
 * 1. Busca na Valorant API (operação assíncrona, `suspend`).
 * 2. Se der certo, grava a resposta em [cacheFile] com kotlinx.serialization (`encodeToString`).
 * 3. Se a rede falhar, lê esse arquivo (`decodeFromString`) e marca o resultado como [AgentsResult.fromCache].
 * 4. Sem rede e sem arquivo, lança [AgentsLoadException] com o motivo, para a tela mostrar o erro.
 *
 * O resultado fica em memória: as telas de detalhe reaproveitam a lista já baixada pela tela inicial.
 */
class AgentRepository(
    private val api: ValorantApi,
    private val json: Json,
    private val cacheFile: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    // Impede que duas telas disparem a mesma requisição ao mesmo tempo.
    private val mutex = Mutex()
    private var inMemory: AgentsResult? = null

    suspend fun getAgents(forceRefresh: Boolean = false): AgentsResult = mutex.withLock {
        val current = inMemory
        if (current != null && !forceRefresh) {
            current
        } else {
            val result = withContext(ioDispatcher) { fetchAgents() }
            inMemory = result
            result
        }
    }

    /** Devolve null se o id não existir na lista (por exemplo, um agente removido da API). */
    suspend fun getAgent(agentId: String): Agent? =
        getAgents().agents.firstOrNull { it.id == agentId }

    private suspend fun fetchAgents(): AgentsResult =
        try {
            val response = api.getAgents(
                language = ValorantApi.LANGUAGE_PT_BR,
                playableOnly = true,
            )
            saveCache(response)
            AgentsResult(response.toAgents(), fromCache = false)
        } catch (e: CancellationException) {
            // Cancelamento não é erro: a tela que pediu os dados foi fechada.
            throw e
        } catch (e: Exception) {
            val cached = readCache() ?: throw AgentsLoadException(e.toLoadError(), e)
            AgentsResult(cached.toAgents(), fromCache = true)
        }

    private fun saveCache(response: AgentsResponseDto) {
        // Falhar ao gravar o cache não impede de mostrar os dados que acabaram de chegar.
        runCatching { cacheFile.writeText(json.encodeToString(response)) }
    }

    private fun readCache(): AgentsResponseDto? {
        if (!cacheFile.exists()) return null
        return runCatching {
            json.decodeFromString<AgentsResponseDto>(cacheFile.readText())
        }.getOrNull()
    }
}
