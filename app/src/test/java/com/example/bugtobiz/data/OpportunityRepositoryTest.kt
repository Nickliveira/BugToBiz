package com.example.bugtobiz.data

import com.example.bugtobiz.data.remote.OpportunityDto
import com.example.bugtobiz.model.CatalogState
import com.example.bugtobiz.model.LoadFailure
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OpportunityRepositoryTest {

    @Test
    fun `successful load exposes loaded catalog`() = runTest {
        val repository = OpportunityRepository { listOf(dto("agenda")) }

        repository.loadCatalog()

        val catalog = repository.catalog.value as CatalogState.Loaded
        assertEquals(listOf("agenda"), catalog.opportunities.map { it.id })
    }

    @Test
    fun `network error becomes NoConnection`() = runTest {
        val repository = OpportunityRepository { throw IOException("offline") }

        repository.loadCatalog()

        assertEquals(CatalogState.Failed(LoadFailure.NoConnection), repository.catalog.value)
    }

    @Test
    fun `invalid json becomes InvalidData`() = runTest {
        val repository = OpportunityRepository { throw SerializationException("bad json") }

        repository.loadCatalog()

        assertEquals(CatalogState.Failed(LoadFailure.InvalidData), repository.catalog.value)
    }

    @Test
    fun `loaded catalog is reused unless refresh is forced`() = runTest {
        var requests = 0
        val repository = OpportunityRepository {
            requests++
            listOf(dto("agenda"))
        }

        repository.loadCatalog()
        repository.loadCatalog()
        assertEquals(1, requests)

        repository.loadCatalog(forceRefresh = true)
        assertEquals(2, requests)
    }

    @Test
    fun `toggle adds and removes investigation`() {
        val repository = OpportunityRepository { emptyList() }

        repository.toggleInvestigation("agenda")
        assertTrue("agenda" in repository.investigatingIds.value)

        repository.toggleInvestigation("agenda")
        assertTrue(repository.investigatingIds.value.isEmpty())
    }

    private fun dto(id: String) = OpportunityDto(
        id = id,
        title = "Título",
        audience = "Público",
        category = "Categoria",
        summary = "Resumo",
        problem = "Problema",
        solution = "Solução",
        firstVersion = "Primeira versão",
    )
}
