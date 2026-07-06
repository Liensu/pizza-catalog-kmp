package com.simplesmartsoft.pizza.domain

import kotlin.math.roundToLong

data class Pizza(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val variants: List<PizzaVariant>,
    val defaultSize: PizzaSize?,
)

data class PizzaVariant(
    val size: PizzaSize,
    val price: Double,
)

enum class PizzaSize {
    S,
    M,
    L;

    companion object {
        fun fromApi(value: String): PizzaSize =
            entries.firstOrNull { it.name == value.uppercase() } ?: M
    }
}

fun Pizza.initialSize(): PizzaSize =
    defaultSize ?: variants.firstOrNull { it.size == PizzaSize.M }?.size ?: variants.first().size

fun Pizza.priceFor(size: PizzaSize): Double =
    variants.firstOrNull { it.size == size }?.price ?: variants.first().price

fun calculateTotalPrice(unitPrice: Double, quantity: Int): Double =
    unitPrice * quantity.coerceAtLeast(1)

fun formatUsd(amount: Double): String {
    val cents = (amount * 100).roundToLong()
    val dollars = cents / 100
    val centsPart = (cents % 100).toString().padStart(2, '0')
    return "$$dollars.$centsPart"
}
