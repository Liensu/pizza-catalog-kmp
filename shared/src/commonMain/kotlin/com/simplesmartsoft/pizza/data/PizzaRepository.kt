package com.simplesmartsoft.pizza.data

import com.simplesmartsoft.pizza.domain.Pizza
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

interface PizzaRepository {
    suspend fun getPizzas(): List<Pizza>
}

class RemotePizzaRepository(
    private val client: HttpClient = createPizzaHttpClient(),
) : PizzaRepository {

    override suspend fun getPizzas(): List<Pizza> =
        client.get(PIZZAS_ENDPOINT).body<PizzasResponseDto>().pizzas.map { it.toDomain() }

    companion object {
        private const val PIZZAS_ENDPOINT = "https://oursongapp.com/api/pizzas"
    }
}

fun createPizzaHttpClient(): HttpClient =
    HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }
    }
