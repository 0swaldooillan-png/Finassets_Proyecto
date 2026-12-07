package com.example.finassets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.pow

fun String.aNumero(): Double? = replace(',', '.').toDoubleOrNull()

data class ResultadoInversion(
    val total: Double,
    val aportado: Double,
    val intereses: Double
)


fun calcularInversion(
    inicial: Double,
    mensual: Double,
    tasaAnualPorcentaje: Double,
    anios: Int
): ResultadoInversion {
    val meses = anios * 12
    val r = tasaAnualPorcentaje / 100.0 / 12.0
    val total = if (r == 0.0) {
        inicial + mensual * meses
    } else {
        val factor = (1 + r).pow(meses)
        inicial * factor + mensual * (factor - 1) / r
    }
    val aportado = inicial + mensual * meses
    return ResultadoInversion(total, aportado, total - aportado)
}

@Composable
fun CampoNumero(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
fun PantallaInversiones() {
    var inicialTxt by remember { mutableStateOf("10000") }
    var mensualTxt by remember { mutableStateOf("1000") }
    var tasaTxt by remember { mutableStateOf("8") }
    var aniosTxt by remember { mutableStateOf("5") }

    val inicial = inicialTxt.aNumero()
    val mensual = mensualTxt.aNumero()
    val tasa = tasaTxt.aNumero()
    val anios = aniosTxt.toIntOrNull()

    val resultado = if (
        inicial != null && inicial >= 0 &&
        mensual != null && mensual >= 0 &&
        tasa != null && tasa >= 0 &&
        anios != null && anios in 1..60
    ) {
        calcularInversion(inicial, mensual, tasa, anios)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Simulador de inversión", style = MaterialTheme.typography.titleLarge)

        CampoNumero(inicialTxt, { inicialTxt = it }, "Monto inicial", Modifier.fillMaxWidth())
        CampoNumero(mensualTxt, { mensualTxt = it }, "Aportación mensual", Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoNumero(tasaTxt, { tasaTxt = it }, "Tasa anual (%)", Modifier.weight(1f))
            CampoNumero(aniosTxt, { aniosTxt = it }, "Años", Modifier.weight(1f))
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (resultado == null) {
                    Text("Revisa los datos (años entre 1 y 60).")
                } else {
                    Text("Monto final estimado", style = MaterialTheme.typography.titleMedium)
                    Text(dinero(resultado.total), style = MaterialTheme.typography.headlineMedium)
                    Text("Total aportado: ${dinero(resultado.aportado)}")
                    Text("Intereses generados: ${dinero(resultado.intereses)}")
                }
            }
        }

        Text(
            "Es solo una estimación con tasa constante. Los rendimientos reales " +
                    "pueden variar y no están garantizados.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
