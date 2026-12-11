package com.example.myapplication

enum class Bebida(
    val id: Int,
    val nombre: String,
    val precio: Double,
    var cantidad: Int
) {
    CAFE_SOLO(1, "Café Solo", 1.20, 5),
    CAFE_CON_LECHE(2, "Café con Leche", 1.50, 8),
    NO_CAFE(3, "Sin Stock (Prueba)", 1.80, 0)
}

sealed class CoffeeMachineState(val mensajeUI: String) {
    data object E1_Idle : CoffeeMachineState("Listo")
    data object E2_SeleccionBebida : CoffeeMachineState("Comprobando stock de café...")
    data object E3_BebidaNoDisponible : CoffeeMachineState("Error: No queda stock de esta bebida")
    data object E4_SeleccionAzucar : CoffeeMachineState("Comprobando opción de azúcar...")
    data object E5_PreparacionSinAzucar : CoffeeMachineState("Preparando café solo...")
    data object E6_SeleccionCantidadAzucar : CoffeeMachineState("Comprobando azúcar...")
    data object E7_AzucarNoDisponible : CoffeeMachineState("Error: No hay suficiente azúcar")
    data object E8_PreparacionConAzucar : CoffeeMachineState("Preparando café con azúcar...")
    data class E9_RecogidaCafe(val bebida: Bebida?, val cambio: Double) :
        CoffeeMachineState("¡Toma tu ${bebida?.nombre ?: "café"}! Cambio: ${String.format("%.2f", cambio)} €")
}