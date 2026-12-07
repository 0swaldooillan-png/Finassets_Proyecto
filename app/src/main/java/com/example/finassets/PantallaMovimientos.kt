package com.example.finassets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
fun PantallaMovimientos(vm: FinanzasViewModel) {
    val movimientos by vm.movimientos.collectAsState()
    val tarjetas by vm.tarjetas.collectAsState()

    var mostrarDialogo by remember { mutableStateOf(false) }
    var movEditando by remember { mutableStateOf<Movimiento?>(null) }
    var movAEliminar by remember { mutableStateOf<Movimiento?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (movimientos.isEmpty()) {
            Text(
                "Aún no tienes movimientos.\nToca + para registrar el primero.",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (movimientos.isNotEmpty()) {
                item {
                    Text(
                        "Toca un movimiento para editarlo o eliminarlo",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            items(movimientos) { mov ->
                FilaMovimiento(
                    mov = mov,
                    onClick = {
                        movEditando = mov
                        mostrarDialogo = true
                    }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                movEditando = null
                mostrarDialogo = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar movimiento")
        }
    }

    if (mostrarDialogo && tarjetas.isNotEmpty()) {
        DialogoMovimiento(
            inicial = movEditando,
            tarjetas = tarjetas,
            onCancelar = {
                mostrarDialogo = false
                movEditando = null
            },
            onGuardar = { descripcion, monto, tarjetaId, categoria ->
                val editando = movEditando
                if (editando == null) {
                    vm.agregarMovimiento(descripcion, monto, tarjetaId, categoria.name)
                } else {
                    vm.editarMovimiento(editando, descripcion, monto, tarjetaId, categoria.name)
                }
                mostrarDialogo = false
                movEditando = null
            },
            onEliminar = {

                movAEliminar = movEditando
                mostrarDialogo = false
                movEditando = null
            }
        )
    }

    movAEliminar?.let { mov ->
        AlertDialog(
            onDismissRequest = { movAEliminar = null },
            title = { Text("¿Eliminar movimiento?") },
            text = {
                Text(
                    "Se eliminará \"${mov.descripcion}\" (${dinero(mov.monto)}) y se " +
                            "ajustará el saldo de la tarjeta. Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminarMovimiento(mov)
                        movAEliminar = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { movAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoMovimiento(
    inicial: Movimiento?,
    tarjetas: List<Tarjeta>,
    onCancelar: () -> Unit,
    onGuardar: (String, Double, Int, Categoria) -> Unit,
    onEliminar: () -> Unit
) {
    var descripcion by remember { mutableStateOf(inicial?.descripcion ?: "") }
    var montoTexto by remember {
        mutableStateOf(inicial?.let { String.format(Locale.US, "%.2f", abs(it.monto)) } ?: "")
    }
    var esGasto by remember { mutableStateOf(inicial?.let { it.monto < 0 } ?: true) }
    var tarjetaId by remember { mutableStateOf(inicial?.tarjetaId ?: tarjetas.first().id) }
    var categoria by remember {
        mutableStateOf(
            Categoria.desde(inicial?.categoria ?: "OTROS").let { c ->

                if (c.esIngreso == !esGasto) c else Categoria.porDefecto(esGasto)
            }
        )
    }
    var menuCategoriaAbierto by remember { mutableStateOf(false) }

    val monto = montoTexto.aNumero()
    val valido = descripcion.isNotBlank() && monto != null && monto > 0

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial == null) "Nuevo movimiento" else "Editar movimiento") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = montoTexto,
                    onValueChange = { montoTexto = it },
                    label = { Text("Monto") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tipo", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = esGasto,
                        onClick = {
                            if (!esGasto) {
                                esGasto = true
                                categoria = Categoria.porDefecto(true)
                            }
                        },
                        label = { Text("Gasto") }
                    )
                    FilterChip(
                        selected = !esGasto,
                        onClick = {
                            if (esGasto) {
                                esGasto = false
                                categoria = Categoria.porDefecto(false)
                            }
                        },
                        label = { Text("Ingreso") }
                    )
                }

                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(
                        onClick = { menuCategoriaAbierto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(categoria.nombre) }
                    DropdownMenu(
                        expanded = menuCategoriaAbierto,
                        onDismissRequest = { menuCategoriaAbierto = false }
                    ) {
                        Categoria.deTipo(esGasto).forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion.nombre) },
                                onClick = {
                                    categoria = opcion
                                    menuCategoriaAbierto = false
                                }
                            )
                        }
                    }
                }

                Text("Tarjeta", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    tarjetas.forEach { t ->
                        FilterChip(
                            selected = tarjetaId == t.id,
                            onClick = { tarjetaId = t.id },
                            label = { Text("${t.nombre} •••• ${t.ultimos4}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = {

                    val valor = if (esGasto) -monto!! else monto!!
                    onGuardar(descripcion.trim(), valor, tarjetaId, categoria)
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            Row {
                if (inicial != null) {
                    TextButton(
                        onClick = onEliminar,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) { Text("Eliminar") }
                }
                TextButton(onClick = onCancelar) { Text("Cancelar") }
            }
        }
    )
}