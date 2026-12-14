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
import com.example.myapplication.CoffeeMachineState.*
import com.example.myapplication.ui.theme.MyApplicationTheme

/**
 * EN CONJUNTO (¿Qué hace este archivo?):
 * Es la interfaz gráfica (lo que ve y toca el usuario).
 * No toma decisiones de negocio: simplemente lee las variables del ViewModel para
 * mostrarlas en pantalla y le avisa al ViewModel cada vez que el usuario pulsa un botón.
 */
@Composable
fun IU(modifier: Modifier = Modifier, model: MyViewModel) {

    // =========================================================================
    // 1. ESTADOS LOCALES DE LA PANTALLA Y LECTURA DEL VIEWMODEL
    // =========================================================================

    // Controla si la lista desplegable de bebidas está abierta (true) o cerrada (false)
    var menuAbierto by remember { mutableStateOf(false) }

    // Guarda el texto exacto que el usuario escribe en la caja del dinero
    var dineroTexto by remember { mutableStateOf("") }

    // Leemos los datos en tiempo real desde el ViewModel
    val currentState = model.currentState
    val bebidaSeleccionada = model.bebidaSeleccionada
    val quiereAzucar = model.quiereAzucar
    val cantidadAzucar = model.cantidadAzucarDeseada
    val stockAzucar = model.stockAzucar
    val saldo = model.saldo

    // =========================================================================
    // 2. REGLAS VISUALES DERIVADAS (Para bloquear botones o habilitar el inicio)
    // =========================================================================

    // La máquina está ocupada si NO está en reposo (E1_Idle). Sirve para bloquear botones.
    val maquinaOcupada = currentState !is E1_Idle

    // Obtiene el precio de la bebida elegida, o 0.0 si aún no se ha elegido ninguna
    val precioActual = bebidaSeleccionada?.precio ?: 0.0

    // Es true solo si se cumplen las 3 condiciones para poder pulsar "Preparar café"
    val listoParaPreparar = bebidaSeleccionada != null && quiereAzucar != null && saldo >= precioActual

    // Efecto secundario: vigila 'currentState'. Cuando llega a E9 (entrega), limpia la caja de texto.
    LaunchedEffect(currentState) {
        if (currentState is E9_RecogidaCafe) {
            dineroTexto = ""
        }
    }

    // =========================================================================
    // 3. ESTRUCTURA VISUAL DE LA PANTALLA (Columna vertical de arriba a abajo)
    // =========================================================================
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- BLOQUE 1: TÍTULO ---
        Text(
            text = "Máquina de\ncafé",
            style = MaterialTheme.typography.headlineLarge, // Usa el tamaño de título del tema
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
        )

        // --- BLOQUE 2: MENÚ DESPLEGABLE DE BEBIDAS ---
        Box(modifier = Modifier.fillMaxWidth()) {
            // Tarjeta con borde que funciona como botón para abrir el menú
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !maquinaOcupada) { menuAbierto = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Si hay bebida elegida muestra sus datos; si no, muestra "Selecciona"
                    val textoDesplegable = bebidaSeleccionada?.let {
                        "${it.nombre} - ${String.format("%.2f", it.precio)} € (Stock: ${it.cantidad})"
                    } ?: "Selecciona"
                    Text(text = textoDesplegable, style = MaterialTheme.typography.bodyLarge)
                    Text(text = "▼", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Lista flotante que se despliega al pulsar la tarjeta anterior
            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false } // Se cierra si tocas fuera
            ) {
                // Recorre todas las bebidas del enum Bebida y crea una fila por cada una
                Bebida.entries.forEach { bebida ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${bebida.nombre} (${String.format("%.2f", bebida.precio)} €) - Stock: ${bebida.cantidad}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            model.seleccionarBebida(bebida) // Avisa al ViewModel
                            menuAbierto = false             // Cierra el menú
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp)) // Espacio vertical de separación

        // --- BLOQUE 3: CAJA DE TEXTO PARA INTRODUCIR DINERO ---
        OutlinedTextField(
            value = dineroTexto,
            onValueChange = { nuevo ->
                dineroTexto = nuevo
                // Convierte comas en puntos y pasa el texto a número Double (si falla pone 0.0)
                model.saldo = nuevo.replace(',', '.').toDoubleOrNull() ?: 0.0
            },
            label = { Text("Introduce dinero (€)") },
            singleLine = true,
            enabled = !maquinaOcupada, // Se bloquea mientras prepara el café
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), // Teclado numérico
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f)) // Empuja lo siguiente hacia abajo
        HorizontalDivider(thickness = 1.5.dp)   // Línea horizontal separadora

        // --- BLOQUE 4: SECCIÓN DEL AZÚCAR ---
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "AZÚCAR (Stock: $stockAzucar)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Fila con las opciones "Sí" y "No"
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

            // Si el usuario marcó "Sí", aparecen los botones "-" y "+" para las cucharadas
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

        // --- BLOQUE 5: BOTÓN DE ACCIÓN "PREPARAR CAFÉ" ---
        Text(
            text = if (maquinaOcupada) "En proceso..." else "Preparar café",
            style = MaterialTheme.typography.titleMedium,
            // Se ilumina con el color primario solo si está listo para preparar
            color = if (listoParaPreparar && !maquinaOcupada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickable(enabled = listoParaPreparar && !maquinaOcupada) {
                    model.iniciarCicloMaquina() // Arranca la secuencia E1 -> E9
                }
        )

        HorizontalDivider(thickness = 1.5.dp)

        // --- BLOQUE 6: PANEL DE INFORMACIÓN Y ESTADO ACTUAL ---
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mensaje principal del estado actual (ej: "Listo", "Preparando...", "¡Toma tu café!")
            Text(
                text = currentState.mensajeUI,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            // Nombre técnico del estado (ej: "E1_Idle")
            Text(
                text = "Estado actual: ${currentState::class.simpleName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Aviso en rojo si eligió bebida pero aún no ha metido dinero suficiente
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

/**
 * COMPONENTE REUTILIZABLE:
 * Dibuja una casilla de verificación (Checkbox) junto a su texto ("Sí" o "No")
 * para no tener que repetir este bloque de código dos veces arriba.
 */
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

/**
 * VISTA PREVIA:
 * Permite ver cómo queda el diseño en el panel derecho de Android Studio sin ejecutar el emulador.
 */
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun IUPreview() {
    MyApplicationTheme {
        IU(model = MyViewModel())
    }
}