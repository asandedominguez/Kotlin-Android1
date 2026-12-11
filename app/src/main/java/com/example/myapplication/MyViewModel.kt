package com.example.observador

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.random.Random

class MyViewModel : ViewModel() {
    val saldo: MutableStateFlow<Double> = MutableStateFlow(0.0)

    fun ingresar(cantidad: Double) {
        saldo.value += cantidad
    }

    fun gastar(cantidad: Double) {
        if (saldo.value >= cantidad) {
            saldo.value -= cantidad
        }
    }
}

