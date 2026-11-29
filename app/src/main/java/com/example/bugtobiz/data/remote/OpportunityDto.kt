package com.example.bugtobiz.data.remote

import com.example.bugtobiz.model.Opportunity
import kotlinx.serialization.Serializable

/** Formato do arquivo `data/opportunities.json` publicado no repositório. */
@Serializable
data class OpportunityCatalogDto(
    val opportunities: List<OpportunityDto>,
)

/**
 * Representação de uma oportunidade no JSON.
 *
 * Campos opcionais têm valor padrão `null`, então podem ser omitidos no arquivo.
 */
@Serializable
data class OpportunityDto(
    val id: String,
    val title: String,
    val audience: String,
    val category: String,
    val summary: String,
    val problem: String,
    val solution: String,
    val firstVersion: String,
    val note: String? = null,
    val estimatedWeeks: Int? = null,
)

/** Converte o DTO no modelo do app, descartando opcionais vazios ou inválidos. */
fun OpportunityDto.toModel(): Opportunity = Opportunity(
    id = id,
    title = title,
    audience = audience,
    category = category,
    summary = summary,
    problem = problem,
    solution = solution,
    firstVersion = firstVersion,
    note = note?.trim()?.takeIf { it.isNotEmpty() },
    estimatedWeeks = estimatedWeeks?.takeIf { it > 0 },
)
