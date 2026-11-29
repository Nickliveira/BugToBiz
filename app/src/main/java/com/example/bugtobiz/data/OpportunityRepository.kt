package com.example.bugtobiz.data

import com.example.bugtobiz.data.remote.OpportunityRemoteDataSource
import com.example.bugtobiz.data.remote.toModel
import com.example.bugtobiz.model.CatalogState
import com.example.bugtobiz.model.LoadFailure
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import java.io.IOException

/**
 * Fonte única de verdade do app: guarda o catálogo carregado e as oportunidades
 * marcadas para investigação. Todas as telas observam os mesmos fluxos, então
 * uma mudança feita em uma tela aparece imediatamente nas outras.
 */
class OpportunityRepository(
    private val remoteDataSource: OpportunityRemoteDataSource,
) {
    private val _catalog = MutableStateFlow<CatalogState>(CatalogState.Loading)
    val catalog: StateFlow<CatalogState> = _catalog.asStateFlow()

    private val _investigatingIds = MutableStateFlow<Set<String>>(emptySet())
    val investigatingIds: StateFlow<Set<String>> = _investigatingIds.asStateFlow()

    private val loadMutex = Mutex()

    /**
     * Carrega o catálogo da rede. Sem [forceRefresh], reaproveita um catálogo já
     * carregado. O [Mutex] evita downloads duplicados quando várias telas pedem
     * o catálogo ao mesmo tempo.
     */
    suspend fun loadCatalog(forceRefresh: Boolean = false) = loadMutex.withLock {
        if (!forceRefresh && _catalog.value is CatalogState.Loaded) return@withLock

        _catalog.value = CatalogState.Loading
        _catalog.value = try {
            val opportunities = remoteDataSource.fetchOpportunities().map { it.toModel() }
            CatalogState.Loaded(opportunities)
        } catch (_: ResponseException) {
            CatalogState.Failed(LoadFailure.Server)
        } catch (_: IOException) {
            CatalogState.Failed(LoadFailure.NoConnection)
        } catch (_: SerializationException) {
            CatalogState.Failed(LoadFailure.InvalidData)
        }
    }

    fun toggleInvestigation(opportunityId: String) {
        _investigatingIds.update { ids ->
            if (opportunityId in ids) ids - opportunityId else ids + opportunityId
        }
    }
}
