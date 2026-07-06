package com.simplesmartsoft.pizza.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simplesmartsoft.pizza.data.PizzaRepository
import com.simplesmartsoft.pizza.data.RemotePizzaRepository
import com.simplesmartsoft.pizza.domain.Pizza
import com.simplesmartsoft.pizza.domain.PizzaSize
import com.simplesmartsoft.pizza.domain.initialSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PizzaCatalogViewModel(
    private val repository: PizzaRepository = RemotePizzaRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow(PizzaCatalogState())
    val state: StateFlow<PizzaCatalogState> = _state.asStateFlow()

    init {
        loadPizzas()
    }

    fun retry() {
        loadPizzas()
    }

    fun selectPizza(index: Int) {
        _state.update { current ->
            val pizza = current.pizzas.getOrNull(index) ?: return@update current
            // Keep the user's size choice across pizzas; fall back only if the new
            // pizza doesn't offer that size.
            val keptSize = if (pizza.variants.any { it.size == current.selectedSize }) {
                current.selectedSize
            } else {
                pizza.initialSize()
            }
            current.copy(
                selectedPizzaIndex = index,
                selectedSize = keptSize,
                quantity = 1,
            )
        }
    }

    fun selectSize(size: PizzaSize) {
        _state.update { current ->
            val pizza = current.selectedPizza ?: return@update current
            if (pizza.variants.none { it.size == size }) current else current.copy(selectedSize = size)
        }
    }

    fun increaseQuantity() {
        _state.update { current ->
            current.copy(quantity = current.quantity + 1)
        }
    }

    fun decreaseQuantity() {
        _state.update { current ->
            current.copy(quantity = (current.quantity - 1).coerceAtLeast(1))
        }
    }

    private fun loadPizzas() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            runCatching { repository.getPizzas() }
                .onSuccess(::applyPizzas)
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Не удалось загрузить каталог пиццы",
                        )
                    }
                }
        }
    }

    private fun applyPizzas(pizzas: List<Pizza>) {
        val firstPizza = pizzas.firstOrNull()
        _state.update {
            it.copy(
                isLoading = false,
                pizzas = pizzas,
                selectedPizzaIndex = 0,
                selectedSize = firstPizza?.initialSize() ?: PizzaSize.M,
                quantity = 1,
                errorMessage = null,
            )
        }
    }
}
