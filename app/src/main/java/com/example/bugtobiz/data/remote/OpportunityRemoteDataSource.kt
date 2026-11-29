package com.example.bugtobiz.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Fonte remota do catálogo. A interface permite trocar a implementação nos testes. */
fun interface OpportunityRemoteDataSource {
    suspend fun fetchOpportunities(): List<OpportunityDto>
}

/**
 * Baixa o JSON do catálogo com Ktor e o desserializa com `kotlinx.serialization`.
 *
 * Exceções de rede, HTTP e desserialização são propagadas para o repositório,
 * que as traduz em [com.example.bugtobiz.model.LoadFailure].
 */
class KtorOpportunityRemoteDataSource(
    private val client: HttpClient,
    private val json: Json,
    private val catalogUrl: String,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : OpportunityRemoteDataSource {

    override suspend fun fetchOpportunities(): List<OpportunityDto> = withContext(ioDispatcher) {
        val body = client.get(catalogUrl).bodyAsText()
        json.decodeFromString<OpportunityCatalogDto>(body).opportunities
    }
}
