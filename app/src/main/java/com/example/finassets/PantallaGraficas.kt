package com.example.finassets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale



private val ColorIngresos = Color(0xFF2E7D32)
private val ColorGastos = Color(0xFFC62828)
private val LocaleMx = Locale("es", "MX")

data class ResumenMes(val mes: YearMonth, val ingresos: Double, val gastos: Double)

private fun mesDe(m: Movimiento): YearMonth {
    val fecha = Instant.ofEpochMilli(m.fechaMillis).atZone(ZoneId.systemDefault())
    return YearMonth.of(fecha.year, fecha.month)
}

private fun YearMonth.corto(): String =
    month.getDisplayName(TextStyle.SHORT, LocaleMx).replace(".", "")

private fun YearMonth.largo(): String =
    month.getDisplayName(TextStyle.FULL, LocaleMx).replaceFirstChar { it.uppercase() } + " $year"


@Composable
fun TarjetaIngresosGastos(movimientos: List<Movimiento>) {
    val ahora = remember { YearMonth.now() }

    val resumenes = remember(movimientos) {
        (5 downTo 0).map { i ->
            val mes = ahora.minusMonths(i.toLong())
            val delMes = movimientos.filter { mesDe(it) == mes }
            ResumenMes(
                mes = mes,
                ingresos = delMes.filter { it.monto > 0 }.sumOf { it.monto },
                gastos = delMes.filter { it.monto < 0 }.sumOf { -it.monto }
            )
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ingresos vs gastos", style = MaterialTheme.typography.titleMedium)
            Text("Últimos 6 meses", style = MaterialTheme.typography.bodySmall)

            val alturaMaxima = 150
            val maximo = resumenes.maxOf { maxOf(it.ingresos, it.gastos) }.takeIf { it > 0 } ?: 1.0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                resumenes.forEach { r ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.height(alturaMaxima.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height((alturaMaxima * (r.ingresos / maximo)).dp)
                                    .background(ColorIngresos)
                            )
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height((alturaMaxima * (r.gastos / maximo)).dp)
                                    .background(ColorGastos)
                            )
                        }
                        Text(r.mes.corto(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Leyenda("Ingresos", ColorIngresos)
                Leyenda("Gastos", ColorGastos)
            }

            val actual = resumenes.last()
            Text(
                "Este mes: ingresos ${dinero(actual.ingresos)} · gastos ${dinero(actual.gastos)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


@Composable
fun TarjetaGastosPorCategoria(movimientos: List<Movimiento>) {
    val ahora = remember { YearMonth.now() }

    var mesesAtras by rememberSaveable { mutableStateOf(0) }

    val mesElegido = ahora.minusMonths(mesesAtras.toLong())
    val gastosPorCategoria = remember(movimientos, mesesAtras) {
        movimientos
            .filter { mesDe(it) == mesElegido && it.monto < 0 }
            .groupBy { Categoria.desde(it.categoria) }
            .mapValues { (_, lista) -> lista.sumOf { -it.monto } }
            .entries
            .sortedByDescending { it.value }
    }
    val totalGastos = gastosPorCategoria.sumOf { it.value }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Gastos por categoría", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = mesesAtras < 5,
                    onClick = { mesesAtras++ }
                ) { Text("Anterior") }
                Text(mesElegido.largo(), style = MaterialTheme.typography.titleSmall)
                TextButton(
                    enabled = mesesAtras > 0,
                    onClick = { mesesAtras-- }
                ) { Text("Siguiente") }
            }

            if (gastosPorCategoria.isEmpty()) {
                Text("No hay gastos registrados en este mes.", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text("Total: ${dinero(totalGastos)}", style = MaterialTheme.typography.titleMedium)
                gastosPorCategoria.forEach { (categoria, monto) ->
                    val proporcion = (monto / totalGastos).toFloat()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(categoria.nombre, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${dinero(monto)} (${(proporcion * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        LinearProgressIndicator(
                            progress = { proporcion },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Leyenda(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color)
        )
        Text("  $texto", style = MaterialTheme.typography.bodySmall)
    }
}