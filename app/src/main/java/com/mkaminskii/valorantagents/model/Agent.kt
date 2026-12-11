package com.mkaminskii.valorantagents.model

import kotlinx.serialization.Serializable

/**
 * Agente jogável, já convertido do formato da API para o formato usado pelas telas.
 *
 * Campos que a API pode não trazer (ou que nem todo agente tem) são opcionais e cada tela
 * decide o que mostrar no lugar: função ausente vira "Sem função", nome real ausente mostra
 * "Nome real não revelado", sem tags a linha some, sem cor usa a cor do tema e sem imagem
 * aparece a inicial do nome.
 */
data class Agent(
    val id: String,
    val name: String,
    val description: String,
    val role: AgentRole?,
    val abilities: List<Ability>,
    val realName: String? = null,
    val tags: List<String>? = null,
    val colorHex: String? = null,
    val iconUrl: String? = null,
    val portraitUrl: String? = null,
    val backgroundUrl: String? = null,
) {
    val initial: String
        get() = name.firstOrNull()?.uppercase() ?: "?"

    fun abilityAt(slot: AbilitySlot): Ability? = abilities.firstOrNull { it.slot == slot }
}

data class AgentRole(
    val id: String,
    val name: String,
    val description: String?,
    val iconUrl: String? = null,
)

data class Ability(
    val slot: AbilitySlot,
    val name: String,
    val description: String,
    val iconUrl: String? = null,
)

/**
 * Tecla de cada habilidade. É [Serializable] porque faz parte da chave de navegação
 * da tela de detalhe da habilidade (navigation/Routes.kt).
 */
@Serializable
enum class AbilitySlot(val key: String, val apiName: String) {
    GRENADE("C", "Grenade"),
    ABILITY_1("Q", "Ability1"),
    ABILITY_2("E", "Ability2"),
    ULTIMATE("X", "Ultimate");

    companion object {
        /** Converte o nome usado pela API; devolve null para slots que o app não mostra (ex.: "Passive"). */
        fun fromApiName(name: String?): AbilitySlot? = entries.firstOrNull { it.apiName == name }
    }
}
