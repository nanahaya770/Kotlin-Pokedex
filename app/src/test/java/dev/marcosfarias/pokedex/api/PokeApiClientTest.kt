package dev.marcosfarias.pokedex.api

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Story
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException

@Epic("API-тесты PokeAPI через Ktor Client")
@Feature("Автономная проверка методов получения данных о покемонах")
class PokeApiClientTest {

    @Test
    @Story("Получение списка покемонов с корректным лимитом")
    @Description("Проверяет, что запрос списка покемонов с лимитом 20 возвращает статус 200 и ровно 20 элементов в ответе.")
    fun `GIVEN positive limit WHEN get pokemon list THEN returns ok status and expected item count`() {
        createClient { request ->
            assertEquals("/api/v2/pokemon", request.url.encodedPath)
            assertEquals("20", request.url.parameters["limit"])

            respondJson(pokemonListPayload(20), HttpStatusCode.OK)
        }.use { client ->
            val response = runBlocking { client.getPokemonList(20) }

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals(20, response.body.results.size)
            assertEquals("pokemon-1", response.body.results.first().name)
        }
    }

    @Test
    @Story("Валидация лимита списка покемонов")
    @Description("Проверяет, что отрицательный лимит не отправляет сетевой запрос и приводит к IllegalArgumentException на стороне клиента.")
    fun `GIVEN negative limit WHEN get pokemon list THEN throws validation error without request`() {
        var requestMade = false

        createClient { _ ->
            requestMade = true
            respondJson(pokemonListPayload(1), HttpStatusCode.OK)
        }.use { client ->
            val exception = assertThrows(IllegalArgumentException::class.java) {
                runBlocking { client.getPokemonList(-1) }
            }

            assertEquals("Limit must be greater than zero.", exception.message)
            assertFalse(requestMade)
        }
    }

    @Test
    @Story("Обработка ошибки сервера при получении списка покемонов")
    @Description("Проверяет, что при ответе сервера HTTP 500 клиент выбрасывает ServerResponseException и сохраняет корректный статус ошибки.")
    fun `GIVEN server error WHEN get pokemon list THEN throws server response exception`() {
        createClient {
            respondJson("{\"error\":\"internal\"}", HttpStatusCode.InternalServerError)
        }.use { client ->
            val exception = assertThrows(ServerResponseException::class.java) {
                runBlocking { client.getPokemonList(10) }
            }

            assertEquals(HttpStatusCode.InternalServerError, exception.response.status)
        }
    }

    @Test
    @Story("Получение деталей существующего покемона")
    @Description("Проверяет, что запрос данных о покемоне bulbasaur возвращает статус 200, корректное имя, id, базовый опыт и список типов.")
    fun `GIVEN bulbasaur WHEN get pokemon details THEN returns expected core fields`() {
        createClient { request ->
            assertEquals("/api/v2/pokemon/bulbasaur", request.url.encodedPath)

            respondJson(bulbasaurDetailsPayload(), HttpStatusCode.OK)
        }.use { client ->
            val response = runBlocking { client.getPokemonDetails("bulbasaur") }

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("bulbasaur", response.body.name)
            assertEquals(1, response.body.id)
            assertEquals(64, response.body.baseExperience)
            assertEquals(listOf("grass", "poison"), response.body.types)
        }
    }

    @Test
    @Story("Обработка отсутствующего покемона")
    @Description("Проверяет, что запрос несуществующего покемона приводит к HTTP 404 и корректно обрабатывается через ClientRequestException.")
    fun `GIVEN missing pokemon WHEN get pokemon details THEN throws not found error`() {
        createClient { request ->
            assertEquals("/api/v2/pokemon/nonexistent-pokemon", request.url.encodedPath)

            respondJson("{\"detail\":\"Not Found\"}", HttpStatusCode.NotFound)
        }.use { client ->
            val exception = assertThrows(ClientRequestException::class.java) {
                runBlocking { client.getPokemonDetails("nonexistent-pokemon") }
            }

            assertEquals(HttpStatusCode.NotFound, exception.response.status)
        }
    }

    @Test
    @Story("Получение данных о виде покемона")
    @Description("Проверяет, что запрос pokemon-species возвращает статус 200, flavor text entries и ссылку на цепочку эволюции.")
    fun `GIVEN pokemon species WHEN get pokemon species THEN returns flavor text and evolution chain`() {
        createClient { request ->
            assertEquals("/api/v2/pokemon-species/1", request.url.encodedPath)

            respondJson(bulbasaurSpeciesPayload(), HttpStatusCode.OK)
        }.use { client ->
            val response = runBlocking { client.getPokemonSpecies("1") }

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("bulbasaur", response.body.name)
            assertTrue(response.body.flavorTextEntries.isNotEmpty())
            assertTrue(response.body.flavorTextEntries.any { it.language == "en" })
            assertEquals(
                "https://pokeapi.co/api/v2/evolution-chain/1/",
                response.body.evolutionChainUrl
            )
        }
    }

    @Test
    @Story("Обработка сетевого таймаута при запросе вида покемона")
    @Description("Проверяет, что при сетевом таймауте клиент выбрасывает SocketTimeoutException и не маскирует исходную ошибку соединения.")
    fun `GIVEN network timeout WHEN get pokemon species THEN throws socket timeout exception`() {
        createClient {
            throw SocketTimeoutException("Timed out while requesting species")
        }.use { client ->
            val exception = assertThrows(SocketTimeoutException::class.java) {
                runBlocking { client.getPokemonSpecies("1") }
            }

            assertEquals("Timed out while requesting species", exception.message)
        }
    }

    private fun createClient(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> io.ktor.client.request.HttpResponseData
    ): PokeApiClient {
        val engine = MockEngine(handler)
        return PokeApiClient(createPokeApiHttpClient(engine))
    }

    private fun MockRequestHandleScope.respondJson(
        payload: String,
        status: HttpStatusCode
    ) = respond(
        content = payload,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
    )

    private fun pokemonListPayload(limit: Int): String {
        val results = (1..limit).joinToString(",") { index ->
            """{"name":"pokemon-$index","url":"https://pokeapi.co/api/v2/pokemon/$index/"}"""
        }

        return """
            {
              "count": 1302,
              "results": [$results]
            }
        """.trimIndent()
    }

    private fun bulbasaurDetailsPayload(): String =
        """
            {
              "id": 1,
              "name": "bulbasaur",
              "base_experience": 64,
              "types": [
                {
                  "slot": 1,
                  "type": {
                    "name": "grass",
                    "url": "https://pokeapi.co/api/v2/type/12/"
                  }
                },
                {
                  "slot": 2,
                  "type": {
                    "name": "poison",
                    "url": "https://pokeapi.co/api/v2/type/4/"
                  }
                }
              ]
            }
        """.trimIndent()

    private fun bulbasaurSpeciesPayload(): String =
        """
            {
              "id": 1,
              "name": "bulbasaur",
              "flavor_text_entries": [
                {
                  "flavor_text": "A strange seed was planted on its back at birth.",
                  "language": {
                    "name": "en",
                    "url": "https://pokeapi.co/api/v2/language/9/"
                  }
                },
                {
                  "flavor_text": "うまれたときから せなかに ふしぎな タネが うえてあって",
                  "language": {
                    "name": "ja",
                    "url": "https://pokeapi.co/api/v2/language/11/"
                  }
                }
              ],
              "evolution_chain": {
                "url": "https://pokeapi.co/api/v2/evolution-chain/1/"
              }
            }
        """.trimIndent()
}