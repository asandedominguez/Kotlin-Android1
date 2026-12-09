package com.example.myapplication

// 1. Molde para representar cada tipo de café disponible
data class Cafe(
    val nombre: String,
    val precio: Double
)

// 2. Molde para guardar el pedido actual del usuario
data class PedidoCafe(
    val cafe: Cafe? = null,
    val conAzucar: Boolean? = null, // true = con azúcar, false = sin azúcar, null = sin elegir
    val dineroIntroducido: Double = 0.0
)

// 3. Objeto con los datos fijos de la máquina (catálogo)
object DatosMaquina {
    val listaCafes = listOf(
        Cafe(nombre = "Latte", precio = 1.50),
        Cafe(nombre = "Solo", precio = 1.00),
        Cafe(nombre = "Leche", precio = 1.20)
    )
}
