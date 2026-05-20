package dev.marcosfarias.pokedex.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.Closeable

class PokeApiClient(
    private val httpClient: HttpClient,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val json: Json = DEFAULT_JSON
) : Closeable {

    suspend fun getPokemonList(limit: Int): ApiResponse<PokemonListResponse> {
        require(limit > 0) { "Limit must be greater than zero." }

        val response = httpClient.get("$baseUrl/pokemon") {
            parameter("limit", limit)
        }

        return response.toApiResponse { parsePokemonList(it) }
    }

    suspend fun getPokemonDetails(nameOrId: String): ApiResponse<PokemonDetailsResponse> {
        require(nameOrId.isNotBlank()) { "Pokemon identifier must not be blank." }

        val response = httpClient.get("$baseUrl/pokemon/$nameOrId")
        return response.toApiResponse { parsePokemonDetails(it) }
    }

    suspend fun getPokemonSpecies(nameOrId: String): ApiResponse<PokemonSpeciesResponse> {
        require(nameOrId.isNotBlank()) { "Pokemon identifier must not be blank." }

        val response = httpClient.get("$baseUrl/pokemon-species/$nameOrId")
        return response.toApiResponse { parsePokemonSpecies(it) }
    }

    override fun close() {
        httpClient.close()
    }

    private suspend fun <T> HttpResponse.toApiResponse(parser: (String) -> T): ApiResponse<T> {
        val responseBody = bodyAsText()
        return ApiResponse(
            status = status,
            body = parser(responseBody)
        )
    }

    private fun parsePokemonList(payload: String): PokemonListResponse {
        val root = parseRoot(payload)
        return PokemonListResponse(
            count = root.int("count"),
            results = root.array("results").map { item ->
                val result = item.jsonObject
                NamedApiResource(
                    name = result.string("name"),
                    url = result.string("url")
                )
            }
        )
    }

    private fun parsePokemonDetails(payload: String): PokemonDetailsResponse {
        val root = parseRoot(payload)
        return PokemonDetailsResponse(
            id = root.int("id"),
            name = root.string("name"),
            baseExperience = root.int("base_experience"),
            types = root.array("types").map { item ->
                item.jsonObject.objectAt("type").string("name")
            }
        )
    }

    private fun parsePokemonSpecies(payload: String): PokemonSpeciesResponse {
        val root = parseRoot(payload)
        return PokemonSpeciesResponse(
            id = root.int("id"),
            name = root.string("name"),
            flavorTextEntries = root.array("flavor_text_entries").map { item ->
                val entry = item.jsonObject
                FlavorTextEntry(
                    flavorText = entry.string("flavor_text"),
                    language = entry.objectAt("language").string("name")
                )
            },
            evolutionChainUrl = root.objectAt("evolution_chain").string("url")
        )
    }

    private fun parseRoot(payload: String): JsonObject {
        return json.parseToJsonElement(payload).jsonObject
    }

    private fun JsonObject.array(name: String): JsonArray = value(name).jsonArray

    private fun JsonObject.int(name: String): Int = value(name).jsonPrimitive.int

    private fun JsonObject.objectAt(name: String): JsonObject = value(name).jsonObject

    private fun JsonObject.string(name: String): String = value(name).jsonPrimitive.content

    private fun JsonObject.value(name: String): JsonElement = getValue(name)

    companion object {
        const val DEFAULT_BASE_URL = "https://pokeapi.co/api/v2"

        val DEFAULT_JSON: Json = Json {
            ignoreUnknownKeys = true
        }
    }
}

fun createPokeApiHttpClient(engine: HttpClientEngine): HttpClient {
    return HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(PokeApiClient.DEFAULT_JSON)
        }
    }
}

fun createPokeApiHttpClient(): HttpClient {
    return HttpClient(CIO) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(PokeApiClient.DEFAULT_JSON)
        }
    }
}

data class ApiResponse<T>(
    val status: HttpStatusCode,
    val body: T
)

data class PokemonListResponse(
    val count: Int,
    val results: List<NamedApiResource>
)

data class NamedApiResource(
    val name: String,
    val url: String
)

data class PokemonDetailsResponse(
    val id: Int,
    val name: String,
    val baseExperience: Int,
    val types: List<String>
)

data class PokemonSpeciesResponse(
    val id: Int,
    val name: String,
    val flavorTextEntries: List<FlavorTextEntry>,
    val evolutionChainUrl: String
)

data class FlavorTextEntry(
    val flavorText: String,
    val language: String
)