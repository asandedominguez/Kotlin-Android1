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
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MaquinaDeCafeScreen(modifier: Modifier = Modifier) {
    var menuAbierto by remember { mutableStateOf(false) }
    var tipoCafe by remember { mutableStateOf("") }
    var azucar by remember { mutableStateOf("") }
    var dinero by remember { mutableStateOf("") }
    var preparando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val cantidadDinero = dinero.toDoubleOrNull() ?: 0.0
    val listoParaPreparar = tipoCafe.isNotEmpty() && azucar.isNotEmpty() && cantidadDinero > 0.0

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

        // 2. DESPLEGABLE
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().clickable { menuAbierto = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = tipoCafe.ifEmpty { "Selecciona" }, fontSize = 18.sp)
                    Text(text = "▼", fontSize = 16.sp)
                }
            }

            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false }
            ) {
                listOf("Latte", "Solo", "Leche").forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion, fontSize = 16.sp) },
                        onClick = {
                            tipoCafe = opcion
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ELEMENTO PARA INTRODUCIR DINERO
        OutlinedTextField(
            value = dinero,
            onValueChange = { dinero = it },
            label = { Text("Introduce dinero (€)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(thickness = 1.5.dp)

        // 3. SECCIÓN AZÚCAR
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "AZÚCAR",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OpcionAzucar("Sí", azucar == "con azúcar") { azucar = "con azúcar" }
            OpcionAzucar("No", azucar == "sin azúcar") { azucar = "sin azúcar" }
        }

        HorizontalDivider(thickness = 1.5.dp)

        // 4. PREPARAR
        Text(
            text = if (preparando) "Preparando..." else "Preparar café",
            fontSize = 20.sp,
            color = if (preparando) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickable(enabled = listoParaPreparar && !preparando) {
                    scope.launch {
                        preparando = true
                        delay(3000)
                        preparando = false
                    }
                }
        )

        HorizontalDivider(thickness = 1.5.dp)

        // 5. ESTADO FINAL
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (preparando) "..." else "Listo",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            if (listoParaPreparar && !preparando) {
                Text(
                    text = "$tipoCafe $azucar (${String.format("%.2f", cantidadDinero)} €)",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OpcionAzucar(texto: String, marcado: Boolean, onSeleccionar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onSeleccionar() }.padding(vertical = 4.dp)
    ) {
        Checkbox(checked = marcado, onCheckedChange = { onSeleccionar() })
        Text(text = texto, fontSize = 18.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MaquinaDeCafePreview() {
    MyApplicationTheme {
        MaquinaDeCafeScreen()
    }
}
