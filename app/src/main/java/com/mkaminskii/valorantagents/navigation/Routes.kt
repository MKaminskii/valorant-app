package com.mkaminskii.valorantagents.navigation

import androidx.navigation3.runtime.NavKey
import com.mkaminskii.valorantagents.model.AbilitySlot
import kotlinx.serialization.Serializable

/*
 * Destinos do Navigation 3. Cada chave carrega os argumentos da tela.
 * São @Serializable para que a pilha de navegação seja salva e restaurada
 * (rotação de tela, processo encerrado pelo sistema).
 */

@Serializable
data object AgentsRoute : NavKey

@Serializable
data class AgentDetailRoute(val agentId: String) : NavKey

@Serializable
data class AbilityDetailRoute(val agentId: String, val slot: AbilitySlot) : NavKey
