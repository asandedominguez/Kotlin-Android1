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
        // coerceIn(1, 5) evita que el número baje de 1 o suba de 5
        cantidadAzucarDeseada = cantidad.coerceIn(1, 5)
    }


    // =========================================================================
    // 3. MÁQUINA DE ESTADOS (El proceso automático de preparación del café)
    // =========================================================================

    // Se ejecuta al pulsar "Preparar café"
    fun iniciarCicloMaquina() {
        // Guardamos una referencia local a la bebida para trabajar seguros con ella
        val bebida = bebidaSeleccionada

        // Filtro de seguridad: solo arranca si hay bebida, opción de azúcar y dinero suficiente
        if (bebida != null && quiereAzucar != null && saldo >= bebida.precio) {

            // viewModelScope.launch abre un hilo secundario (corrutina) para poder usar delay()
            // y hacer pausas sin congelar la pantalla del móvil.
            viewModelScope.launch {

                // --- PASO 1: COMPROBAR STOCK DE CAFÉ ---
                currentState = E2_SeleccionBebida
                delay(1000) // Espera 1 segundo simulando que comprueba la máquina

                if (bebida.cantidad <= 0) {
                    // CAMINO DE ERROR 1: No quedan unidades de esa bebida
                    currentState = E3_BebidaNoDisponible
                    delay(2000)            // Muestra el error 2 segundos
                    currentState = E1_Idle // Vuelve al estado inicial sin cobrar dinero
                } else {
                    // HAY STOCK DE CAFÉ: Reservamos 1 unidad y pasamos al siguiente paso
                    bebida.cantidad--
                    currentState = E4_SeleccionAzucar
                    delay(1000)

                    if (quiereAzucar == false) {
                        // --- CAMINO A: PREPARACIÓN SIN AZÚCAR ---
                        currentState = E5_PreparacionSinAzucar
                        delay(2000) // Simula el tiempo preparando el café

                        // --- PASO FINAL (E9): ENTREGA Y VUELTAS ---
                        val cambio = saldo - bebida.precio // Calcula lo que sobra
                        saldo = 0.0                        // Resetea el dinero de la máquina
                        currentState = E9_RecogidaCafe(bebida, cambio) // Muestra mensaje final
                        delay(3000)                        // Deja el mensaje 3 segundos
                        currentState = E1_Idle             // Vuelve a quedar lista para otro cliente
                    } else {
                        // --- CAMINO B: PREPARACIÓN CON AZÚCAR ---
                        currentState = E6_SeleccionCantidadAzucar
                        delay(1000)

                        if (stockAzucar < cantidadAzucarDeseada) {
                            // CAMINO DE ERROR 2: No hay azúcar suficiente para las cucharadas pedidas
                            currentState = E7_AzucarNoDisponible
                            bebida.cantidad++      // Devolvemos al stock el café que habíamos reservado
                            delay(2000)            // Muestra el error 2 segundos
                            currentState = E1_Idle // Vuelve al reposo sin cobrar
                        } else {
                            // HAY AZÚCAR SUFICIENTE: Descontamos las cucharadas y preparamos
                            stockAzucar -= cantidadAzucarDeseada
                            currentState = E8_PreparacionConAzucar
                            delay(2000) // Simula el tiempo preparando el café con azúcar

                            // --- PASO FINAL (E9): ENTREGA Y VUELTAS ---
                            val cambio = saldo - bebida.precio
                            saldo = 0.0
                            currentState = E9_RecogidaCafe(bebida, cambio)
                            delay(3000)
                            currentState = E1_Idle
                        }
                    }
                }
            }
        }
    }
}