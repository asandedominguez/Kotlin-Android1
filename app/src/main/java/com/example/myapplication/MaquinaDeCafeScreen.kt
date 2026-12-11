package com.example.myapplication

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.CoffeeMachineState.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.observador.MyViewModel

// Indica que esta función dibuja elementos visuales en la pantalla
@Composable
// Función principal que construye toda la pantalla de la máquina de café
fun MaquinaDeCafeScreen(modifier: Modifier = Modifier, model: MyViewModel) {

    // Guarda si el menú desplegable está abierto (true) o cerrado (false)
    var menuAbierto by remember { mutableStateOf(false) }
    // Guarda como texto el dinero que escribe el usuario en la caja
    var dineroTexto by remember { mutableStateOf("") }

    // Leemos los valores directamente del ViewModel
    val currentState = model.currentState
    val bebidaSeleccionada = model.bebidaSeleccionada
    val quiereAzucar = model.quiereAzucar
    val cantidadAzucar = model.cantidadAzucarDeseada
    val stockAzucar = model.stockAzucar
    val saldo = model.saldo

    // La máquina está ocupada si NO está en reposo (E1_Idle)
    val maquinaOcupada = currentState !is E1_Idle
    // Precio de la bebida elegida (o 0.0 si no hay ninguna)
    val precioActual = bebidaSeleccionada?.precio ?: 0.0
    // Comprueba que haya bebida, opción de azúcar y dinero suficiente para pagarla
    val listoParaPreparar = bebidaSeleccionada != null && quiereAzucar != null && saldo >= precioActual

    // Cuando el café se entrega (E9), vacía la caja de texto del dinero
    LaunchedEffect(currentState) {
        if (currentState is E9_RecogidaCafe) {
            dineroTexto = ""
        }
    }

    // Organiza todos los elementos de la pantalla uno debajo del otro (en columna)
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. TÍTULO
        Text(
            text = "Máquina de\ncafé",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 38.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
        )

        // 2. DESPLEGABLE (Conectado a Bebida y model.seleccionarBebida)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !maquinaOcupada) { menuAbierto = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val textoDesplegable = bebidaSeleccionada?.let {
                        "${it.nombre} - ${String.format("%.2f", it.precio)} € (Stock: ${it.cantidad})"
                    } ?: "Selecciona"
                    Text(text = textoDesplegable, fontSize = 18.sp)
                    Text(text = "▼", fontSize = 16.sp)
                }
            }

            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false }
            ) {
                // Recorre todas las bebidas del enum Bebida
                Bebida.entries.forEach { bebida ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${bebida.nombre} (${String.format("%.2f", bebida.precio)} €) - Stock: ${bebida.cantidad}",
                                fontSize = 16.sp
                            )
                        },
                        onClick = {
                            model.seleccionarBebida(bebida)
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ELEMENTO PARA INTRODUCIR DINERO (Actualiza model.saldo)
        OutlinedTextField(
            value = dineroTexto,
            onValueChange = { nuevo ->
                dineroTexto = nuevo
                model.saldo = nuevo.replace(',', '.').toDoubleOrNull() ?: 0.0
            },
            label = { Text("Introduce dinero (€)") },
            singleLine = true,
            enabled = !maquinaOcupada,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(thickness = 1.5.dp)

        // 3. SECCIÓN AZÚCAR (Conectada a model.seleccionarAzucar y stockAzucar)
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "AZÚCAR (Stock: $stockAzucar)",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OpcionAzucar("Sí", quiereAzucar == true, !maquinaOcupada) {
                    model.seleccionarAzucar(true)
                }
                OpcionAzucar("No", quiereAzucar == false, !maquinaOcupada) {
                    model.seleccionarAzucar(false)
                }
            }

            // Si elige "Sí", muestra botones - y + para elegir cucharadas
            if (quiereAzucar == true) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { model.cambiarCantidadAzucar(cantidadAzucar - 1) },
                        enabled = !maquinaOcupada && cantidadAzucar > 1
                    ) { Text("-") }

                    Text(
                        text = "$cantidadAzucar cucharadas",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    OutlinedButton(
                        onClick = { model.cambiarCantidadAzucar(cantidadAzucar + 1) },
                        enabled = !maquinaOcupada && cantidadAzucar < 5
                    ) { Text("+") }
                }
            }
        }

        HorizontalDivider(thickness = 1.5.dp)

        // 4. PREPARAR (Arranca la máquina de estados E1 -> E9)
        Text(
            text = if (maquinaOcupada) "En proceso..." else "Preparar café",
            fontSize = 20.sp,
            color = if (listoParaPreparar && !maquinaOcupada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickable(enabled = listoParaPreparar && !maquinaOcupada) {
                    model.iniciarCicloMaquina()
                }
        )

        HorizontalDivider(thickness = 1.5.dp)

        // 5. ESTADO FINAL (Muestra el mensaje y el nombre del estado E1..E9)
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentState.mensajeUI,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Estado actual: ${currentState::class.simpleName}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Si falta dinero, avisa cuánto falta
            if (!maquinaOcupada && bebidaSeleccionada != null && saldo < precioActual) {
                Text(
                    text = "Faltan ${String.format("%.2f", precioActual - saldo)} €",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun OpcionAzucar(texto: String, marcado: Boolean, habilitado: Boolean, onSeleccionar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable(enabled = habilitado) { onSeleccionar() }
            .padding(vertical = 4.dp)
    ) {
        Checkbox(checked = marcado, enabled = habilitado, onCheckedChange = { onSeleccionar() })
        Text(text = texto, fontSize = 18.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MaquinaDeCafePreview() {
    MyApplicationTheme {
        MaquinaDeCafeScreen(model = MyViewModel())
    }
}