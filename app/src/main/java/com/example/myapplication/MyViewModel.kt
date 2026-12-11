package com.example.observador

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.Bebida
import com.example.myapplication.CoffeeMachineState
import com.example.myapplication.CoffeeMachineState.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MyViewModel : ViewModel() {

    var currentState by mutableStateOf<CoffeeMachineState>(E1_Idle)
    var bebidaSeleccionada by mutableStateOf<Bebida?>(null)
    var quiereAzucar by mutableStateOf<Boolean?>(null)
    var cantidadAzucarDeseada by mutableIntStateOf(1)
    var stockAzucar by mutableIntStateOf(5)
    var saldo by mutableDoubleStateOf(0.0)

    fun seleccionarBebida(bebida: Bebida) {
        bebidaSeleccionada = bebida
        currentState = E1_Idle
    }

    fun seleccionarAzucar(quiere: Boolean) {
        quiereAzucar = quiere
        cantidadAzucarDeseada = if (quiere) 1 else 0
    }

    fun cambiarCantidadAzucar(cantidad: Int) {
        cantidadAzucarDeseada = cantidad.coerceIn(1, 5)
    }

    fun iniciarCicloMaquina() {
        val bebida = bebidaSeleccionada

        // Comprobamos antes de empezar que haya bebida, elección de azúcar y dinero suficiente
        if (bebida != null && quiereAzucar != null && saldo >= bebida.precio) {
            viewModelScope.launch {
                // E2: Comprobar stock de café
                currentState = E2_SeleccionBebida
                delay(1000)

                if (bebida.cantidad <= 0) {
                    // CAMINO DE ERROR 1: No queda café
                    currentState = E3_BebidaNoDisponible
                    delay(2000)
                    currentState = E1_Idle
                } else {
                    // HAY CAFÉ: Descontamos 1 y pasamos al azúcar
                    bebida.cantidad--
                    currentState = E4_SeleccionAzucar
                    delay(1000)

                    if (quiereAzucar == false) {
                        // CAMINO A: Sin azúcar
                        currentState = E5_PreparacionSinAzucar
                        delay(2000)

                        // E9: Entregar y calcular cambio
                        val cambio = saldo - bebida.precio
                        saldo = 0.0
                        currentState = E9_RecogidaCafe(bebida, cambio)
                        delay(3000)
                        currentState = E1_Idle
                    } else {
                        // CAMINO B: Con azúcar
                        currentState = E6_SeleccionCantidadAzucar
                        delay(1000)

                        if (stockAzucar < cantidadAzucarDeseada) {
                            // CAMINO DE ERROR 2: No queda suficiente azúcar
                            currentState = E7_AzucarNoDisponible
                            bebida.cantidad++ // Devuelve el café reservado
                            delay(2000)
                            currentState = E1_Idle
                        } else {
                            // HAY AZÚCAR: Descontamos y preparamos
                            stockAzucar -= cantidadAzucarDeseada
                            currentState = E8_PreparacionConAzucar
                            delay(2000)

                            // E9: Entregar y calcular cambio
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