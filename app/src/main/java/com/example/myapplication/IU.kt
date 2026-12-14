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

@Composable
fun IU(modifier: Modifier = Modifier, model: MyViewModel) {

    var menuAbierto by remember { mutableStateOf(false) }
    var dineroTexto by remember { mutableStateOf("") }

    val currentState = model.currentState
    val bebidaSeleccionada = model.bebidaSeleccionada
    val quiereAzucar = model.quiereAzucar
    val cantidadAzucar = model.cantidadAzucarDeseada
    val stockAzucar = model.stockAzucar
    val saldo = model.saldo

    val maquinaOcupada = currentState !is E1_Idle
    val precioActual = bebidaSeleccionada?.precio ?: 0.0
    val listoParaPreparar = bebidaSeleccionada != null && quiereAzucar != null && saldo >= precioActual

    // Cuando el café se entrega (E9), vacía la caja de texto del dinero
    LaunchedEffect(currentState) {
        if (currentState is E9_RecogidaCafe) {
            dineroTexto = ""
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. TÍTULO
        Text(
            text = "Máquina de\ncafé",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
        )

        // 2. DESPLEGABLE DE BEBIDAS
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
                    Text(text = textoDesplegable, style = MaterialTheme.typography.bodyLarge)
                    Text(text = "▼", style = MaterialTheme.typography.bodyMedium)
                }
            }

            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false }
            ) {
                Bebida.entries.forEach { bebida ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${bebida.nombre} (${String.format("%.2f", bebida.precio)} €) - Stock: ${bebida.cantidad}",
                                style = MaterialTheme.typography.bodyMedium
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

        // CAMPO PARA INTRODUCIR DINERO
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

        // 3. SECCIÓN AZÚCAR
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "AZÚCAR (Stock: $stockAzucar)",
                style = MaterialTheme.typography.titleMedium,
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
                        style = MaterialTheme.typography.bodyMedium,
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

        // 4. BOTÓN DE PREPARAR
        Text(
            text = if (maquinaOcupada) "En proceso..." else "Preparar café",
            style = MaterialTheme.typography.titleMedium,
            color = if (listoParaPreparar && !maquinaOcupada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickable(enabled = listoParaPreparar && !maquinaOcupada) {
                    model.iniciarCicloMaquina()
                }
        )

        HorizontalDivider(thickness = 1.5.dp)

        // 5. ESTADO DE LA MÁQUINA
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentState.mensajeUI,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Estado actual: ${currentState::class.simpleName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!maquinaOcupada && bebidaSeleccionada != null && saldo < precioActual) {
                Text(
                    text = "Faltan ${String.format("%.2f", precioActual - saldo)} €",
                    style = MaterialTheme.typography.bodySmall,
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
        Text(text = texto, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun IUPreview() {
    MyApplicationTheme {
        IU(model = MyViewModel())
    }
}