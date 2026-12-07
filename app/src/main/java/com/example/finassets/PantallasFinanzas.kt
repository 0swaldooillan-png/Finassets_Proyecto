package com.example.finassets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.abs

fun dinero(valor: Double): String {
    val texto = String.format(Locale.US, "\$%,.2f", abs(valor))
    return if (valor < 0 && abs(valor) >= 0.005) "-$texto" else texto
}

@Composable
fun PantallaInicio(vm: FinanzasViewModel) {
    val balance by vm.balanceTotal.collectAsState()
    val tarjetas by vm.tarjetas.collectAsState()
    val movimientos by vm.movimientos.collectAsState()


    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "balance") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Balance total", style = MaterialTheme.typography.titleMedium)
                    Text(
                        dinero(balance),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Suma de tus ${tarjetas.size} tarjetas",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item(key = "ingresos_gastos") { TarjetaIngresosGastos(movimientos) }
        item(key = "gastos_categoria") { TarjetaGastosPorCategoria(movimientos) }

        item(key = "ultimos_movimientos") {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Últimos movimientos", style = MaterialTheme.typography.titleMedium)
                    if (movimientos.isEmpty()) {
                        Text(
                            "Aún no hay movimientos.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    movimientos.take(10).forEach { mov ->
                        FilaMovimiento(mov)
                    }
                }
            }
        }
    }
}

@Composable
fun FilaMovimiento(mov: Movimiento, onClick: (() -> Unit)? = null) {
    val categoria = Categoria.desde(mov.categoria)
    val signo = if (mov.monto > 0) "+" else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(categoria.emoji)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                mov.descripcion,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${mov.fecha} · ${categoria.nombre}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            signo + dinero(mov.monto),
            style = MaterialTheme.typography.titleSmall,
            color = colorMonto(mov.monto)
        )
    }
}