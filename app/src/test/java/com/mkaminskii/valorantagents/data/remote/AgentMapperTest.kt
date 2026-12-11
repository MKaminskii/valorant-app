package com.mkaminskii.valorantagents.data.remote

import com.mkaminskii.valorantagents.data.remote.dto.AgentsResponseDto
import com.mkaminskii.valorantagents.model.AbilitySlot
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AgentMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val sample = """
        {
          "status": 200,
          "data": [
            {
              "uuid": "1",
              "displayName": "Sova",
              "description": "  Nascido no\r\n inverno russo.  ",
              "characterTags": null,
              "displayIcon": "https://example.com/sova.png",
              "fullPortrait": null,
              "backgroundGradientColors": ["0b84ffff", "000000ff"],
              "isPlayableCharacter": true,
              "campoQueOAppNaoUsa": 42,
              "role": { "uuid": "r1", "displayName": "Iniciador", "description": null },
              "abilities": [
                { "slot": "Ultimate", "displayName": "Fúria do Caçador", "description": "X" },
                { "slot": "Passive", "displayName": "Passiva", "description": "ignorada" },
                { "slot": "Grenade", "displayName": "Drone Coruja", "description": "C", "displayIcon": null }
              ]
            },
            {
              "uuid": "2",
              "displayName": "Agente de teste",
              "isPlayableCharacter": false
            },
            {
              "uuid": "3",
              "displayName": "Omen",
              "isPlayableCharacter": true,
              "role": null,
              "backgroundGradientColors": ["inválida"]
            }
          ]
        }
    """.trimIndent()

    @Test
    fun `le o JSON da API e converte para os modelos do app`() {
        val agents = json.decodeFromString<AgentsResponseDto>(sample).toAgents()

        assertEquals(listOf("Omen", "Sova"), agents.map { it.name })

        val sova = agents.last()
        assertEquals("Nascido no inverno russo.", sova.description)
        assertEquals("Sasha Novikov", sova.realName)
        assertEquals("#0B84FF", sova.colorHex)
        assertEquals("Iniciador", sova.role?.name)
        assertNull(sova.role?.description)
        assertNull(sova.tags)
        assertNull(sova.portraitUrl)
        assertEquals(listOf(AbilitySlot.GRENADE, AbilitySlot.ULTIMATE), sova.abilities.map { it.slot })
    }

    @Test
    fun `campos opcionais ausentes viram null`() {
        val omen = json.decodeFromString<AgentsResponseDto>(sample).toAgents().first()

        assertNull(omen.role)
        assertNull(omen.realName)
        assertNull(omen.colorHex)
        assertNull(omen.iconUrl)
        assertEquals("", omen.description)
        assertEquals(emptyList<Any>(), omen.abilities)
    }

    @Test
    fun `descricoes chegam sem as marcacoes de estilo da API`() {
        val response = """
            {
              "status": 200,
              "data": [
                {
                  "uuid": "4",
                  "displayName": "Astra",
                  "isPlayableCharacter": true,
                  "description": "Agente <teal>ganense</teal>.",
                  "abilities": [
                    {
                      "slot": "Grenade",
                      "displayName": "Poço Gravitacional",
                      "description": "ATIVE uma <whitebold>Estrela</> que <debuffred>puxa</> quem estiver a < 5 m."
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val astra = json.decodeFromString<AgentsResponseDto>(response).toAgents().single()

        assertEquals("Agente ganense.", astra.description)
        assertEquals(
            "ATIVE uma Estrela que puxa quem estiver a < 5 m.",
            astra.abilities.single().description,
        )
    }

    @Test
    fun `resposta salva em cache pode ser lida de volta`() {
        val original = json.decodeFromString<AgentsResponseDto>(sample)
        val restored = json.decodeFromString<AgentsResponseDto>(json.encodeToString(original))

        assertEquals(original, restored)
    }
}
