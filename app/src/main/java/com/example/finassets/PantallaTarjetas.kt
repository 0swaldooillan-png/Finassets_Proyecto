package com.example.finassets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.abs

@Composable
fun PantallaTarjetas(vm: FinanzasViewModel) {
    val tarjetas by vm.tarjetas.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var tarjetaEditando by remember { mutableStateOf<Tarjeta?>(null) }
    var tarjetaAEliminar by remember { mutableStateOf<Tarjeta?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (tarjetas.isEmpty()) {
            Text(
                "Aún no tienes tarjetas.\nToca + para agregar la primera.",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),

            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tarjetas) { tarjeta ->
                val banco = Banco.desde(tarjeta.banco)

                val colorFinal = if (banco.colorTexto == Color.White) {
                    lerp(banco.color, Color.Black, 0.35f)
                } else {
                    lerp(banco.color, Color.White, 0.35f)
                }


                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent,
                        contentColor = banco.colorTexto
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(banco.color, colorFinal)))
                            .padding(start = 20.dp, top = 20.dp, end = 12.dp, bottom = 8.dp)
                    ) {
                        Text(banco.nombre, style = MaterialTheme.typography.labelLarge)
                        Text(tarjeta.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("•••• ${tarjeta.ultimos4}", style = MaterialTheme.typography.bodyMedium)
                        Text(dinero(tarjeta.saldo), style = MaterialTheme.typography.headlineSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            val colorBotones = ButtonDefaults.textButtonColors(contentColor = banco.colorTexto)
                            TextButton(
                                onClick = {
                                    tarjetaEditando = tarjeta
                                    mostrarFormulario = true
                                },
                                colors = colorBotones
                            ) { Text("Editar") }
                            TextButton(
                                onClick = { tarjetaAEliminar = tarjeta },
                                colors = colorBotones
                            ) { Text("Eliminar") }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                tarjetaEditando = null
                mostrarFormulario = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar tarjeta")
        }
    }

    if (mostrarFormulario) {
        DialogoTarjeta(
            inicial = tarjetaEditando,
            onCancelar = {
                mostrarFormulario = false
                tarjetaEditando = null
            },
            onGuardar = { nombre, ultimos4, saldo, banco ->
                val editando = tarjetaEditando
                if (editando == null) {
                    vm.agregarTarjeta(nombre, ultimos4, saldo, banco.name)
                } else {
                    vm.editarTarjeta(
                        editando.copy(nombre = nombre, ultimos4 = ultimos4, saldo = saldo, banco = banco.name)
                    )
                }
                mostrarFormulario = false
                tarjetaEditando = null
            }
        )
    }

    tarjetaAEliminar?.let { tarjeta ->
        AlertDialog(
            onDismissRequest = { tarjetaAEliminar = null },
            title = { Text("¿Eliminar tarjeta?") },
            text = {
                Text(
                    "Se eliminará \"${tarjeta.nombre}\" y todos sus movimientos. " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminarTarjeta(tarjeta.id)
                        tarjetaAEliminar = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { tarjetaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoTarjeta(
    inicial: Tarjeta?,
    onCancelar: () -> Unit,
    onGuardar: (String, String, Double, Banco) -> Unit
) {
    var nombre by remember { mutableStateOf(inicial?.nombre ?: "") }
    var ultimos4 by remember { mutableStateOf(inicial?.ultimos4 ?: "") }
    var saldoTxt by remember {
        mutableStateOf(inicial?.let { String.format(Locale.US, "%.2f", abs(it.saldo)) } ?: "")
    }
    var esDeuda by remember { mutableStateOf((inicial?.saldo ?: 0.0) < 0) }
    var banco by remember { mutableStateOf(Banco.desde(inicial?.banco ?: Banco.OTRO.name)) }
    var menuAbierto by remember { mutableStateOf(false) }

    val saldo = saldoTxt.aNumero()
    val valido = nombre.isNotBlank() && ultimos4.length == 4 && saldo != null && saldo >= 0

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial == null) "Nueva tarjeta" else "Editar tarjeta") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Box {
                    OutlinedButton(
                        onClick = { menuAbierto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(banco.color, CircleShape)
                        )
                        Text("  Banco: ${banco.nombre}")
                    }
                    DropdownMenu(
                        expanded = menuAbierto,
                        onDismissRequest = { menuAbierto = false }
                    ) {
                        Banco.entries.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion.nombre) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(opcion.color, CircleShape)
                                    )
                                },
                                onClick = {
                                    banco = opcion
                                    menuAbierto = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(30) },
                    label = { Text("Nombre (ej. Débito nómina)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ultimos4,
                    onValueChange = { ultimos4 = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Últimos 4 dígitos") },
                    supportingText = { Text("Nunca escribas el número completo ni el CVV") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                CampoNumero(
                    valor = saldoTxt,
                    onCambio = { saldoTxt = it },
                    etiqueta = "Saldo",
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !esDeuda,
                        onClick = { esDeuda = false },
                        label = { Text("Saldo a favor") }
                    )
                    FilterChip(
                        selected = esDeuda,
                        onClick = { esDeuda = true },
                        label = { Text("Deuda") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = {
                    val s = saldo!!
                    val saldoFinal = if (esDeuda && s != 0.0) -s else s
                    onGuardar(nombre.trim(), ultimos4, saldoFinal, banco)
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}