package com.simplesmartsoft.pizza.data

import com.simplesmartsoft.pizza.domain.Pizza
import com.simplesmartsoft.pizza.domain.PizzaSize
import com.simplesmartsoft.pizza.domain.PizzaVariant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PizzasResponseDto(
    val pizzas: List<PizzaDto>,
)

@Serializable
data class PizzaDto(
    val id: String,
    val name: String,
    val description: String,
    @SerialName("image_url")
    val imageUrl: String,
    val variants: List<PizzaVariantDto>,
    @SerialName("default_size")
    val defaultSize: String? = null,
)

@Serializable
data class PizzaVariantDto(
    val size: String,
    val price: Double,
)

fun PizzaDto.toDomain(): Pizza =
    Pizza(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        variants = variants.map { it.toDomain() },
        defaultSize = defaultSize?.let(PizzaSize::fromApi),
    )

fun PizzaVariantDto.toDomain(): PizzaVariant =
    PizzaVariant(
        size = PizzaSize.fromApi(size),
        price = price,
    )
