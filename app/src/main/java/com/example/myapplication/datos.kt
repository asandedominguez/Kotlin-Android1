package com.example.myapplication

/**
 * EN CONJUNTO (¿Qué hace este archivo?):
 * Es el "diccionario" de la aplicación. Aquí definimos los datos fijos (qué bebidas existen)
 * y todos los estados posibles por los que puede pasar la máquina de café (desde el reposo
 * hasta la entrega del producto). No tiene lógica ni dibuja nada; solo define estructuras.
 */

// =========================================================================
// 1. CATÁLOGO DE BEBIDAS (Enum)
// Un 'enum class' sirve para definir una lista cerrada de opciones fijas.
// =========================================================================
enum class Bebida(
    val id: Int,          // Identificador numérico único de la bebida (val = no cambia)
    val nombre: String,   // Nombre que verá el usuario en pantalla
    val precio: Double,   // Precio en euros
    var cantidad: Int     // Stock disponible en la máquina (var = sí cambia al gastar cafés)
) {
    // Cada línea es una bebida disponible con sus valores iniciales:
    CAFE_SOLO(1, "Café Solo", 1.20, 5),
    CAFE_CON_LECHE(2, "Café con Leche", 1.50, 8),
    NO_CAFE(3, "Sin Stock (Prueba)", 1.80, 0) // Bebida con 0 unidades para probar errores
}

// =========================================================================
// 2. ESTADOS DE LA MÁQUINA (Sealed Class)
// Una 'sealed class' (clase sellada) define todos los pasos posibles de la máquina.
// Cada estado lleva dentro el texto ('mensajeUI') que se mostrará en pantalla.
// =========================================================================
sealed class CoffeeMachineState(val estado: String,val mensajeUI: String) {

    // 'data object' se usa para estados que no necesitan guardar datos extra, solo el mensaje:
    data object E1_Idle : CoffeeMachineState("E1_Idle","Listo")
    data object E2_SeleccionBebida : CoffeeMachineState("E2_SeleccionBebida","Comprobando stock de café...")
    data object E3_BebidaNoDisponible : CoffeeMachineState("E3_BebidaNoDisponible","Error: No queda stock de esta bebida")
    data object E4_SeleccionAzucar : CoffeeMachineState("E4_SeleccionAzucar","Comprobando opción de azúcar...")
    data object E5_PreparacionSinAzucar : CoffeeMachineState("E5_PreparacionSinAzucar","Preparando café solo...")
    data object E6_SeleccionCantidadAzucar : CoffeeMachineState("E6_SeleccionCantidadAzucar","Comprobando azúcar...")
    data object E7_AzucarNoDisponible : CoffeeMachineState("E7_AzucarNoDisponible","Error: No hay suficiente azúcar")
    data object E8_PreparacionConAzucar : CoffeeMachineState("E8_PreparacionConAzucar","Preparando café con azúcar...")

    // 'data class' se usa porque este estado SÍ necesita recibir datos variables:
    // la bebida preparada y el cambio en euros para construir el mensaje final dinámicamente.
    data class E9_RecogidaCafe(val bebida: Bebida?, val cambio: Double) :
        CoffeeMachineState("E9_RecogidaCafe","¡Toma tu ${bebida?.nombre ?: "café"}! Cambio: ${String.format("%.2f", cambio)} €")
}