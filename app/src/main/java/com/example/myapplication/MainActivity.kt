package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.myapplication.ui.theme.MyApplicationTheme

/**
 * EN CONJUNTO (¿Qué hace este archivo?):
 * Es la puerta de entrada de la aplicación Android. Cuando pulsas el icono de la app
 * en el móvil, Android arranca esta clase, aplica los colores/tipografías del tema,
 * crea el cerebro (MyViewModel) y dibuja la pantalla principal (IU).
 */
class MainActivity : ComponentActivity() {

    // Se ejecuta una sola vez al abrir la aplicación
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite que la app ocupe toda la pantalla hasta los bordes del teléfono
        enableEdgeToEdge()

        // Define qué interfaz gráfica se va a pintar en esta pantalla
        setContent {
            // Aplica la paleta de colores y tipografías de tu proyecto
            MyApplicationTheme {

                // Crea el ViewModel y usa 'remember' para que no se borre ni se reinicie
                // cada vez que la pantalla se redibuje.
                val viewModel = remember { MyViewModel() }

                // Scaffold crea la estructura base de Material Design y calcula 'innerPadding'
                // para que la barra de la hora/batería de arriba no tape nuestro título.
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    // Llamamos a nuestra pantalla principal pasándole el margen seguro y el ViewModel
                    IU(
                        modifier = Modifier.padding(innerPadding),
                        model = viewModel
                    )
                }
            }
        }
    }
}