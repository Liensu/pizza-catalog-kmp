package com.simplesmartsoft.pizza.presentation

import com.simplesmartsoft.pizza.domain.Pizza
import com.simplesmartsoft.pizza.domain.PizzaSize
import com.simplesmartsoft.pizza.domain.calculateTotalPrice
import com.simplesmartsoft.pizza.domain.formatUsd
import com.simplesmartsoft.pizza.domain.priceFor

data class PizzaCatalogState(
    val isLoading: Boolean = true,
    val pizzas: List<Pizza> = emptyList(),
    val selectedPizzaIndex: Int = 0,
    val selectedSize: PizzaSize = PizzaSize.M,
    val quantity: Int = 1,
    val errorMessage: String? = null,
) {
    val selectedPizza: Pizza?
        get() = pizzas.getOrNull(selectedPizzaIndex)

    val unitPrice: Double
        get() = selectedPizza?.priceFor(selectedSize) ?: 0.0

    val totalPrice: Double
        get() = calculateTotalPrice(unitPrice, quantity)

    val formattedTotalPrice: String
        get() = formatUsd(totalPrice)
}
