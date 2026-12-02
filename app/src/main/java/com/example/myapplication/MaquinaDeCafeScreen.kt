package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.observador.MyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Indica que esta función dibuja elementos visuales en la pantalla
@Composable
// Función principal que construye toda la pantalla de la máquina de café
fun MaquinaDeCafeScreen(modifier: Modifier = Modifier) {
    val model: MyViewModel = MyViewModel()

    // Guarda si el menú desplegable está abierto (true) o cerrado (false)
    var menuAbierto by remember { mutableStateOf(false) }
    // Guarda el tipo de café elegido ("Latte", "Solo", "Leche" o vacío)
    var tipoCafe by remember { mutableStateOf("") }
    // Guarda si se eligió "con azúcar", "sin azúcar" o nada aún
    var azucar by remember { mutableStateOf("") }
    // Guarda como texto el dinero que escribe el usuario
    var dinero by remember { mutableStateOf("") }
    // Guarda si la máquina está preparando el café en este momento
    var preparando by remember { mutableStateOf(false) }

    // Crea un controlador para ejecutar tareas con espera de tiempo (temporizador)
    val scope = rememberCoroutineScope()
    // Convierte el texto del dinero a número decimal; si no es válido, pone 0.0
    val cantidadDinero = dinero.toDoubleOrNull() ?: 0.0
    // Comprueba que haya café elegido, opción de azúcar y dinero mayor a 0
    val listoParaPreparar = tipoCafe.isNotEmpty() && azucar.isNotEmpty() && cantidadDinero > 0.0

    class MainActivity: ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()
            setContent {
                (model)
            }
        }
    }

    // Organiza todos los elementos de la pantalla uno debajo del otro (en columna)
    Column(
        // Ocupa toda la pantalla y deja un margen interior de 24dp en los bordes
        modifier = modifier.fillMaxSize().padding(24.dp),
        // Centra todos los elementos horizontalmente
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. TÍTULO
        // Muestra el texto principal en la parte superior
        Text(
            // El texto a mostrar (\n hace un salto de línea)
            text = "Máquina de\ncafé",
            // Tamaño grande de letra
            fontSize = 32.sp,
            // Pone la letra en negrita
            fontWeight = FontWeight.Bold,
            // Centra el texto dentro de su espacio
            textAlign = TextAlign.Center,
            // Espacio vertical entre la línea "Máquina de" y "café"
            lineHeight = 38.sp,
            // Margen de 16dp por arriba y 24dp por abajo
            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
        )

        // 2. DESPLEGABLE
        // Contenedor que permite que el menú desplegable flote encima de otros elementos
        Box(modifier = Modifier.fillMaxWidth()) {
            // Tarjeta con borde que hace de botón para abrir el menú
            OutlinedCard(
                // Ocupa todo el ancho y al pulsarla cambia 'menuAbierto' a true
                modifier = Modifier.fillMaxWidth().clickable { menuAbierto = true }
            ) {
                // Organiza los textos de la tarjeta uno al lado del otro (en fila)
                Row(
                    // Ocupa todo el ancho y deja un espacio interior de 16dp
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    // Separa los dos textos: uno a la izquierda y otro a la derecha
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Muestra el café elegido o "Selecciona" si aún no hay ninguno
                    Text(text = tipoCafe.ifEmpty { "Selecciona" }, fontSize = 18.sp)
                    // Muestra el icono de una flecha hacia abajo
                    Text(text = "▼", fontSize = 16.sp)
                }
            }

            // Menú flotante con la lista de cafés
            DropdownMenu(
                // Se muestra solo si 'menuAbierto' es true
                expanded = menuAbierto,
                // Si el usuario pulsa fuera del menú, se cierra ('menuAbierto' = false)
                onDismissRequest = { menuAbierto = false }
            ) {
                // Recorre la lista de opciones para crear un botón por cada café
                listOf("Latte", "Solo", "Leche").forEach { opcion ->
                    // Cada opción individual dentro de la lista desplegable
                    DropdownMenuItem(
                        // Texto que muestra el nombre del café
                        text = { Text(opcion, fontSize = 16.sp) },
                        // Acción al pulsar una opción
                        onClick = {
                            // Guarda el café seleccionado
                            tipoCafe = opcion
                            // Cierra el menú desplegable
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        // Espacio vacío vertical de 16dp para separar bloques
        Spacer(modifier = Modifier.height(16.dp))

        // ELEMENTO PARA INTRODUCIR DINERO
        // Caja de texto con borde donde el usuario escribe el importe
        OutlinedTextField(
            // Muestra el texto guardado en la variable 'dinero'
            value = dinero,
            // Cada vez que el usuario escribe o borra, actualiza la variable 'dinero'
            onValueChange = { dinero = it },
            // Texto flotante que indica qué debe escribir el usuario
            label = { Text("Introduce dinero (€)") },
            // Impide que el texto ocupe más de una línea
            singleLine = true,
            // Abre el teclado numérico con punto/coma decimal en el móvil
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            // Hace que la caja ocupe todo el ancho disponible
            modifier = Modifier.fillMaxWidth()
        )

        // Espacio flexible que empuja todo lo siguiente hacia la parte inferior
        Spacer(modifier = Modifier.weight(1f))
        // Dibuja una línea horizontal separadora
        HorizontalDivider(thickness = 1.5.dp)

        // 3. SECCIÓN AZÚCAR
        // Agrupa en columna el título y las casillas de azúcar con margen arriba y abajo
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            // Título de la sección
            Text(
                text = "AZÚCAR",
                fontSize = 20.sp,
                // Letra seminegrita
                fontWeight = FontWeight.SemiBold,
                // Centra solo este texto horizontalmente dentro de la columna
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            // Pequeño espacio vertical de 8dp
            Spacer(modifier = Modifier.height(8.dp))

            // Dibuja la fila con casilla para "Sí"; si se pulsa, guarda "con azúcar"
            OpcionAzucar("Sí", azucar == "con azúcar") { azucar = "con azúcar" }
            // Dibuja la fila con casilla para "No"; si se pulsa, guarda "sin azúcar"
            OpcionAzucar("No", azucar == "sin azúcar") { azucar = "sin azúcar" }
        }

        // Dibuja otra línea horizontal separadora
        HorizontalDivider(thickness = 1.5.dp)

        // 4. PREPARAR
        // Texto que funciona como botón de inicio
        Text(
            // Cambia el mensaje según si está preparando o esperando
            text = if (preparando) "Preparando..." else "Preparar café",
            fontSize = 20.sp,
            // Cambia el color del texto cuando está preparando para destacarlo
            color = if (preparando) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                // Espacio arriba y abajo de 16dp
                .padding(vertical = 16.dp)
                // Solo permite hacer clic si todo está listo y no está ya preparando
                .clickable(enabled = listoParaPreparar && !preparando) {
                    // Inicia una tarea en segundo plano para no congelar la pantalla
                    scope.launch {
                        // Activa el estado "preparando"
                        preparando = true
                        // Espera 3000 milisegundos (3 segundos) simulando que hace el café
                        delay(3000)
                        // Termina la preparación
                        preparando = false
                    }
                }
        )

        // Dibuja la última línea horizontal separadora
        HorizontalDivider(thickness = 1.5.dp)

        // 5. ESTADO FINAL
        // Columna para mostrar el estado actual y el resumen del pedido
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Muestra "..." mientras trabaja o "Listo" cuando está libre/terminado
            Text(
                text = if (preparando) "..." else "Listo",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            // Si todos los datos están rellenos y ya no está preparando, muestra el resumen
            if (listoParaPreparar && !preparando) {
                Text(
                    // Une el café, el azúcar y el dinero formateado a 2 decimales (ej: 1.50 €)
                    text = "$tipoCafe $azucar (${String.format("%.2f", cantidadDinero)} €)",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Indica que esta función reutilizable también dibuja interfaz visual
@Composable
// Función auxiliar para crear una casilla de verificación (Checkbox) junto a su texto
private fun OpcionAzucar(texto: String, marcado: Boolean, onSeleccionar: () -> Unit) {
    // Coloca la casilla y el texto en horizontal (uno al lado del otro)
    Row(
        // Alinea verticalmente el centro de la casilla con el centro del texto
        verticalAlignment = Alignment.CenterVertically,
        // Permite pulsar en toda la fila (no solo en el cuadrito) y da margen vertical
        modifier = Modifier.clickable { onSeleccionar() }.padding(vertical = 4.dp)
    ) {
        // Dibuja el cuadro de verificación marcado o desmarcado según la variable 'marcado'
        Checkbox(checked = marcado, onCheckedChange = { onSeleccionar() })
        // Dibuja el texto ("Sí" o "No") al lado de la casilla
        Text(text = texto, fontSize = 18.sp)
    }
}

// Permite ver una vista previa de la pantalla dentro de Android Studio sin abrir un móvil
@Preview(showBackground = true, showSystemUi = true)
@Composable
// Función que carga el tema visual de la app y muestra la pantalla de la máquina
fun MaquinaDeCafePreview() {
    MyApplicationTheme {
        MaquinaDeCafeScreen()
    }
}