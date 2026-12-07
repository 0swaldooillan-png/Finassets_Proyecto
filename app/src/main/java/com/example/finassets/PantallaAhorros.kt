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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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

@Composable
fun PantallaAhorros(vm: FinanzasViewModel) {
    val metas by vm.metas.collectAsState()
    val tarjetas by vm.tarjetas.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var metaEditando by remember { mutableStateOf<MetaAhorro?>(null) }
    var metaParaAbonar by remember { mutableStateOf<MetaAhorro?>(null) }
    var metaAEliminar by remember { mutableStateOf<MetaAhorro?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (metas.isEmpty()) {
            Text(
                "Aún no tienes metas de ahorro.\nToca + para crear la primera.",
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
            items(metas) { meta ->
                TarjetaMeta(
                    meta = meta,
                    onAbonar = { metaParaAbonar = meta },
                    onEditar = {
                        metaEditando = meta
                        mostrarFormulario = true
                    },
                    onEliminar = { metaAEliminar = meta }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                metaEditando = null
                mostrarFormulario = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Nueva meta")
        }
    }

    if (mostrarFormulario) {
        DialogoMeta(
            inicial = metaEditando,
            onCancelar = {
                mostrarFormulario = false
                metaEditando = null
            },
            onGuardar = { nombre, objetivo, ahorrado ->
                val editando = metaEditando
                if (editando == null) {
                    vm.agregarMeta(nombre, objetivo)
                } else {
                    vm.editarMeta(editando.copy(nombre = nombre, objetivo = objetivo, ahorrado = ahorrado))
                }
                mostrarFormulario = false
                metaEditando = null
            }
        )
    }

    metaParaAbonar?.let { meta ->
        DialogoAbono(
            meta = meta,
            tarjetas = tarjetas,
            onCancelar = { metaParaAbonar = null },
            onGuardar = { monto, tarjetaId ->
                vm.abonarAMeta(meta, monto, tarjetaId)
                metaParaAbonar = null
            }
        )
    }

    metaAEliminar?.let { meta ->
        AlertDialog(
            onDismissRequest = { metaAEliminar = null },
            title = { Text("¿Eliminar meta?") },
            text = {
                Text(
                    "Se eliminará \"${meta.nombre}\" y su progreso (${dinero(meta.ahorrado)}). " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminarMeta(meta.id)
                        metaAEliminar = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { metaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun TarjetaMeta(
    meta: MetaAhorro,
    onAbonar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val progreso = (meta.ahorrado / meta.objetivo).toFloat().coerceIn(0f, 1f)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(meta.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                "${dinero(meta.ahorrado)} de ${dinero(meta.objetivo)}",
                style = MaterialTheme.typography.bodyMedium
            )
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (progreso >= 1f) "¡Meta cumplida!" else "${(progreso * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedButton(onClick = onAbonar) { Text("Abonar") }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditar) { Text("Editar") }
                TextButton(
                    onClick = onEliminar,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            }
        }
    }
}


@Composable
fun DialogoMeta(
    inicial: MetaAhorro?,
    onCancelar: () -> Unit,
    onGuardar: (String, Double, Double) -> Unit
) {
    var nombre by remember { mutableStateOf(inicial?.nombre ?: "") }
    var objetivoTxt by remember {
        mutableStateOf(inicial?.let { String.format(Locale.US, "%.2f", it.objetivo) } ?: "")
    }
    var ahorradoTxt by remember {
        mutableStateOf(inicial?.let { String.format(Locale.US, "%.2f", it.ahorrado) } ?: "0")
    }

    val objetivo = objetivoTxt.aNumero()
    val ahorrado = ahorradoTxt.aNumero()
    val valido = nombre.isNotBlank() &&
            objetivo != null && objetivo > 0 &&
            ahorrado != null && ahorrado >= 0

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial == null) "Nueva meta de ahorro" else "Editar meta") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(40) },
                    label = { Text("¿Para qué estás ahorrando?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = objetivoTxt,
                    onValueChange = { objetivoTxt = it },
                    label = { Text("Monto objetivo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (inicial != null) {
                    OutlinedTextField(
                        value = ahorradoTxt,
                        onValueChange = { ahorradoTxt = it },
                        label = { Text("Ahorrado hasta ahora") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = { onGuardar(nombre.trim(), objetivo!!, ahorrado!!) }
            ) { Text(if (inicial == null) "Crear" else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoAbono(
    meta: MetaAhorro,
    tarjetas: List<Tarjeta>,
    onCancelar: () -> Unit,
    onGuardar: (Double, Int?) -> Unit
) {
    var montoTexto by remember { mutableStateOf("") }

    var tarjetaId by remember { mutableStateOf<Int?>(null) }

    val monto = montoTexto.aNumero()
    val valido = monto != null && monto > 0

    val tarjetaElegida = tarjetas.firstOrNull { it.id == tarjetaId }
    val quedariaEnNegativo = tarjetaElegida != null && monto != null &&
            tarjetaElegida.saldo >= 0 && tarjetaElegida.saldo - monto < 0

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Abonar a ${meta.nombre}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = montoTexto,
                    onValueChange = { montoTexto = it },
                    label = { Text("Monto a abonar") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("¿De dónde sale el dinero?", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = tarjetaId == null,
                        onClick = { tarjetaId = null },
                        label = { Text("Sin tarjeta (efectivo)") }
                    )
                    tarjetas.forEach { t ->
                        FilterChip(
                            selected = tarjetaId == t.id,
                            onClick = { tarjetaId = t.id },
                            label = { Text("${t.nombre} •••• ${t.ultimos4}") }
                        )
                    }
                }

                if (tarjetaElegida != null) {
                    Text(
                        "Se descontará de la tarjeta y quedará registrado como un movimiento.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (quedariaEnNegativo) {
                    Text(
                        "Ojo: esta tarjeta quedaría con saldo negativo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = { onGuardar(monto!!, tarjetaId) }
            ) { Text("Abonar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}