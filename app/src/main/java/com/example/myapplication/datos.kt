package com.example.myapplication

enum class EstadoMaquina(val texto: String) {
    ESPERANDO("Listo"),
    PREPARANDO("Preparando..."),
    ENTREGADO("¡Café entregado!")
}

data class Cafe(
    val nombre: String,
    val precio: Double
)

data class Pedido(
    val cafe: Cafe? = null,
    val azucar: Boolean? = null,
    val dinero: Double = 0.0
)

object Datos {
    val Cafes = listOf(
        Cafe(nombre = "Latte", precio = 2.50),
        Cafe(nombre = "Solo", precio = 1.20),
        Cafe(nombre = "Leche", precio = 3.00)
    )

    val Estados = EstadoMaquina.entries
}