package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.CoffeeMachineState.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * EN CONJUNTO (¿Qué hace esta clase?):
 * MyViewModel es el "cerebro" de la máquina de café.
 * Guarda toda la memoria de la máquina (qué bebida se eligió, cuánto dinero hay,
 * cuánto azúcar queda y en qué paso del proceso está) y controla las transiciones
 * de estados (E1 -> E9) sin que la pantalla (IU) tenga que preocuparse por la lógica.
 */
class MyViewModel : ViewModel() {

    // =========================================================================
    // 1. VARIABLES DE ESTADO (La memoria reactiva de la máquina)
    // Usamos "mutableStateOf" para que, cada vez que cambie un valor aquí,
    // la pantalla (IU) se redibuje automáticamente con el dato nuevo.
    // =========================================================================

    // Guarda en qué paso exacto está la máquina ahora mismo (empieza en reposo: E1_Idle)
    var currentState by mutableStateOf<CoffeeMachineState>(E1_Idle)

    // Guarda la bebida elegida en el desplegable (es null al principio porque no hay nada elegido)
    var bebidaSeleccionada by mutableStateOf<Bebida?>(null)

    // Guarda si el usuario marcó "Sí" (true), "No" (false) o aún no ha tocado nada (null)
    var quiereAzucar by mutableStateOf<Boolean?>(null)

    // Guarda cuántas cucharadas quiere el usuario (por defecto 1)
    var cantidadAzucarDeseada by mutableIntStateOf(1)

    // Inventario total de azúcar disponible en la máquina (empieza con 5 cucharadas)
    var stockAzucar by mutableIntStateOf(5)

    // Dinero actual introducido por el usuario en euros
    var saldo by mutableDoubleStateOf(0.0)


    // =========================================================================
    // 2. ACCIONES DEL USUARIO (Funciones que llama la pantalla al tocar botones)
    // =========================================================================

    // Se ejecuta al elegir una bebida en el menú desplegable
    fun seleccionarBebida(bebida: Bebida) {
        bebidaSeleccionada = bebida // Guardamos la bebida elegida
        currentState = E1_Idle      // Aseguramos que la máquina esté lista en reposo
    }

    // Se ejecuta al marcar el checkbox de "Sí" o "No" en el azúcar
    fun seleccionarAzucar(quiere: Boolean) {
        quiereAzucar = quiere
        // Si elige "Sí", ponemos 1 cucharada por defecto; si elige "No", ponemos 0
        cantidadAzucarDeseada = if (quiere) 1 else 0
    }

    // Se ejecuta al pulsar los botones "-" o "+" de las cucharadas
    fun cambiarCantidadAzucar(cantidad: Int) {
        if (cantidad < 1) {
            cantidadAzucarDeseada = 1
        } else if (cantidad > 5) {
            cantidadAzucarDeseada = 5
        } else {
            cantidadAzucarDeseada = cantidad
        }
    }


    // =========================================================================
    // 3. MÁQUINA DE ESTADOS (El proceso automático de preparación del café)
    // =========================================================================

    // Se ejecuta al pulsar "Preparar café"
    fun iniciarCicloMaquina() {
        val bebida = bebidaSeleccionada

        if (bebida != null && quiereAzucar != null && saldo >= bebida.precio) {
            if (bebida.cantidad <= 0) {
                currentState = E3_BebidaNoDisponible
            } else {
                bebida.cantidad--
                if (quiereAzucar == false) {
                    val cambio = saldo - bebida.precio
                    saldo = 0.0
                    currentState = E9_RecogidaCafe(bebida, cambio)
                } else {
                    if (stockAzucar < cantidadAzucarDeseada) {
                        currentState = E7_AzucarNoDisponible
                        bebida.cantidad++
                    } else {
                        stockAzucar -= cantidadAzucarDeseada
                        val cambio = saldo - bebida.precio
                        saldo = 0.0
                        currentState = E9_RecogidaCafe(bebida, cambio)
                    }
                }
            }
        }
    }
}