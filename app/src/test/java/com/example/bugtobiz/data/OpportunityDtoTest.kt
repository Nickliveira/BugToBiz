package com.example.bugtobiz.data

import com.example.bugtobiz.data.remote.OpportunityCatalogDto
import com.example.bugtobiz.data.remote.toModel
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpportunityDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `decodes optional fields when present`() {
        val catalog = json.decodeFromString<OpportunityCatalogDto>(catalogJson(extra = """, "note": "Dica", "estimatedWeeks": 3"""))

        val opportunity = catalog.opportunities.single().toModel()

        assertEquals("Dica", opportunity.note)
        assertEquals(3, opportunity.estimatedWeeks)
    }

    @Test
    fun `missing optional fields become null`() {
        val catalog = json.decodeFromString<OpportunityCatalogDto>(catalogJson())

        val opportunity = catalog.opportunities.single().toModel()

        assertNull(opportunity.note)
        assertNull(opportunity.estimatedWeeks)
    }

    @Test
    fun `blank note and non positive estimate are treated as absent`() {
        val catalog = json.decodeFromString<OpportunityCatalogDto>(catalogJson(extra = """, "note": "   ", "estimatedWeeks": 0"""))

        val opportunity = catalog.opportunities.single().toModel()

        assertNull(opportunity.note)
        assertNull(opportunity.estimatedWeeks)
    }

    @Test
    fun `unknown keys are ignored`() {
        val catalog = json.decodeFromString<OpportunityCatalogDto>(catalogJson(extra = """, "newField": true"""))

        assertEquals("agenda", catalog.opportunities.single().id)
    }

    @Test(expected = SerializationException::class)
    fun `missing required field fails`() {
        json.decodeFromString<OpportunityCatalogDto>("""{ "opportunities": [ { "id": "agenda" } ] }""")
    }

    private fun catalogJson(extra: String = "") = """
        {
          "opportunities": [
            {
              "id": "agenda",
              "title": "Horários duplicados",
              "audience": "Barbearias",
              "category": "Atendimento",
              "summary": "Resumo",
              "problem": "Problema",
              "solution": "Solução",
              "firstVersion": "Primeira versão"
              $extra
            }
          ]
        }
    """.trimIndent()
}
