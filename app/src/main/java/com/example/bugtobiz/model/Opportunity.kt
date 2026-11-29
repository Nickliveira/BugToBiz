package com.example.bugtobiz.model

/**
 * Problema de um pequeno negócio e a ideia de solução digital proposta.
 *
 * [note] e [estimatedWeeks] são opcionais: nem toda oportunidade possui uma
 * observação ou um prazo estimado para a primeira versão.
 */
data class Opportunity(
    val id: String,
    val title: String,
    val audience: String,
    val category: String,
    val summary: String,
    val problem: String,
    val solution: String,
    val firstVersion: String,
    val note: String?,
    val estimatedWeeks: Int?,
)
