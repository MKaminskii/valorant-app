package com.mkaminskii.valorantagents.data.remote.dto

import kotlinx.serialization.Serializable

/*
 * Formato do JSON devolvido por https://valorant-api.com/v1/agents.
 *
 * Só os campos usados pelo app estão declarados; os demais são ignorados
 * (Json { ignoreUnknownKeys = true }). Tudo o que a API pode mandar como null ou omitir
 * é nullable ou tem valor padrão, para que um agente incompleto não quebre a leitura da lista.
 */

@Serializable
data class AgentsResponseDto(
    val status: Int,
    val data: List<AgentDto> = emptyList(),
)

@Serializable
data class AgentDto(
    val uuid: String,
    val displayName: String? = null,
    val description: String? = null,
    val characterTags: List<String>? = null,
    val displayIcon: String? = null,
    val fullPortrait: String? = null,
    val background: String? = null,
    val backgroundGradientColors: List<String>? = null,
    val isPlayableCharacter: Boolean = false,
    val role: RoleDto? = null,
    val abilities: List<AbilityDto>? = null,
)

@Serializable
data class RoleDto(
    val uuid: String,
    val displayName: String? = null,
    val description: String? = null,
    val displayIcon: String? = null,
)

@Serializable
data class AbilityDto(
    val slot: String? = null,
    val displayName: String? = null,
    val description: String? = null,
    val displayIcon: String? = null,
)
