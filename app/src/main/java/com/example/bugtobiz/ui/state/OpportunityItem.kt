package com.example.bugtobiz.ui.state

import com.example.bugtobiz.model.Opportunity

/** Oportunidade pronta para ser exibida em uma lista, junto com seu status. */
data class OpportunityItem(
    val opportunity: Opportunity,
    val isInvestigating: Boolean,
)
