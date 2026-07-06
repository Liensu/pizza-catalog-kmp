package com.simplesmartsoft.pizza

import com.simplesmartsoft.pizza.data.PizzaDto
import com.simplesmartsoft.pizza.data.PizzaVariantDto
import com.simplesmartsoft.pizza.data.toDomain
import com.simplesmartsoft.pizza.domain.Pizza
import com.simplesmartsoft.pizza.domain.PizzaSize
import com.simplesmartsoft.pizza.domain.PizzaVariant
import com.simplesmartsoft.pizza.domain.calculateTotalPrice
import com.simplesmartsoft.pizza.domain.formatUsd
import com.simplesmartsoft.pizza.domain.initialSize
import com.simplesmartsoft.pizza.domain.priceFor
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedCommonTest {

    @Test
    fun dtoMappingPreservesApiContent() {
        val dto = PizzaDto(
            id = "pepperoni-blast",
            name = "Pepperoni Blast",
            description = "Mozzarella, tomato sauce and pepperoni.",
            imageUrl = "https://oursongapp.com/images/pizzas/pizza_pepperoni_blast.png",
            variants = listOf(
                PizzaVariantDto(size = "S", price = 15.50),
                PizzaVariantDto(size = "M", price = 17.99),
                PizzaVariantDto(size = "L", price = 22.50),
            ),
            defaultSize = "M",
        )

        val pizza = dto.toDomain()

        assertEquals("pepperoni-blast", pizza.id)
        assertEquals("Pepperoni Blast", pizza.name)
        assertEquals(PizzaSize.M, pizza.defaultSize)
        assertEquals(22.50, pizza.priceFor(PizzaSize.L))
    }

    @Test
    fun initialSizeUsesApiDefaultWhenAvailable() {
        val pizza = samplePizza(defaultSize = PizzaSize.L)

        assertEquals(PizzaSize.L, pizza.initialSize())
    }

    @Test
    fun initialSizeFallsBackToMediumVariant() {
        val pizza = samplePizza(defaultSize = null)

        assertEquals(PizzaSize.M, pizza.initialSize())
    }

    @Test
    fun totalPriceNeverUsesQuantityBelowOne() {
        assertEquals(17.99, calculateTotalPrice(unitPrice = 17.99, quantity = 0))
    }

    @Test
    fun priceFormattingRoundsToCents() {
        assertEquals("$35.98", formatUsd(17.99 * 2))
        assertEquals("$15.50", formatUsd(15.5))
    }

    private fun samplePizza(defaultSize: PizzaSize?): Pizza {
        return Pizza(
            id = "midnight-harvest",
            name = "Midnight Harvest",
            description = "Black olives and medley of cheeses.",
            imageUrl = "https://oursongapp.com/images/pizzas/pizza_midnight_harvest.png",
            variants = listOf(
                PizzaVariant(size = PizzaSize.S, price = 14.99),
                PizzaVariant(size = PizzaSize.M, price = 17.99),
                PizzaVariant(size = PizzaSize.L, price = 21.99),
            ),
            defaultSize = defaultSize,
        )
    }
}