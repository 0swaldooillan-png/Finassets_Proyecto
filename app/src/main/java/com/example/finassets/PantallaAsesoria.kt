package com.example.finassets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaAsesoria() {
    var ingresoTxt by remember { mutableStateOf("") }
    val ingreso = ingresoTxt.aNumero()?.takeIf { it > 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Regla 50/30/20", style = MaterialTheme.typography.titleLarge)
        Text(
            "Una guía sencilla para repartir tu ingreso mensual: " +
                    "50% necesidades, 30% gustos y 20% ahorro o pago de deudas.",
            style = MaterialTheme.typography.bodyMedium
        )

        CampoNumero(
            valor = ingresoTxt,
            onCambio = { ingresoTxt = it },
            etiqueta = "Ingreso mensual",
            modifier = Modifier.fillMaxWidth()
        )

        if (ingreso != null) {
            FilaReparto("Necesidades (50%)", "Renta, comida, transporte, servicios", ingreso * 0.50)
            FilaReparto("Gustos (30%)", "Salidas, suscripciones, compras", ingreso * 0.30)
            FilaReparto("Ahorro y deudas (20%)", "Metas, fondo de emergencia, deudas", ingreso * 0.20)
        }

        Text("Consejos generales", style = MaterialTheme.typography.titleMedium)
        Text("• Intenta juntar un fondo de emergencia de 3 a 6 meses de gastos.")
        Text("• Paga primero las deudas con tasas de interés más altas.")
        Text("• Ahorra al inicio del mes, no con lo que sobre al final.")
        Text("• Revisa tus suscripciones: lo pequeño se acumula.")

        Text(
            "Esta información es general y educativa, no sustituye la asesoría " +
                    "de un profesional financiero.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun FilaReparto(titulo: String, detalle: String, monto: Double) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall)
                Text(detalle, style = MaterialTheme.typography.bodySmall)
            }
            Text(dinero(monto), style = MaterialTheme.typography.titleMedium)
        }
    }
}
