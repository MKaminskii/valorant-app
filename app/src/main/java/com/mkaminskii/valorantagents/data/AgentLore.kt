package com.mkaminskii.valorantagents.data

/**
 * Nomes reais dos agentes segundo a história do jogo (pesquisados em sites de lore de Valorant).
 * A Valorant API não traz essa informação. Agentes que não estão aqui não têm nome real
 * revelado e ficam com `realName = null`.
 */
object AgentLore {

    private val realNames = mapOf(
        "Astra" to "Efia Danso",
        "Breach" to "Erik Torsten",
        "Brimstone" to "Liam Byrne",
        "Chamber" to "Vincent Fabron",
        "Cypher" to "Amir El Amari",
        "Deadlock" to "Iselin",
        "Fade" to "Hazal Eyletmez",
        "Gekko" to "Mateo Armendáriz de la Fuente",
        "Harbor" to "Varun Batra",
        "Iso" to "Li Zhao Yu",
        "Jett" to "Sunwoo Han",
        "Killjoy" to "Klara Böhringer",
        "Neon" to "Tala Nicole Dimaapi Valdez",
        "Phoenix" to "Jamie Adeyemi",
        "Raze" to "Tayane Alves",
        "Reyna" to "Zyanya Mondragón",
        "Sage" to "Ling Ying Wei",
        "Skye" to "Kirra Foster",
        "Sova" to "Sasha Novikov",
        "Viper" to "Sabine Callas",
        "Yoru" to "Ryo Kiritani",
    )

    fun realNameOf(agentName: String): String? = realNames[agentName]
}
