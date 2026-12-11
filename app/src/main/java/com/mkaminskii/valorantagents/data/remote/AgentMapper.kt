package com.mkaminskii.valorantagents.data.remote

import com.mkaminskii.valorantagents.data.AgentLore
import com.mkaminskii.valorantagents.data.remote.dto.AbilityDto
import com.mkaminskii.valorantagents.data.remote.dto.AgentDto
import com.mkaminskii.valorantagents.data.remote.dto.AgentsResponseDto
import com.mkaminskii.valorantagents.data.remote.dto.RoleDto
import com.mkaminskii.valorantagents.model.Ability
import com.mkaminskii.valorantagents.model.AbilitySlot
import com.mkaminskii.valorantagents.model.Agent
import com.mkaminskii.valorantagents.model.AgentRole

/**
 * Converte o JSON da API (DTOs) nos modelos do app. É aqui que os valores opcionais da API
 * são normalizados: textos em branco viram null, itens sem nome são descartados e as
 * descrições perdem as marcações de estilo da API.
 */
fun AgentsResponseDto.toAgents(): List<Agent> =
    data
        .filter { it.isPlayableCharacter }
        .mapNotNull { it.toAgentOrNull() }
        .distinctBy { it.id }
        .sortedBy { it.name.lowercase() }

fun AgentDto.toAgentOrNull(): Agent? {
    val name = displayName.cleanOrNull() ?: return null
    return Agent(
        id = uuid,
        name = name,
        description = description.cleanTextOrNull().orEmpty(),
        role = role?.toRoleOrNull(),
        abilities = abilities.orEmpty()
            .mapNotNull { it.toAbilityOrNull() }
            .sortedBy { it.slot.ordinal },
        realName = AgentLore.realNameOf(name),
        tags = characterTags
            ?.mapNotNull { it.cleanOrNull() }
            ?.takeIf { it.isNotEmpty() },
        colorHex = backgroundGradientColors?.firstOrNull()?.toHexColorOrNull(),
        iconUrl = displayIcon.cleanOrNull(),
        portraitUrl = fullPortrait.cleanOrNull(),
        backgroundUrl = background.cleanOrNull(),
    )
}

private fun RoleDto.toRoleOrNull(): AgentRole? {
    val name = displayName.cleanOrNull() ?: return null
    return AgentRole(
        id = uuid,
        name = name,
        description = description.cleanTextOrNull(),
        iconUrl = displayIcon.cleanOrNull(),
    )
}

/** Habilidades passivas (sem tecla) e sem nome ficam de fora. */
private fun AbilityDto.toAbilityOrNull(): Ability? {
    val slot = AbilitySlot.fromApiName(slot) ?: return null
    val name = displayName.cleanOrNull() ?: return null
    return Ability(
        slot = slot,
        name = name,
        description = description.cleanTextOrNull().orEmpty(),
        iconUrl = displayIcon.cleanOrNull(),
    )
}

/** Junta espaços e quebras de linha repetidos; devolve null se não sobrar texto. */
internal fun String?.cleanOrNull(): String? =
    this?.replace(Regex("\\s+"), " ")?.trim()?.takeIf { it.isNotEmpty() }

/**
 * Para descrições: além do que [cleanOrNull] faz, tira as marcações de estilo que a API põe
 * no texto, como em "ATIVE uma <whitebold>Estrela</> que <debuffred>puxa</> os jogadores".
 */
internal fun String?.cleanTextOrNull(): String? =
    this?.replace(apiMarkup, "").cleanOrNull()

/** Uma tag de abertura (<whitebold>) ou de fechamento (</> ou </whitebold>). */
private val apiMarkup = Regex("</?[a-zA-Z]*>")

/** A API manda as cores como RRGGBBAA (ex.: "ff4655ff"); o app usa "#RRGGBB". */
internal fun String.toHexColorOrNull(): String? =
    takeIf { Regex("[0-9a-fA-F]{8}").matches(it) }
        ?.let { "#" + it.substring(0, 6).uppercase() }
