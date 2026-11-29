package com.example.bugtobiz.di

import com.example.bugtobiz.BuildConfig
import com.example.bugtobiz.data.OpportunityRepository
import com.example.bugtobiz.data.remote.KtorOpportunityRemoteDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import kotlinx.serialization.json.Json

/**
 * Injeção de dependências manual: cria uma única instância de cada dependência
 * compartilhada pelo app.
 *
 * O cliente HTTP não instala o plugin de logging do Ktor, então nenhuma
 * requisição ou resposta é escrita no Logcat.
 */
class AppContainer {

    private val httpClient = HttpClient(OkHttp) {
        expectSuccess = true
        install(HttpTimeout) {
            requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        }
    }

    private val json = Json { ignoreUnknownKeys = true }

    val opportunityRepository = OpportunityRepository(
        remoteDataSource = KtorOpportunityRemoteDataSource(
            client = httpClient,
            json = json,
            catalogUrl = BuildConfig.OPPORTUNITIES_URL,
        ),
    )

    private companion object {
        const val REQUEST_TIMEOUT_MILLIS = 10_000L
    }
}
