package com.example.bugtobiz.ui.preview

import com.example.bugtobiz.model.Opportunity

/** Dados fixos usados apenas pelos `@Preview` do Android Studio. */
internal object PreviewData {
    val opportunities = listOf(
        Opportunity(
            id = "encomendas",
            title = "Pedidos pelo WhatsApp",
            audience = "Confeitarias de bairro",
            category = "Vendas",
            summary = "É difícil acompanhar os pedidos no meio das mensagens.",
            problem = "Os pedidos chegam pelo WhatsApp e ficam misturados com as conversas.",
            solution = "Um app para anotar os pedidos e consultar as datas de entrega.",
            firstVersion = "Cadastro com nome do cliente, produto e data.",
            note = "Pensado para quem trabalha por encomenda.",
            estimatedWeeks = 3,
        ),
        Opportunity(
            id = "agenda",
            title = "Horários duplicados",
            audience = "Barbearias e salões",
            category = "Atendimento",
            summary = "Às vezes dois clientes são marcados no mesmo horário.",
            problem = "Os horários são anotados em um caderno.",
            solution = "Uma agenda que mostra os horários ocupados.",
            firstVersion = "Cadastrar cliente, serviço e horário.",
            note = null,
            estimatedWeeks = null,
        ),
    )
}
