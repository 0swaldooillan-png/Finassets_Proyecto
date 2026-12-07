package com.example.finassets

import androidx.compose.ui.graphics.Color


enum class Banco(
    val nombre: String,
    val color: Color,
    val colorTexto: Color = Color.White
) {
    BBVA("BBVA", Color(0xFF0307B7)),
    BANORTE("Banorte", Color(0xFFEB0029)),
    SANTANDER("Santander", Color(0xFFEC0000)),
    HSBC("HSBC", Color(0xFFDB0011)),
    SCOTIABANK("Scotiabank", Color(0xFFEC111A)),
    BANAMEX("Banamex", Color(0xFF00539F)),
    NU("Nu", Color(0xFF820AD1)),
    MERCADO_PAGO("Mercado Pago", Color(0xFFFFEB3B)),
    OTRO("Otro banco", Color(0xFF455A64));

    companion object {

        fun desde(clave: String): Banco = entries.firstOrNull { it.name == clave } ?: OTRO
    }
}